package io.github.koalaplot.core.xygraph

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import io.github.koalaplot.core.gestures.GestureConfig
import io.github.koalaplot.core.util.ExperimentalKoalaPlotApi
import org.junit.Rule
import org.junit.Test
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class XYGraphTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @OptIn(ExperimentalKoalaPlotApi::class)
    @Test
    fun testTickIncrementLessThanRangeSucceeds() {
        val x = 1709868843600L
        val points = listOf(DefaultPoint(x - 2000, 0.0), DefaultPoint(x, 0.0))

        composeTestRule.setContent {
            XYGraph(
                xAxisModel = LongLinearAxisModel(
                    0L..2000L,
                    minorTickCount = 0,
                    minimumMajorTickIncrement = 1000,
                ),
                yAxisModel = DoubleLinearAxisModel(
                    points.autoScaleYRange(),
                    minorTickCount = 2,
                ),
                xAxisContent = AxisContent({}, {}, rememberAxisStyle()),
                yAxisContent = AxisContent({}, {}, rememberAxisStyle()),
            ) {
            }

            XYGraph(
                xAxisModel = IntLinearAxisModel(
                    0..2000,
                    minorTickCount = 0,
                    minimumMajorTickIncrement = 1000,
                ),
                yAxisModel = DoubleLinearAxisModel(
                    points.autoScaleYRange(),
                    minorTickCount = 2,
                ),
                xAxisContent = AxisContent({}, {}, rememberAxisStyle()),
                yAxisContent = AxisContent({}, {}, rememberAxisStyle()),
            ) {
            }

            XYGraph(
                xAxisModel = FloatLinearAxisModel(
                    0f..2000f,
                    minorTickCount = 0,
                    minimumMajorTickIncrement = 1000f,
                ),
                yAxisModel = DoubleLinearAxisModel(
                    points.autoScaleYRange(),
                    minorTickCount = 2,
                ),
                xAxisContent = AxisContent({}, {}, rememberAxisStyle()),
                yAxisContent = AxisContent({}, {}, rememberAxisStyle()),
            ) {
            }

            XYGraph(
                xAxisModel = DoubleLinearAxisModel(
                    0.0..2000.0,
                    minorTickCount = 0,
                    minimumMajorTickIncrement = 1000.0,
                ),
                yAxisModel = DoubleLinearAxisModel(
                    points.autoScaleYRange(),
                    minorTickCount = 2,
                ),
                xAxisContent = AxisContent({}, {}, rememberAxisStyle()),
                yAxisContent = AxisContent({}, {}, rememberAxisStyle()),
            ) {
            }
        }
    }

    @OptIn(ExperimentalKoalaPlotApi::class)
    @Test
    fun testTickIncrementGreaterThanRangeThrowsIllegalArgumentException() {
        val x = 1709868843600L
        val points = listOf(DefaultPoint(x - 2000, 0.0), DefaultPoint(x, 0.0))

        composeTestRule.setContent {
            assertFailsWith<IllegalArgumentException> {
                XYGraph(
                    xAxisModel = LongLinearAxisModel(
                        0L..2000L,
                        minorTickCount = 0,
                        minimumMajorTickIncrement = 5000,
                    ),
                    yAxisModel = DoubleLinearAxisModel(
                        points.autoScaleYRange(),
                        minorTickCount = 2,
                    ),
                    xAxisContent = AxisContent({}, {}, rememberAxisStyle()),
                    yAxisContent = AxisContent({}, {}, rememberAxisStyle()),
                ) {
                }
            }

            assertFailsWith<IllegalArgumentException> {
                XYGraph(
                    xAxisModel = IntLinearAxisModel(
                        0..2000,
                        minorTickCount = 0,
                        minimumMajorTickIncrement = 5000,
                    ),
                    yAxisModel = DoubleLinearAxisModel(
                        points.autoScaleYRange(),
                        minorTickCount = 2,
                    ),
                    xAxisContent = AxisContent({}, {}, rememberAxisStyle()),
                    yAxisContent = AxisContent({}, {}, rememberAxisStyle()),
                ) {
                }
            }

            assertFailsWith<IllegalArgumentException> {
                XYGraph(
                    xAxisModel = FloatLinearAxisModel(
                        0f..2000f,
                        minorTickCount = 0,
                        minimumMajorTickIncrement = 5000f,
                    ),
                    yAxisModel = DoubleLinearAxisModel(
                        points.autoScaleYRange(),
                        minorTickCount = 2,
                    ),
                    xAxisContent = AxisContent({}, {}, rememberAxisStyle()),
                    yAxisContent = AxisContent({}, {}, rememberAxisStyle()),
                ) {
                }
            }

            assertFailsWith<IllegalArgumentException> {
                XYGraph(
                    xAxisModel = DoubleLinearAxisModel(
                        0.0..2000.0,
                        minorTickCount = 0,
                        minimumMajorTickIncrement = 5000.0,
                    ),
                    yAxisModel = DoubleLinearAxisModel(
                        points.autoScaleYRange(),
                        minorTickCount = 2,
                    ),
                    xAxisContent = AxisContent({}, {}, rememberAxisStyle()),
                    yAxisContent = AxisContent({}, {}, rememberAxisStyle()),
                ) {
                }
            }
        }
    }

    @OptIn(ExperimentalKoalaPlotApi::class)
    @Test
    fun testNoRoomForMinorTicks() {
        composeTestRule.setContent {
            XYGraph(
                xAxisModel = LongLinearAxisModel(
                    0L..10L,
                    minorTickCount = 0,
                    minimumMajorTickIncrement = 2L,
                ),
                // yAxis doesn't have room for 4 minor ticks (default value)
                yAxisModel = LongLinearAxisModel(
                    0L..10L,
                ),
                xAxisContent = AxisContent({}, {}, rememberAxisStyle()),
                yAxisContent = AxisContent({}, {}, rememberAxisStyle()),
            ) {
            }
        }
    }

    @OptIn(ExperimentalKoalaPlotApi::class)
    @Test
    fun testZoomRangeLimit() {
        composeTestRule.setContent {
            XYGraph(
                xAxisModel = LongLinearAxisModel(
                    0L..1L,
                    minorTickCount = 0,
                    minimumMajorTickIncrement = 1L,
                ),
                yAxisModel = LongLinearAxisModel(
                    0L..10L,
                ),
                xAxisContent = AxisContent({}, {}, rememberAxisStyle()),
                yAxisContent = AxisContent({}, {}, rememberAxisStyle()),
            ) {
            }
        }
    }

    @OptIn(ExperimentalKoalaPlotApi::class)
    @Test
    fun testSecondaryYAxisIsDisplayedRightOfPlotArea() {
        val y2Ticks = mutableSetOf<Float>()
        composeTestRule.setContent {
            TestGraph(
                listOf(
                    rememberSecondaryYAxis(
                        rememberFloatLinearAxisModel(0f..100f, minorTickCount = 0),
                        testAxisContent("y2") { y2Ticks.add(it) },
                    ),
                ),
            )
        }

        val graph = composeTestRule.onNodeWithTag(GraphTag).getBoundsInRoot()
        val plot = plotArea()
        val y2Labels = labels("y2")
        val y2Title = title("y2")

        assertTrue(y2Ticks.isNotEmpty())
        assertEquals(y2Ticks.size, y2Labels.size)
        assertTrue(y2Labels.all { it.left >= plot.right - Tolerance }, "labels must be right of the plot area")
        assertTrue(y2Title.left >= y2Labels.maxOf { it.right } - Tolerance, "title must be right of the labels")
        assertTrue(y2Title.right <= graph.right + Tolerance, "title must be within the graph")
        assertTrue(title("y").right <= plot.left + Tolerance, "primary y-axis must stay left of the plot area")
        assertTrue(labels("y").all { it.right <= plot.left + Tolerance })

        // each label is centered on the position of its tick value, scaled against the secondary axis range 0..100
        y2Ticks.forEach { value ->
            val label = composeTestRule.onNodeWithTag(labelTag("y2", value)).getBoundsInRoot()
            val expectedCenter = plot.bottom - (plot.bottom - plot.top) * value / 100f
            assertClose(expectedCenter, (label.top + label.bottom) / 2, "center of label $value")
        }
    }

    @OptIn(ExperimentalKoalaPlotApi::class)
    @Test
    fun testSecondaryYAxesAreStackedOutwardOnEachSide() {
        composeTestRule.setContent {
            TestGraph(
                listOf(
                    rememberSecondaryYAxis(rememberFloatLinearAxisModel(0f..100f), testAxisContent("r1")),
                    rememberSecondaryYAxis(rememberFloatLinearAxisModel(0f..10f), testAxisContent("l1"), YAxisSide.Left),
                    rememberSecondaryYAxis(rememberFloatLinearAxisModel(0f..1000f), testAxisContent("r2")),
                ),
            )
        }

        val graph = composeTestRule.onNodeWithTag(GraphTag).getBoundsInRoot()
        val plot = plotArea()

        // Right side, from the plot area outward: r1 labels, r1 title, r2 labels, r2 title
        assertTrue(labels("r1").minOf { it.left } >= plot.right - Tolerance)
        assertTrue(title("r1").left >= labels("r1").maxOf { it.right } - Tolerance)
        assertTrue(labels("r2").minOf { it.left } >= title("r1").right - Tolerance)
        assertTrue(title("r2").left >= labels("r2").maxOf { it.right } - Tolerance)
        assertTrue(title("r2").right <= graph.right + Tolerance)

        // Left side, from the plot area outward: primary y labels, primary y title, l1 labels, l1 title
        assertTrue(labels("y").maxOf { it.right } <= plot.left + Tolerance)
        assertTrue(title("y").right <= labels("y").minOf { it.left } + Tolerance)
        assertTrue(labels("l1").maxOf { it.right } <= title("y").left + Tolerance)
        assertTrue(title("l1").right <= labels("l1").minOf { it.left } + Tolerance)
        assertTrue(title("l1").left >= graph.left - Tolerance)

        // the x-axis title area starts at the left of the plot area
        assertClose(plot.left, title("x").left, "x-axis title left")
    }

    @OptIn(ExperimentalKoalaPlotApi::class)
    @Test
    fun testWithSecondaryYAxisScalesAgainstSecondaryAxis() {
        lateinit var xModel: AxisModel<Float>
        lateinit var y2: SecondaryYAxis<Float>
        lateinit var y3: SecondaryYAxis<Float>
        var y2Scope: XYGraphScope<Float, Float>? = null
        var y3Scope: XYGraphScope<Float, Float>? = null
        val y2Ticks = mutableSetOf<Float>()

        composeTestRule.setContent {
            xModel = rememberFloatLinearAxisModel(0f..100f)
            y2 =
                rememberSecondaryYAxis(
                    rememberFloatLinearAxisModel(0f..100f, minorTickCount = 0),
                    testAxisContent("y2") { y2Ticks.add(it) },
                )
            y3 = rememberSecondaryYAxis(rememberFloatLinearAxisModel(-10f..10f), testAxisContent("y3"))
            TestGraph(listOf(y2, y3), xModel = xModel) {
                WithSecondaryYAxis(y2) {
                    y2Scope = this
                    WithSecondaryYAxis(y3) { y3Scope = this }
                }
            }
        }
        composeTestRule.waitForIdle()

        val scope2 = checkNotNull(y2Scope)
        assertSame(xModel, scope2.xAxisModel)
        assertSame(y2.model, scope2.yAxisModel)
        assertEquals(y2Ticks.map { it / 100f }, scope2.yAxisState.majorTickOffsets)
        assertEquals(Offset(50f, 75f), scope2.scale(DefaultPoint(25f, 25f), Size(200f, 100f)))

        val scope3 = checkNotNull(y3Scope)
        assertSame(xModel, scope3.xAxisModel)
        assertSame(y3.model, scope3.yAxisModel)
        assertEquals(Offset(50f, 25f), scope3.scale(DefaultPoint(25f, 5f), Size(200f, 100f)))
    }

    @OptIn(ExperimentalKoalaPlotApi::class)
    @Test
    fun testWithSecondaryYAxisRejectsAxisNotInGraph() {
        assertFailsWith<IllegalArgumentException> {
            composeTestRule.setContent {
                val notInGraph = rememberSecondaryYAxis(rememberFloatLinearAxisModel(0f..1f))
                TestGraph(emptyList()) {
                    WithSecondaryYAxis(notInGraph) {}
                }
            }
            composeTestRule.waitForIdle()
        }
    }

    @OptIn(ExperimentalKoalaPlotApi::class)
    @Test
    fun testPanIsAppliedToSecondaryYAxesThroughTheirTransform() {
        val yModel = FloatLinearAxisModel(0f..100f).apply { setViewRange(25f..75f) }
        val followingModel = FloatLinearAxisModel(0f..100f).apply { setViewRange(25f..75f) }
        val lockedModel = FloatLinearAxisModel(0f..100f).apply { setViewRange(25f..75f) }

        composeTestRule.setContent {
            TestGraph(
                listOf(
                    rememberSecondaryYAxis(followingModel, testAxisContent("following")),
                    rememberSecondaryYAxis(lockedModel, testAxisContent("locked"), zoomPanTransform = ZoomPanTransform.Locked),
                ),
                yModel = yModel,
                gestureConfig = GestureConfig(panYEnabled = true),
            )
        }

        // On desktop, scrolling without a modifier key pans the graph
        composeTestRule.onNodeWithTag(PlotAreaTag).performMouseInput {
            moveTo(center)
            scroll(1f)
        }
        composeTestRule.waitForIdle()

        assertNotEquals<ClosedRange<Float>>(25f..75f, yModel.viewRange.value, "primary y-axis must pan")
        assertEquals(yModel.viewRange.value, followingModel.viewRange.value, "OneToOne axis must pan as the primary one")
        assertEquals<ClosedRange<Float>>(25f..75f, lockedModel.viewRange.value, "Locked axis must not pan")
    }

    @OptIn(ExperimentalKoalaPlotApi::class)
    @Test
    fun testPanIsAppliedOncePerAxisModel() {
        val yModel = FloatLinearAxisModel(0f..100f).apply { setViewRange(25f..75f) }
        val sharedModel = FloatLinearAxisModel(0f..100f).apply { setViewRange(25f..75f) }
        val controlModel = FloatLinearAxisModel(0f..100f).apply { setViewRange(25f..75f) }

        composeTestRule.setContent {
            val sharedAxis = rememberSecondaryYAxis(sharedModel, testAxisContent("shared"))
            TestGraph(
                listOf(
                    // shows the scale of the primary y-axis on the right too
                    rememberSecondaryYAxis(yModel, testAxisContent("mirror")),
                    // the same model on both sides, and the same axis listed twice
                    sharedAxis,
                    rememberSecondaryYAxis(sharedModel, testAxisContent("sharedLeft"), YAxisSide.Left),
                    sharedAxis,
                    rememberSecondaryYAxis(controlModel, testAxisContent("control")),
                ),
                yModel = yModel,
                gestureConfig = GestureConfig(panYEnabled = true),
                width = 1200.dp, // room for the plot area next to the six y-axes
            )
        }

        composeTestRule.onNodeWithTag(PlotAreaTag).performMouseInput {
            moveTo(center)
            scroll(1f)
        }
        composeTestRule.waitForIdle()

        assertNotEquals<ClosedRange<Float>>(25f..75f, controlModel.viewRange.value, "control axis must pan")
        assertEquals(controlModel.viewRange.value, yModel.viewRange.value, "primary y-axis must pan once")
        assertEquals(controlModel.viewRange.value, sharedModel.viewRange.value, "shared axis model must pan once")
    }

    @OptIn(ExperimentalKoalaPlotApi::class)
    @Composable
    private fun TestGraph(
        secondaryYAxes: List<SecondaryYAxis<*>>,
        xModel: AxisModel<Float> = rememberFloatLinearAxisModel(0f..100f),
        yModel: AxisModel<Float> = rememberFloatLinearAxisModel(0f..100f),
        gestureConfig: GestureConfig = GestureConfig(),
        width: Dp = 600.dp,
        content: @Composable XYGraphScope<Float, Float>.() -> Unit = {},
    ) {
        Box(Modifier.size(width, 400.dp)) {
            XYGraph(
                xAxisModel = xModel,
                yAxisModel = yModel,
                xAxisContent = testAxisContent("x"),
                yAxisContent = testAxisContent("y"),
                secondaryYAxes = secondaryYAxes,
                modifier = Modifier.fillMaxSize().testTag(GraphTag),
                gestureConfig = gestureConfig,
            ) {
                Box(Modifier.fillMaxSize().testTag(PlotAreaTag))
                content()
            }
        }
    }

    @Composable
    private fun testAxisContent(
        name: String,
        onLabel: (Float) -> Unit = {},
    ): AxisContent<Float> = rememberAxisContent(
        labels = {
            onLabel(it)
            Box(Modifier.testTag("$name-label")) {
                Text(it.toString(), Modifier.testTag(labelTag(name, it)))
            }
        },
        title = { Text("Title $name", Modifier.testTag("$name-title")) },
        style = rememberAxisStyle(tickPosition = TickPosition.Outside, majorTickSize = 5.dp),
    )

    private fun labelTag(
        name: String,
        value: Float,
    ) = "$name-label-$value"

    private fun plotArea(): DpRect = composeTestRule.onNodeWithTag(PlotAreaTag).getBoundsInRoot()

    private fun title(name: String): DpRect = composeTestRule.onNodeWithTag("$name-title").getBoundsInRoot()

    private fun labels(name: String): List<DpRect> = composeTestRule.onAllNodesWithTag("$name-label").fetchSemanticsNodes().map { node ->
        with(node.boundsInRoot) {
            composeTestRule.density.run { DpRect(left.toDp(), top.toDp(), right.toDp(), bottom.toDp()) }
        }
    }

    private fun assertClose(
        expected: Dp,
        actual: Dp,
        message: String,
    ) {
        assertTrue(abs((expected - actual).value) <= Tolerance.value, "$message: expected $expected but was $actual")
    }

    private companion object {
        const val GraphTag = "graph"
        const val PlotAreaTag = "plotArea"
        val Tolerance = 1.dp
    }
}
