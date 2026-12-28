package com.dirtyredz.astromath.storage

import android.database.sqlite.SQLiteDatabase
import java.util.UUID

data class BonusReceipt(
    val pilot: String,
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

/** Adds one flight's stars to the stored total. Banking the latest flight again adds nothing. */
internal fun SQLiteDatabase.bank(receipt: BonusReceipt): Long {
    val (pilot, flight) = receipt
    val latest = rawQuery("SELECT flight FROM bonus WHERE pilot=?", arrayOf(pilot)).use {
        if (it.moveToFirst()) it.getString(0) else null
    }
    if (latest == null) {
        execSQL("INSERT INTO bonus VALUES(?,?,?)", arrayOf<Any>(flight, pilot, BonusReceipt.STARS))
    } else if (latest != flight) {
        execSQL("UPDATE bonus SET flight=?, stars=stars+? WHERE pilot=?",
            arrayOf<Any>(flight, BonusReceipt.STARS, pilot))
    }
    return stars(pilot)
}
