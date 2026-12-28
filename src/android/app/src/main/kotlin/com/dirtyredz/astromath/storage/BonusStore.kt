package com.dirtyredz.astromath.storage

import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import java.util.UUID

data class BonusReceipt(
    val pilot: String,
    val previous: Long,
    val flight: String = UUID.randomUUID().toString(),
) {
    companion object {
        const val STARS = 8
    }
}

internal fun SQLiteDatabase.createBonus() {
    execSQL("""CREATE TABLE bonus(
        flight TEXT PRIMARY KEY NOT NULL, pilot TEXT UNIQUE NOT NULL REFERENCES pilot(id),
        stars INTEGER NOT NULL CHECK(stars > 0 AND stars % 8 = 0))""")
}

internal fun SQLiteDatabase.stars(pilot: String): Long =
    rawQuery("SELECT stars FROM bonus WHERE pilot=?", arrayOf(pilot)).use {
        if (it.moveToFirst()) it.getLong(0) else 0L
    }

internal fun SQLiteDatabase.bank(receipt: BonusReceipt): Long {
    val (pilot, previous, flight) = receipt
    val total = previous + BonusReceipt.STARS
    rawQuery("SELECT flight, stars FROM bonus WHERE pilot=?", arrayOf(pilot)).use {
        if (it.moveToFirst()) {
            val current = it.getLong(1)
            if (it.getString(0) == flight && current == total) return current
            // Only the latest flight can be pending. Reject older retries after compaction.
            if (current != previous || it.getString(0) == flight) throw SQLException("Stale flight")
            execSQL("UPDATE bonus SET flight=?, stars=? WHERE pilot=?", arrayOf<Any>(flight, total, pilot))
        } else {
            if (previous != 0L) throw SQLException("Missing previous flight")
            execSQL("INSERT INTO bonus VALUES(?,?,?)", arrayOf<Any>(flight, pilot, total))
        }
    }
    return stars(pilot)
}
