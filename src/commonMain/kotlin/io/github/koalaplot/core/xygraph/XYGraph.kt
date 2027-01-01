@file:Suppress("TooManyFunctions") // expected
@file:OptIn(ExperimentalKoalaPlotApi::class)

package io.github.koalaplot.core.xygraph

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.SubcomposeMeasureScope
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import io.github.koalaplot.core.gestures.GestureConfig
import io.github.koalaplot.core.style.LineStyle
import io.github.koalaplot.core.util.Deg2Rad
import io.github.koalaplot.core.util.ExperimentalKoalaPlotApi
import io.github.koalaplot.core.util.Vector
import io.github.koalaplot.core.util.length
import io.github.koalaplot.core.util.lineDistance
import io.github.koalaplot.core.util.onGestureInput
import io.github.koalaplot.core.util.rotate
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * A composable that lays out a chart consisting of two axes, a grid, and plot content.
 *
 * The layout process is performed in several steps:
 * 1. The sizes of the axis titles are determined.
 * 2. The axis models are consulted to determine the tick values.
 * 3. The axis labels are sub-composed and measured to determine their sizes.
 * 4. The remaining space is allocated to the plot area.
 * 5. The grid, axes, and plot content are composed and placed in the plot area.
 *
 * The `content` of the `XYGraph` is a Composable lambda that receives an [XYGraphScope]. This
 * scope provides the context of the graph's axes and allows for the conversion between data
 * coordinates and screen coordinates, which is necessary for plotting data.
 *
 * To display additional y-axes, use the [XYGraph] overload that takes `secondaryYAxes`.
 *
 * @param X The data type for the x-axis.
 * @param Y The data type for the y-axis.
 * @param xAxisModel The [AxisModel] for the x-axis, which controls the range, coordinate transformation, and tick marks.
 * @param yAxisModel The [AxisModel] for the y-axis, which controls the range, coordinate transformation, and tick marks.
 * @param xAxisContent The content for the x-axis, including the title and labels.
 * See [AxisContent].
 * @param yAxisContent The content for the y-axis, including the title and labels.
 * See [AxisContent].
 * @param modifier The modifier to be applied to the graph.
 * @param gridStyle The styling for the major and minor grid lines. See [GridStyle].
 * @param gestureConfig Configuration for pan and zoom gestures. See [GestureConfig].
 * @param onPointerEvent A callback that is invoked when a pointer event occurs within the plot
 * area. The [XYGraphPointerEventScope] provides a `scale` function to convert from screen to
 * data coordinates.
 * @param content The composable content to be displayed within the graph, which typically
 * includes one or more plot types like [io.github.koalaplot.core.line.LinePlot] or [io.github.koalaplot.core.line.AreaPlot].
 */
@Composable
public fun <X, Y> XYGraph(
    xAxisModel: AxisModel<X>,
    yAxisModel: AxisModel<Y>,
    xAxisContent: AxisContent<X>,
    yAxisContent: AxisContent<Y>,
    modifier: Modifier = Modifier,
    gridStyle: GridStyle = rememberGridStyle(),
    gestureConfig: GestureConfig = GestureConfig(),
    onPointerEvent: (XYGraphPointerEventScope<X, Y>.(PointerEvent) -> Unit)? = null,
    content: @Composable XYGraphScope<X, Y>.() -> Unit,
) {
    XYGraph(
        xAxisModel = xAxisModel,
        yAxisModel = yAxisModel,
        xAxisContent = xAxisContent,
        yAxisContent = yAxisContent,
        secondaryYAxes = emptyList(),
        modifier = modifier,
        gridStyle = gridStyle,
        gestureConfig = gestureConfig,
        onPointerEvent = onPointerEvent,
        content = content,
    )
}

