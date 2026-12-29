package com.dirtyredz.astromath.storage

import com.dirtyredz.astromath.hub.Station
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.dirtyredz.astromath.cockpit.CockpitEngine
import com.dirtyredz.astromath.cockpit.Phase
import com.dirtyredz.astromath.math.PatrolMix
import com.dirtyredz.astromath.players.*
import com.dirtyredz.astromath.session.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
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
class GameDatabaseTest {
    private val context get() = RuntimeEnvironment.getApplication()
    private val prefs get() = context.getSharedPreferences("cadet", Context.MODE_PRIVATE)

    @Before fun reset() {
        context.deleteDatabase("patrol.db")
        prefs.edit().clear().commit()
    }

    private fun legacyPreferences() {
        prefs.edit().putInt("grade", 5).putInt("style", 2).putInt("hair", 3)
            .putInt("skin", 0).putBoolean("emoji", true).putInt("eyes", 2)
            .putBoolean("muted", true).putBoolean("reduced", true).commit()
    }

    private fun legacyDatabase(block: SQLiteDatabase.() -> Unit) {
        context.openOrCreateDatabase("patrol.db", Context.MODE_PRIVATE, null).use {
            it.execSQL("CREATE TABLE best(grade INTEGER PRIMARY KEY, points INTEGER NOT NULL)")
            it.execSQL("INSERT INTO best VALUES (0,0),(1,72),(2,48),(3,30),(4,50),(5,60)")
            it.version = 1
            it.block()
        }
    }

    private fun SQLiteDatabase.countRows(table: String) =
        rawQuery("SELECT count(*) FROM $table", null).use { it.moveToFirst(); it.getInt(0) }

    private fun GameDatabase.storedGrade(pilot: Player) =
        readableDatabase.rawQuery("SELECT grade FROM pilot WHERE id=?", arrayOf(pilot.id)).use {
            check(it.moveToFirst())
            it.getInt(0)
        }

    @Test fun preferencesAloneSeedGuestExactlyOnce() {
        legacyPreferences()
        val edited = GameDatabase(context).use { db ->
            val guest = db.load()!!.pilots.single()
            assertEquals(Cadet(2, 3, 0, 5), guest.cadet)
            assertEquals(5, db.storedGrade(guest))
            assertEquals("Cadet I", guest.rank.title)
            assertEquals(DeviceSettings(true, true), db.settings())
            db.save(guest.copy(cadet = Cadet()))!!.active
        }
        GameDatabase(context).use { db ->
            assertEquals(edited, db.load()!!.active)
            assertEquals(DeviceSettings(true, true), db.settings())
        }
    }

    @Test fun upgradePreservesAllRawTotalsAndDoesNotFabricateRuns() {
        legacyPreferences()
        legacyDatabase {}
        GameDatabase(context).use { db ->
            val guest = db.load()!!.active
            assertEquals(Cadet(2, 3, 0, 5), guest.cadet)
            assertEquals(5, db.storedGrade(guest))
            assertEquals("Cadet I", guest.rank.title)
            assertEquals(4, db.readableDatabase.version)
            val history = listOf(0, 72, 48, 30, 50, 60).mapIndexed { grade, points ->
                HistoricalBest(guest.id, grade, points)
            }
            assertEquals(history, db.load()!!.history)
            assertTrue(db.load()!!.records.isEmpty())
            assertEquals(0L, db.load()!!.shop.balance)
            assertEquals(0, db.readableDatabase.countRows("receipt"))
            val result = db.complete(RunCommit(PatrolLaunch(guest), 40))!!
            assertEquals(40, result.best)
            assertEquals(history, result.session.history)
            assertEquals(6, result.session.active.completedQuestions)
        }
    }

