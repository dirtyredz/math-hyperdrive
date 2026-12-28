package com.dirtyredz.astromath.hub

import com.dirtyredz.astromath.drawing.*

fun Art.canopy() = mirror {
    path("M0 0H166L104 55L39 99L16 173V603L65 673H0Z", GLASS)
    path("M166 0L104 55L39 99L16 173V603L65 673", INK, 6f)
    path("M0 128L26 86L91 43L117 0M6 547v48l36 59", STEEL, 7f)
    path("M9 132L31 91L98 46", MINT, 3f)
    dot(17f, 57f, 6f, INK)
}
