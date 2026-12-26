package com.dirtyredz.astromath.storage

import android.content.Context
import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.session.*
import com.dirtyredz.astromath.shop.*

interface PlayerStore : AutoCloseable {
    fun settings(): DeviceSettings
    fun configure(settings: DeviceSettings)
    fun load(): PlayerSession?
    fun select(id: String): PlayerSession?
    fun save(player: Player): PlayerSession?
    fun complete(run: RunCommit): CommittedRun?
    fun updateShop(pilot: String, item: Sidekick, action: ShopAction): PlayerSession?
}

internal fun readCadet(saved: Map<String, *>) = Cadet(
    style = saved["style"] as? Int ?: 0,
    hair = saved["hair"] as? Int ?: 0,
    skin = saved["skin"] as? Int ?: 1,
    eyes = if (saved["emoji"] == true) 5 else 0,
)

internal fun readSettings(saved: Map<String, *>) = DeviceSettings(
    muted = saved["muted"] == true,
    reduced = saved["reduced"] == true,
)

class GameDatabase(context: Context) : SQLiteOpenHelper(context, "patrol.db", null, 3), PlayerStore {
    private val prefs = context.getSharedPreferences("cadet", Context.MODE_PRIVATE)

    override fun settings() = readSettings(prefs.all)

    override fun configure(settings: DeviceSettings) {
        prefs.edit().putBoolean("muted", settings.muted).putBoolean("reduced", settings.reduced).apply()
    }

    override fun onConfigure(db: SQLiteDatabase) = db.setForeignKeyConstraintsEnabled(true)

    override fun onCreate(db: SQLiteDatabase) {
        createProfiles(db)
        db.createShop()
    }

    private fun createProfiles(db: SQLiteDatabase): Player {
        db.execSQL("""CREATE TABLE pilot(
            id TEXT PRIMARY KEY NOT NULL, nickname TEXT NOT NULL, picture TEXT NOT NULL,
            grade INTEGER NOT NULL, style INTEGER NOT NULL, hair INTEGER NOT NULL,
            skin INTEGER NOT NULL, eyes INTEGER NOT NULL)""")
        db.execSQL("CREATE TABLE selection(slot INTEGER PRIMARY KEY CHECK(slot=1), pilot TEXT NOT NULL REFERENCES pilot(id))")
        db.execSQL("""CREATE TABLE best(
            pilot TEXT NOT NULL REFERENCES pilot(id), grade INTEGER NOT NULL,
            activity TEXT NOT NULL, mission TEXT NOT NULL, rules INTEGER NOT NULL, points INTEGER NOT NULL,
            PRIMARY KEY(pilot, grade, activity, mission, rules))""")
        db.execSQL("""CREATE TABLE receipt(
            run TEXT PRIMARY KEY NOT NULL, pilot TEXT NOT NULL REFERENCES pilot(id), grade INTEGER NOT NULL,
            activity TEXT NOT NULL, mission TEXT NOT NULL, rules INTEGER NOT NULL, points INTEGER NOT NULL,
            improved INTEGER NOT NULL, result_best INTEGER NOT NULL)""")
        val guest = Player("Guest", Picture.SHIP, readCadet(prefs.all))
        db.writePilot(guest, prefs.all["grade"] as? Int)
        db.execSQL("INSERT INTO selection VALUES(1, ?)", arrayOf(guest.id))
        return guest
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        check(oldVersion in 1..2 && newVersion == 3)
        if (oldVersion == 1) {
            db.execSQL("ALTER TABLE best RENAME TO old_best")
            val guest = createProfiles(db)
            db.execSQL("INSERT INTO best SELECT ?, grade, ?, ?, ?, points FROM old_best",
                arrayOf<Any>(guest.id, "sum-patrol", "six", 1))
            db.execSQL("DROP TABLE old_best")
        }
        db.createShop()
    }

    private inline fun <T> transaction(block: SQLiteDatabase.() -> T): T? = try {
        with(writableDatabase) {
            beginTransaction()
            try {
                val result = block()
                setTransactionSuccessful()
                result
            } finally {
                endTransaction()
            }
        }
    } catch (_: SQLException) {
        null
    }

    private fun SQLiteDatabase.writePilot(player: Player, importedGrade: Int? = null) = with(player.cadet) {
        val fields = arrayOf<Any>(player.nickname, player.picture.name, style, hair, skin, eyes, player.id)
        execSQL("""INSERT OR IGNORE INTO pilot(grade,nickname,picture,style,hair,skin,eyes,id)
            VALUES(?,?,?,?,?,?,?,?)""", arrayOf<Any>(importedGrade ?: -1, *fields))
        execSQL("""UPDATE pilot SET nickname=?,picture=?,style=?,hair=?,skin=?,eyes=?
            WHERE id=?""", fields)
    }

