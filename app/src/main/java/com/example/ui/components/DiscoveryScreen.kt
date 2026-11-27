package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CatalogDevice
import com.example.data.repository.CatalogRepository
import com.example.ui.theme.pimovilColors
import kotlin.math.roundToInt

enum class CuratedRanking(
    val title: String,
    val subtitle: String,
    val icon: ImageVector
) {
    VALUE("Mejor Calidad-Precio", "Máximas prestaciones por euro invertido", Icons.Default.Diamond),
    CAMERA("Mejor Cámara", "Sensores de 1 pulgada y zoom periscópico", Icons.Default.CameraAlt),
    GAMING("Rendimiento / Gaming", "Snapdragon 8 Elite / Gen 3 y A18 Pro", Icons.Default.FlashOn),
    BATTERY("Mejor Batería", "Capacidades masivas de +5400 mAh y carga ultra rápida", Icons.Default.BatteryChargingFull),
    COMPACT("Compactos", "Ergonomía superior y uso a una mano", Icons.Default.PhoneIphone)
}

/**
 * Intelligent Discovery & Recommendations Center.
 * Replaces the old scanner with two structured levels:
 * - Level 1: Curated Rankings Carousel (Best Value, Camera, Gaming, Battery, Compact)
 * - Level 2: Budget Slider & Advanced Multi-Criteria Filter Tags
 */
