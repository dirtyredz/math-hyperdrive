package com.dirtyredz.astromath.storage

import android.content.Context
import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.session.*
import com.dirtyredz.astromath.shop.*
import kotlinx.coroutines.sync.Mutex

interface PlayerStore {
    /** Shared by every caller of this store to run its calls in request order. */
    val queue: Mutex
    fun settings(): DeviceSettings
    fun configure(settings: DeviceSettings)
    fun load(): PlayerSession?
    fun select(id: String): PlayerSession?
    fun save(player: Player): PlayerSession?
    fun saveBonus(receipt: BonusReceipt): Long?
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

class GameDatabase(context: Context) : SQLiteOpenHelper(context, "patrol.db", null, 4), PlayerStore {
    private val prefs = context.getSharedPreferences("cadet", Context.MODE_PRIVATE)
    override val queue = Mutex()

    override fun settings() = readSettings(prefs.all)

    override fun configure(settings: DeviceSettings) {
        prefs.edit().putBoolean("muted", settings.muted).putBoolean("reduced", settings.reduced).apply()
    }

    override fun onConfigure(db: SQLiteDatabase) = db.setForeignKeyConstraintsEnabled(true)

    override fun onCreate(db: SQLiteDatabase) {
        createProfiles(db)
        db.createShop()
        db.createBonus()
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
        check(oldVersion in 1..3 && newVersion == 4)
        if (oldVersion == 1) {
            db.execSQL("ALTER TABLE best RENAME TO old_best")
            val guest = createProfiles(db)
            db.execSQL("INSERT INTO best SELECT ?, grade, ?, ?, ?, points FROM old_best",
                arrayOf<Any>(guest.id, "sum-patrol", "six", 1))
            db.execSQL("DROP TABLE old_best")
        }
        if (oldVersion < 3) db.createShop()
        db.createBonus()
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
        val selected = rawQuery("SELECT pilot FROM selection", null).use {
            if (!it.moveToFirst()) throw SQLException("Missing pilot selection")
            it.getString(0)
        }
        val pilots = pilotsWithProgress()
        val active = pilots.firstOrNull { it.id == selected } ?: throw SQLException("Missing pilot")
        val shop = shop(selected)
        val records = try {
            patrolRecords(active.rank.grade)
        } catch (error: SQLException) {
            if (requireRecords) throw error
            // A loaded pilot can still fly when only the leaderboard is unavailable.
            PatrolRecords(emptyMap(), emptyList())
        }
        return PlayerSession(active, pilots, records.scores, records.history, shop, stars(selected))
    }

    override fun updateShop(pilot: String, item: Sidekick, action: ShopAction) = transaction {
        applyShopAction(pilot, item, action)
        session()
    }

    override fun saveBonus(receipt: BonusReceipt) = transaction { bank(receipt) }

    override fun complete(run: RunCommit) = transaction {
        val result = savePatrol(run)
        CommittedRun(run, result.best, result.improved, session(requireRecords = true))
    }
}
