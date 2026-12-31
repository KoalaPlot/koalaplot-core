# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/), and this project
adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Secondary y-axes for `XYGraph` (#29): an `XYGraph` overload with a `secondaryYAxes` parameter displays any
  number of additional y-axes on the left or right of the plot area, and `WithSecondaryYAxis` draws plots against one
  of them. A `ZoomPanTransform` maps the zoom and pan gestures of the primary y-axis to each secondary y-axis, with
  `ZoomPanTransform.OneToOne` and `ZoomPanTransform.Locked` provided. This API is experimental.

## [0.13.0]

### Added

- `VerticalPlanoConvexShape`, `VerticalBiConvexShape`, `HorizontalPlanoConvexShape`, and
  `HorizontalBiConvexShape` accept the `BarScope` of the bar composable, which provides the exact pixel
  geometry of the bar plot. The bar factory functions such as `verticalPlanoConvexBar` pass it
  automatically. Without it, the shapes estimate the geometry from the bar size as before.

### Changed
- update AGP to 9.5.3, Kotlin to 2.5.0, Compose Multiplatform to 1.13.0, and bump compileSdk to 37.1
- The parameters of `VerticalBarComposable` and `HorizontalBarComposable` are named and documented in the
  order in which the bar plots pass them: the index of the data point, then the index of the bar within its
  group or stack.

### Fixed

- Gaps and overlaps of one pixel between the bars of stacked bar plots, at rest and during the start
  animation. The position and the size of each bar are now derived from the same pixel edges.
- Plano-convex and bi-convex bars close to the zero line extending beyond it or ending short of it,
  because their distance to the zero line was estimated from the bar size.
- Horizontal bi-convex bars losing most of their area when the bars before them in the stack are shorter
  than the arc radius.
- Plano-convex and bi-convex bars of grouped bar plots being drawn the wrong way round when their sign
  differs from the first bar in their group, whose position was used for all bars of the group.
- Bars set for a single item with `item(…, bar)` in the DSLs of `VerticalBarPlot`, `HorizontalBarPlot`,
  `StackedVerticalBarPlot`, and `StackedHorizontalBarPlot` being ignored, while the bar of the first item
  was used for all items of its series.
- The `bar` of `StackedVerticalBarPlot` and `StackedHorizontalBarPlot` receiving 0 instead of the index of
  the data point.
- `StackedVerticalBarPlot` and `StackedHorizontalBarPlot` built with the DSL crashing with an
  `IndexOutOfBoundsException` when the first stack holds fewer items than another stack.

## [0.12.1]

### Changed

- For pie charts, minPieDiameter is required to be greater than 0 and less than maxPieDiameter.

### Fixed

- Pie and donut charts collapsing to their minimum diameter, and being placed outside of their own
  bounds, when measured with tight constraints such as `Modifier.fillMaxSize()` or `Modifier.size()`.

## [0.12.0]

### Changed

- Updated dependencies: Compose 1.11.1, Kotlin 2.4.10, Coroutines 1.11.0.
- Restored original names for several components by updating their signatures to match their "v2" (
  or "v3") counterparts and deprecating the numbered versions. This includes `AreaPlot`,
  `ColumnLegend`, `FlowLegend`, `LinePlot`, `PolarPlotSeries`, `StairstepPlot`, and
  `VerticalBarPlot`.
- `BarScope` and `PieSliceScope` interfaces no longer extend `HoverableElementAreaScope`.
- Build the plano-convex bar shapes as a single continuous Path instead of several independent subpaths (#153).

### Removed

- `iosX64` build target.
- `HoverableElementAreaScope` and its usage in deprecated functions.
- `AreaBaseline.ConstantLine` (replaced by `HorizontalLine`).
- `DiamondIndicator` (replaced by `DiamondIndicatorDp`).
- `Symbol` overload with `Modifier` as its first parameter.
- `LineIndicator`, `HorizontalBarPlot`, and `PolarGraph` overloads with non-standard parameter
  orders (to align with Compose API guidelines).
- `io.github.koalaplot.core.style.Axis.tickPosition` property.
- `PolarGraphDefaults.PolarGraphPropertyDefaults`.
- `hoverElement` parameter from `PieSliceScope` (`BiConvexSlice`, `ConcaveConvexSlice`,
  `DefaultSlice`) and `BarScope.DefaultBar`.

### Fixed

- update XYGraphPointerEventScope size on each pointer event (#150)

## [0.11.1]

### Fixed

- Index out of bounds exception in BulletGraph under resize/animation conditions. Corrected same
  code pattern used in PieChart since it was also theoretically possible there due to composition
  skipping.

## [0.11.0]

### Added

- CategoryAxisOffset to have more control over CategoryAxisModel's positioning of categories
  relative to the origin.
- AxisContent and GridStyle to shorten the function signature of XYGraph.
- Support for cubic Bezier curves in line, area, and stacked area plots.
- Heatmap plots

### Changed

- Deprecated XYGraph overload that does not use AxisContent and GridStyle.
- Update dependencies: Compose 1.10.0, AGP 9.0.0, Kotlin 2.3.0
- Deprecated Composable functions that did not comply with Compose coding standards, and implemented
  compliant replacements.
- Renamed ConstantLine to HorizontalLine for area plot baselines.
- XYGraph pointer input callback replaced with a pointer event handler and a scope for converting
  pointer coordinates (pixels) to graph AxisModel coordinates.

### Fixed

- Incorrect padding on y-axis labels for XYPlot overload that uses a String producer for axis labels
  instead of a Composable.
- XYGraph pointer tracking would throw an exception if the pointer event had a position outside the
  bounds of the component.

## [0.10.4]

### Fixed

- rememberLongLinearAxisModel incorrectly computing minViewExtent=0 if range set to 0..1

## [0.10.3]

### Fixed

- XYGraph pointer tracking would throw an exception if the pointer event had a position outside the
  bounds of the component.

## [0.10.2]

### Fixed

- IndexOutOfBoundsException from LinePlots if Symbols is an empty function.

## [0.10.1]

### Added

- Biconvex Pie Chart shape implementation

### Changed

- Deprecated AreaPlot, LinePlot, PolarPlotSeries, StairstepPlot to replace with AreaPlot2,
  LinePlot2, PolarPlotSeries2, StairstepPlot2 as part of deprecation of HoverableElementArea.

## [0.10.0]

### Added

- Alternate pie chart slice style, ConcaveConvexSlice.
- #55 mouse tracking
- #24 Horizontal bar plot

### Changed

- Update dependencies: Compose to 1.9.2, Kotlin to 2.2.21, agp to 8.13.0, android compile sdk to 36
- VerticalBarPosition renamed to BarPosition
- DefaultVerticalBarPosition renamed to DefaultBarPosition
- DefaultVerticalBar renamed to DefaultBar
- VerticalBarPlotGroupedPointEntry renamed to BarPlotGroupedPointEntry and changed names of member
  values
- Deprecated HoverableElementArea and its associated hoverableElement Modifier. Use ToolTipArea or
  ToolTipBox instead.

## [0.9.1]

### Fixed

- PieChart hole content padding being calculated incorrectly

## [0.9.0]

### Added

- Support for StartAnimationUseCase in bar-chart (GroupedVerticalBarPlot)
- Ability to disable the consumption of gesture events
- Pan fling behavior for Android and iOS platforms (#106)

### Changed

- Move the logic of enabling/disabling pan and zoom to the gesture handler
- A separate object has been created for the gesture configuration GestureConfig
- Removing the gesture logic "pastTouchSlop", in practice it turned out to be inconsistent when
  capturing panning from the parent container
- Upgrade Gradle and detekt versions
- Update dependencies: Kotlin, Coroutines, Compose

### Fixed

- Discrete panning in X and Y axes (#104)
- Fix an error in the logic of setting the initial zoom direction,
  which is why the orthogonal axis of the first touch movement was not reset

## [0.8.0]

### Added

- viewRange property to LinearAxisModel.
- Support for "inverted" linear axes that plot their values from most to least.
- Support for StartAnimationUseCase in PieChart

### Changed

- Upgrade Compose plugin to 1.7.3
- Upgrade Kotlin to 2.1.0
- Upgrade kotlinx-coroutines to 1.10.1
- Upgrade Dokka to 2.0.0
- Android Gradle Plugin to 8.7.2
- Android compileSDK to 34 and minSDK to 23
- BulletGraph using default qualitative range indicators will accept a max of 5 values when being
  configured rather than throwing a null pointer exception when Composing.

### Fixed

- Panning support for Int and Long linear axis models by introducing ContinuousLinearAxisModel and
  DiscreteLinearAxisModel interfaces
- BulletGraph null pointer exception if more than 4 qualitative range indicators are used.
- BulletGraph qualitative range default shading not according to spec under some conditions.
- Divide by 0 in XYGraph if an axis has no tick labels (#105).
- XYGraph size changes when panning (#101). **Important Note**: This required a change to the
  XYGraph size calculation that may result in clipping of the rightmost x-axis tick label and/or
  topmost y-axis tick label. Padding can be explicitly added to the parent Composable to leave space
  for labels that extend beyond the graph edge.

## [0.7.1]

### Fixed

- PieChart causing array index out of bounds exceptions if values were added/removed after initial
  composition.

## [0.7.0]

### Added

- setViewRange function on LinearAxisModel interface.
- zoom and pan support for all platforms within XYGraph
- labelAnimationSpec parameter for PieCharts

### Changed

- Renamed ILinearAxisModel to LinearAxisModel
- Removed minimumMajorTickSpacing from AxisModel interface and added to LinearAxisModel
- Upgrade Kotlin to 2.0.21
- Upgrade com.android.library to 8.5.2
- Upgrade gradle wrapper to 8.10
- Upgrade Compose to 1.7.0
- Upgrade coroutines to 1.9.0
- Rename PieChart's animationSpec parameter to pieAnimationSpec
- zoomRangeLimit in LinearAxisModel implementations replaced with minViewExtent and maxViewExtent to
  control both the allowed upper and lower bounds of the visible range

### Fixed

- #81 Add coerceAtLeast to rememberIntLinearAxisModel to fix Zoom range limit when range is small
- BulletGraph vertical centering of ranges

### Removed

- Removed deprecated LinearAxisModel class and rememberLinearAxisModel function

## [0.6.4]

### Fixed

- Added guards to avoid division by 0 in multiple places.

## [0.6.3]

### Fixed

- XYGraph didn't fill all available width when x-axis label intrinsic widths are greater than tick
  spacing

## [0.6.2]

### Fixed

- XYGraph wouldn't zoom properly if recomposed with modified axis models.

### Changed

- Upgrade versions: Kotlin to 2.0.0, coroutines to 1.8.1, compose to 1.6.11, dokka to 1.9.20, detekt
  to 1.23.6
- ZoomRangeLimitDefault applied to Int and Long linear axis models to be consistent with the
  original FloatLinearAxisModel

## [0.6.1]

### Changed

- VerticalBarPlot scales bar width by number of x-axis major ticks when there is only 1 data point.

## [0.6.0]

### Changed

- Replaced LinearAxisModel (deprecated) with FloatLinearAxisModel
- BulletGraphs can use any linear axis model type

### Fixed

- autoScaleRange throws Exception if provide an empty list
- ArithmeticException if linear axis minimumMajorTickIncrement is less than the range extent.
- publishToMavenLocal on Mac will publish all artifacts, not just iOS

### Added

- StairstepPlot variant that accepts a LineStyle for each y-axis value.
- PieChart variant that takes a labelPositionProvider to allow pluggable label placement algorithms.
- LongLinearAxisModel, DoubleLinearAxisModel, & IntLinearAxisModel
- Ability to place labels inside PieChart slices.

### Removed

- BulletGraph function that deferred to BulletGraphs
- labelWidth from BulletBuilderScope, use BulletGraphScope.labelWidth instead
- io.github.koalaplot.core.xychart.* classes and functions which were deprecated in 0.5.0

## [0.5.4]

### Fixed

- VerticalBarPlot can't be updated (#40, #52)

## [0.5.3]

### Changed

- Update Compose to version 1.6.0

## [0.5.2]

### Changed

- Update Compose to version 1.6.0-beta01.
- Update Kotlin to version 1.9.22

## [0.5.1]

### Fixed

- @Deprecated ReplaceWith using incorrect replacement names

## [0.5.0]

### Changed

- Update to Compose version 1.6.0-alpha01
- Update Kotlin version to 1.9.21
- Moved package for AreaStyle, LineStyle, Point, DefaultPoint, and KoalaPlotTheme
- Line/Area chart scaling applied to paths instead of canvas so PathEffects scale the same as
  drawing on an unscaled Canvas
- Deprecated XYChart and renamed to XYGraph - behavior and breaking changes introduced into
  XYGraph (see below)
- Deprecated LineChart, StairStepChart, and StackedAreaChart and renamed to LinePlot, StairStepPlot,
  and AreaPlot
- Separated variants of VerticalBarChart, depending on grouping or stacking, into
  GroupedVerticalBarPlot, VerticalBarPlot, and StackedVerticalBarPlot
- Area plots no longer require LineStyle to be non-null
- Separate AreaPlot from LinePlot to simplify null/not-null requirements on parameters to LinePlot
- X and Y-axis titles in XYGraph fill entire width/height of plot so user can choose to align
  content along the axis rather than centered-only. Consequently, default behavior is for titles to
  be "start" positioned instead of centered.

### Added

- wasm target
- Polar/Radar/Spider plots
- Annotations for XY Charts
- More helper functions for auto scaling axis ranges
- VerticalBarPlot overload for single series taking list of x-axis values and y-axis Floats.
- Vertical bar plot builder DSLs

### Fixed

- LinearAxisModel adding 2 extra minor ticks overlapping the first and last major ticks
- XYGraph width calculation to consume more of the available space

## [0.4.0]

### Changed

- Update Compose version to 1.5.1
- Update Kotlin version to 1.9.10
- Update Kotlin Coroutines to version 1.7.3
- Update Detekt to version 1.23.1
- Update Android Gradle plugin to 8.1.1
- Upgrade Gradle to 8.3

### Added

- forceCenteredPie parameter to PieChart that always places the pie in the center of the component,
  adjusting its size as needed to accommodate the labels.
- Support for ios
- Step chart
- Support for rotating x-axis and y-axis labels on XYCharts
- panZoomEnabled XYChart option that can be used to disable pan/zoom functionality
- Animation for line charts
- Area option for line charts
- Stacked area chart

### Fixed

- Vertical bar chart crash when only 1 data element in the series
- generateHueColorPalette generating 1 extra color and causing exception when number of colors is 0
- XYChart crashes if graph size is computed to be < 0
- BulletGraph reanimating unnecessarily

## [0.3.0]

### Added

- Pie slice gap setting

### Changed

- Update Compose version to 1.3.1
- Update Kotlin version to 1.8.10
- Update Android plugin version to 7.4.2
- Update Android compileSdk and targetSdk versions to 33
- Migrate to Material 3
- CategoryAxisModel.computeOffset will throw an IllegalArgumentException instead of returning NaN if
  an invalid category value is provided.

### Fixed

- Avoid compose Exception and subsequent application crash when using a border on a pie slice
- Crash when pie chart values are all zeros
- Crash when ColumnLegend was not provided symbol, label, and value Composables for every entry.

## [0.2.1]

### Fixed

- Add anti-alias option to default pie slice, which when false avoids visual artifacts appearing
  between adjacent slices.

## [0.2.0]

### Added

- maxPieDiameter parameter to the PieChart Composable

### Changed

- HoverableElementArea sets its size based on contained content rather than filling its parent
- Improve Bullet axis auto range implementation
- PieChart to use a StraightLineConnector as the default labelConnector instead of none
- StraightLineConnector and BezierLabelConnector to use a default color of the Material theme's
  onBackground instead of black

### Fixed

- Ensure List<Float>.autoScaleRange() works if receiver's min & max values are equal or zero.
- LinearAxisModel tick value calculation due to precision causing tick values to be duplicated and
  skipped

## [0.1.2]

- Fix BulletGraph auto axis range calculation so min and max of range cannot be equal
- Fix rendering of feature bar when axis range does not start at 0

## [0.1.1]

- Fixed bug in BulletGraph where a height of 0 would cause an exception due to trying to set a
  negative height constraint
- Fix pie chart size calculation that caused clipping of pie or labels in some circumstances
- Fix pie slice not showing when slice is a full circle
- Fix pie chart infinite measuring loop

## [0.1.0] - 2022-08-23

### Added

- pie chart
- line chart
- vertical bar chart
- bullet graph
