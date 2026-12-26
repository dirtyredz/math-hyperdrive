package com.dirtyredz.astromath.storage

import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.session.*
import com.dirtyredz.astromath.shop.Shop
import com.dirtyredz.astromath.shop.ShopAction.*
import com.dirtyredz.astromath.shop.Sidekick.*
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.SQLiteMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@SQLiteMode(SQLiteMode.Mode.NATIVE)
class ShopStoreTest {
    private val context get() = RuntimeEnvironment.getApplication()

    @Before fun reset() {
        context.deleteDatabase("patrol.db")
    }

    private fun GameDatabase.earn(score: Int): RunCommit {
        val run = RunCommit(PatrolLaunch(load()!!.active), score)
        checkNotNull(complete(run))
        return run
    }

    @Test fun exactPriceRetryReequipAndRestartStayWithPilot() {
        val pilot = GameDatabase(context).use { db ->
            val initial = db.load()!!
            val id = initial.active.id
            assertEquals(Shop(), initial.shop)
            val first = db.earn(60)
            db.earn(60)
            assertNull(db.updateShop(id, RIPPLE, BUY))
            assertNull(db.updateShop(id, RIPPLE, EQUIP))
            db.earn(20)
            assertEquals(140L, db.complete(first)!!.session.shop.balance)
            val bought = db.updateShop(id, RIPPLE, BUY)!!.shop
            assertEquals(Shop(0, setOf(TEMPO, RIPPLE), TEMPO), bought)
            assertNull(db.updateShop(id, RIPPLE, BUY))
            assertEquals(RIPPLE, db.updateShop(id, RIPPLE, EQUIP)!!.shop.equipped)
            assertEquals(bought, db.updateShop(id, TEMPO, EQUIP)!!.shop)
            db.updateShop(id, RIPPLE, EQUIP)!!
            assertEquals(0L, db.complete(first)!!.session.shop.balance)
            id
        }
        GameDatabase(context).use { db ->
            val restored = db.load()!!
            assertEquals(Shop(0, setOf(TEMPO, RIPPLE), RIPPLE), restored.shop)
            assertEquals(restored.shop, db.save(restored.active.copy(nickname = "New"))!!.shop)
            val other = db.save(Player("New", Picture.SHIP))!!
            assertEquals(Shop(), other.shop)
            assertNull(db.updateShop(pilot, TEMPO, EQUIP))
            assertNull(db.updateShop(other.active.id, RIPPLE, EQUIP))
            db.earn(50)
            assertEquals(restored.shop, db.select(pilot)!!.shop)
            assertEquals(Shop(50), db.select(other.active.id)!!.shop)
        }
    }

    @Test fun failureRollsBackPurchaseAndEquipment() {
        GameDatabase(context).use { db ->
            val id = db.load()!!.active.id
            repeat(3) { db.earn(50) }
            val sql = db.writableDatabase
            sql.execSQL("""CREATE TRIGGER fail AFTER INSERT ON purchase
                BEGIN SELECT RAISE(FAIL,'full'); END""")
            assertNull(db.updateShop(id, RIPPLE, BUY))
            assertEquals(Shop(150), db.load()!!.shop)
            sql.execSQL("DROP TRIGGER fail")
            val owned = db.updateShop(id, RIPPLE, BUY)!!.shop
            sql.execSQL("""CREATE TRIGGER fail AFTER UPDATE ON equipment
                BEGIN SELECT RAISE(FAIL,'full'); END""")
            assertNull(db.updateShop(id, RIPPLE, EQUIP))
            assertEquals(owned, db.load()!!.shop)
        }
    }

    @Test fun simultaneousPurchasesCannotDoubleChargeOrOverdraw() {
        GameDatabase(context).use { db ->
            val id = db.load()!!.active.id
            repeat(5) { db.earn(60) }
            fun race() = runBlocking {
                List(2) { async(Dispatchers.IO) { db.updateShop(id, RIPPLE, BUY) } }.awaitAll()
            }
            assertEquals(1, race().count { it != null })
            assertEquals(160L, db.load()!!.shop.balance)
            db.earn(20)
            val attempts = runBlocking {
                listOf(PURL, FIZZ).map { async(Dispatchers.IO) { db.updateShop(id, it, BUY) } }.awaitAll()
            }
            assertEquals(1, attempts.count { it != null })
            assertTrue(db.load()!!.shop.balance in setOf(0L, 20L))
        }
    }
}