/**
 * A composable that lays out a chart consisting of an x-axis, a primary y-axis, any number of secondary y-axes, a grid,
 * and plot content.
 *
 * This overload of [XYGraph] adds [secondaryYAxes], for plots that share the x-axis but need their own y-axis scale,
 * e.g. a bar plot of quantities on the primary y-axis and a line plot of amounts on a secondary y-axis. Plots are
 * drawn against the primary y-axis by default. Wrap plots in [WithSecondaryYAxis] to draw them against a secondary
 * y-axis instead:
 *
 * ```
 * val amountAxis = rememberSecondaryYAxis(rememberFloatLinearAxisModel(0f..5000f), amountAxisContent)
 *
 * XYGraph(xAxisModel, yAxisModel, xAxisContent, yAxisContent, secondaryYAxes = listOf(amountAxis)) {
 *     VerticalBarPlot(quantities)
 *     WithSecondaryYAxis(amountAxis) {
 *         LinePlot(amounts)
 *     }
 * }
 * ```
 *
 * Each secondary y-axis is displayed with its axis line, labels, and title on the side given by
 * [SecondaryYAxis.side]. Axes on the same side are stacked outward from the plot area, the primary y-axis being
 * closest to the plot area on the left. The grid follows the primary axes. Zoom and pan gestures on the y-axis are
 * applied to the primary y-axis and, through their [SecondaryYAxis.zoomPanTransform], to the secondary y-axes.
 *
 * See the other [XYGraph] overload for a description of the layout process.
 *
 * @param X The data type for the x-axis.
 * @param Y The data type for the primary y-axis.
 * @param xAxisModel The [AxisModel] for the x-axis, which controls the range, coordinate transformation, and tick marks.
 * @param yAxisModel The [AxisModel] for the primary y-axis, which controls the range, coordinate transformation, and
 * tick marks.
 * @param xAxisContent The content for the x-axis, including the title and labels.
 * See [AxisContent].
 * @param yAxisContent The content for the primary y-axis, including the title and labels.
 * See [AxisContent].
 * @param secondaryYAxes The secondary y-axes of the graph. See [SecondaryYAxis].
 * @param modifier The modifier to be applied to the graph.
 * @param gridStyle The styling for the major and minor grid lines. See [GridStyle].
 * @param gestureConfig Configuration for pan and zoom gestures. See [GestureConfig].
 * @param onPointerEvent A callback that is invoked when a pointer event occurs within the plot
 * area. The [XYGraphPointerEventScope] provides a `scale` function to convert from screen to
 * data coordinates of the x-axis and of the primary y-axis.
 * @param content The composable content to be displayed within the graph, which typically
 * includes one or more plot types like [io.github.koalaplot.core.line.LinePlot] or [io.github.koalaplot.core.line.AreaPlot],
 * and [WithSecondaryYAxis] for plots drawn against a secondary y-axis.
 */
