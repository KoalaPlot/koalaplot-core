package io.github.koalaplot.core.xygraph

import io.github.koalaplot.core.util.ExperimentalKoalaPlotApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalKoalaPlotApi::class)
class ZoomPanTransformTest {
    private val inputs = listOf(0.25f, 0.5f, 1f, 1.5f, 4f)
    private val pans = listOf(-0.5f, -0.1f, 0f, 0.1f, 0.5f)

    @Test
    fun oneToOneKeepsZoomFactor() {
        inputs.forEach { assertEquals(it, ZoomPanTransform.OneToOne.transformZoom(it)) }
    }

    @Test
    fun oneToOneKeepsPanAmount() {
        pans.forEach { assertEquals(it, ZoomPanTransform.OneToOne.transformPan(it)) }
    }

    @Test
    fun lockedNeutralizesZoomFactor() {
        inputs.forEach { assertEquals(1f, ZoomPanTransform.Locked.transformZoom(it)) }
    }

    @Test
    fun lockedNeutralizesPanAmount() {
        pans.forEach { assertEquals(0f, ZoomPanTransform.Locked.transformPan(it)) }
    }

    @Test
    fun zoomAppliesOneToOneTransformToAxisModel() {
        val axis = SecondaryYAxis(FloatLinearAxisModel(0f..100f), testAxisContent())

        axis.zoom(2f, 0.5f)

        assertEquals(25f..75f, axis.floatModel.viewRange.value)
    }

    @Test
    fun zoomLeavesLockedAxisModelUnchanged() {
        val axis = SecondaryYAxis(FloatLinearAxisModel(0f..100f), testAxisContent(), zoomPanTransform = ZoomPanTransform.Locked)

        axis.zoom(2f, 0.5f)

        assertEquals(0f..100f, axis.floatModel.viewRange.value)
    }

    @Test
    fun zoomAppliesCustomTransformToAxisModel() {
        val halfZoom = object : ZoomPanTransform {
            override fun transformZoom(zoomFactor: Float): Float = 1f + (zoomFactor - 1f) / 2f

            override fun transformPan(amount: Float): Float = amount / 2f
        }
        val axis = SecondaryYAxis(FloatLinearAxisModel(0f..100f), testAxisContent(), zoomPanTransform = halfZoom)

        axis.zoom(3f, 0f) // zoom factor 2 once transformed

        assertEquals(0f..50f, axis.floatModel.viewRange.value)

        assertTrue(axis.pan(0.5f)) // pans by 25% of the 50 wide view range once transformed

        assertEquals(12.5f..62.5f, axis.floatModel.viewRange.value)
    }

    @Test
    fun panAppliesOneToOneTransformToAxisModel() {
        val axis = SecondaryYAxis(FloatLinearAxisModel(0f..100f), testAxisContent())
        axis.floatModel.setViewRange(0f..50f)

        assertTrue(axis.pan(0.5f))

        assertEquals(25f..75f, axis.floatModel.viewRange.value)
    }

    @Test
    fun panLeavesLockedAxisModelUnchanged() {
        val axis = SecondaryYAxis(FloatLinearAxisModel(0f..100f), testAxisContent(), zoomPanTransform = ZoomPanTransform.Locked)
        axis.floatModel.setViewRange(0f..50f)

        assertFalse(axis.pan(0.5f))

        assertEquals(0f..50f, axis.floatModel.viewRange.value)
    }

    private val SecondaryYAxis<Float>.floatModel: FloatLinearAxisModel
        get() = model as FloatLinearAxisModel

    private fun testAxisContent() = AxisContent<Float>({}, {}, AxisStyle())
}
