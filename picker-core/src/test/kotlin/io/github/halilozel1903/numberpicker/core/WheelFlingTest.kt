package io.github.halilozel1903.numberpicker.core

import kotlin.test.Test
import kotlin.test.assertEquals

class WheelFlingTest {

    @Test
    fun distanceAndVelocityAreInverse() {
        val v = WheelFling.velocityForDistance(300f, 1.5f)
        assertEquals(300f, WheelFling.decayDistance(v, 1.5f), 0.001f)
        assertEquals(1000f / 4.2f, WheelFling.decayDistance(1000f), 0.001f)
    }

    @Test
    fun slowReleaseSnapsToNearest() {
        assertEquals(3, WheelFling.snapTarget(3.3f, 0f, 10, loop = false))
        assertEquals(4, WheelFling.snapTarget(3.6f, 0f, 10, loop = false))
    }

    @Test
    fun flingProjectsAhead() {
        // 4.2 items per second travels one item.
        assertEquals(4, WheelFling.snapTarget(3f, 4.2f, 10, loop = false))
        assertEquals(1, WheelFling.snapTarget(3f, -8.4f, 10, loop = false))
    }

    @Test
    fun nonLoopingFlingsStopAtTheEnds() {
        assertEquals(9, WheelFling.snapTarget(5f, 420f, 10, loop = false))
        assertEquals(0, WheelFling.snapTarget(5f, -420f, 10, loop = false))
    }

    @Test
    fun loopingFlingsKeepGoing() {
        assertEquals(105, WheelFling.snapTarget(5f, 420f, 10, loop = true))
        assertEquals(-95, WheelFling.snapTarget(5f, -420f, 10, loop = true))
    }

    @Test
    fun maxItemsLimitsOneFling() {
        assertEquals(25, WheelFling.snapTarget(5f, 4200f, 60, loop = true, maxItems = 20))
    }
}