    @Test fun upgradeFrom016KeepsRankedDataAndCompactsOnlyBonusReceipts() {
        val before = GameDatabase(context).use { db ->
            val guest = db.load()!!.active
            val session = db.complete(RunCommit(PatrolLaunch(guest), 40))!!.session
            db.writableDatabase.apply {
                execSQL("DROP TABLE bonus")
                version = 3
            }
            session
        }
        val first = BonusReceipt(before.active.id)
        GameDatabase(context).use { db ->
            assertEquals(before, db.load())
            assertEquals(4, db.readableDatabase.version)
            assertEquals(8L, db.saveBonus(first))
        }
        GameDatabase(context).use { db ->
            assertEquals(8L, db.saveBonus(first))
            assertEquals(before.copy(bonusStars = 8), db.load())
            val other = db.save(Player("Rio", Picture.MOON))!!
            assertEquals(0L, other.bonusStars)
            assertNull(db.saveBonus(first.copy(pilot = other.active.id)))
            assertEquals(8L, db.saveBonus(BonusReceipt(other.active.id)))
            assertEquals(8L, db.select(before.active.id)!!.bonusStars)
            val second = BonusReceipt(before.active.id)
            assertEquals(16L, db.saveBonus(second))
            assertEquals(16L, db.saveBonus(second))
        }
        GameDatabase(context).use { db ->
            val after = db.load()!!
            assertEquals(before.copy(pilots = after.pilots, bonusStars = 16), after)
            assertEquals(2, db.readableDatabase.countRows("bonus"))
            assertEquals(1, db.readableDatabase.countRows("receipt"))
            assertEquals(1, db.readableDatabase.countRows("best"))
            assertEquals(8L, db.select(after.pilots.single { it.id != first.pilot }.id)!!.bonusStars)
        }
    }

    @Test fun populatedV2KeepsHistoricalGradesAndReceiptsAcrossRankedPlay() {
        legacyPreferences()
        GameDatabase(context).use { db ->
            val sql = db.writableDatabase
            sql.execSQL("DROP TABLE equipment")
            sql.execSQL("DROP TABLE purchase")
            sql.execSQL("DROP TABLE bonus")
            sql.version = 2
            sql.execSQL("INSERT INTO pilot VALUES('moon','Guest','MOON',3,1,2,3,4)")
            sql.execSQL("UPDATE selection SET pilot='moon'")
            sql.execSQL("INSERT INTO best SELECT id,grade,'sum-patrol','six',1,48 FROM pilot")
            sql.execSQL("INSERT INTO receipt SELECT id,id,grade,'sum-patrol','six',1,48,1,48 FROM pilot")
        }
        GameDatabase(context).use { db ->
            val loaded = db.load()!!
            assertEquals(4, db.readableDatabase.version)
            assertEquals(listOf(5, 3), loaded.pilots.map { db.storedGrade(it) })
            assertTrue(loaded.pilots.all { it.completedQuestions == 0 && it.rank.title == "Cadet I" })
            assertEquals(Player("Guest", Picture.MOON, Cadet(1, 2, 3, 4), "moon"), loaded.active)
            assertTrue(loaded.records.isEmpty())
            assertEquals(48L, loaded.shop.balance)
            assertEquals(2, loaded.history.size)
            assertTrue(loaded.history.all { it.points == 48 })
            assertEquals(DeviceSettings(true, true), db.settings())
            db.complete(RunCommit(PatrolLaunch(loaded.active), 40))
            db.save(loaded.active.copy(nickname = "Rio"))
        }
        GameDatabase(context).use { db ->
            val restored = db.load()!!
            assertEquals("Rio", restored.active.nickname)
            assertEquals(3, db.storedGrade(restored.active))
            assertEquals(listOf(0, 6), restored.pilots.map { it.completedQuestions })
            assertEquals(88L, restored.shop.balance)
            assertEquals(40, restored.best(restored.active))
            assertEquals(2, db.readableDatabase.countRows("receipt WHERE rules=1 AND points=48"))
        }
    }

    @Test fun missingReceiptsCannotSilentlyResetProgress() {
        GameDatabase(context).use { db ->
            db.writableDatabase.execSQL("DROP TABLE receipt")
            assertNull(db.load())
        }
    }

    @Test fun migrationFailureRollsBackSchemaAndVersionForRetry() {
        legacyDatabase { execSQL("CREATE TABLE receipt(conflict INTEGER)") }
        GameDatabase(context).use { assertNull(it.load()) }
        context.openOrCreateDatabase("patrol.db", Context.MODE_PRIVATE, null).use {
            assertEquals(1, it.version)
            assertEquals(6, it.countRows("best"))
            it.execSQL("DROP TABLE receipt")
        }
        GameDatabase(context).use { assertEquals(72, it.load()!!.history.single { score -> score.grade == 1 }.points) }
    }

