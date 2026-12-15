package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.io.File
import kotlin.math.roundToInt

data class ChartPoint(
    val label: String,
    val value: Float
)

@Composable
fun IronCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        content()
    }
}

@Composable
fun SectionTitle(
    title: String,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun CalorieRing(
    consumed: Int,
    target: Int,
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val safeTarget = target.coerceAtLeast(1)
    val rawProgress = (consumed.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1.2f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceAtMost(1f),
        animationSpec = tween(durationMillis = 550),
        label = "calorie_ring"
    )
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokeWidth = 11.dp.toPx()
            val inset = strokeWidth / 2f
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(this.size.width - strokeWidth, this.size.height - strokeWidth),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = accentColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(this.size.width - strokeWidth, this.size.height - strokeWidth),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$consumed",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "/ $target kcal",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MacroProgressBar(
    label: String,
    consumed: Double,
    target: Int,
    unit: String = "g",
    color: Color,
    modifier: Modifier = Modifier
) {
    val safeTarget = target.coerceAtLeast(1)
    val progress by animateFloatAsState(
        targetValue = (consumed.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "macro_bar_$label"
    )
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${consumed.roundToInt()} / $target $unit",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        ) {
            drawRoundRect(
                color = trackColor,
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                size = Size(this.size.width, this.size.height)
            )
            val fillW = (this.size.width * progress).coerceAtLeast(if (consumed > 0) 6.dp.toPx() else 0f)
            if (fillW > 0f) {
                drawRoundRect(
                    color = color,
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                    size = Size(fillW, this.size.height)
                )
            }
        }
    }
}

