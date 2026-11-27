package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.FrontHand
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CatalogDevice
import com.example.ui.theme.pimovilColors
import java.util.Locale
import kotlin.math.roundToInt

enum class ScaleReference(
    val title: String,
    val icon: ImageVector,
    val height_mm: Double,
    val width_mm: Double,
    val thickness_mm: Double
) {
    CREDIT_CARD("Tarjeta Bancaria", Icons.Default.CreditCard, 85.6, 53.98, 0.76),
    AVERAGE_HAND("Mano Estándar", Icons.Default.FrontHand, 185.0, 85.0, 22.0),
    COMPACT_PHONE("iPhone Estándar", Icons.Default.PhoneAndroid, 147.6, 71.6, 7.8)
}

enum class VisualizerView(val label: String) {
    FRONTAL("Frente (Alto x Ancho)"),
    PERFIL("Perfil (Grosor x Bump)")
}

@Composable
fun DimensionVisualizer(
    device: CatalogDevice,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.pimovilColors
    val haptic = LocalHapticFeedback.current

    var selectedReference by remember { mutableStateOf(ScaleReference.CREDIT_CARD) }
    var selectedView by remember { mutableStateOf(VisualizerView.FRONTAL) }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header del Visualizador
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Straighten,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Visualizador de Tamaño a Escala",
                        color = colors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = colors.surfaceElevated,
                    border = BorderStroke(1.dp, colors.borderSubtle)
                ) {
                    Text(
                        text = "1:1 ESCALA RELATIVA",
                        color = colors.textMuted,
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Selector de perspectiva: Frontal vs Perfil
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VisualizerView.entries.forEach { view ->
                    val isSel = selectedView == view
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectedView = view
                        },
                        shape = CircleShape,
                        color = if (isSel) colors.interactive else colors.surfaceElevated,
                        border = BorderStroke(1.dp, if (isSel) colors.textPrimary else colors.borderSubtle),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = view.label,
                            color = if (isSel) colors.textPrimary else colors.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Selector de objeto de referencia
            Text(
                text = "Comparar silueta con:",
                color = colors.textMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ScaleReference.entries.forEach { ref ->
                    val isSelected = selectedReference == ref
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectedReference = ref
                        },
                        label = { Text(ref.title, fontSize = 11.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = ref.icon,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                                tint = if (isSelected) colors.textPrimary else colors.textMuted
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (colors.isDark) colors.surfaceElevated else colors.interactive,
                            selectedLabelColor = colors.textPrimary,
                            containerColor = colors.surfaceElevated,
                            labelColor = colors.textSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = if (isSelected) colors.textPrimary else colors.borderSubtle,
                            enabled = true,
                            selected = isSelected
                        ),
                        shape = CircleShape
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Canvas Blueprint de Comparación Visual
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp),
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceElevated,
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                AnimatedContent(
                    targetState = Pair(selectedView, selectedReference),
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(200)) },
                    label = "scale_canvas_transition"
                ) { (view, reference) ->
                    ScaleCanvasRenderer(
                        device = device,
                        reference = reference,
                        view = view,
                        primaryColor = colors.textPrimary,
                        accentGreen = colors.statusGreen,
                        gridColor = colors.borderSubtle,
                        mutedColor = colors.textMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Ficha de Comparación de Medidas y Resumen Ergonómico
            ComparisonDimensionsSummary(device = device, reference = selectedReference, view = selectedView)
        }
    }
}

