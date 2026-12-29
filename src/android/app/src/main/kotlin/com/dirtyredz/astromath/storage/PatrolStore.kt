package com.dirtyredz.astromath.storage

import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import com.dirtyredz.astromath.players.Cadet
import com.dirtyredz.astromath.players.Picture
import com.dirtyredz.astromath.players.Player
import com.dirtyredz.astromath.session.HistoricalBest
import com.dirtyredz.astromath.session.PatrolLaunch
import com.dirtyredz.astromath.session.RunCommit
import com.dirtyredz.astromath.hub.Station
import com.dirtyredz.astromath.shop.CREDIT_RULES

internal fun SQLiteDatabase.pilotsWithProgress(): List<Player> {
    val pilots = mutableListOf<Player>()
    rawQuery("""SELECT id,nickname,picture,style,hair,skin,eyes,coalesce(saved,0)
        FROM pilot LEFT JOIN (
            SELECT pilot,count(*) AS saved FROM receipt WHERE rules=? GROUP BY pilot
        ) AS progress ON pilot.id=progress.pilot ORDER BY pilot.rowid""", arrayOf(PatrolLaunch.RULES.toString())).use {
        while (it.moveToNext()) {
            pilots.add(Player(
                id = it.getString(0),
                nickname = it.getString(1),
                picture = Picture.valueOf(it.getString(2)),
                cadet = Cadet(it.getInt(3), it.getInt(4), it.getInt(5), it.getInt(6)),
                savedPatrols = it.getInt(7),
            ))
        }
    }
    return pilots
}

/** What separates one best-score table from another; the leaderboard read and the save share it. */
private data class RecordKey(val grade: Int, val activity: String, val mission: String, val rules: Int)

internal data class PatrolRecords(val scores: Map<String, Int>, val history: List<HistoricalBest>)

internal fun SQLiteDatabase.patrolRecords(grade: Int): PatrolRecords {
    val scores = mutableMapOf<String, Int>()
    val history = mutableListOf<HistoricalBest>()
    val key = RecordKey(grade, Station.PATROL.activity, PatrolLaunch.MISSION, PatrolLaunch.RULES)
    rawQuery("""SELECT pilot,grade,points,rules FROM best WHERE activity=? AND mission=?
        AND (rules=1 OR (grade=? AND rules=?)) ORDER BY pilot,grade""",
        arrayOf(key.activity, key.mission, key.grade.toString(), key.rules.toString())).use {
        while (it.moveToNext()) {
            if (it.getInt(3) == 1) history.add(HistoricalBest(it.getString(0), it.getInt(1), it.getInt(2)))
            else scores[it.getString(0)] = it.getInt(2)
        }
    }
    return PatrolRecords(scores, history)
}

internal fun SQLiteDatabase.patrolEarnings(pilot: String): Long {
    return rawQuery("""SELECT coalesce(sum(points),0) FROM receipt
        WHERE pilot=? AND mission=? AND (
            (activity=? AND rules IN (${CREDIT_RULES.joinToString()})) OR
            (activity IN (?,?,?) AND rules=2))""",
        arrayOf(pilot, PatrolLaunch.MISSION, Station.PATROL.activity, Station.FREIGHT.activity, Station.MOON.activity,
            Station.REPAIR.activity)
    ).use { it.moveToFirst(); it.getLong(0) }
}

internal data class PatrolResult(val best: Int, val improved: Boolean)

/** Called in the same transaction as the required session refresh. */
internal fun SQLiteDatabase.savePatrol(run: RunCommit): PatrolResult {
    val launch = run.launch
    val record = with(launch) { RecordKey(grade, activity, mission, rules) }
    val key = with(record) { arrayOf(launch.player.id, grade.toString(), activity, mission, rules.toString()) }
    val filter = "pilot=? AND grade=? AND activity=? AND mission=? AND rules=?"
    // Receipts are append-only. Match a retry against its original ordinal, even after promotion.
    rawQuery("""SELECT improved,result_best,
        (SELECT count(*) FROM receipt AS prior WHERE prior.pilot=r.pilot
            AND prior.rules=r.rules AND prior.rowid<r.rowid)
        FROM receipt AS r WHERE run=? AND $filter AND points=?""",
        arrayOf(launch.id, *key, run.score.toString())).use {
        if (it.moveToFirst()) {
            if (it.getInt(2) != launch.player.savedPatrols) throw SQLException("Conflicting patrol")
            return PatrolResult(it.getInt(1), it.getInt(0) == 1)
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
    return PatrolResult(best, improved)
}
