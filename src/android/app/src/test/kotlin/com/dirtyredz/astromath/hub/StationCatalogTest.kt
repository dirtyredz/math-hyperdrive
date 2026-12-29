package com.dirtyredz.astromath.hub

import org.junit.Assert.*
import org.junit.Test

class StationCatalogTest {
    @Test fun onlyCoreStationsHaveRankedActivities() {
        assertEquals("Freight Snake", Station.FREIGHT.title)
        assertEquals("planet-catch", Station.FREIGHT.activity)
        assertEquals(listOf(Station.RUSH), Station.entries.filterNot { it.ranked })
        assertEquals(listOf(Station.PATROL, Station.FREIGHT, Station.MOON, Station.REPAIR), Station.entries.filter { it.ranked })
    }
}