    @Test fun sameNamesAndPicturesRemainIndependentAcrossRestartAndRename() {
        val first = Player("Maya", Picture.SUN)
        val second = Player("Maya", Picture.SUN, Cadet(style = 2))
        GameDatabase(context).use { db ->
            val guest = db.load()!!.pilots.single()
            assertEquals("Guest", guest.nickname)
            assertEquals(Cadet(), guest.cadet)
            db.configure(DeviceSettings(true, true))
            db.save(first)
            val pending = RunCommit(PatrolLaunch(first), 50)
            db.save(second)
            db.complete(RunCommit(PatrolLaunch(second), 30))
            db.complete(pending)
            assertEquals(second.copy(savedPatrols = 1), db.load()!!.active)
            assertEquals(mapOf(first.id to 50, second.id to 30), db.load()!!.records)
            assertEquals("Maya #1", db.load()!!.displayName(first))
            assertEquals(first.copy(savedPatrols = 1), db.select(first.id)!!.active)
            assertEquals("Maya #2", db.load()!!.displayName(second))
            db.save(first.copy(nickname = "Rio", picture = Picture.ORBIT, savedPatrols = 99))
        }
        GameDatabase(context).use { db ->
            val session = db.load()!!
            assertEquals(3, session.pilots.size)
            assertEquals(first.id, session.active.id)
            assertEquals("Rio · Orbit", session.active.identity)
            assertEquals(1, session.active.savedPatrols)
            assertEquals(-1, db.storedGrade(session.active))
            assertEquals(second.copy(savedPatrols = 1), db.select(second.id)!!.active)
            assertEquals(DeviceSettings(true, true), db.settings())
            assertEquals(mapOf(first.id to 50, second.id to 30), db.load()!!.records)
        }
    }

    @Test fun flyShortcutCommitsGeneratedPatrolForChosenPilotOnly() {
        legacyPreferences()
        legacyDatabase {}
        GameDatabase(context).use { db ->
            var clock = 0L
            val vm = GameViewModel(db, { clock }, Dispatchers.Unconfined, CoroutineScope(Dispatchers.Unconfined))
            vm.visibility(true)
            val guest = vm.player
            val other = Player(guest.nickname, Picture.MOON)
            vm.navigate(Screen.PILOTS)
            vm.navigate(Screen.ADD)
            vm.savePilot(other)
            assertNull(vm.session.best(vm.player))
            vm.navigate(Screen.PILOTS)
            vm.select(guest, false)
            assertNull(vm.session.best(vm.player))
            vm.navigate(Screen.PILOTS)
            vm.select(other, true)
            assertEquals(Screen.FLIGHT, vm.screen)
            repeat(6) { index ->
                val question = vm.flight.current
                if (index == 0) {
                    val wrong = question.choices.indexOfFirst { it != question.answer }
                    vm.flight.press(1, wrong)
                    vm.flight.release(1)
                    repeat(9) {
                        vm.flight.missDrawn()
                        clock += 100
                        vm.flight.advanceFrame()
                    }
                    assertEquals(Phase.RETRY, vm.flight.phase)
                    clock += CockpitEngine.IMPACT_MS
                    vm.flight.proceed()
                }
                vm.flight.press(2, question.choices.indexOf(question.answer))
                vm.flight.release(2)
                clock += vm.flight.phase.duration
                vm.flight.advanceFrame()
                if (vm.flight.phase == Phase.JUMP) {
                    clock += Phase.JUMP.duration
                    vm.flight.advanceFrame()
                }
            }
            assertEquals(Screen.RESULTS, vm.screen)
            assertEquals(other, vm.result.receipt.launch.player)
            assertEquals(50L, vm.session.shop.balance)
            assertEquals(50, vm.session.best(vm.player))
            assertNull(vm.session.best(guest))
            vm.start()
            vm.pause()
            vm.hub()
            assertEquals(1, db.readableDatabase.countRows("receipt"))
        }
        GameDatabase(context).use { db ->
            val restored = db.load()!!
            assertEquals(Picture.MOON, restored.active.picture)
            assertEquals(50L, restored.shop.balance)
            assertEquals(50, restored.best(restored.active))
            assertEquals(1, restored.active.savedPatrols)
            assertEquals(0, restored.pilots.single { it.picture == Picture.SHIP }.savedPatrols)
            assertEquals(60, restored.history.single { it.grade == 5 }.points)
        }
    }