@ExperimentalKoalaPlotApi
@Suppress("LongMethod", "LongParameterList") // expected
@Composable
public fun <X, Y> XYGraph(
    xAxisModel: AxisModel<X>,
    yAxisModel: AxisModel<Y>,
    xAxisContent: AxisContent<X>,
    yAxisContent: AxisContent<Y>,
    secondaryYAxes: List<SecondaryYAxis<*>>,
    modifier: Modifier = Modifier,
    gridStyle: GridStyle = rememberGridStyle(),
    gestureConfig: GestureConfig = GestureConfig(),
    onPointerEvent: (XYGraphPointerEventScope<X, Y>.(PointerEvent) -> Unit)? = null,
    content: @Composable XYGraphScope<X, Y>.() -> Unit,
) {
    SubcomposeLayout(modifier) { constraints ->
        val xAxisTitleMeasurable =
            subcompose("xaxistitle") {
                Box(modifier = Modifier.fillMaxWidth()) { xAxisContent.title() }
            }[0]

        val yAxisTitleMeasurable =
            subcompose("yaxistitle") {
                Box(modifier = Modifier.fillMaxHeight()) { yAxisContent.title() }
            }[0]

        // Computing the tick values isn't exact because composables can't be measured twice
        // and there's no way to compute the height/width of the axis tick labels before knowing
        // how many tick labels there should be. So we leave them out of the calculation for
        // the axis length constraints, meaning the actual min distance of the axis tick labels
        // may be closer than specified because the actual axis lengths computed later, which
        // take into account the axis label sizes, will be smaller than the lengths computed here.
        val xAxis =
            AxisDelegate.createHorizontalAxis(
                xAxisModel,
                xAxisContent.style,
                (constraints.maxWidth - -yAxisTitleMeasurable.maxIntrinsicWidth(constraints.maxHeight)).toDp(),
            )

        val yAxisLength = (constraints.maxHeight - -xAxisTitleMeasurable.maxIntrinsicHeight(constraints.maxWidth)).toDp()
        val yAxis = AxisDelegate.createVerticalAxis(yAxisModel, yAxisContent.style, yAxisLength)
        val secondaryYAxisDelegates = secondaryYAxes.map { it.createAxisDelegate(yAxisLength) }

        val xAxisMeasurable = subcompose("xaxis") { Axis(xAxis) }[0]
        val yAxisMeasurable = subcompose("yaxis") { Axis(yAxis) }[0]

        val chartMeasurable =
            subcompose("chart") {
                val currentSecondaryYAxes by rememberUpdatedState(secondaryYAxes.gestureTargets(yAxisModel))
                val panZoomModifier =
                    if (gestureConfig.gesturesEnabled) {
                        Modifier.onGestureInput(
                            key1 = xAxisModel,
                            key2 = yAxisModel,
                            gestureConfig = gestureConfig,
                            onZoomChange = { size, centroid, zoom ->
                                val normalizedCentroid = centroid.normalizeCentroid(size)
                                zoomAxis(xAxisModel, size.width, normalizedCentroid.x, zoom.x)
                                zoomAxis(yAxisModel, size.height, normalizedCentroid.y, zoom.y)
                                currentSecondaryYAxes.forEach {
                                    it.zoom(zoom.y, zoomPivot(size.height, normalizedCentroid.y))
                                }
                            },
                            onPanChange = { size, pan ->
                                val normalizedPan = pan.normalizePan()
                                val xPanChanged = panAxis(xAxisModel, size.width, normalizedPan.x)
                                val yPanChanged = panAxis(yAxisModel, size.height, normalizedPan.y)
                                // map before any so that every secondary y-axis is panned
                                val secondaryYPanChanged = currentSecondaryYAxes
                                    .map { it.pan(normalizedPan.y / size.height.toFloat()) }
                                    .any { it }

                                val allowXPanConsumption =
                                    xPanChanged && gestureConfig.panXConsumptionEnabled
                                val allowYPanConsumption =
                                    (yPanChanged || secondaryYPanChanged) && gestureConfig.panYConsumptionEnabled

                                return@onGestureInput allowXPanConsumption || allowYPanConsumption
                            },
                        )
                    } else {
                        Modifier
                    }

                Box(
                    modifier =
                        Modifier
                            .clip(RectangleShape)
                            .then(panZoomModifier)
                            .onPointerMove(xAxisModel, yAxisModel, onPointerEvent),
                ) {
                    val chartScope =
                        XYGraphScopeImpl(
                            xAxisModel,
                            yAxisModel,
                            xAxis,
                            yAxis,
                            secondaryYAxisDelegates.associate { it.axis to it.delegate },
                        )
                    chartScope.content()
                }
            }[0]

        val gridMeasurable = subcompose("grid") {
            Grid(
                xAxis,
                yAxis,
                gridStyle.horizontalMajorStyle,
                gridStyle.horizontalMinorStyle,
                gridStyle.verticalMajorStyle,
                gridStyle.verticalMinorStyle,
            )
        }

        val xAxisLabelMeasurables = axisLabels("xAxisLabels", xAxis, xAxisContent)
        val yAxisLabelMeasurables = axisLabels("yAxisLabels", yAxis, yAxisContent)

        val primaryYAxisMeasurables =
            VerticalAxisMeasurables(yAxis, YAxisSide.Left, yAxisMeasurable, yAxisLabelMeasurables, yAxisTitleMeasurable)
        val secondaryYAxisMeasurables = secondaryYAxisDelegates.mapIndexed { index, delegate ->
            with(delegate) { subcomposeMeasurables("secondaryYAxis $index") }
        }

        val measurablesMap =
            Measurables(
                gridMeasurable[0],
                chartMeasurable,
                xAxisMeasurable,
                xAxisLabelMeasurables,
                xAxisTitleMeasurable,
                listOf(primaryYAxisMeasurables) + secondaryYAxisMeasurables,
            )

        with(XYAxisMeasurePolicy(xAxis)) {
            measure(measurablesMap, constraints)
        }
    }
}

private fun <T> SecondaryYAxis<T>.createAxisDelegate(length: Dp): SecondaryYAxisDelegate<T> =
    SecondaryYAxisDelegate(this, AxisDelegate.createVerticalAxis(model, content.style, length))

/**
 * A secondary y-axis with the [AxisDelegate] created from it, keeping their data types consistent.
 */
private class SecondaryYAxisDelegate<T>(
    val axis: SecondaryYAxis<T>,
    val delegate: AxisDelegate<T>,
) {
    /**
     * Subcomposes the axis line, labels, and title of the secondary y-axis.
     */
    fun SubcomposeMeasureScope.subcomposeMeasurables(id: String): VerticalAxisMeasurables = VerticalAxisMeasurables(
        delegate = delegate,
        side = axis.side,
        axis = subcompose("$id axis") { Axis(delegate, mirrored = axis.side == YAxisSide.Right) }[0],
        labels = axisLabels("$id labels", delegate, axis.content),
        title = subcompose("$id title") {
            Box(modifier = Modifier.fillMaxHeight()) { axis.content.title() }
        }[0],
    )
}

