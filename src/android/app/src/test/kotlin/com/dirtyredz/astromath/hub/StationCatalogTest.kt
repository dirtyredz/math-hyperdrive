package com.dirtyredz.astromath.hub

import org.junit.Assert.*
import org.junit.Test

class StationCatalogTest {
    @Test fun onlyBuiltStationsLaunch() {
        assertEquals(5, Station.entries.size)
        assertEquals(listOf(Station.PATROL, Station.CATCH, Station.MOON, Station.REPAIR), Station.entries.filter { it.playable })
    }
}