    @Test fun sixSavesPromoteRegardlessOfScoreAndOnlyForTheFlyingPilot() {
        GameDatabase(context).use { db ->
            var pilot = db.load()!!.active
            val other = db.save(Player("Rio", Picture.MOON))!!.active
            repeat(6) { index ->
                val result = db.complete(RunCommit(PatrolLaunch(pilot), if (index == 0) 60 else 40))!!
                assertEquals(other, result.session.active)
                pilot = result.session.pilots.single { it.id == pilot.id }
                assertEquals((index + 1) * 6, pilot.completedQuestions)
                assertEquals(if (index < 5) "Cadet I" else "Cadet II", pilot.rank.title)
            }
            assertEquals(60, db.select(pilot.id)!!.best(pilot))
        }
    }

    @Test fun all312PatrolsThroughReplayThenPracticeAndOfflineReopen() {
        GameDatabase(context).use { db ->
            db.configure(DeviceSettings(muted = true, reduced = true))
            var clock = 0L
            val vm = GameViewModel(db, { clock }, Dispatchers.Unconfined, CoroutineScope(Dispatchers.Unconfined))
            vm.visibility(true)
            var promotion: RunCommit? = null
            for (saved in 0..312) {
                val level = minOf(52, saved / 6 + 1)
                assertEquals(saved * 6, vm.player.completedQuestions)
                assertEquals(level, vm.player.rank.level)
                assertEquals(minOf(12, saved / 24), vm.player.rank.grade)
                assertEquals(saved >= 312, vm.player.ladderComplete)
                vm.start()
                assertEquals(maxOf(20_000L, 25_000L - 100L * (level - 1)), vm.flight.deadline)
                val slots = PatrolMix.forPatrol(saved)
                repeat(6) { index ->
                    assertEquals(Phase.AIM, vm.flight.phase)
                    val question = vm.flight.current
                    assertEquals(slots[index], question.slot)
                    vm.flight.press(1, question.choices.indexOf(question.answer))
                    vm.flight.release(1)
                    clock += Phase.HIT.duration
                    vm.flight.advanceFrame()
                    if (vm.flight.phase == Phase.JUMP) {
                        clock += Phase.JUMP.duration
                        vm.flight.advanceFrame()
                    }
                }
                assertEquals(Screen.RESULTS, vm.screen)
                val result = vm.result
                assertEquals(2, result.receipt.launch.rules)
                assertEquals(60, result.best)
                assertEquals(result.after, vm.player)
                val count = saved + 1
                assertEquals(count * 60L, result.session.shop.balance)
                assertEquals(count < 312 && count % 6 == 0, result.promoted)
                assertEquals(count < 312 && count % 24 == 0, result.gradeChanged)
                assertEquals(count == 312, result.finishedLadder)
                assertEquals(if (count >= 312) 36 else count % 6 * 6, vm.player.rankQuestions)
                if (result.gradeChanged) assertNull(vm.session.best(vm.player)) else assertEquals(60, vm.session.best(vm.player))
                if (count == 24) promotion = result.receipt
            }
            val retry = db.complete(checkNotNull(promotion))!!
            assertTrue(retry.gradeChanged)
            assertEquals(144, retry.after.completedQuestions)
            assertEquals(313 * 60L, retry.session.shop.balance)
            assertEquals(313, retry.session.active.savedPatrols)
            assertEquals(13, db.readableDatabase.countRows("best WHERE rules=2"))
        }
        GameDatabase(context).use { db ->
            val pilot = db.load()!!.active
            assertEquals("Fleet Admiral IV", pilot.rank.title)
            assertEquals(1878, pilot.completedQuestions)
            assertTrue(pilot.ladderComplete)
        }
    }

    @Test fun firstZeroImprovesAndTiedZeroKeepsItsOwnRetryResult() {
        GameDatabase(context).use { db ->
            val first = db.complete(RunCommit(PatrolLaunch(db.load()!!.active), 0))!!
            assertTrue(first.improved)
            assertEquals(0, first.best)
            val tie = db.complete(RunCommit(PatrolLaunch(first.after), 0))!!
            assertFalse(tie.improved)
            assertEquals(0, tie.best)
            assertEquals(first.copy(session = tie.session), db.complete(first.receipt))
            assertEquals(tie, db.complete(tie.receipt))
            assertEquals(2, db.readableDatabase.countRows("receipt"))
            assertEquals(1, db.readableDatabase.countRows("best WHERE points=0"))
        }
    }

