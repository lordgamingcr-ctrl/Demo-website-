package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.BookingItem
import com.example.data.CustomerDataRecord
import com.example.data.DateUtils
import com.example.data.PreviousCustomerRecord
import com.example.ui.theme.AntiqueBrass
import com.example.ui.theme.DeepPine
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.StatusCancelledFg
import com.example.ui.theme.WarmCream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

data class MonthlyMetric(
    val yearMonth: String,
    val shortLabel: String,
    val verifiedRevenue: Long = 0L,
    val pendingRevenue: Long = 0L,
    val totalBookings: Int = 0,
    val confirmedOrCompleted: Int = 0,
    val rejectedOrCancelled: Int = 0,
) {
    val combinedRevenue: Long get() = verifiedRevenue + pendingRevenue
}

private data class MonthAggregate(
    var verifiedRevenue: Long = 0L,
    var pendingRevenue: Long = 0L,
    var totalBookings: Int = 0,
    var confirmedOrCompleted: Int = 0,
    var rejectedOrCancelled: Int = 0,
)

fun buildMonthlyMetrics(
    bookings: List<BookingItem>,
    customerData: List<CustomerDataRecord>,
    previousCustomersData: List<PreviousCustomerRecord>,
    monthCount: Int,
): List<MonthlyMetric> {
    val safeCount = monthCount.coerceIn(3, 12)
    val ymFormat = SimpleDateFormat("yyyy-MM", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    val labelFormat = SimpleDateFormat("MMM", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.MONTH, -(safeCount - 1))
    }

    val orderedKeys = mutableListOf<Pair<String, String>>()
    repeat(safeCount) {
        orderedKeys.add(ymFormat.format(cal.time) to labelFormat.format(cal.time))
        cal.add(Calendar.MONTH, 1)
    }

    val buckets = linkedMapOf<String, MonthAggregate>()
    orderedKeys.forEach { (ym, _) -> buckets[ym] = MonthAggregate() }
    val seenCodes = mutableSetOf<String>()

    fun resolveMonth(checkIn: String): String? {
        if (checkIn.length >= 7) {
            val candidate = checkIn.substring(0, 7)
            if (candidate in buckets) return candidate
        }
        return null
    }

    // 1. Verified & checked-out archive records
    customerData.forEach { cd ->
        val ym = resolveMonth(cd.checkIn) ?: return@forEach
        val agg = buckets[ym] ?: return@forEach
        val dedupeKey = cd.bookingCode.ifBlank { cd.id }
        if (seenCodes.add(dedupeKey)) {
            agg.totalBookings += 1
            agg.confirmedOrCompleted += 1
            agg.verifiedRevenue += cd.totalAmount.coerceAtLeast(0L)
        }
    }

    // 2. Active orders
    bookings.forEach { b ->
        val ym = resolveMonth(b.checkIn) ?: return@forEach
        val agg = buckets[ym] ?: return@forEach
        val dedupeKey = b.bookingCode.ifBlank { b.id }
        if (seenCodes.add(dedupeKey)) {
            agg.totalBookings += 1
            when (b.bookingStatus) {
                "Confirmed", "Completed", "Checked Out" -> agg.confirmedOrCompleted += 1
                "Rejected", "Cancelled" -> agg.rejectedOrCancelled += 1
            }
            if (b.bookingStatus !in listOf("Rejected", "Cancelled")) {
                if (b.paymentStatus == "Verified") {
                    agg.verifiedRevenue += b.totalAmount.coerceAtLeast(0L)
                } else {
                    agg.pendingRevenue += b.totalAmount.coerceAtLeast(0L)
                }
            }
        }
    }

    // 3. Previous 1-year archive entries not already counted above
    previousCustomersData.forEach { prev ->
        val ym = resolveMonth(prev.checkIn) ?: return@forEach
        val agg = buckets[ym] ?: return@forEach
        val dedupeKey = prev.bookingCode.ifBlank { prev.id }
        if (seenCodes.add(dedupeKey)) {
            agg.totalBookings += 1
            if (prev.outcome == "Rejected") {
                agg.rejectedOrCancelled += 1
            } else {
                agg.confirmedOrCompleted += 1
                agg.verifiedRevenue += prev.totalAmount.coerceAtLeast(0L)
            }
        }
    }

    return orderedKeys.map { (ym, label) ->
        val agg = buckets[ym] ?: MonthAggregate()
        MonthlyMetric(
            yearMonth = ym,
            shortLabel = label,
            verifiedRevenue = agg.verifiedRevenue,
            pendingRevenue = agg.pendingRevenue,
            totalBookings = agg.totalBookings,
            confirmedOrCompleted = agg.confirmedOrCompleted,
            rejectedOrCancelled = agg.rejectedOrCancelled,
        )
    }
}