private fun <T> SubcomposeMeasureScope.axisLabels(
    id: String,
    axis: AxisDelegate<T>,
    content: AxisContent<T>,
): List<Measurable> = with(DefaultAxisLabelScope(axis.tickValues)) {
    axis.majorTickValues
        .mapIndexed { index, value ->
            subcompose("$id $index") {
                Box(modifier = Modifier.rotate(-content.style.labelRotation.toFloat())) {
                    content.labels(this@with, value)
                }
            }
        }.flatten()
}

/**
 * Modifier that tracks pointer movement
 *
 * @param onPointerEvent Callback invoked when a pointer event occurs.
 */
private fun <X, Y> Modifier.onPointerMove(
    xAxisModel: AxisModel<X>,
    yAxisModel: AxisModel<Y>,
    onPointerEvent: (XYGraphPointerEventScope<X, Y>.(PointerEvent) -> Unit)?,
) = this.pointerInput(xAxisModel, yAxisModel, onPointerEvent) {
    val xyGraphPointerEventScope = XYGraphPointerEventScopeImpl(xAxisModel, yAxisModel, this.size)
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            xyGraphPointerEventScope.size = this.size
            onPointerEvent?.invoke(xyGraphPointerEventScope, event)
        }
    }
}

/**
 * A scope that provides context for pointer events within an [XYGraph], allowing conversion
 * between screen coordinates and graph data coordinates.
 *
 * @param X The data type of the x-axis.
 * @param Y The data type of the y-axis.
 */
public interface XYGraphPointerEventScope<X, Y> {
    /**
     * Transforms a screen coordinate [position] in pixels, relative to the plot area, to a [Point]
     * in the graph's data coordinate system.
     */
    public fun scale(position: Offset): Point<X, Y>
}

private class XYGraphPointerEventScopeImpl<X, Y>(
    val xAxisModel: AxisModel<X>,
    val yAxisModel: AxisModel<Y>,
    var size: IntSize,
) : XYGraphPointerEventScope<X, Y> {
    override fun scale(position: Offset): Point<X, Y> = DefaultPoint(
        xAxisModel.offsetToValue((position.x / size.width).coerceIn(0f, 1f)),
        yAxisModel.offsetToValue(1f - (position.y / size.height).coerceIn(0f, 1f)),
    )
}

private fun <T> zoomAxis(
    axis: AxisModel<T>,
    length: Int,
    centroid: Float,
    zoom: Float,
) {
    axis.zoom(zoom, zoomPivot(length, centroid))
}

/**
 * Converts the [centroid] of a zoom gesture, in pixels along an axis of [length] pixels, to the pivot expected by
 * [AxisModel.zoom].
 */
private fun zoomPivot(
    length: Int,
    centroid: Float,
): Float = (centroid / length.toFloat()).coerceIn(0f, 1f)

private fun <T> panAxis(
    axis: AxisModel<T>,
    length: Int,
    pan: Float,
): Boolean = axis.pan(pan / length.toFloat())

/**
 * Normalization of coordinates to the lower left point
 * Normalization is necessary because the scaling calculation is based on the fact that the origin point
 * of the coordinates is in the lower left corner
 */
private fun Offset.normalizeCentroid(size: IntSize): Offset = copy(
    y = abs(y - size.height),
)

private fun Offset.normalizePan(): Offset = copy(
    x = -x,
)

private data class Measurables(
    val grid: Measurable,
    val chart: Measurable,
    val xAxis: Measurable,
    val xAxisLabels: List<Measurable>,
    val xAxisTitle: Measurable,
    /**
     * The y-axes of the graph: the primary y-axis first, then the secondary y-axes in the order they were provided.
     */
    val yAxes: List<VerticalAxisMeasurables>,
)

/**
 * The measurables of a vertical axis, displayed on the [side] of the plot area.
 */
private class VerticalAxisMeasurables(
    val delegate: AxisDelegate<*>,
    val side: YAxisSide,
    val axis: Measurable,
    val labels: List<Measurable>,
    val title: Measurable,
)

private const val IterationLimit = 10
private const val ChangeThreshold = 0.01 // Threshold for relative size changes to stop iterating

