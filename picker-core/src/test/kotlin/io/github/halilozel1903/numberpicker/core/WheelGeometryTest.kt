package io.github.halilozel1903.numberpicker.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WheelGeometryTest {

    @Test
    fun centerItemIsUntouched() {
        val t = WheelGeometry.transform(0f, 5, 0.8f)
        assertEquals(0f, t.offset, 0.0001f)
        assertEquals(0f, t.rotationX, 0.0001f)
        assertEquals(1f, t.alpha, 0.0001f)
        assertTrue(t.visible)
    }

    @Test
    fun flatWheelKeepsSpacing() {
        val t = WheelGeometry.transform(2f, 5, 0f)
        assertEquals(2f, t.offset)
        assertEquals(0f, t.rotationX)
        assertFalse(WheelGeometry.transform(3.1f, 5, 0f).visible)
    }

    @Test
    fun curvedWheelIsSymmetricAndCrowdsTowardTheEdges() {
        val up = WheelGeometry.transform(-2f, 5, 1f)
        val down = WheelGeometry.transform(2f, 5, 1f)
        assertEquals(-up.offset, down.offset, 0.0001f)
        assertEquals(-up.rotationX, down.rotationX, 0.0001f)
        assertTrue(down.offset < 2f && down.offset > 1.5f)
        // Items above the center tilt their top away from the viewer.
        assertTrue(up.rotationX > 0f)
        val o1 = WheelGeometry.transform(1f, 5, 1f).offset
        val o2 = WheelGeometry.transform(2f, 5, 1f).offset
        val o3 = WheelGeometry.transform(3f, 5, 1f).offset
        assertTrue(o2 - o1 < o1 && o3 - o2 < o2 - o1)
    }

    @Test
    fun itemsBehindTheDrumAreHidden() {
        // Radius 2.5 at curvature 1: a quarter turn is 2.5 * pi / 2 ≈ 3.93 items.
        assertTrue(WheelGeometry.transform(3.8f, 5, 1f).visible)
        val behind = WheelGeometry.transform(4.1f, 5, 1f)
        assertFalse(behind.visible)
        assertEquals(0f, behind.alpha)
    }

    @Test
    fun alphaFadesTowardTheEdge() {
        val near = WheelGeometry.transform(1f, 5, 0.5f, minAlpha = 0.2f).alpha
        val far = WheelGeometry.transform(2f, 5, 0.5f, minAlpha = 0.2f).alpha
        assertTrue(far < near && near < 1f)
        assertTrue(far >= 0.2f)
    }

    @Test
    fun itemsCutByTheEdgeAreInvisible() {
        // Flat wheel of 5: the edge is 2.5 items from the center.
        assertEquals(0f, WheelGeometry.transform(2.5f, 5, 0f).alpha, 0.0001f)
        assertTrue(WheelGeometry.transform(2f, 5, 0f).alpha > 0.2f)
        // Curved: the third item out sits past the edge and is hidden.
        assertEquals(0f, WheelGeometry.transform(3f, 5, 0.8f).alpha, 0.0001f)
    }

    @Test
    fun distanceAtInvertsTransform() {
        for (c in listOf(0f, 0.4f, 0.8f, 1f)) {
            for (d in listOf(-2f, -0.5f, 0f, 1.3f, 2.2f)) {
                val offset = WheelGeometry.transform(d, 5, c).offset
                assertEquals(d, WheelGeometry.distanceAt(offset, 5, c), 0.001f)
            }
        }
    }

    @Test
    fun slotsCoverEveryVisibleItem() {
        for (count in listOf(3, 5, 7)) {
            for (c in listOf(0f, 0.3f, 1f)) {
                val slots = WheelGeometry.slotsPerSide(count, c)
                assertFalse(WheelGeometry.transform(slots.toFloat() + 0.01f, count, c).visible, "count $count curvature $c")
            }
        }
    }
}
