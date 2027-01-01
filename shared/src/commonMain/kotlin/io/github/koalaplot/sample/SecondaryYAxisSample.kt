package io.github.koalaplot.sample

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import io.github.koalaplot.core.ChartLayout
import io.github.koalaplot.core.Symbol
import io.github.koalaplot.core.bar.VerticalBarPlot
import io.github.koalaplot.core.bar.verticalSolidBar
import io.github.koalaplot.core.gestures.GestureConfig
import io.github.koalaplot.core.legend.FlowLegend
import io.github.koalaplot.core.legend.LegendLocation
import io.github.koalaplot.core.line.LinePlot
import io.github.koalaplot.core.style.LineStyle
import io.github.koalaplot.core.util.ExperimentalKoalaPlotApi
import io.github.koalaplot.core.util.VerticalRotation
import io.github.koalaplot.core.util.rotateVertically
import io.github.koalaplot.core.util.toString
import io.github.koalaplot.core.xygraph.AxisContent
import io.github.koalaplot.core.xygraph.DefaultPoint
import io.github.koalaplot.core.xygraph.TickPosition
import io.github.koalaplot.core.xygraph.WithSecondaryYAxis
import io.github.koalaplot.core.xygraph.XYGraph
import io.github.koalaplot.core.xygraph.XYGraphScope
import io.github.koalaplot.core.xygraph.YAxisSide
import io.github.koalaplot.core.xygraph.ZoomPanTransform
import io.github.koalaplot.core.xygraph.rememberAxisContent
import io.github.koalaplot.core.xygraph.rememberAxisStyle
import io.github.koalaplot.core.xygraph.rememberFloatLinearAxisModel
import io.github.koalaplot.core.xygraph.rememberSecondaryYAxis
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private val SalesColor = Color(0xFF4E79A7)
private val RevenueColor = Color(0xFFF28E2B)
private val TemperatureColor = Color(0xFFF28E2B)
private val HumidityColor = Color(0xFF4E79A7)
private val PressureColor = Color(0xFF59A14F)
private val WindColor = Color(0xFFE15759)

private const val SalesBarWidth = 0.6f

val secondaryYAxisSampleView = object : SimpleSampleView {
    override val name: String = "Secondary Y-Axis"

    override fun toString(): String = name

    @Composable
    override fun Content() {
        SalesAndRevenuePlot("Sales and Revenue per Day")
    }
}

val multipleYAxesSampleView = object : SimpleSampleView {
    override val name: String = "Multiple Y-Axes"

    override fun toString(): String = name

    @Composable
    override fun Content() {
        WeatherPlot("Weather over a Day")
    }
}

private val days = (1..7).map { it.toFloat() }
private val sales = listOf(12f, 18f, 9f, 22f, 30f, 26f, 15f)
private val revenue = listOf(480f, 750f, 390f, 910f, 1320f, 1080f, 640f)

/**
 * Bars drawn against the primary y-axis on the left, and a line drawn against a secondary y-axis on the right, sharing
 * the same x-axis.
 */
@OptIn(ExperimentalKoalaPlotApi::class)
@Composable
private fun SalesAndRevenuePlot(
    title: String,
    modifier: Modifier = Modifier,
) {
    ChartLayout(
        modifier = modifier.then(paddingMod),
        title = { ChartTitle(title) },
        legend = { Legend(listOf("Sales" to SalesColor, "Revenue" to RevenueColor)) },
        legendLocation = LegendLocation.BOTTOM,
    ) {
        val revenueAxis = rememberSecondaryYAxis(
            model = rememberFloatLinearAxisModel(0f..1500f, minorTickCount = 0),
            content = yAxisContent("Revenue ($)", RevenueColor, YAxisSide.Right),
        )

        XYGraph(
            xAxisModel = rememberFloatLinearAxisModel(0.5f..7.5f, minimumMajorTickIncrement = 1f, minorTickCount = 0),
            yAxisModel = rememberFloatLinearAxisModel(0f..35f, minorTickCount = 0),
            xAxisContent = rememberAxisContent(
                labels = { AxisLabel("Day ${it.toInt()}", Modifier.padding(top = 2.dp)) },
                title = { CenteredXAxisTitle("Day of the Week") },
                style = rememberAxisStyle(tickPosition = TickPosition.Outside),
            ),
            yAxisContent = yAxisContent("Sales", SalesColor, YAxisSide.Left),
            secondaryYAxes = listOf(revenueAxis),
        ) {
            // Drawn against the primary y-axis
            VerticalBarPlot(days, sales, bar = verticalSolidBar(SalesColor), barWidth = SalesBarWidth)

            // Drawn against the secondary y-axis
            WithSecondaryYAxis(revenueAxis) {
                LinePlot(
                    days.zip(revenue) { x, y -> DefaultPoint(x, y) },
                    lineStyle = LineStyle(SolidColor(RevenueColor), strokeWidth = 3.dp),
                    symbol = { Symbol(shape = CircleShape, fillBrush = SolidColor(RevenueColor)) },
                )
            }
        }
    }
}