/**
 * Calculates the heights of the x-axis labels constrained by the space available to them.
 * @receiver The measurables for the labels
 * @param labelRotation The angle, in degrees, at which the labels will be drawn
 * @param tickSpacing The spacing between adjacent ticks on the axis
 * @param verticalSpace The amount of vertical space available for the labels.
 * @param measure Measures the measurable given the width constraint and returns an object that can be used to get
 * the height for the measurable using the [getHeight] function.
 * @param getHeight Gets the height for the object returned by [measure]
 */
private fun <T> List<Measurable>.calcXAxisLabelWidthConstraints(
    labelRotation: Int,
    tickSpacing: Int,
    verticalSpace: Int,
    measure: (m: Measurable, width: Int) -> T,
    getHeight: (T) -> Int,
): List<T> = buildList {
    var lastHeight = 0
    this@calcXAxisLabelWidthConstraints.forEachIndexed { index, label ->
        val w =
            if (labelRotation == 0) {
                tickSpacing
            } else {
                if (index == 0) {
                    max((verticalSpace / sin(labelRotation * Deg2Rad)).roundToInt(), 0)
                } else { // potentially constrain the width so the label does not overlap the previous label
                    val origin = Vector(0f, 0f)
                    val p1 = Vector(0f, lastHeight.toFloat())
                    val p2 = p1.rotate(-labelRotation.toFloat())
                    val (distance, intersection) =
                        lineDistance(
                            origin,
                            p2,
                            Vector(tickSpacing.toFloat(), 0f),
                        )

                    // Check if the intersection point interferes with the previous label
                    // The origin, p2, and intersection are on the same line
                    // So check if intersection is closer to p1 than p2
                    if (intersection.norm() < p2.norm()) {
                        distance.toInt() // limit allowed width to position of previous label
                    } else {
                        max((verticalSpace / sin(labelRotation * Deg2Rad)).roundToInt(), 0)
                    }
                }
            }

        val t = measure(label, w)
        add(t)
        lastHeight = getHeight(t)
    }
}

/**
 * The horizontal space taken by a vertical axis next to the graph area: its title, its labels, and the part of the
 * axis line and ticks that is outside the graph area.
 */
private data class VerticalAxisArea(
    val side: YAxisSide,
    val axisOffset: Int,
    val titleWidth: Int = 0,
    val labelAreaWidth: Int = 0,
) {
    val width: Int
        get() = titleWidth + labelAreaWidth + axisOffset
}

/**
 * Class that holds the dimensions of different areas of the overall Chart to be used for computing the graph area,
 * with helper functions for recomputing the areas.
 */