    @Test fun reactorSharesProgressButKeepsOneCreditAndItsOwnGradeBest() {
        GameDatabase(context).use { db ->
            val pilot = db.load()!!.active
            fun save(station: Station, score: Int) =
                db.complete(RunCommit(PatrolLaunch(db.load()!!.active, station = station), score))!!

            save(Station.PATROL, 10)
            save(Station.MOON, 60)
            save(Station.FREIGHT, 20)
            repeat(2) { save(Station.REPAIR, 30) }
            val sixth = save(Station.REPAIR, 50)
            assertEquals(36, sixth.after.completedQuestions)
            assertTrue(sixth.promoted)
            assertEquals(50, sixth.best)
            assertEquals(10, sixth.session.best(pilot))
            assertEquals(sixth, db.complete(sixth.receipt))
            assertEquals(6, db.readableDatabase.countRows("receipt"))
            assertEquals(200L, db.load()!!.shop.balance)
            repeat(17) { save(Station.FREIGHT, 0) }
            val promotion = save(Station.REPAIR, 0)
            assertTrue(promotion.gradeChanged)
            assertEquals(50, promotion.best)
            assertEquals(10, save(Station.REPAIR, 10).best)
            assertEquals(0L, db.save(Player("Ari", Picture.SHIP))!!.shop.balance)
            assertEquals(0, save(Station.REPAIR, 0).best)
            assertEquals(210L, db.select(pilot.id)!!.shop.balance)
        }
    }

    @Test fun moonCreditAndBestSurviveRetryPromotionAndPilotSwitch() {
        GameDatabase(context).use { db ->
            val guest = db.load()!!.active
            fun save(station: Station, score: Int) =
                db.complete(RunCommit(PatrolLaunch(db.load()!!.active, station = station), score))!!

            save(Station.PATROL, 20)
            save(Station.FREIGHT, 60)
            repeat(3) { save(Station.MOON, 10) }
            val sixth = save(Station.MOON, 50)
            assertTrue(sixth.promoted)
            assertEquals(36, sixth.after.completedQuestions)
            assertEquals(50, sixth.best)
            assertEquals(20, sixth.session.best(guest))
            assertEquals(160L, sixth.session.shop.balance)
            assertEquals(sixth, db.complete(sixth.receipt))
            assertEquals(6, db.readableDatabase.countRows("receipt"))
            repeat(17) { save(Station.FREIGHT, 0) }
            val promotion = save(Station.MOON, 30)
            assertTrue(promotion.gradeChanged)
            assertEquals(50, promotion.best)
            assertEquals(10, save(Station.MOON, 10).best)
            val other = db.save(Player("Rio", Picture.MOON))!!
            assertEquals(0L, other.shop.balance)
            assertEquals(20, save(Station.MOON, 20).best)
            assertEquals(200L, db.select(guest.id)!!.shop.balance)
        }
    }

    @Test fun freightKeepsHistoricalBestAndCreditsAnInterruptedDeliveryOnlyOnce() {
        GameDatabase(context).use { db ->
            val guest = db.load()!!.active
            val key = arrayOf<Any>(guest.id, guest.rank.grade)
            db.writableDatabase.execSQL("INSERT INTO best VALUES (?,?,'planet-catch','six',2,60)", key)
            db.writableDatabase.execSQL("INSERT INTO receipt VALUES ('old',?,?,'planet-catch','six',2,60,1,60)", key)
        }
        GameDatabase(context).use { db ->
            val previous = db.load()!!
            assertEquals(1, previous.active.savedPatrols)
            assertEquals(60L, previous.shop.balance)
            val receipt = RunCommit(PatrolLaunch(previous.active, station = Station.FREIGHT), 50)
            val saved = db.complete(receipt)!!
            assertEquals(60, saved.best)
            assertFalse(saved.improved)
            assertEquals(saved, db.complete(receipt))
            val current = db.load()!!
            assertEquals(2, current.active.savedPatrols)
            assertEquals(110L, current.shop.balance)
            assertNull(current.best(current.active))
        }
    }