private fun formatCompactInr(amount: Long): String {
    return when {
        amount >= 100_000L -> {
            val lakhs = amount / 100_000.0
            if (lakhs % 1.0 == 0.0) "₹${lakhs.toInt()}L" else String.format(Locale.US, "₹%.1fL", lakhs)
        }
        amount >= 1_000L -> {
            val k = amount / 1_000.0
            if (k % 1.0 == 0.0) "₹${k.toInt()}k" else String.format(Locale.US, "₹%.1fk", k)
        }
        else -> "₹$amount"
    }
}

private fun niceRevenueMax(rawMax: Long): Long {
    if (rawMax <= 0L) return 10_000L
    val step = when {
        rawMax <= 5_000L -> 1_000L
        rawMax <= 25_000L -> 5_000L
        rawMax <= 100_000L -> 20_000L
        else -> 50_000L
    }
    return ceil(rawMax.toDouble() / step).toLong() * step
}

@Composable
fun AdminAnalyticsChartsSection(
    bookings: List<BookingItem>,
    customerData: List<CustomerDataRecord>,
    previousCustomersData: List<PreviousCustomerRecord>,
    modifier: Modifier = Modifier,
) {
    var rangeMonths by remember { mutableIntStateOf(6) }
    val metrics = remember(bookings, customerData, previousCustomersData, rangeMonths) {
        buildMonthlyMetrics(
            bookings = bookings,
            customerData = customerData,
            previousCustomersData = previousCustomersData,
            monthCount = rangeMonths,
        )
    }
    var selectedIndex by remember(rangeMonths) { mutableIntStateOf(metrics.lastIndex.coerceAtLeast(0)) }
    val safeIndex = selectedIndex.coerceIn(0, metrics.lastIndex.coerceAtLeast(0))

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Revenue & Trends",
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepPine,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Tap any month to inspect figures",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(6 to "6M", 12 to "12M").forEach { (months, label) ->
                    FilterChip(
                        selected = rangeMonths == months,
                        onClick = { rangeMonths = months },
                        label = { Text(label, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestGreen,
                            selectedLabelColor = WarmCream,
                        ),
                        modifier = Modifier.testTag("chart_range_$label"),
                    )
                }
            }
        }

        MonthlyRevenueChartCard(
            metrics = metrics,
            selectedIndex = safeIndex,
            onSelectIndex = { selectedIndex = it },
        )

        BookingTrendsChartCard(
            metrics = metrics,
            selectedIndex = safeIndex,
            onSelectIndex = { selectedIndex = it },
        )
    }
}