private data class ChartAreas(
    private val constraints: Constraints,
    /**
     * The areas of the y-axes, in the same order as [Measurables.yAxes].
     */
    val yAxisAreas: List<VerticalAxisArea>,
    val xAxisHeight: Int = 0,
    val xAxisOffset: Int = 0,
    val xAxisTitleHeight: Int = 0,
    val xAxisLabelAreaHeight: Int = 0,
) {
    val graphSize: IntSize by lazy {
        IntSize(
            (constraints.maxWidth - yAxisAreas.sumOf { it.width }).coerceAtLeast(0),
            (
                constraints.maxHeight -
                    (xAxisTitleHeight + xAxisLabelAreaHeight + xAxisHeight - xAxisOffset)
            ).coerceAtLeast(0),
        )
    }

    /**
     * The location of the graph area within the chart.
     */
    val graphArea: IntRect by lazy {
        IntRect(
            IntOffset(yAxisAreas.filter { it.side == YAxisSide.Left }.sumOf { it.width }, 0),
            graphSize,
        )
    }

    /**
     * Calculates the x-axis tick spacing based on the width of the graph size and the provided [number] of ticks.
     */
    fun xTickSpacing(number: Int): Int = graphSize.width / number.coerceAtLeast(1)

    /**
     * Returns a copy of this ChartAreas after setting the [xAxisLabelAreaHeight],
     * based on the x-axis labels and their rotation angle.
     */
    fun withComputedXAxisLabelAreas(
        xAxisLabels: List<Measurable>,
        rotation: Int,
    ): ChartAreas {
        val xAxisLabelHeights =
            xAxisLabels.calcXAxisLabelWidthConstraints(
                rotation,
                xTickSpacing(xAxisLabels.size),
                constraints.maxHeight - graphSize.height - xAxisHeight - xAxisTitleHeight + xAxisOffset,
                { meas, w -> meas.maxIntrinsicHeight(w) },
                { h -> h },
            )

        val labelAreas =
            xAxisLabels.mapIndexed { index, label ->
                RotatedComposableAreaDelegate(
                    IntSize(label.maxIntrinsicWidth(xAxisLabelHeights[index]), xAxisLabelHeights[index]),
                    rotation.toFloat(),
                )
            }

        return copy(xAxisLabelAreaHeight = labelAreas.maxOfOrNull { it.height } ?: 0)
    }

    /**
     * Returns a copy of this ChartAreas after setting the [VerticalAxisArea.titleWidth] of each y-axis.
     */
    fun withComputedYAxisTitleAreas(yAxes: List<VerticalAxisMeasurables>): ChartAreas = copy(
        yAxisAreas = yAxisAreas.mapIndexed { index, area ->
            area.copy(titleWidth = yAxes[index].title.maxIntrinsicWidth(graphSize.height))
        },
    )

    /**
     * Returns a copy of this ChartAreas after setting the [VerticalAxisArea.labelAreaWidth] of each y-axis
     * based on its labels and their rotation angle.
     */
    fun withComputedYAxisLabelAreas(yAxes: List<VerticalAxisMeasurables>): ChartAreas = copy(
        yAxisAreas = yAxisAreas.mapIndexed { index, area ->
            area.copy(labelAreaWidth = yAxes[index].labelAreaWidth(graphSize.height))
        },
    )

    private fun VerticalAxisMeasurables.labelAreaWidth(graphHeight: Int): Int {
        val labelAreas =
            labels.map {
                val width = it.maxIntrinsicWidth(graphHeight / labels.size)

                RotatedComposableAreaDelegate(
                    IntSize(width, it.maxIntrinsicHeight(width)),
                    delegate.style.labelRotation.toFloat(),
                )
            }

        return labelAreas.maxOfOrNull { it.width } ?: 0
    }
}

private fun <X> Density.optimizeGraphSize(
    constraints: Constraints,
    m: Measurables,
    xAxis: AxisDelegate<X>,
): ChartAreas {
    var iterations = 0
    var oldSize: IntSize

    val xAxisHeight = xAxis.thicknessDp.roundToPx()
    val xAxisOffset = xAxis.axisOffset.roundToPx()
    val yAxisAreas = m.yAxes.map { VerticalAxisArea(it.side, it.delegate.axisOffset.roundToPx()) }
    var chartAreas = ChartAreas(constraints, yAxisAreas, xAxisHeight, xAxisOffset)

    do {
        oldSize = chartAreas.graphSize

        // The x-axis and y-axis titles are all computed from the graph size of the previous iteration
        chartAreas =
            chartAreas
                .withComputedYAxisTitleAreas(m.yAxes)
                .copy(xAxisTitleHeight = m.xAxisTitle.maxIntrinsicHeight(chartAreas.graphSize.width))

        chartAreas =
            chartAreas.withComputedXAxisLabelAreas(m.xAxisLabels, xAxis.style.labelRotation)
        chartAreas = chartAreas.withComputedYAxisLabelAreas(m.yAxes)

        iterations++
    } while (iterations < IterationLimit &&
        abs(chartAreas.graphSize.length() - oldSize.length()) / oldSize.length() > ChangeThreshold
    )

    return chartAreas
}