    override fun load() = transaction { session() }

    override fun select(id: String) = transaction { activate(id) }

    override fun save(player: Player) = transaction {
        writePilot(player)
        ensureStarter(player.id)
        activate(player.id)
    }

    private fun SQLiteDatabase.activate(id: String): PlayerSession {
        execSQL("UPDATE selection SET pilot=?", arrayOf(id))
        return session()
    }

    private fun SQLiteDatabase.session(requireRecords: Boolean = false): PlayerSession {
        val pilots = mutableListOf<Player>()
        val selected = rawQuery("SELECT pilot FROM selection", null).use {
            if (!it.moveToFirst()) throw SQLException("Missing pilot selection")
            it.getString(0)
        }
        rawQuery("""SELECT id,nickname,picture,grade,style,hair,skin,eyes,coalesce(saved,0)
            FROM pilot LEFT JOIN (
                SELECT pilot,count(*) AS saved FROM receipt WHERE rules=? GROUP BY pilot
            ) AS progress ON pilot.id=progress.pilot ORDER BY pilot.rowid""", arrayOf(PatrolLaunch.RULES.toString())).use {
            while (it.moveToNext()) {
                val cadet = Cadet(it.getInt(4), it.getInt(5), it.getInt(6), it.getInt(7))
                pilots.add(Player(it.getString(1), Picture.valueOf(it.getString(2)), cadet, it.getString(0),
                    savedPatrols = it.getInt(8), historicalGrade = it.getInt(3).takeIf { grade -> grade >= 0 }))
            }
        }
        val active = pilots.firstOrNull { it.id == selected } ?: throw SQLException("Missing pilot")
        val shop = shop(selected)
        return try {
            val scores = mutableMapOf<String, Int>()
            val history = mutableListOf<HistoricalBest>()
            val key = arrayOf(PatrolLaunch.ACTIVITY, PatrolLaunch.MISSION,
                active.rank.grade.toString(), PatrolLaunch.RULES.toString())
            rawQuery("""SELECT pilot,grade,points,rules FROM best WHERE activity=? AND mission=?
                AND (rules=1 OR (grade=? AND rules=?)) ORDER BY pilot,grade""", key).use {
                while (it.moveToNext()) {
                    if (it.getInt(3) == 1) history.add(HistoricalBest(it.getString(0), it.getInt(1), it.getInt(2)))
                    else scores[it.getString(0)] = it.getInt(2)
                }
            }
            PlayerSession(active, pilots, scores, history, shop)
        } catch (error: SQLException) {
            if (requireRecords) throw error
            // A loaded pilot can still fly when only the leaderboard is unavailable.
            PlayerSession(active, pilots, emptyMap(), shop = shop)
        }
    }

    override fun updateShop(pilot: String, item: Sidekick, action: ShopAction) = transaction {
        applyShopAction(pilot, item, action)
        session()
    }

    override fun complete(run: RunCommit) = transaction {
        val launch = run.launch
        val key = with(launch) { arrayOf(player.id, grade.toString(), activity, mission, rules.toString()) }
        val filter = "pilot=? AND grade=? AND activity=? AND mission=? AND rules=?"
        // Receipts are append-only. Match a retry against its original ordinal, even after promotion.
        rawQuery("""SELECT improved,result_best,
            (SELECT count(*) FROM receipt AS prior WHERE prior.pilot=r.pilot
                AND prior.rules=r.rules AND prior.rowid<r.rowid)
            FROM receipt AS r WHERE run=? AND $filter AND points=?""",
            arrayOf(launch.id, *key, run.score.toString())).use {
            if (it.moveToFirst()) {
                if (it.getInt(2) != launch.player.savedPatrols) throw SQLException("Conflicting patrol")
                return@transaction CommittedRun(run, it.getInt(1), it.getInt(0) == 1, session(requireRecords = true))
            }
        }
        rawQuery("SELECT count(*) FROM receipt WHERE pilot=? AND rules=?",
            arrayOf(launch.player.id, launch.rules.toString())).use {
            it.moveToFirst()
            if (it.getInt(0) != launch.player.savedPatrols) throw SQLException("Stale patrol")
        }
        val previous = rawQuery("SELECT points FROM best WHERE $filter", key).use {
            if (it.moveToFirst()) it.getInt(0) else null
        }
        val improved = previous == null || run.score > previous
        val best = maxOf(previous ?: 0, run.score)
        execSQL("INSERT INTO receipt VALUES(?,?,?,?,?,?,?,?,?)",
            arrayOf<Any>(launch.id, *key, run.score, if (improved) 1 else 0, best))
        if (improved) {
            execSQL("INSERT OR REPLACE INTO best VALUES(?,?,?,?,?,?)", arrayOf<Any>(*key, best))
        }
        CommittedRun(run, best, improved, session(requireRecords = true))
    }
}