private val hours = (0..24).map { it.toFloat() }
private val temperature = hours.map { 12f + 8f * sin((it - 8f) / 24f * 2f * PI.toFloat()) }
private val humidity = hours.map { 70f - 20f * sin((it - 8f) / 24f * 2f * PI.toFloat()) }
private val pressure = hours.map { 1012f + it * 0.4f }
private val wind = hours.map { 5f + 10f * abs(sin(it / 6f)) }

/**
 * Four y-axes: the primary y-axis and a secondary one on the left, and two secondary y-axes on the right. Panning and
 * zooming the y-axis moves all of them together, except the pressure axis, which is locked.
 */
@OptIn(ExperimentalKoalaPlotApi::class)
@Composable
private fun WeatherPlot(
    title: String,
    modifier: Modifier = Modifier,
) {
    ChartLayout(
        modifier = modifier.then(paddingMod),
        title = { ChartTitle(title) },
        legend = {
            Legend(
                listOf(
                    "Temperature" to TemperatureColor,
                    "Humidity" to HumidityColor,
                    "Pressure (locked when zooming and panning)" to PressureColor,
                    "Wind" to WindColor,
                ),
            )
        },
        legendLocation = LegendLocation.BOTTOM,
    ) {
        val humidityAxis = rememberSecondaryYAxis(
            model = rememberFloatLinearAxisModel(0f..100f, minViewExtent = 10f),
            content = yAxisContent("Humidity (%)", HumidityColor, YAxisSide.Right),
        )
        val pressureAxis = rememberSecondaryYAxis(
            model = rememberFloatLinearAxisModel(1000f..1030f),
            content = yAxisContent("Pressure (hPa)", PressureColor, YAxisSide.Right),
            zoomPanTransform = ZoomPanTransform.Locked,
        )
        val windAxis = rememberSecondaryYAxis(
            model = rememberFloatLinearAxisModel(0f..20f, minViewExtent = 2f),
            content = yAxisContent("Wind (km/h)", WindColor, YAxisSide.Left),
            side = YAxisSide.Left,
        )

        XYGraph(
            xAxisModel = rememberFloatLinearAxisModel(0f..24f, minViewExtent = 2f),
            yAxisModel = rememberFloatLinearAxisModel(0f..25f, minViewExtent = 2.5f),
            xAxisContent = rememberAxisContent(
                labels = { AxisLabel("${it.toInt()}h", Modifier.padding(top = 2.dp)) },
                title = { CenteredXAxisTitle("Hour") },
                style = rememberAxisStyle(tickPosition = TickPosition.Outside),
            ),
            yAxisContent = yAxisContent("Temperature (°C)", TemperatureColor, YAxisSide.Left),
            secondaryYAxes = listOf(humidityAxis, pressureAxis, windAxis),
            gestureConfig = GestureConfig(panXEnabled = true, panYEnabled = true, zoomXEnabled = true, zoomYEnabled = true),
        ) {
            WeatherLine(hours, temperature, TemperatureColor)
            WithSecondaryYAxis(humidityAxis) { WeatherLine(hours, humidity, HumidityColor) }
            WithSecondaryYAxis(pressureAxis) { WeatherLine(hours, pressure, PressureColor) }
            WithSecondaryYAxis(windAxis) { WeatherLine(hours, wind, WindColor) }
        }
    }
}

@Composable
private fun XYGraphScope<Float, Float>.WeatherLine(
    x: List<Float>,
    y: List<Float>,
    color: Color,
) {
    LinePlot(x.zip(y) { a, b -> DefaultPoint(a, b) }, lineStyle = LineStyle(SolidColor(color), strokeWidth = 2.dp))
}

/**
 * The labels, title, and style of a y-axis in the color of its plot. The title reads toward the plot area.
 */
@OptIn(ExperimentalKoalaPlotApi::class)
@Composable
private fun yAxisContent(
    title: String,
    color: Color,
    side: YAxisSide,
): AxisContent<Float> = rememberAxisContent(
    labels = {
        Text(
            it.toString(0),
            color = color,
            modifier = if (side == YAxisSide.Left) {
                Modifier.absolutePadding(right = 2.dp)
            } else {
                Modifier.absolutePadding(left = 2.dp)
            },
        )
    },
    title = {
        Box(modifier = Modifier.fillMaxHeight(), contentAlignment = Alignment.Center) {
            Text(
                title,
                color = color,
                modifier = if (side == YAxisSide.Left) {
                    Modifier.rotateVertically(VerticalRotation.COUNTER_CLOCKWISE).padding(bottom = padding)
                } else {
                    Modifier.rotateVertically(VerticalRotation.CLOCKWISE).padding(bottom = padding)
                },
            )
        }
    },
    style = rememberAxisStyle(color = color, tickPosition = TickPosition.Outside),
)

@Composable
private fun CenteredXAxisTitle(title: String) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        AxisTitle(title)
    }
}

@OptIn(ExperimentalKoalaPlotApi::class)
@Composable
private fun Legend(entries: List<Pair<String, Color>>) {
    FlowLegend(
        itemCount = entries.size,
        symbol = { Symbol(shape = CircleShape, fillBrush = SolidColor(entries[it].second)) },
        label = { Text(entries[it].first) },
        modifier = paddingMod,
    )
}