@Composable
fun DiscoveryScreen(
    onSelectDevice: (CatalogDevice) -> Unit,
    onCompareDevice: (CatalogDevice) -> Unit
) {
    val context = LocalContext.current
    val colors = MaterialTheme.pimovilColors
    val haptic = LocalHapticFeedback.current

    val repository = remember { CatalogRepository(context) }
    val allDevices = remember { repository.getDevices() }

    // Level 1 State: Curated Rankings
    var selectedRanking by remember { mutableStateOf(CuratedRanking.VALUE) }

    val curatedList = remember(selectedRanking, allDevices) {
        when (selectedRanking) {
            CuratedRanking.VALUE -> allDevices.filter { it.isBestValue }.sortedByDescending { it.hardware_score }
            CuratedRanking.CAMERA -> allDevices.filter { it.isBestCamera }.sortedByDescending { it.hardware_score }
            CuratedRanking.GAMING -> allDevices.filter { it.isGamingOrMaxPerformance }.sortedByDescending { it.hardware_score }
            CuratedRanking.BATTERY -> allDevices.filter { it.isBestBattery }.sortedByDescending { it.battery_mah }
            CuratedRanking.COMPACT -> allDevices.filter { it.isCompact }.sortedBy { it.height_mm }
        }
    }

    // Level 2 State: Budget & Advanced Filters
    var maxBudget by remember { mutableFloatStateOf(1600f) }
    var filterWifi7 by remember { mutableStateOf(false) }
    var filterLtpo by remember { mutableStateOf(false) }
    var filterCharge80W by remember { mutableStateOf(false) }
    var filterIp68 by remember { mutableStateOf(false) }
    var filter5YearsSupport by remember { mutableStateOf(false) }
    var filterTitanium by remember { mutableStateOf(false) }
    var filter12GbRam by remember { mutableStateOf(false) }
    var filterPeriscope by remember { mutableStateOf(false) }

    val filteredByBudget = remember(
        maxBudget, filterWifi7, filterLtpo, filterCharge80W,
        filterIp68, filter5YearsSupport, filterTitanium,
        filter12GbRam, filterPeriscope, allDevices
    ) {
        allDevices.filter { device ->
            val matchesPrice = maxBudget >= 1550f || device.lowest_web_price_eur <= maxBudget
            val matchesWifi7 = !filterWifi7 || device.hasWifi7
            val matchesLtpo = !filterLtpo || device.hasLtpo
            val matchesCharge = !filterCharge80W || device.hasFastCharge80W
            val matchesIp68 = !filterIp68 || device.hasIp68OrIp69
            val matchesSupport = !filter5YearsSupport || device.has5PlusYearsSupport
            val matchesTitanium = !filterTitanium || device.hasTitanium
            val matchesRam = !filter12GbRam || device.has12GbRamOrMore
            val matchesPeriscope = !filterPeriscope || device.hasPeriscopeZoom

            matchesPrice && matchesWifi7 && matchesLtpo && matchesCharge &&
                    matchesIp68 && matchesSupport && matchesTitanium && matchesRam && matchesPeriscope
        }.sortedByDescending { it.hardware_score }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 20.dp)
            .testTag("discovery_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cabecera Principal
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
                            text = "DESCUBRIMIENTO INTELIGENTE",
                            color = colors.textMuted,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Recomendaciones & Filtros",
                        color = colors.textPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Rankings evaluados por ingeniería y búsqueda por presupuesto",
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                }

                TooltipInfoButton(
                    title = "Centro de Descubrimiento πmovil",
                    explanation = "¿Para qué sirve? Sustituye al escáner manual por dos niveles de búsqueda asistida: 1) Rankings curados por criterios de ingeniería (Calidad-Precio, Cámaras, Rendimiento, Batería, Compactos) y 2) Un motor de búsqueda por presupuesto con deslizador interactivo y etiquetas técnicas avanzadas (Wi-Fi 7, LTPO, +80W, IP68, 5+ años de soporte)."
                )
            }
        }

        // ========================================================
        // NIVEL 1: RANKINGS CURADOS
        // ========================================================
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = colors.statusGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "NIVEL 1: RANKINGS CURADOS",
                                color = colors.textMuted,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = colors.surfaceElevated,
                            border = BorderStroke(1.dp, colors.borderSubtle)
                        ) {
                            Text(
                                text = "${curatedList.size} destacados",
                                color = colors.textSecondary,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Chips de Categorías del Ranking
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CuratedRanking.entries.forEach { ranking ->
                            val isSelected = selectedRanking == ranking
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    selectedRanking = ranking
                                },
                                label = { Text(ranking.title, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = ranking.icon,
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

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = selectedRanking.subtitle,
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Carrusel Horizontal de los Ganadores del Ranking
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(curatedList.take(8), key = { it.id }) { device ->
                            CuratedDeviceFeaturedCard(
                                device = device,
                                onOpen = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onSelectDevice(device)
                                },
                                onCompare = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onCompareDevice(device)
                                }
                            )
                        }
                    }
                }
            }
        }

        // ========================================================
        // NIVEL 2: BUSCADOR POR PRESUPUESTO & FILTROS AVANZADOS
        // ========================================================
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = colors.statusGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "NIVEL 2: MOTOR POR PRESUPUESTO",
                                color = colors.textMuted,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }

                        Text(
                            text = if (maxBudget >= 1550f) "Cualquier precio" else "Máximo: ${maxBudget.toInt()} €",
                            color = colors.statusGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Deslizador de Presupuesto
                    Slider(
                        value = maxBudget,
                        onValueChange = {
                            maxBudget = it
                        },
                        valueRange = 250f..1600f,
                        steps = 26,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.textPrimary,
                            activeTrackColor = colors.textPrimary,
                            inactiveTrackColor = colors.surfaceElevated
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Presets rápidos de presupuesto
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuickBudgetChip("< 350 €", isSelected = (maxBudget == 350f)) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            maxBudget = 350f
                        }
                        QuickBudgetChip("< 600 €", isSelected = (maxBudget == 600f)) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            maxBudget = 600f
                        }
                        QuickBudgetChip("< 900 €", isSelected = (maxBudget == 900f)) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            maxBudget = 900f
                        }
                        QuickBudgetChip("< 1200 €", isSelected = (maxBudget == 1200f)) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            maxBudget = 1200f
                        }
                        QuickBudgetChip("Sin Límite", isSelected = (maxBudget >= 1550f)) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            maxBudget = 1600f
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Etiquetas Técnicas Filtrables
                    Text(
                        text = "Filtros Técnicos Rápidos:",
                        color = colors.textMuted,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AdvancedToggleChip("Wi-Fi 7", filterWifi7) { filterWifi7 = !filterWifi7 }
                        AdvancedToggleChip("Pantalla LTPO", filterLtpo) { filterLtpo = !filterLtpo }
                        AdvancedToggleChip("Carga +80W", filterCharge80W) { filterCharge80W = !filterCharge80W }
                        AdvancedToggleChip("IP68 / IP69", filterIp68) { filterIp68 = !filterIp68 }
                        AdvancedToggleChip("5+ Años Soporte", filter5YearsSupport) { filter5YearsSupport = !filter5YearsSupport }
                        AdvancedToggleChip("Titanio", filterTitanium) { filterTitanium = !filterTitanium }
                        AdvancedToggleChip("+12GB RAM", filter12GbRam) { filter12GbRam = !filter12GbRam }
                        AdvancedToggleChip("Zoom Periscopio", filterPeriscope) { filterPeriscope = !filterPeriscope }
                    }
                }
            }
        }

        // ========================================================
        // RESULTADOS DEL FILTRADO INTELIGENTE
        // ========================================================
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RESULTADOS (${filteredByBudget.size} SMARTPHONES)",
                    color = colors.textMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                if (filteredByBudget.size < allDevices.size) {
                    Text(
                        text = "Filtros aplicados",
                        color = colors.statusGreen,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (filteredByBudget.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, colors.borderSubtle)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Ningún smartphone coincide", color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Intenta aumentar el presupuesto o desactivar algunos filtros técnicos.", color = colors.textSecondary, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items(filteredByBudget, key = { it.id }) { device ->
                DiscoveryResultCard(
                    device = device,
                    onOpen = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSelectDevice(device)
                    },
                    onCompare = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onCompareDevice(device)
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(88.dp))
        }
    }
}