    @Test fun mixedRoundsShareCreditButKeepLaunchGradeBestsPerStationAndPilot() {
        GameDatabase(context).use { db ->
            val guest = db.load()!!.active
            fun save(station: Station, score: Int) =
                db.complete(RunCommit(PatrolLaunch(db.load()!!.active, station = station), score))!!

            save(Station.PATROL, 20)
            repeat(4) { save(Station.FREIGHT, 10) }
            val sixth = save(Station.FREIGHT, 50)
            assertEquals(30, sixth.before.completedQuestions)
            assertEquals(36, sixth.after.completedQuestions)
            assertEquals("Cadet II", sixth.after.rank.title)
            assertTrue(sixth.promoted)
            assertEquals(50, sixth.best)
            assertEquals(20, sixth.session.best(guest))
            assertEquals(110L, sixth.session.shop.balance)
            assertEquals(sixth, db.complete(sixth.receipt))
            assertEquals(6, db.readableDatabase.countRows("receipt"))

            repeat(17) { save(Station.PATROL, 0) }
            val promotion = save(Station.FREIGHT, 30)
            assertTrue(promotion.gradeChanged)
            assertEquals(50, promotion.best)
            assertNull(promotion.session.best(guest))
            assertEquals(10, save(Station.FREIGHT, 10).best)
            val other = db.save(Player("Rio", Picture.MOON))!!
            assertEquals(0L, other.shop.balance)
            assertEquals(0, other.active.savedPatrols)
            assertEquals(20, save(Station.FREIGHT, 20).best)
            assertEquals(150L, db.select(guest.id)!!.shop.balance)
        }
        GameDatabase(context).use { db ->
            val restored = db.load()!!
            assertEquals(25, restored.active.savedPatrols)
            assertEquals(150L, restored.shop.balance)
        }
    }

    @Test fun earlierReceiptKeepsOriginalBestAndRefreshesTheSelectedPilot() {
        GameDatabase(context).use { db ->
            val guest = db.load()!!.active
            val other = db.save(Player("Rio", Picture.MOON))!!.active
            db.complete(RunCommit(PatrolLaunch(other), 30))!!
            val earlier = db.complete(RunCommit(PatrolLaunch(db.select(guest.id)!!.active), 20))!!
            db.select(other.id)!!
            val latest = db.complete(RunCommit(PatrolLaunch(earlier.after), 60))!!.session

            val retry = db.complete(earlier.receipt)!!
            assertEquals(earlier.copy(session = latest), retry)
            assertEquals(20, retry.best)
            assertTrue(retry.improved)
            assertEquals(other.id, retry.session.active.id)
            assertEquals(30L, retry.session.shop.balance)
            assertEquals(60, retry.session.best(guest))
            assertEquals(80L, db.select(guest.id)!!.shop.balance)
            assertEquals(3, db.readableDatabase.countRows("receipt"))
        }
    }

    @Test fun bestFailureRollsBackReceiptAndRetryIsIdempotent() {
        GameDatabase(context).use { db ->
            val guest = db.load()!!.active
            val run = RunCommit(PatrolLaunch(guest), 40)
            val sql = db.writableDatabase
            sql.execSQL("""CREATE TRIGGER fail BEFORE INSERT ON best
                BEGIN SELECT RAISE(ABORT, 'full'); END""")
            assertNull(db.complete(run))
            assertEquals(0L, db.load()!!.shop.balance)
            assertEquals(0, sql.countRows("receipt"))
            assertTrue(db.load()!!.records.isEmpty())
            sql.execSQL("DROP TRIGGER fail")
            val result = db.complete(run)!!
            assertTrue(result.improved)
            assertEquals(result, db.complete(run))
            assertNull(db.complete(run.copy(score = 60)))
            assertEquals(1, sql.countRows("receipt"))
            assertNull(db.complete(RunCommit(PatrolLaunch(guest), 20)))
            assertNull(db.complete(run.copy(launch = PatrolLaunch(result.after, run.launch.id))))
            assertFalse(db.complete(RunCommit(PatrolLaunch(result.after), 20))!!.improved)
            assertEquals(2, sql.countRows("receipt"))
            assertEquals(40, db.load()!!.best(guest))
            db.complete(RunCommit(PatrolLaunch(db.load()!!.active), 60))
            val duplicate = db.complete(run)!!
            assertEquals(result.copy(session = duplicate.session), duplicate)
            assertEquals(3, duplicate.session.active.savedPatrols)
            assertEquals(60, db.load()!!.best(guest))
        }
    }
}
