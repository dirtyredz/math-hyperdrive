package com.dirtyredz.astromath.hub

import org.junit.Assert.*
import org.junit.Test

class StationCatalogTest {
    @Test fun onlyPatrolAndCatchLaunch() {
        assertEquals(5, Station.entries.size)
        assertEquals(listOf(Station.PATROL, Station.CATCH), Station.entries.filter { it.playable })
    }
}