@Composable
fun CuratedDeviceFeaturedCard(
    device: CatalogDevice,
    onOpen: () -> Unit,
    onCompare: () -> Unit
) {
    val colors = MaterialTheme.pimovilColors

    Card(
        modifier = Modifier
            .width(260.dp)
            .clickable { onOpen() },
        colors = CardDefaults.cardColors(containerColor = colors.surfaceElevated),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = device.brand.uppercase(),
                    color = colors.textMuted,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                ScoreBadge(score = device.hardware_score)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = device.name,
                color = colors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${device.screen_size_inches}\" • ${device.weight_g.toInt()}g • ${device.processor.split("(").firstOrNull()?.trim() ?: device.processor}",
                color = colors.textSecondary,
                fontSize = 11.sp,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${device.lowest_web_price_eur.toInt()} €",
                        color = colors.statusGreen,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "PVP ${device.detected_price_eur.toInt()} €",
                        color = colors.textMuted,
                        fontSize = 10.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onCompare,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(colors.interactive)
                    ) {
                        Icon(Icons.Default.CompareArrows, contentDescription = "Comparar", tint = colors.textPrimary, modifier = Modifier.size(14.dp))
                    }

                    Button(
                        onClick = onOpen,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.textPrimary,
                            contentColor = colors.background
                        ),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("Ver Ficha", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DiscoveryResultCard(
    device: CatalogDevice,
    onOpen: () -> Unit,
    onCompare: () -> Unit
) {
    val colors = MaterialTheme.pimovilColors

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() },
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${device.brand.uppercase()} • ${device.year}",
                        color = colors.textMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = device.name,
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${device.height_mm}x${device.width_mm} mm • ${device.weight_g.toInt()}g • ${device.pocket_fit}",
                        color = colors.textSecondary,
                        fontSize = 11.sp
                    )
                }

                ScoreBadge(score = device.hardware_score)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Badges técnicos destacados
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SpecBadge(text = "${device.screen_size_inches}\" ${device.screen_type}")
                SpecBadge(text = "${device.battery_mah} mAh")
                SpecBadge(text = "Mano: ${device.thumb_reach_percentage}%")
                if (device.hasWifi7) SpecBadge(text = "Wi-Fi 7")
                if (device.hasFastCharge80W) SpecBadge(text = "+80W Carga")
                if (device.hasIp68OrIp69) SpecBadge(text = "IP68")
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Mejor Precio: ${device.lowest_web_price_eur.toInt()} €",
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "PVP Oficial: ${device.detected_price_eur.toInt()} €",
                        color = colors.textMuted,
                        fontSize = 10.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = onCompare,
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.surfaceElevated,
                            contentColor = colors.textPrimary
                        ),
                        border = BorderStroke(1.dp, colors.borderSubtle),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.CompareArrows, contentDescription = null, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Comparar", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onOpen,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.textPrimary,
                            contentColor = colors.background
                        ),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("Ficha Completa", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickBudgetChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.pimovilColors
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (isSelected) colors.interactive else colors.surfaceElevated,
        border = BorderStroke(1.dp, if (isSelected) colors.textPrimary else colors.borderSubtle)
    ) {
        Text(
            text = label,
            color = if (isSelected) colors.textPrimary else colors.textSecondary,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun AdvancedToggleChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.pimovilColors
    val haptic = LocalHapticFeedback.current

    FilterChip(
        selected = isSelected,
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        label = { Text(label, fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
        leadingIcon = {
            if (isSelected) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(11.dp))
            }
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