private class XYAxisMeasurePolicy<X>(
    val xAxis: AxisDelegate<X>,
) {
    fun MeasureScope.measure(
        m: Measurables,
        constraints: Constraints,
    ): MeasureResult {
        val chartAreas = optimizeGraphSize(constraints, m, xAxis)

        val yAxisPlaceables = measureYAxes(m, chartAreas)

        val xAxisPlaceable = m.xAxis.measure(Constraints.fixedWidth(chartAreas.graphSize.width))
        val xAxisTitlePlaceable = m.xAxisTitle.measure(Constraints(maxWidth = chartAreas.graphSize.width))

        val xAxisLabelPlaceableDelegates = createXAxisRotatedPlaceableDelegates(m, chartAreas)

        return layout(constraints.maxWidth, constraints.maxHeight) {
            m.grid.measure(Constraints.fixed(chartAreas.graphSize.width, chartAreas.graphSize.height)).place(
                chartAreas.graphArea.left,
                chartAreas.graphArea.top,
            )

            xAxisTitlePlaceable.place(
                chartAreas.graphArea.left + chartAreas.graphArea.width / 2 - xAxisTitlePlaceable.width / 2,
                chartAreas.graphArea.bottom +
                    xAxisPlaceable.height -
                    xAxis.axisOffset.roundToPx() +
                    chartAreas.xAxisLabelAreaHeight,
            )

            xAxisLabelPlaceableDelegates.forEachIndexed { index, placeable ->
                val anchor =
                    if (xAxis.style.labelRotation == 0) {
                        AnchorPoint.TopCenter
                    } else {
                        AnchorPoint.RightMiddle
                    }
                with(placeable) {
                    place(
                        (chartAreas.graphArea.left + xAxis.majorTickOffsets[index] * chartAreas.graphArea.width)
                            .toInt(),
                        chartAreas.graphArea.bottom + xAxisPlaceable.height - xAxis.axisOffset.roundToPx(),
                        anchor,
                    )
                }
            }

            yAxisPlaceables.forEach { with(it) { placeTitleAndLabels(chartAreas.graphArea) } }

            m.chart
                .measure(Constraints.fixed(chartAreas.graphArea.width, chartAreas.graphArea.height))
                .place(chartAreas.graphArea.left, chartAreas.graphArea.top)

            yAxisPlaceables.forEach { with(it) { placeAxis(chartAreas.graphArea) } }
            xAxisPlaceable.place(chartAreas.graphArea.left, chartAreas.graphArea.bottom - xAxis.axisOffset.roundToPx())
        }
    }

    /**
     * Measures the y-axes and computes the position of their axis lines. Axes on the same side of the graph area are
     * placed outward from the graph area in the order of [Measurables.yAxes].
     */
    private fun MeasureScope.measureYAxes(
        m: Measurables,
        chartAreas: ChartAreas,
    ): List<VerticalAxisPlaceables> {
        var leftEdge = chartAreas.graphArea.left
        var rightEdge = chartAreas.graphArea.right

        return m.yAxes.mapIndexed { index, yAxis ->
            val area = chartAreas.yAxisAreas[index]
            val edge =
                if (yAxis.side == YAxisSide.Left) {
                    leftEdge.also { leftEdge -= area.width }
                } else {
                    rightEdge.also { rightEdge += area.width }
                }

            VerticalAxisPlaceables(
                delegate = yAxis.delegate,
                edge = edge,
                area = area,
                axis = yAxis.axis.measure(Constraints.fixedHeight(chartAreas.graphSize.height)),
                labels = yAxis.labels.map {
                    RotatedPlaceableDelegate(
                        it.measure(Constraints(maxHeight = chartAreas.graphSize.height / yAxis.labels.size)),
                        -yAxis.delegate.style.labelRotation
                            .toFloat(),
                    )
                },
                title = yAxis.title.measure(Constraints(maxHeight = chartAreas.graphSize.height)),
            )
        }
    }

    private fun createXAxisRotatedPlaceableDelegates(
        m: Measurables,
        chartAreas: ChartAreas,
    ) = if (m.xAxisLabels.isNotEmpty()) {
        m.xAxisLabels
            .calcXAxisLabelWidthConstraints(
                xAxis.style.labelRotation,
                chartAreas.graphSize.width / m.xAxisLabels.size,
                chartAreas.xAxisLabelAreaHeight,
                { meas, w -> meas.measure(Constraints(maxWidth = w)) },
                { placeable -> placeable.height },
            ).map {
                RotatedPlaceableDelegate(it, -xAxis.style.labelRotation.toFloat())
            }
    } else {
        listOf()
    }
}

/**
 * The measured axis line, labels, and title of a vertical axis, with the position of its axis line.
 *
 * A vertical axis on the left of the graph area is laid out from its axis line leftward: the part of the axis line
 * and ticks outside the graph area, the labels, then the title. A vertical axis on the right is its mirror image.
 *
 * @param delegate The axis.
 * @param edge The horizontal position of the axis line, in the coordinates of the chart.
 * @param area The horizontal space taken by the axis next to the graph area.
 */