@Composable
fun IronLineChart(
    points: List<ChartPoint>,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    unitLabel: String = "",
    emptyMessage: String = "Log entries to see trend data.",
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val minVal = points.minOf { it.value }
    val maxVal = points.maxOf { it.value }
    val range = (maxVal - minVal).takeIf { it > 0.01f } ?: 1f
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val labelTextColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Min ${((minVal * 10).roundToInt() / 10.0)} $unitLabel",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = labelTextColor
            )
            Text(
                text = "Max ${((maxVal * 10).roundToInt() / 10.0)} $unitLabel",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = lineColor
            )
        }
        Spacer(Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
                .padding(horizontal = 4.dp)
        ) {
            val w = size.width
            val h = size.height
            val padTop = 10.dp.toPx()
            val padBottom = 10.dp.toPx()
            val usableH = (h - padTop - padBottom).coerceAtLeast(20f)

            for (i in 0..3) {
                val y = padTop + usableH * (i / 3f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            if (points.size == 1) {
                val cx = w / 2f
                val cy = padTop + usableH / 2f
                drawCircle(color = lineColor, radius = 5.dp.toPx(), center = Offset(cx, cy))
                return@Canvas
            }

            val coords = points.mapIndexed { idx, pt ->
                val x = (idx.toFloat() / (points.size - 1).toFloat()) * w
                val norm = (pt.value - minVal) / range
                val y = padTop + usableH * (1f - norm)
                Offset(x, y)
            }

            val areaPath = Path().apply {
                moveTo(coords.first().x, h)
                coords.forEach { lineTo(it.x, it.y) }
                lineTo(coords.last().x, h)
                close()
            }
            drawPath(
                path = areaPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.28f), lineColor.copy(alpha = 0.0f))
                )
            )

            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 1 until coords.size) {
                    lineTo(coords[i].x, coords[i].y)
                }
            }
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
            )

            coords.forEach { pt ->
                drawCircle(color = lineColor, radius = 3.5.dp.toPx(), center = pt)
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = points.first().label,
                style = MaterialTheme.typography.labelSmall,
                color = labelTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (points.size > 2) {
                Text(
                    text = points[points.size / 2].label,
                    style = MaterialTheme.typography.labelSmall,
                    color = labelTextColor,
                    maxLines = 1
                )
            }
            Text(
                text = points.last().label,
                style = MaterialTheme.typography.labelSmall,
                color = labelTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun IronBarChart(
    bars: List<ChartPoint>,
    barColor: Color = MaterialTheme.colorScheme.primary,
    unitLabel: String = "",
    emptyMessage: String = "No recorded data for this range.",
    modifier: Modifier = Modifier
) {
    if (bars.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(145.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val maxVal = bars.maxOf { it.value }.takeIf { it > 0f } ?: 1f
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val labelTextColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val avg = bars.map { it.value }.average()
            Text(
                text = "Avg ${avg.roundToInt()} $unitLabel",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = labelTextColor
            )
            Text(
                text = "Peak ${maxVal.roundToInt()} $unitLabel",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = barColor
            )
        }
        Spacer(Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(135.dp)
        ) {
            val w = size.width
            val h = size.height
            drawLine(gridColor, Offset(0f, h - 2f), Offset(w, h - 2f), 1.dp.toPx())
            drawLine(gridColor, Offset(0f, h / 2f), Offset(w, h / 2f), 1.dp.toPx())

            val slotW = w / bars.size.toFloat()
            val barW = (slotW * 0.58f).coerceIn(4.dp.toPx(), 26.dp.toPx())
            bars.forEachIndexed { idx, pt ->
                val ratio = (pt.value / maxVal).coerceIn(0f, 1f)
                val barH = (h * 0.9f * ratio).coerceAtLeast(if (pt.value > 0f) 4.dp.toPx() else 2.dp.toPx())
                val x = idx * slotW + (slotW - barW) / 2f
                val y = h - barH
                drawRoundRect(
                    color = if (pt.value > 0f) barColor else gridColor,
                    topLeft = Offset(x, y),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(bars.first().label, style = MaterialTheme.typography.labelSmall, color = labelTextColor)
            if (bars.size > 2) {
                Text(bars[bars.size / 2].label, style = MaterialTheme.typography.labelSmall, color = labelTextColor)
            }
            Text(bars.last().label, style = MaterialTheme.typography.labelSmall, color = labelTextColor)
        }
    }
}

@Composable
fun FoodImageThumbnail(
    imagePath: String?,
    categoryOrName: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    cornerRadius: Dp = 12.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    val customFile = remember(imagePath) { imagePath?.let(::File)?.takeIf { it.exists() } }
    val fallbackRes = remember(categoryOrName) {
        val lower = categoryOrName.lowercase()
        if (lower.contains("ethiopian") ||
            lower.contains("injera") ||
            lower.contains("shiro") ||
            lower.contains("misir") ||
            lower.contains("kik") ||
            lower.contains("doro") ||
            lower.contains("firfir") ||
            lower.contains("genfo") ||
            lower.contains("dabo") ||
            lower.contains("ful")
        ) {
            R.drawable.img_food_ethiopian
        } else {
            R.drawable.img_food_healthy
        }
    }

    val imageModifier = modifier
        .size(size)
        .clip(shape)
        .background(MaterialTheme.colorScheme.surfaceVariant)
        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), shape)

    if (customFile != null) {
        AsyncImage(
            model = customFile,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = imageModifier
        )
    } else {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = imageModifier
        )
    }
}

@Composable
fun WorkoutImageThumbnail(
    imagePath: String?,
    category: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    cornerRadius: Dp = 12.dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    val customFile = remember(imagePath) { imagePath?.let(::File)?.takeIf { it.exists() } }
    val fallbackRes = remember(category) {
        when (category.lowercase()) {
            "chest", "back", "legs", "shoulders" -> R.drawable.img_workout_banner
            "biceps", "triceps", "forearms" -> R.drawable.img_hero_strength
            else -> R.drawable.img_empty_workout
        }
    }

    val imageModifier = modifier
        .size(size)
        .clip(shape)
        .background(MaterialTheme.colorScheme.surfaceVariant)
        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), shape)

    if (customFile != null) {
        AsyncImage(
            model = customFile,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = imageModifier
        )
    } else {
        Image(
            painter = painterResource(id = fallbackRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = imageModifier
        )
    }
}
