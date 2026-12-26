package com.dirtyredz.astromath.storage

import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import com.dirtyredz.astromath.session.PatrolLaunch
import com.dirtyredz.astromath.shop.*

internal fun SQLiteDatabase.createShop() {
    execSQL("""CREATE TABLE purchase(
        pilot TEXT NOT NULL REFERENCES pilot(id), item TEXT NOT NULL,
        cost INTEGER NOT NULL CHECK(cost >= 0), PRIMARY KEY(pilot,item))""")
    execSQL("""CREATE TABLE equipment(
        pilot TEXT PRIMARY KEY NOT NULL, item TEXT NOT NULL,
        FOREIGN KEY(pilot,item) REFERENCES purchase(pilot,item))""")
    execSQL("INSERT INTO purchase SELECT id,?,0 FROM pilot", arrayOf(Sidekick.TEMPO.id))
    execSQL("INSERT INTO equipment SELECT pilot,item FROM purchase")
}

internal fun SQLiteDatabase.ensureStarter(pilot: String) {
    val args = arrayOf(pilot, Sidekick.TEMPO.id)
    execSQL("INSERT OR IGNORE INTO purchase VALUES(?,?,0)", args)
    execSQL("INSERT OR IGNORE INTO equipment VALUES(?,?)", args)
}

internal fun SQLiteDatabase.shop(pilot: String): Shop {
    val earned = rawQuery("""SELECT coalesce(sum(points),0) FROM receipt
        WHERE pilot=? AND activity=? AND mission=? AND rules IN (1,?)""",
        arrayOf(pilot, PatrolLaunch.ACTIVITY, PatrolLaunch.MISSION, PatrolLaunch.RULES.toString())
    ).use { it.moveToFirst(); it.getLong(0) }
    val owned = mutableSetOf<Sidekick>()
    var equipped: Sidekick? = null
    var balance = earned
    rawQuery("""SELECT p.item,p.cost,e.item FROM purchase p
        JOIN equipment e ON p.pilot=e.pilot WHERE p.pilot=?""", arrayOf(pilot)).use {
        while (it.moveToNext()) {
            val id = it.getString(0)
            val item = Sidekick.entries.firstOrNull { candidate -> candidate.id == id }
                ?: throw SQLException("Unknown sidekick")
            owned.add(item)
            if (id == it.getString(2)) equipped = item
            balance -= it.getLong(1)
        }
    }
    if (balance < 0 || Sidekick.TEMPO !in owned) throw SQLException("Invalid shop")
    return Shop(balance, owned, equipped ?: throw SQLException("Missing equipment"))
}

internal fun SQLiteDatabase.applyShopAction(pilot: String, item: Sidekick, action: ShopAction) {
    rawQuery("SELECT 1 FROM selection WHERE pilot=?", arrayOf(pilot)).use {
        if (!it.moveToFirst()) throw SQLException("Pilot changed")
    }
    val state = shop(pilot)
    when (action) {
        ShopAction.BUY -> {
            if (!state.canBuy(item)) throw SQLException("Unavailable purchase")
            execSQL("INSERT INTO purchase VALUES(?,?,?)", arrayOf<Any>(pilot, item.id, item.price))
        }
        ShopAction.EQUIP -> {
            if (item !in state.owned) throw SQLException("Unowned sidekick")
            execSQL("UPDATE equipment SET item=? WHERE pilot=?", arrayOf(item.id, pilot))
        }
    }
}
