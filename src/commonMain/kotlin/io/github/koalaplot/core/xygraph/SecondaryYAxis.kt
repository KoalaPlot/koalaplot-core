package io.github.koalaplot.core.xygraph

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import io.github.koalaplot.core.util.ExperimentalKoalaPlotApi

/**
 * The side of the plot area on which a vertical axis is displayed.
 */
@ExperimentalKoalaPlotApi
public enum class YAxisSide {
    /**
     * The axis is displayed to the left of the plot area.
     */
    Left,

    /**
     * The axis is displayed to the right of the plot area.
     */
    Right,
}

/**
 * Maps the zoom and pan gestures applied to the primary y-axis of an [XYGraph] to a secondary y-axis.
 *
 * Gestures act on the primary y-axis of an [XYGraph] as configured by its
 * [io.github.koalaplot.core.gestures.GestureConfig]. The zoom factor and the pan amount computed for the primary
 * y-axis are passed through this transform before they are applied to the [AxisModel] of the secondary y-axis. The
 * pivot of a zoom keeps the same position on the screen for all y-axes.
 *
 * Each [AxisModel] is zoomed and panned once per gesture: if several secondary y-axes share a model, the transform of
 * the first of them is used, and a secondary y-axis that uses the model of the primary y-axis follows it.
 *
 * Use [OneToOne] to zoom and pan the secondary y-axis together with the primary y-axis, [Locked] to keep the
 * secondary y-axis fixed, or provide your own implementation for other behaviors.
 */
@ExperimentalKoalaPlotApi
@Stable
public interface ZoomPanTransform {
    /**
     * Transforms the zoom factor applied to the primary y-axis into the zoom factor to apply to the secondary y-axis.
     *
     * @param zoomFactor The zoom factor applied to the primary y-axis, as defined by [AxisModel.zoom]: greater than 0,
     * values less than 1 zoom out and values greater than 1 zoom in.
     * @return The zoom factor to apply to the secondary y-axis. Must be greater than 0. A value of 1 does not zoom.
     */
    public fun transformZoom(zoomFactor: Float): Float

    /**
     * Transforms the pan amount applied to the primary y-axis into the pan amount to apply to the secondary y-axis.
     *
     * @param amount The pan amount applied to the primary y-axis, as a fraction of its range, as defined by
     * [AxisModel.pan].
     * @return The pan amount to apply to the secondary y-axis, as a fraction of its range. A value of 0 does not pan.
     */
    public fun transformPan(amount: Float): Float

    public companion object {
        /**
         * Applies the zoom and pan of the primary y-axis unchanged to the secondary y-axis, so that the plots of both
         * axes stay aligned with each other while zooming and panning.
         *
         * Each [AxisModel] limits zooming and panning on its own, e.g. to its range or to its minimum view extent.
         * The plots stay aligned as long as neither axis reaches such a limit before the other one, and as long as
         * both axes have the same orientation (neither or both inverted).
         */
        public val OneToOne: ZoomPanTransform = object : ZoomPanTransform {
            override fun transformZoom(zoomFactor: Float): Float = zoomFactor

            override fun transformPan(amount: Float): Float = amount
        }

        /**
         * Keeps the secondary y-axis fixed: the zoom factor is replaced by 1 and the pan amount by 0 before they are
         * applied to the secondary y-axis.
         */
        public val Locked: ZoomPanTransform = object : ZoomPanTransform {
            override fun transformZoom(zoomFactor: Float): Float = NeutralZoom

            override fun transformPan(amount: Float): Float = 0f
        }
    }
}

private const val NeutralZoom = 1f

/**
 * A y-axis displayed in addition to the primary y-axis of an [XYGraph].
 *
 * Pass secondary y-axes to the `secondaryYAxes` parameter of [XYGraph], then draw plots against one of them by
 * wrapping the plots in [WithSecondaryYAxis] with the same instance:
 *
 * ```
 * val revenueAxis = rememberSecondaryYAxis(
 *     model = rememberFloatLinearAxisModel(0f..5000f),
 *     content = rememberAxisContent(labels = { Text(it.toString()) }, title = { Text("Revenue") }),
 * )
 *
 * XYGraph(
 *     xAxisModel = xAxisModel,
 *     yAxisModel = yAxisModel,
 *     xAxisContent = xAxisContent,
 *     yAxisContent = yAxisContent,
 *     secondaryYAxes = listOf(revenueAxis),
 * ) {
 *     VerticalBarPlot(sales) // drawn against the primary y-axis
 *     WithSecondaryYAxis(revenueAxis) {
 *         LinePlot(revenue) // drawn against the secondary y-axis
 *     }
 * }
 * ```
 *
 * Each secondary y-axis is displayed with its own axis line, tick labels, and title next to the plot area, on its
 * [side]. Axes on the same side are stacked outward from the plot area: the primary y-axis is always closest to the
 * plot area on the left, then the secondary y-axes follow in the order of the `secondaryYAxes` list. The grid lines
 * of the [XYGraph] follow the primary axes only.
 *
 * A secondary y-axis is identified by its instance, so create it once, e.g. with [rememberSecondaryYAxis], and use the
 * same instance in `secondaryYAxes` and in [WithSecondaryYAxis].
 *
 * @param Y The data type of the axis values.
 * @property model The [AxisModel] of the axis, which controls its range, coordinate transformation, and tick marks.
 * @property content The labels, title, and style of the axis. See [AxisContent].
 * @property side The side of the plot area on which the axis is displayed.
 * @property zoomPanTransform Maps the zoom and pan gestures applied to the primary y-axis to this axis.
 */