private class VerticalAxisPlaceables(
    val delegate: AxisDelegate<*>,
    val edge: Int,
    val area: VerticalAxisArea,
    val axis: Placeable,
    val labels: List<RotatedPlaceableDelegate>,
    val title: Placeable,
) {
    private val side: YAxisSide
        get() = area.side

    fun Placeable.PlacementScope.placeTitleAndLabels(graphArea: IntRect) {
        val titleX =
            if (side == YAxisSide.Left) {
                edge - area.axisOffset - area.labelAreaWidth - title.width
            } else {
                edge + area.axisOffset + area.labelAreaWidth
            }
        title.place(titleX, graphArea.top + graphArea.height / 2 - title.height / 2)

        @Suppress("MagicNumber")
        val anchor =
            when {
                side == YAxisSide.Left && delegate.style.labelRotation == 90 -> AnchorPoint.BottomCenter
                side == YAxisSide.Left -> AnchorPoint.RightMiddle
                delegate.style.labelRotation == 90 -> AnchorPoint.TopCenter
                else -> AnchorPoint.LeftMiddle
            }
        val labelX = if (side == YAxisSide.Left) edge - area.axisOffset else edge + area.axisOffset

        labels.forEachIndexed { index, label ->
            with(label) {
                place(labelX, (graphArea.bottom - delegate.majorTickOffsets[index] * graphArea.height).toInt(), anchor)
            }
        }
    }

    fun Placeable.PlacementScope.placeAxis(graphArea: IntRect) {
        // A right axis is drawn mirrored, so the part of its width that is inside the graph area is on its left
        val axisX = if (side == YAxisSide.Left) edge - area.axisOffset else edge + area.axisOffset - axis.width
        axis.place(axisX, graphArea.top)
    }
}

/**
 * A scope for XY plots providing axis and state context.
 */
public interface XYGraphScope<X, Y> {
    public val xAxisModel: AxisModel<X>
    public val yAxisModel: AxisModel<Y>
    public val xAxisState: AxisState
    public val yAxisState: AxisState

    /**
     * Transforms [point] from [AxisModel] space to display coordinates provided a plot area [size].
     */
    public fun scale(
        point: Point<X, Y>,
        size: Size,
    ): Offset = Offset(
        xAxisModel.computeOffset(point.x) * size.width,
        size.height - yAxisModel.computeOffset(point.y) * size.height,
    )
}

/**
 * The [XYGraphScope] of an [XYGraph], which also holds the [AxisState] of each of its secondary y-axes for
 * [WithSecondaryYAxis].
 */
internal class XYGraphScopeImpl<X, Y>(
    override val xAxisModel: AxisModel<X>,
    override val yAxisModel: AxisModel<Y>,
    override val xAxisState: AxisState,
    override val yAxisState: AxisState,
    val secondaryYAxisStates: Map<SecondaryYAxis<*>, AxisState> = emptyMap(),
) : XYGraphScope<X, Y>

@Composable
private fun Grid(
    xAxisState: AxisState,
    yAxisState: AxisState,
    horizontalMajorGridLineStyle: LineStyle? = null,
    horizontalMinorGridLineStyle: LineStyle? = null,
    verticalMajorGridLineStyle: LineStyle? = null,
    verticalMinorGridLineStyle: LineStyle? = null,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawVerticalGridLines(
            xAxisState.majorTickOffsets,
            size.width,
            verticalMajorGridLineStyle,
        )

        drawVerticalGridLines(
            xAxisState.minorTickOffsets,
            size.width,
            verticalMinorGridLineStyle,
        )

        drawHorizontalGridLines(
            yAxisState.majorTickOffsets,
            size.height,
            horizontalMajorGridLineStyle,
        )

        drawHorizontalGridLines(
            yAxisState.minorTickOffsets,
            size.height,
            horizontalMinorGridLineStyle,
        )
    }
}

private fun DrawScope.drawVerticalGridLines(
    values: List<Float>,
    scale: Float,
    style: LineStyle?,
) {
    if (style != null) {
        values.forEach {
            drawGridLine(
                style,
                start = Offset(it * scale, 0f),
                end = Offset(it * scale, size.height),
            )
        }
    }
}

private fun DrawScope.drawHorizontalGridLines(
    values: List<Float>,
    scale: Float,
    style: LineStyle?,
) {
    if (style != null) {
        values.forEach {
            drawGridLine(
                style,
                start = Offset(0f, scale - it * scale),
                end = Offset(size.width, scale - it * scale),
            )
        }
    }
}

private fun DrawScope.drawGridLine(
    gridLineStyle: LineStyle?,
    start: Offset,
    end: Offset,
) {
    if (gridLineStyle != null) {
        with(gridLineStyle) {
            drawLine(
                start = start,
                end = end,
                brush = brush,
                strokeWidth = strokeWidth.toPx(),
                pathEffect = pathEffect,
                alpha = alpha,
                colorFilter = colorFilter,
                blendMode = blendMode,
            )
        }
    }
}