@Composable
fun ScaleCanvasRenderer(
    device: CatalogDevice,
    reference: ScaleReference,
    view: VisualizerView,
    primaryColor: Color,
    accentGreen: Color,
    gridColor: Color,
    mutedColor: Color
) {
    Canvas(modifier = Modifier.fillMaxWidth().height(230.dp).padding(16.dp)) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        // Draw Nothing OS minimalist blueprint dotted grid
        val gridStep = 24.dp.toPx()
        val dotRadius = 1.2.dp.toPx()
        var x = 0f
        while (x < canvasWidth) {
            var y = 0f
            while (y < canvasHeight) {
                drawCircle(color = gridColor, radius = dotRadius, center = Offset(x, y))
                y += gridStep
            }
            x += gridStep
        }

        if (view == VisualizerView.FRONTAL) {
            // Frontal view: Compare Height & Width
            val maxH = maxOf(device.height_mm, reference.height_mm)
            val availableHeight = canvasHeight * 0.82f
            val pxPerMm = (availableHeight / maxH).toFloat()

            val devW = (device.width_mm * pxPerMm).toFloat()
            val deviceH = (device.height_mm * pxPerMm).toFloat()

            val refW = (reference.width_mm * pxPerMm).toFloat()
            val refH = (reference.height_mm * pxPerMm).toFloat()

            // Positions: Reference on left, Device on right
            val spacing = 36.dp.toPx()
            val totalWidth = devW + refW + spacing
            val startX = (canvasWidth - totalWidth) / 2f
            val groundY = canvasHeight * 0.90f

            // 1. Draw Reference Object
            val refLeft = startX
            val refTop = groundY - refH
            val refCorner = if (reference == ScaleReference.CREDIT_CARD) 8.dp.toPx() else if (reference == ScaleReference.AVERAGE_HAND) 24.dp.toPx() else 14.dp.toPx()

            drawRoundRect(
                color = mutedColor.copy(alpha = 0.15f),
                topLeft = Offset(refLeft, refTop),
                size = Size(refW, refH),
                cornerRadius = CornerRadius(refCorner, refCorner)
            )
            drawRoundRect(
                color = mutedColor,
                topLeft = Offset(refLeft, refTop),
                size = Size(refW, refH),
                cornerRadius = CornerRadius(refCorner, refCorner),
                style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
            )

            // 2. Draw Target Smartphone
            val devLeft = refLeft + refW + spacing
            val devTop = groundY - deviceH
            val devCorner = 16.dp.toPx()

            // Device Shadow/Body
            drawRoundRect(
                color = primaryColor.copy(alpha = 0.08f),
                topLeft = Offset(devLeft, devTop),
                size = Size(devW, deviceH),
                cornerRadius = CornerRadius(devCorner, devCorner)
            )
            drawRoundRect(
                color = primaryColor,
                topLeft = Offset(devLeft, devTop),
                size = Size(devW, deviceH),
                cornerRadius = CornerRadius(devCorner, devCorner),
                style = Stroke(width = 2.dp.toPx())
            )

            // Inner screen line
            val screenInset = 4.dp.toPx()
            drawRoundRect(
                color = primaryColor.copy(alpha = 0.25f),
                topLeft = Offset(devLeft + screenInset, devTop + screenInset),
                size = Size(devW - screenInset * 2, deviceH - screenInset * 2),
                cornerRadius = CornerRadius(devCorner - 2, devCorner - 2),
                style = Stroke(width = 1.dp.toPx())
            )

            // Dynamic Island / camera pill indicator
            drawRoundRect(
                color = primaryColor,
                topLeft = Offset(devLeft + (devW / 2) - 8.dp.toPx(), devTop + 6.dp.toPx()),
                size = Size(16.dp.toPx(), 4.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )

            // Ground baseline
            drawLine(
                color = gridColor,
                start = Offset(startX - 16.dp.toPx(), groundY),
                end = Offset(devLeft + devW + 16.dp.toPx(), groundY),
                strokeWidth = 1.5.dp.toPx()
            )
        } else {
            // Profile view: Compare thickness and camera bump
            val maxThickness = maxOf(device.camera_bump_mm, 24.0)
            val availableHeight = canvasHeight * 0.70f
            val pxPerMm = (availableHeight / maxThickness).toFloat()

            val deviceBodyW = (device.thickness_mm * pxPerMm * 4f).toFloat().coerceIn(30f, 90f)
            val deviceH = canvasHeight * 0.75f
            val bumpW = ((device.camera_bump_mm - device.thickness_mm) * pxPerMm * 4f).toFloat().coerceIn(8f, 25f)

            val refBodyW = (reference.thickness_mm * pxPerMm * 4f).toFloat().coerceIn(4f, 85f)
            val refH = (deviceH * (reference.height_mm / device.height_mm)).toFloat().coerceIn(50f, canvasHeight * 0.8f)

            val spacing = 50.dp.toPx()
            val totalW = refBodyW + deviceBodyW + bumpW + spacing
            val startX = (canvasWidth - totalW) / 2f
            val groundY = canvasHeight * 0.88f

            // 1. Reference Profile
            val refLeft = startX
            val refTop = groundY - refH
            drawRoundRect(
                color = mutedColor.copy(alpha = 0.2f),
                topLeft = Offset(refLeft, refTop),
                size = Size(refBodyW, refH),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
            drawRoundRect(
                color = mutedColor,
                topLeft = Offset(refLeft, refTop),
                size = Size(refBodyW, refH),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                style = Stroke(width = 1.5.dp.toPx())
            )

            // 2. Smartphone Profile + Bump
            val devLeft = refLeft + refBodyW + spacing
            val devTop = groundY - deviceH
            // Phone body
            drawRoundRect(
                color = primaryColor.copy(alpha = 0.10f),
                topLeft = Offset(devLeft, devTop),
                size = Size(deviceBodyW, deviceH),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            drawRoundRect(
                color = primaryColor,
                topLeft = Offset(devLeft, devTop),
                size = Size(deviceBodyW, deviceH),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )

            // Camera Bump on the back top
            val bumpH = deviceH * 0.28f
            drawRoundRect(
                color = accentGreen.copy(alpha = 0.25f),
                topLeft = Offset(devLeft + deviceBodyW, devTop + 10.dp.toPx()),
                size = Size(bumpW, bumpH),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            drawRoundRect(
                color = accentGreen,
                topLeft = Offset(devLeft + deviceBodyW, devTop + 10.dp.toPx()),
                size = Size(bumpW, bumpH),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Baseline
            drawLine(
                color = gridColor,
                start = Offset(startX - 16.dp.toPx(), groundY),
                end = Offset(devLeft + deviceBodyW + bumpW + 16.dp.toPx(), groundY),
                strokeWidth = 1.5.dp.toPx()
            )
        }
    }
}

@Composable
fun ComparisonDimensionsSummary(
    device: CatalogDevice,
    reference: ScaleReference,
    view: VisualizerView
) {
    val colors = MaterialTheme.pimovilColors

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${device.brand.uppercase()} ${device.name}",
                        color = colors.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = if (view == VisualizerView.FRONTAL)
                            "${device.height_mm} mm (alto) × ${device.width_mm} mm (ancho)"
                        else
                            "${device.thickness_mm} mm (chasis) | ${device.camera_bump_mm} mm (con módulo de cámara)",
                        color = colors.statusGreen,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = reference.title.uppercase(),
                        color = colors.textMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (view == VisualizerView.FRONTAL)
                            "${reference.height_mm} mm × ${reference.width_mm} mm"
                        else
                            "${reference.thickness_mm} mm grosor",
                        color = colors.textSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Comparative narrative note
            val noteText = when (view) {
                VisualizerView.FRONTAL -> when (reference) {
                    ScaleReference.CREDIT_CARD ->
                        "El smartphone mide ${(device.height_mm - reference.height_mm).let { "+%.1f mm".format(Locale.ROOT, it) }} más de alto que una tarjeta de crédito (~${((device.height_mm / reference.height_mm) * 100).toInt()}% de su longitud) y ${(device.width_mm - reference.width_mm).let { "+%.1f mm".format(Locale.ROOT, it) }} más de ancho."
                    ScaleReference.AVERAGE_HAND ->
                        "En una mano promedio (18.5 cm palma-dedo), este móvil ocupa el ${((device.height_mm / reference.height_mm) * 100).toInt()}% del largo total. Su alcance ergonómico a una mano es del ${device.thumb_reach_percentage}%."
                    ScaleReference.COMPACT_PHONE -> {
                        val diffH = device.height_mm - reference.height_mm
                        val diffW = device.width_mm - reference.width_mm
                        "Frente a un móvil compacto estándar: ${if (diffH >= 0) "+%.1f mm".format(Locale.ROOT, diffH) else "%.1f mm".format(Locale.ROOT, diffH)} en altura y ${if (diffW >= 0) "+%.1f mm".format(Locale.ROOT, diffW) else "%.1f mm".format(Locale.ROOT, diffW)} en anchura."
                    }
                }
                VisualizerView.PERFIL -> when (reference) {
                    ScaleReference.CREDIT_CARD ->
                        "El chasis del smartphone equivale a ${(device.thickness_mm / reference.thickness_mm).let { "%.1f".format(Locale.ROOT, it) }} tarjetas de crédito apiladas. El saliente de la cámara añade ${(device.camera_bump_mm - device.thickness_mm).let { "%.1f mm".format(Locale.ROOT, it) }} de resalte."
                    ScaleReference.AVERAGE_HAND ->
                        "Grosor de agarre en mano: ${device.thickness_mm} mm. Diseñado para un encaje ergonómico con ajuste en bolsillo '${device.pocket_fit}'."
                    ScaleReference.COMPACT_PHONE -> {
                        val diffT = device.thickness_mm - reference.thickness_mm
                        "El chasis es ${if (diffT >= 0) "+%.1f mm".format(Locale.ROOT, diffT) else "%.1f mm".format(Locale.ROOT, diffT)} respecto al teléfono compacto de referencia."
                    }
                }
            }

            Text(
                text = noteText,
                color = colors.textSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}
