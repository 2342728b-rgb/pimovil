package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CatalogDevice
import com.example.data.model.PimovilAnalysis
import com.example.data.repository.CatalogRepository
import com.example.ui.theme.pimovilColors
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceComparatorScreen(
    initialDeviceAId: Int? = null,
    initialDeviceBId: Int? = null,
    onOpenDeviceDetail: (CatalogDevice) -> Unit
) {
    val context = LocalContext.current
    val colors = MaterialTheme.pimovilColors
    val haptic = LocalHapticFeedback.current

    val repository = remember { CatalogRepository(context) }
    val allDevices = remember { repository.getDevices() }

    // State for selected devices (defaulting to iPhone 16 Pro Max and S24 Ultra or provided IDs)
    var deviceA by remember(allDevices, initialDeviceAId) {
        mutableStateOf(
            allDevices.firstOrNull { it.id == initialDeviceAId }
                ?: allDevices.firstOrNull { it.name.contains("16 Pro Max", true) }
                ?: allDevices.firstOrNull()
                ?: createFallbackDevice("Apple iPhone 16 Pro Max", 1)
        )
    }

    var deviceB by remember(allDevices, initialDeviceBId) {
        mutableStateOf(
            allDevices.firstOrNull { it.id == initialDeviceBId }
                ?: allDevices.firstOrNull { it.name.contains("S24 Ultra", true) || it.name.contains("S25 Ultra", true) }
                ?: allDevices.getOrNull(1)
                ?: createFallbackDevice("Samsung Galaxy S24 Ultra", 2)
        )
    }

    // Modal Sheet State for choosing Device A or Device B
    var pickingTarget by remember { mutableStateOf<String?>(null) } // "A" or "B" or null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 20.dp)
            .testTag("comparator_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Encabezado
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(colors.statusGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "COMPARADOR CARA A CARA",
                            color = colors.textMuted,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Comparativa Técnica",
                        color = colors.textPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Contraste milimétrico, ergonomía, sensores y longevidad",
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                }

                TooltipInfoButton(
                    title = "Comparador de Smartphones πmovil",
                    explanation = "¿Para qué sirve? Permite enfrentar dos smartphones cara a cara y contrastar en tiempo real todas sus especificaciones: dimensiones físicas milimétricas (alto, ancho, grosor, peso), ergonomía y alcance de pulgar (Thumb Reach %), pantalla, procesador, cámaras, batería, longevidad estimada a 5 años y cupones de descuento directos."
                )
            }
        }

        // Selectores de Dispositivos A y B + Botón Intercambiar
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "SELECCIÓN DE TELÉFONOS:",
                        color = colors.textMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Slot Dispositivo A
                        DeviceSlotButton(
                            label = "DISPOSITIVO A",
                            device = deviceA,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                pickingTarget = "A"
                            }
                        )

                        // Botón de Intercambio (Swap)
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val temp = deviceA
                                deviceA = deviceB
                                deviceB = temp
                            },
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceElevated)
                                .testTag("swap_devices_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = "Intercambiar lados",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Slot Dispositivo B
                        DeviceSlotButton(
                            label = "DISPOSITIVO B",
                            device = deviceB,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                pickingTarget = "B"
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Presets rápidos
                    Text(
                        text = "Comparativas populares:",
                        color = colors.textMuted,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuickPresetChip(
                            title = "iPhone 16 Pro Max vs S24 Ultra",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                allDevices.firstOrNull { it.name.contains("16 Pro Max", true) }?.let { deviceA = it }
                                allDevices.firstOrNull { it.name.contains("S24 Ultra", true) }?.let { deviceB = it }
                            }
                        )
                        QuickPresetChip(
                            title = "Honor Magic 7 Pro vs Xiaomi 15 Pro",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                allDevices.firstOrNull { it.name.contains("Magic 7 Pro", true) }?.let { deviceA = it }
                                allDevices.firstOrNull { it.name.contains("15 Pro", true) }?.let { deviceB = it }
                            }
                        )
                        QuickPresetChip(
                            title = "Pixel 9 Pro XL vs iPhone 16 Pro",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                allDevices.firstOrNull { it.name.contains("Pixel 9 Pro XL", true) }?.let { deviceA = it }
                                allDevices.firstOrNull { it.name.contains("16 Pro", true) }?.let { deviceB = it }
                            }
                        )
                        QuickPresetChip(
                            title = "Nothing Phone (2) vs OnePlus 12",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                allDevices.firstOrNull { it.name.contains("Phone (2)", true) }?.let { deviceA = it }
                                allDevices.firstOrNull { it.name.contains("OnePlus 12", true) }?.let { deviceB = it }
                            }
                        )
                    }
                }
            }
        }

        // Hero Card de Veredicto / Comparación Global
        item {
            HeroComparisonSummaryCard(deviceA = deviceA, deviceB = deviceB)
        }

        // MÓDULO 1: DIMENSIONES FÍSICAS & BIOMECÁNICA
        item {
            ComparisonCategoryCard(
                categoryTitle = "1. Dimensiones Físicas y Biomecánica",
                badge = "MILÍMETROS & ERGONOMÍA",
                icon = Icons.Default.Straighten
            ) {
                // Alto
                MetricComparisonRow(
                    metricName = "Alto (mm)",
                    valA = "${deviceA.height_mm} mm",
                    valB = "${deviceB.height_mm} mm",
                    diffNote = getDifferenceText(deviceA.height_mm, deviceB.height_mm, "mm", lowerIsBetter = false)
                )

                // Ancho
                MetricComparisonRow(
                    metricName = "Ancho (mm)",
                    valA = "${deviceA.width_mm} mm",
                    valB = "${deviceB.width_mm} mm",
                    diffNote = getDifferenceText(deviceA.width_mm, deviceB.width_mm, "mm", lowerIsBetter = true)
                )

                // Grosor
                MetricComparisonRow(
                    metricName = "Grosor cuerpo",
                    valA = "${deviceA.thickness_mm} mm",
                    valB = "${deviceB.thickness_mm} mm",
                    diffNote = getDifferenceText(deviceA.thickness_mm, deviceB.thickness_mm, "mm", lowerIsBetter = true)
                )

                // Resalte Cámara (Bump)
                MetricComparisonRow(
                    metricName = "Módulo Cámara",
                    valA = "${deviceA.camera_bump_mm} mm",
                    valB = "${deviceB.camera_bump_mm} mm",
                    diffNote = getDifferenceText(deviceA.camera_bump_mm, deviceB.camera_bump_mm, "mm", lowerIsBetter = true)
                )

                // Peso
                MetricComparisonRow(
                    metricName = "Peso total",
                    valA = "${deviceA.weight_g.toInt()} g",
                    valB = "${deviceB.weight_g.toInt()} g",
                    diffNote = getDifferenceText(deviceA.weight_g, deviceB.weight_g, "g", lowerIsBetter = true),
                    highlightA = deviceA.weight_g < deviceB.weight_g,
                    highlightB = deviceB.weight_g < deviceA.weight_g
                )

                // Volumen
                MetricComparisonRow(
                    metricName = "Volumen estimado",
                    valA = "${deviceA.volume_cm3} cm³",
                    valB = "${deviceB.volume_cm3} cm³",
                    diffNote = getDifferenceText(deviceA.volume_cm3, deviceB.volume_cm3, "cm³", lowerIsBetter = true)
                )

                // Bolsillo
                MetricComparisonRow(
                    metricName = "Ajuste en Bolsillo",
                    valA = deviceA.pocket_fit,
                    valB = deviceB.pocket_fit,
                    diffNote = null
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Alcance del Pulgar (Thumb Reach %)
                Text(
                    text = "Alcance con el pulgar a una mano (Thumb Reach %):",
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(4.dp))
                ThumbReachComparisonBar(deviceA = deviceA, deviceB = deviceB)
            }
        }

        // MÓDULO 2: CUERPO, MATERIALES Y RESISTENCIA
        item {
            ComparisonCategoryCard(
                categoryTitle = "2. Cuerpo, Materiales y Resistencia",
                badge = "ESTRUCTURA & CHASIS",
                icon = Icons.Default.Shield
            ) {
                TextComparisonRow(
                    label = "Materiales y Construcción",
                    textA = deviceA.materials,
                    textB = deviceB.materials
                )
                MetricComparisonRow(
                    metricName = "Certificación IP",
                    valA = deviceA.ip_rating,
                    valB = deviceB.ip_rating,
                    diffNote = null
                )
                if (deviceA.special_features.isNotBlank() || deviceB.special_features.isNotBlank()) {
                    TextComparisonRow(
                        label = "Detalles y Botones",
                        textA = deviceA.special_features.ifBlank { "Diseño estándar" },
                        textB = deviceB.special_features.ifBlank { "Diseño estándar" }
                    )
                }
            }
        }

        // MÓDULO 3: PANTALLA Y VISUALIZACIÓN
        item {
            ComparisonCategoryCard(
                categoryTitle = "3. Pantalla y Panel",
                badge = "EXPERIENCIA VISUAL",
                icon = Icons.Default.Tv
            ) {
                MetricComparisonRow(
                    metricName = "Tamaño Pantalla",
                    valA = "${deviceA.screen_size_inches}\"",
                    valB = "${deviceB.screen_size_inches}\"",
                    diffNote = getDifferenceText(deviceA.screen_size_inches, deviceB.screen_size_inches, "\"", lowerIsBetter = false)
                )
                MetricComparisonRow(
                    metricName = "Tipo de Panel",
                    valA = deviceA.screen_type,
                    valB = deviceB.screen_type,
                    diffNote = null
                )
                MetricComparisonRow(
                    metricName = "Brillo Máximo",
                    valA = "${deviceA.screen_nits} nits",
                    valB = "${deviceB.screen_nits} nits",
                    diffNote = getDifferenceText(deviceA.screen_nits.toDouble(), deviceB.screen_nits.toDouble(), "nits", lowerIsBetter = false),
                    highlightA = deviceA.screen_nits > deviceB.screen_nits,
                    highlightB = deviceB.screen_nits > deviceA.screen_nits
                )
                TextComparisonRow(
                    label = "Detalles de Pantalla",
                    textA = deviceA.screen,
                    textB = deviceB.screen
                )
            }
        }

        // MÓDULO 4: RENDIMIENTO Y HARDWARE
        item {
            ComparisonCategoryCard(
                categoryTitle = "4. Rendimiento, Procesador y Memorias",
                badge = "ARQUITECTURA DE CÁLCULO",
                icon = Icons.Default.Memory
            ) {
                TextComparisonRow(
                    label = "Procesador (SoC)",
                    textA = deviceA.processor,
                    textB = deviceB.processor
                )
                TextComparisonRow(
                    label = "Configuración de Memorias",
                    textA = deviceA.memory,
                    textB = deviceB.memory
                )
                TextComparisonRow(
                    label = "Conectividad y Puertos",
                    textA = deviceA.connectivity,
                    textB = deviceB.connectivity
                )
            }
        }

        // MÓDULO 5: CÁMARAS Y SISTEMA ÓPTICO
        item {
            ComparisonCategoryCard(
                categoryTitle = "5. Sistema Óptico y Fotografía",
                badge = "SENSORES MULTICÁMARA",
                icon = Icons.Default.QrCodeScanner
            ) {
                TextComparisonRow(
                    label = "Configuración de Cámaras",
                    textA = deviceA.cameras,
                    textB = deviceB.cameras
                )
            }
        }

        // MÓDULO 6: BATERÍA, CARGA Y ENERGÍA
        item {
            ComparisonCategoryCard(
                categoryTitle = "6. Batería, Autonomía y Carga",
                badge = "SISTEMA ELÉCTRICO",
                icon = Icons.Default.LocalOffer
            ) {
                MetricComparisonRow(
                    metricName = "Capacidad Batería",
                    valA = "${deviceA.battery_mah} mAh",
                    valB = "${deviceB.battery_mah} mAh",
                    diffNote = getDifferenceText(deviceA.battery_mah.toDouble(), deviceB.battery_mah.toDouble(), "mAh", lowerIsBetter = false),
                    highlightA = deviceA.battery_mah > deviceB.battery_mah,
                    highlightB = deviceB.battery_mah > deviceA.battery_mah
                )
                TextComparisonRow(
                    label = "Carga y Tecnologías",
                    textA = deviceA.battery,
                    textB = deviceB.battery
                )
            }
        }

        // MÓDULO 7: LONGEVIDAD Y ACTUALIZACIONES
        item {
            ComparisonCategoryCard(
                categoryTitle = "7. Longevidad y Ciclo de Soporte",
                badge = "VIDA ÚTIL A LARGO PLAZO",
                icon = Icons.Default.Timer
            ) {
                MetricComparisonRow(
                    metricName = "Años de Soporte",
                    valA = "${deviceA.support_years} años",
                    valB = "${deviceB.support_years} años",
                    diffNote = getDifferenceText(deviceA.support_years.toDouble(), deviceB.support_years.toDouble(), "años", lowerIsBetter = false),
                    highlightA = deviceA.support_years > deviceB.support_years,
                    highlightB = deviceB.support_years > deviceA.support_years
                )
                MetricComparisonRow(
                    metricName = "Score de Hardware",
                    valA = "${deviceA.hardware_score} / 10",
                    valB = "${deviceB.hardware_score} / 10",
                    diffNote = null,
                    highlightA = deviceA.hardware_score > deviceB.hardware_score,
                    highlightB = deviceB.hardware_score > deviceA.hardware_score
                )
                TextComparisonRow(
                    label = "Sistema y Actualizaciones",
                    textA = deviceA.support,
                    textB = deviceB.support
                )
            }
        }

        // MÓDULO 8: PRECIOS Y CUPONES DE DESCUENTO
        item {
            ComparisonCategoryCard(
                categoryTitle = "8. Arbitraje de Precios y Cupones πmovil",
                badge = "AHORRO INTELIGENTE",
                icon = Icons.Default.LocalOffer
            ) {
                MetricComparisonRow(
                    metricName = "PVP Oficial",
                    valA = "${deviceA.detected_price_eur.toInt()} €",
                    valB = "${deviceB.detected_price_eur.toInt()} €",
                    diffNote = null
                )
                MetricComparisonRow(
                    metricName = "Mejor Precio Web",
                    valA = "${deviceA.lowest_web_price_eur.toInt()} €",
                    valB = "${deviceB.lowest_web_price_eur.toInt()} €",
                    diffNote = getDifferenceText(deviceA.lowest_web_price_eur, deviceB.lowest_web_price_eur, "€", lowerIsBetter = true),
                    highlightA = deviceA.lowest_web_price_eur < deviceB.lowest_web_price_eur,
                    highlightB = deviceB.lowest_web_price_eur < deviceA.lowest_web_price_eur
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CouponButton(
                        coupon = deviceA.discount_coupon,
                        deviceName = deviceA.name,
                        modifier = Modifier.weight(1f)
                    )
                    CouponButton(
                        coupon = deviceB.discount_coupon,
                        deviceName = deviceB.name,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // MÓDULO 9: ACCESO A FICHAS TÉCNICAS COMPLETAS & VISUALIZADOR
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "FICHAS TÉCNICAS DETALLADAS & ESCALA 1:1:",
                        color = colors.textMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Abre la ventana dedicada con navegación por pestañas (Cuerpo, Pantalla, Rendimiento, Cámaras, Redes, Batería) y el visualizador interactivo a escala:",
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenDeviceDetail(deviceA)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (colors.isDark) colors.surfaceElevated else colors.interactive,
                                contentColor = colors.textPrimary
                            ),
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Icon(Icons.Default.Straighten, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ficha de A", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenDeviceDetail(deviceB)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.textPrimary,
                                contentColor = colors.background
                            ),
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Icon(Icons.Default.Straighten, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ficha de B", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(88.dp))
        }
    }

    // Modal BottomSheet para seleccionar dispositivo del catálogo de 102 smartphones
    if (pickingTarget != null) {
        DevicePickerBottomSheet(
            title = if (pickingTarget == "A") "Selecciona Dispositivo A" else "Selecciona Dispositivo B",
            devices = allDevices,
            currentSelected = if (pickingTarget == "A") deviceA else deviceB,
            onDismiss = { pickingTarget = null },
            onSelect = { selected ->
                if (pickingTarget == "A") {
                    deviceA = selected
                } else {
                    deviceB = selected
                }
                pickingTarget = null
            }
        )
    }
}

@Composable
fun DeviceSlotButton(
    label: String,
    device: CatalogDevice,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.pimovilColors

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    color = colors.textMuted,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "CAMBIAR",
                    color = colors.textSecondary,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = device.name,
                color = colors.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${device.screen_size_inches}\" • ${device.weight_g.toInt()}g • ${device.year}",
                color = colors.textSecondary,
                fontSize = 11.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun QuickPresetChip(
    title: String,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.pimovilColors

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Text(
            text = title,
            color = colors.textPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun HeroComparisonSummaryCard(deviceA: CatalogDevice, deviceB: CatalogDevice) {
    val colors = MaterialTheme.pimovilColors

    Card(
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Info Lado A
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = deviceA.brand.uppercase(),
                        color = colors.textMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = deviceA.name,
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    ScoreBadge(score = deviceA.hardware_score)
                }

                // VS Badge central
                Box(
                    modifier = Modifier
                        .padding(horizontal = 10.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VS",
                        color = colors.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Info Lado B
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = deviceB.brand.uppercase(),
                        color = colors.textMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = deviceB.name,
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        textAlign = TextAlign.End
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    ScoreBadge(score = deviceB.hardware_score)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dictamen rápido de dimensiones
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceElevated,
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(colors.statusGreen)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val weightDiff = (deviceA.weight_g - deviceB.weight_g).roundToInt()
                    val thicknessDiff = ((deviceA.thickness_mm - deviceB.thickness_mm) * 10.0).roundToInt() / 10.0
                    val summaryText = when {
                        weightDiff < 0 -> "${deviceA.name} es ${abs(weightDiff)}g más ligero que ${deviceB.name}."
                        weightDiff > 0 -> "${deviceB.name} es ${weightDiff}g más ligero que ${deviceA.name}."
                        else -> "Ambos terminales tienen exactamente el mismo peso (${deviceA.weight_g.toInt()}g)."
                    }
                    Text(
                        text = summaryText,
                        color = colors.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun ScoreBadge(score: Double) {
    val colors = MaterialTheme.pimovilColors
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = colors.interactive,
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$score",
                color = colors.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "SCORE",
                color = colors.textMuted,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ComparisonCategoryCard(
    categoryTitle: String,
    badge: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.pimovilColors

    Card(
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = categoryTitle,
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
                        text = badge,
                        color = colors.textMuted,
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun MetricComparisonRow(
    metricName: String,
    valA: String,
    valB: String,
    diffNote: String?,
    highlightA: Boolean = false,
    highlightB: Boolean = false
) {
    val colors = MaterialTheme.pimovilColors

    Column(modifier = Modifier.padding(vertical = 5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = metricName,
                color = colors.textMuted,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
            if (diffNote != null) {
                Text(
                    text = diffNote,
                    color = colors.statusGreen,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = valA,
                color = if (highlightA) colors.statusGreen else colors.textPrimary,
                fontSize = 13.sp,
                fontWeight = if (highlightA) FontWeight.Bold else FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = valB,
                color = if (highlightB) colors.statusGreen else colors.textPrimary,
                fontSize = 13.sp,
                fontWeight = if (highlightB) FontWeight.Bold else FontWeight.SemiBold,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.borderSubtle)
        )
    }
}

@Composable
fun TextComparisonRow(
    label: String,
    textA: String,
    textB: String
) {
    val colors = MaterialTheme.pimovilColors

    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(
            text = label,
            color = colors.textMuted,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.surfaceElevated,
                border = BorderStroke(1.dp, colors.borderSubtle),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = textA,
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(8.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.surfaceElevated,
                border = BorderStroke(1.dp, colors.borderSubtle),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = textB,
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}

@Composable
fun ThumbReachComparisonBar(deviceA: CatalogDevice, deviceB: CatalogDevice) {
    val colors = MaterialTheme.pimovilColors

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${deviceA.name.split(" ").take(2).joinToString(" ")}: ${deviceA.thumb_reach_percentage}%",
                color = colors.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${deviceB.name.split(" ").take(2).joinToString(" ")}: ${deviceB.thumb_reach_percentage}%",
                color = colors.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LinearProgressIndicator(
                progress = { deviceA.thumb_reach_percentage / 100f },
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape),
                color = colors.statusGreen,
                trackColor = colors.surfaceElevated
            )
            LinearProgressIndicator(
                progress = { deviceB.thumb_reach_percentage / 100f },
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape),
                color = colors.statusGreen,
                trackColor = colors.surfaceElevated
            )
        }
    }
}

@Composable
fun CouponButton(coupon: String, deviceName: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val colors = MaterialTheme.pimovilColors
    val haptic = LocalHapticFeedback.current

    OutlinedButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Cupón", coupon))
            Toast.makeText(context, "Cupón $coupon copiado", Toast.LENGTH_SHORT).show()
        },
        shape = CircleShape,
        border = BorderStroke(1.dp, colors.borderSubtle),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = colors.surfaceElevated,
            contentColor = colors.textPrimary
        ),
        modifier = modifier.height(36.dp)
    ) {
        Icon(Icons.Default.LocalOffer, contentDescription = null, modifier = Modifier.size(12.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = coupon,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevicePickerBottomSheet(
    title: String,
    devices: List<CatalogDevice>,
    currentSelected: CatalogDevice,
    onDismiss: () -> Unit,
    onSelect: (CatalogDevice) -> Unit
) {
    val colors = MaterialTheme.pimovilColors
    val haptic = LocalHapticFeedback.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedBrand by remember { mutableStateOf("Todos") }

    val brands = remember(devices) {
        listOf("Todos") + devices.map { it.brand }.distinct().sorted()
    }

    val filtered = remember(searchQuery, selectedBrand, devices) {
        devices.filter { d ->
            val matchesSearch = searchQuery.isBlank() ||
                    d.name.contains(searchQuery, ignoreCase = true) ||
                    d.brand.contains(searchQuery, ignoreCase = true) ||
                    d.processor.contains(searchQuery, ignoreCase = true)
            val matchesBrand = selectedBrand == "Todos" || d.brand.equals(selectedBrand, ignoreCase = true)
            matchesSearch && matchesBrand
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(colors.border)
            )
        },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = colors.textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colors.interactive)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = colors.textSecondary, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Buscador
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar entre los 102 smartphones...", color = colors.textMuted, fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(16.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp))
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.textPrimary,
                    unfocusedBorderColor = colors.border,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    cursorColor = colors.textPrimary,
                    focusedContainerColor = colors.surfaceElevated,
                    unfocusedContainerColor = colors.surfaceElevated
                ),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Marcas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                brands.forEach { brand ->
                    val isSel = selectedBrand == brand
                    FilterChip(
                        selected = isSel,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectedBrand = brand
                        },
                        label = { Text(brand, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (colors.isDark) colors.surfaceElevated else colors.interactive,
                            selectedLabelColor = colors.textPrimary,
                            containerColor = colors.surfaceElevated,
                            labelColor = colors.textSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = if (isSel) colors.textPrimary else colors.borderSubtle,
                            enabled = true,
                            selected = isSel
                        ),
                        shape = CircleShape
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Lista de dispositivos
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    val isCurrent = item.id == currentSelected.id
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSelect(item)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isCurrent) colors.interactive else colors.surfaceElevated,
                        border = BorderStroke(1.dp, if (isCurrent) colors.textPrimary else colors.borderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.brand.uppercase(),
                                    color = colors.textMuted,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.name,
                                    color = colors.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${item.height_mm}x${item.width_mm}x${item.thickness_mm} mm • ${item.weight_g.toInt()}g • ${item.screen_size_inches}\"",
                                    color = colors.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            if (isCurrent) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Seleccionado",
                                    tint = colors.statusGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun getDifferenceText(valA: Double, valB: Double, unit: String, lowerIsBetter: Boolean): String {
    val diff = ((valA - valB) * 10.0).roundToInt() / 10.0
    if (abs(diff) < 0.05) return "Iguales"
    return if (diff > 0) {
        "+$diff $unit"
    } else {
        "$diff $unit"
    }
}

private fun createFallbackDevice(name: String, id: Int): CatalogDevice {
    return CatalogDevice(
        id = id,
        name = name,
        brand = if (name.contains("Apple")) "Apple" else "Samsung",
        year = 2024,
        height_mm = 163.0,
        width_mm = 77.6,
        thickness_mm = 8.25,
        camera_bump_mm = 12.2,
        weight_g = 227.0,
        materials = "Titanio Grado 5 y cristal mate",
        ip_rating = "IP68",
        special_features = "Botón de acción capacitivo",
        screen = "6.9\" Super Retina XDR OLED LTPO 120Hz",
        screen_size_inches = 6.9,
        screen_type = "LTPO OLED 120Hz",
        screen_nits = 2000,
        processor = "Apple A18 Pro (3 nm)",
        memory = "8 GB RAM | 256 GB NVMe",
        connectivity = "Wi-Fi 7 | BT 5.3 | UWB",
        cameras = "48MP + 48MP + 12MP 5x",
        battery = "4685 mAh con carga rápida",
        battery_mah = 4685,
        support = "iOS 18 | 7 años de soporte",
        support_years = 7,
        pocket_fit = "Grande",
        thumb_reach_percentage = 48,
        hardware_score = 9.6,
        detected_price_eur = 1469.0,
        lowest_web_price_eur = 1349.0,
        discount_coupon = "PIMOVIL60"
    )
}