@Composable
private fun MonthlyRevenueChartCard(
    metrics: List<MonthlyMetric>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(metrics) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        )
    }

    val rawMax = remember(metrics) { metrics.maxOfOrNull { it.combinedRevenue } ?: 0L }
    val chartMax = remember(rawMax) { niceRevenueMax(rawMax) }
    val totalVerified = remember(metrics) { metrics.sumOf { it.verifiedRevenue } }
    val totalPending = remember(metrics) { metrics.sumOf { it.pendingRevenue } }
    val selected = metrics.getOrNull(selectedIndex)
    val hasData = rawMax > 0L

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
            .testTag("monthly_revenue_chart_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(ForestGreen.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.BarChart,
                            contentDescription = "Monthly revenue chart",
                            tint = ForestGreen,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column {
                        Text("Monthly Revenue", style = MaterialTheme.typography.titleMedium, color = DeepPine, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Verified ${DateUtils.formatInr(totalVerified)} · Pending ${DateUtils.formatInr(totalPending)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Interactive selected-month summary banner
            if (selected != null) {
                AnimatedContent(
                    targetState = selected,
                    transitionSpec = { fadeIn(tween(180)).togetherWith(fadeOut(tween(120))) },
                    label = "revenue_selected_banner",
                ) { m ->
                    Surface(
                        color = ForestGreen.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = m.yearMonth,
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepPine,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Verified ${DateUtils.formatInr(m.verifiedRevenue)}  ·  Pending ${DateUtils.formatInr(m.pendingRevenue)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForestGreen,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            // Legend
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                ChartLegendDot(color = ForestGreen, label = "Verified")
                ChartLegendDot(color = AntiqueBrass, label = "Pending")
            }

            val gridColor = MaterialTheme.colorScheme.outlineVariant
            val highlightBg = ForestGreen.copy(alpha = 0.07f)

            Row(modifier = Modifier.fillMaxWidth().height(170.dp)) {
                // Y-axis tick labels
                Column(
                    modifier = Modifier.width(46.dp).fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End,
                ) {
                    Text(formatCompactInr(chartMax), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatCompactInr(chartMax / 2L), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("₹0", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(8.dp))

                // Bar chart Canvas
                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pointerInput(metrics.size) {
                            detectTapGestures { offset ->
                                if (metrics.isNotEmpty() && size.width > 0) {
                                    val slotW = size.width.toFloat() / metrics.size
                                    val tapped = (offset.x / slotW).toInt().coerceIn(0, metrics.lastIndex)
                                    onSelectIndex(tapped)
                                }
                            }
                        },
                ) {
                    val w = size.width
                    val h = size.height
                    val topPad = 6.dp.toPx()
                    val bottomPad = 4.dp.toPx()
                    val usableH = (h - topPad - bottomPad).coerceAtLeast(1f)
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

                    // Horizontal gridlines
                    listOf(0f, 0.5f, 1f).forEach { frac ->
                        val y = topPad + usableH * (1f - frac)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = if (frac == 0f) 1.4.dp.toPx() else 1.dp.toPx(),
                            pathEffect = if (frac == 0f) null else dashEffect,
                        )
                    }

                    if (metrics.isNotEmpty()) {
                        val slotW = w / metrics.size
                        val barW = (slotW * 0.52f).coerceIn(8.dp.toPx(), 28.dp.toPx())
                        val anim = progress.value

                        metrics.forEachIndexed { i, m ->
                            val centerX = slotW * i + slotW / 2f
                            if (i == selectedIndex) {
                                drawRoundRect(
                                    color = highlightBg,
                                    topLeft = Offset(slotW * i + 2.dp.toPx(), topPad),
                                    size = Size((slotW - 4.dp.toPx()).coerceAtLeast(1f), usableH),
                                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                                )
                            }

                            val verifiedFrac = (m.verifiedRevenue.toFloat() / chartMax.toFloat()).coerceIn(0f, 1f) * anim
                            val pendingFrac = (m.pendingRevenue.toFloat() / chartMax.toFloat()).coerceIn(0f, 1f - verifiedFrac) * anim
                            val verifiedH = usableH * verifiedFrac
                            val pendingH = usableH * pendingFrac
                            val baseLine = topPad + usableH

                            if (verifiedH > 0f) {
                                drawRoundRect(
                                    color = ForestGreen,
                                    topLeft = Offset(centerX - barW / 2f, baseLine - verifiedH),
                                    size = Size(barW, verifiedH),
                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                )
                            }
                            if (pendingH > 0f) {
                                val topY = (baseLine - verifiedH - pendingH).coerceAtLeast(topPad)
                                drawRoundRect(
                                    color = AntiqueBrass.copy(alpha = 0.9f),
                                    topLeft = Offset(centerX - barW / 2f, topY),
                                    size = Size(barW, (pendingH - if (verifiedH > 0f) 2.dp.toPx() else 0f).coerceAtLeast(2.dp.toPx())),
                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                )
                            }
                        }
                    }
                }
            }

            // X-axis clickable month labels
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 54.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                metrics.forEachIndexed { i, m ->
                    val isSelected = i == selectedIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onSelectIndex(i) }
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (metrics.size > 8 && i % 2 == 1 && !isSelected) m.shortLabel.take(1) else m.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }
            }

            if (!hasData) {
                Text(
                    text = "No revenue recorded in this window yet — bars animate in automatically as bookings are added and verified.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun BookingTrendsChartCard(
    metrics: List<MonthlyMetric>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(metrics) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing),
        )
    }

    val rawMax = remember(metrics) { metrics.maxOfOrNull { it.totalBookings } ?: 0 }
    val chartMax = remember(rawMax) { max(4, ceil(rawMax / 2.0).toInt() * 2) }
    val totalAll = remember(metrics) { metrics.sumOf { it.totalBookings } }
    val totalConfirmed = remember(metrics) { metrics.sumOf { it.confirmedOrCompleted } }
    val selected = metrics.getOrNull(selectedIndex)
    val hasData = rawMax > 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
            .testTag("booking_trends_chart_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(AntiqueBrass.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.ShowChart,
                        contentDescription = "Booking trends chart",
                        tint = DeepPine,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column {
                    Text("Booking Trends", style = MaterialTheme.typography.titleMedium, color = DeepPine, fontWeight = FontWeight.Bold)
                    Text(
                        text = "$totalAll total · $totalConfirmed approved / checked out",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (selected != null) {
                AnimatedContent(
                    targetState = selected,
                    transitionSpec = { fadeIn(tween(180)).togetherWith(fadeOut(tween(120))) },
                    label = "trend_selected_banner",
                ) { m ->
                    Surface(
                        color = AntiqueBrass.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = m.yearMonth,
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepPine,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Total ${m.totalBookings} · Approved/Out ${m.confirmedOrCompleted} · Rej/Canc ${m.rejectedOrCancelled}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepPine,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                ChartLegendDot(color = ForestGreen, label = "Total")
                ChartLegendDot(color = AntiqueBrass, label = "Approved / Out")
                ChartLegendDot(color = StatusCancelledFg, label = "Rejected / Canc.")
            }

            val gridColor = MaterialTheme.colorScheme.outlineVariant

            Row(modifier = Modifier.fillMaxWidth().height(165.dp)) {
                Column(
                    modifier = Modifier.width(34.dp).fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End,
                ) {
                    Text(chartMax.toString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text((chartMax / 2).toString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("0", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.width(8.dp))

                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pointerInput(metrics.size) {
                            detectTapGestures { offset ->
                                if (metrics.isNotEmpty() && size.width > 0) {
                                    val stepX = if (metrics.size > 1) size.width.toFloat() / (metrics.size - 1) else size.width.toFloat()
                                    val tapped = (offset.x / stepX).roundToInt().coerceIn(0, metrics.lastIndex)
                                    onSelectIndex(tapped)
                                }
                            }
                        },
                ) {
                    val w = size.width
                    val h = size.height
                    val topPad = 10.dp.toPx()
                    val bottomPad = 8.dp.toPx()
                    val sidePad = 8.dp.toPx()
                    val usableW = (w - sidePad * 2f).coerceAtLeast(1f)
                    val usableH = (h - topPad - bottomPad).coerceAtLeast(1f)
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)

                    listOf(0f, 0.5f, 1f).forEach { frac ->
                        val y = topPad + usableH * (1f - frac)
                        drawLine(
                            color = gridColor,
                            start = Offset(sidePad, y),
                            end = Offset(sidePad + usableW, y),
                            strokeWidth = if (frac == 0f) 1.4.dp.toPx() else 1.dp.toPx(),
                            pathEffect = if (frac == 0f) null else dashEffect,
                        )
                    }

                    if (metrics.size >= 2) {
                        val anim = progress.value
                        val stepX = usableW / (metrics.size - 1)

                        fun pointFor(index: Int, value: Int): Offset {
                            val x = sidePad + stepX * index
                            val frac = (value.toFloat() / chartMax.toFloat()).coerceIn(0f, 1f) * anim
                            val y = topPad + usableH * (1f - frac)
                            return Offset(x, y)
                        }

                        val totalPts = metrics.mapIndexed { i, m -> pointFor(i, m.totalBookings) }
                        val confirmedPts = metrics.mapIndexed { i, m -> pointFor(i, m.confirmedOrCompleted) }
                        val rejectedPts = metrics.mapIndexed { i, m -> pointFor(i, m.rejectedOrCancelled) }

                        fun smoothPath(pts: List<Offset>): Path {
                            val p = Path()
                            p.moveTo(pts.first().x, pts.first().y)
                            for (i in 0 until pts.lastIndex) {
                                val curr = pts[i]
                                val next = pts[i + 1]
                                val ctrlX = (curr.x + next.x) / 2f
                                p.cubicTo(ctrlX, curr.y, ctrlX, next.y, next.x, next.y)
                            }
                            return p
                        }

                        // Selected column vertical guide line
                        val guideX = totalPts[selectedIndex.coerceIn(0, totalPts.lastIndex)].x
                        drawLine(
                            color = ForestGreen.copy(alpha = 0.25f),
                            start = Offset(guideX, topPad),
                            end = Offset(guideX, topPad + usableH),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = dashEffect,
                        )

                        // Gradient area fill under Total Bookings
                        val totalLine = smoothPath(totalPts)
                        val areaPath = Path().apply {
                            addPath(totalLine)
                            lineTo(totalPts.last().x, topPad + usableH)
                            lineTo(totalPts.first().x, topPad + usableH)
                            close()
                        }
                        drawPath(
                            path = areaPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(ForestGreen.copy(alpha = 0.26f), ForestGreen.copy(alpha = 0.02f)),
                                startY = topPad,
                                endY = topPad + usableH,
                            ),
                        )

                        // Draw curves
                        drawPath(
                            path = totalLine,
                            color = ForestGreen,
                            style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                        drawPath(
                            path = smoothPath(confirmedPts),
                            color = AntiqueBrass,
                            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                        if (metrics.any { it.rejectedOrCancelled > 0 }) {
                            drawPath(
                                path = smoothPath(rejectedPts),
                                color = StatusCancelledFg.copy(alpha = 0.8f),
                                style = Stroke(
                                    width = 1.8.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                                ),
                            )
                        }

                        // Data point markers
                        totalPts.forEachIndexed { i, pt ->
                            val isSelected = i == selectedIndex
                            if (isSelected) {
                                drawCircle(
                                    color = ForestGreen.copy(alpha = 0.22f),
                                    radius = 9.dp.toPx(),
                                    center = pt,
                                )
                            }
                            drawCircle(
                                color = Color.White,
                                radius = if (isSelected) 5.dp.toPx() else 3.5.dp.toPx(),
                                center = pt,
                            )
                            drawCircle(
                                color = ForestGreen,
                                radius = if (isSelected) 3.5.dp.toPx() else 2.2.dp.toPx(),
                                center = pt,
                            )
                        }
                    }
                }
            }

            // X-axis clickable labels
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 42.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                metrics.forEachIndexed { i, m ->
                    val isSelected = i == selectedIndex
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onSelectIndex(i) }
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (metrics.size > 8 && i % 2 == 1 && !isSelected) m.shortLabel.take(1) else m.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) DeepPine else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }
            }

            if (!hasData) {
                Text(
                    text = "No booking activity in this window yet — trends will plot live as guests submit reservations.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ChartLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