@ExperimentalKoalaPlotApi
@Stable
public class SecondaryYAxis<Y>(
    public val model: AxisModel<Y>,
    public val content: AxisContent<Y>,
    public val side: YAxisSide = YAxisSide.Right,
    public val zoomPanTransform: ZoomPanTransform = ZoomPanTransform.OneToOne,
)

/**
 * Creates and remembers a [SecondaryYAxis]. See [SecondaryYAxis] for a description of the parameters.
 *
 * @param model The [AxisModel] of the axis.
 * @param content The labels, title, and style of the axis.
 * @param side The side of the plot area on which the axis is displayed.
 * @param zoomPanTransform Maps the zoom and pan gestures applied to the primary y-axis to this axis.
 * @return A [SecondaryYAxis] that is kept across recompositions as long as its parameters do not change.
 */
@ExperimentalKoalaPlotApi
@Composable
public fun <Y> rememberSecondaryYAxis(
    model: AxisModel<Y>,
    content: AxisContent<Y> = rememberAxisContent(),
    side: YAxisSide = YAxisSide.Right,
    zoomPanTransform: ZoomPanTransform = ZoomPanTransform.OneToOne,
): SecondaryYAxis<Y> = remember(model, content, side, zoomPanTransform) {
    SecondaryYAxis(model, content, side, zoomPanTransform)
}

/**
 * Draws [content] against the secondary y-axis [axis] instead of the primary y-axis of the enclosing [XYGraph].
 *
 * Within [content], the [XYGraphScope] uses the [AxisModel] of [axis] as its y-axis, so that any plot, such as
 * [io.github.koalaplot.core.line.LinePlot] or [io.github.koalaplot.core.bar.VerticalBarPlot], is scaled against it.
 * The x-axis is shared with the [XYGraph].
 *
 * @param axis The secondary y-axis to draw against. It must be one of the `secondaryYAxes` of the enclosing [XYGraph].
 * @param content The plots to draw against [axis].
 * @throws IllegalArgumentException if [axis] is not one of the `secondaryYAxes` of the enclosing [XYGraph], or if this
 * is not the [XYGraphScope] provided by an [XYGraph] or by [WithSecondaryYAxis].
 */
@ExperimentalKoalaPlotApi
@Composable
public fun <X, Y> XYGraphScope<X, *>.WithSecondaryYAxis(
    axis: SecondaryYAxis<Y>,
    content: @Composable XYGraphScope<X, Y>.() -> Unit,
) {
    val secondaryYAxisStates = (this as? XYGraphScopeImpl<X, *>)?.secondaryYAxisStates
    val axisState = secondaryYAxisStates?.get(axis)
    require(axisState != null) {
        "WithSecondaryYAxis must be called within the content of an XYGraph that has the axis in its secondaryYAxes"
    }

    XYGraphScopeImpl(xAxisModel, axis.model, xAxisState, axisState, secondaryYAxisStates).content()
}

/**
 * Returns the secondary y-axes that the zoom and pan gestures of the primary y-axis are applied to: one per
 * [AxisModel], the first one that uses it, so that a model shared by several secondary y-axes is not zoomed or panned
 * more than once, and none that uses [yAxisModel], which the gestures already act on.
 */
@ExperimentalKoalaPlotApi
internal fun List<SecondaryYAxis<*>>.gestureTargets(yAxisModel: AxisModel<*>): List<SecondaryYAxis<*>> = buildList {
    // Models are compared by identity: equal models are still distinct axes with their own view ranges
    this@gestureTargets.forEach { axis ->
        if (axis.model !== yAxisModel && none { it.model === axis.model }) add(axis)
    }
}

/**
 * Applies a zoom of the primary y-axis to this secondary y-axis, through its [SecondaryYAxis.zoomPanTransform].
 */
@ExperimentalKoalaPlotApi
internal fun SecondaryYAxis<*>.zoom(
    zoomFactor: Float,
    pivot: Float,
) {
    model.zoom(zoomPanTransform.transformZoom(zoomFactor), pivot)
}

/**
 * Applies a pan of the primary y-axis to this secondary y-axis, through its [SecondaryYAxis.zoomPanTransform].
 *
 * @return true if the pan changed the axis, as returned by [AxisModel.pan].
 */
@ExperimentalKoalaPlotApi
internal fun SecondaryYAxis<*>.pan(amount: Float): Boolean = model.pan(zoomPanTransform.transformPan(amount))
