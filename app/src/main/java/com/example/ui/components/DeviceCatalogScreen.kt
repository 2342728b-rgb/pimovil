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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.TrendingDown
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CatalogDevice
import com.example.data.model.PimovilAnalysis
import com.example.data.repository.CatalogRepository
import com.example.ui.theme.pimovilColors

@Composable
fun DeviceCatalogScreen(
    onSelectDevice: (CatalogDevice) -> Unit,
    onCompareDevice: ((CatalogDevice) -> Unit)? = null
) {
    val context = LocalContext.current
    val colors = MaterialTheme.pimovilColors
    val haptic = LocalHapticFeedback.current

    val repository = remember { CatalogRepository(context) }
    val allDevices = remember { repository.getDevices() }

    var searchQuery by remember { mutableStateOf("") }
    var selectedBrand by remember { mutableStateOf("Todos") }
    var sortBy by remember { mutableStateOf("Score") } // "Score", "Precio", "Thumb Reach", "Dimensiones"

    val brands = remember(allDevices) {
        listOf("Todos") + allDevices.map { it.brand }.distinct().sorted()
    }

    val filteredDevices = remember(searchQuery, selectedBrand, sortBy, allDevices) {
        allDevices
            .filter { device ->
                val matchesQuery = searchQuery.isBlank() ||
                        device.name.contains(searchQuery, ignoreCase = true) ||
                        device.brand.contains(searchQuery, ignoreCase = true) ||
                        device.processor.contains(searchQuery, ignoreCase = true)

                val matchesBrand = selectedBrand == "Todos" ||
                        device.brand.equals(selectedBrand, ignoreCase = true)

                matchesQuery && matchesBrand
            }
            .let { list ->
                when (sortBy) {
                    "Precio" -> list.sortedBy { it.lowest_web_price_eur }
                    "Thumb Reach" -> list.sortedByDescending { it.thumb_reach_percentage }
                    "Peso" -> list.sortedBy { it.weight_g }
                    else -> list.sortedByDescending { it.hardware_score }
                }
            }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(horizontal = 20.dp)
            .testTag("catalog_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cabecera del Catálogo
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
                            text = "CATÁLOGO DE DISPOSITIVOS",
                            color = colors.textMuted,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Dispositivos & Hardware",
                        color = colors.textPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "${filteredDevices.size} smartphones verificados con dimensiones exactas, biomecánica y cupones",
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                }

                TooltipInfoButton(
                    title = "Catálogo de Dispositivos πmovil",
                    explanation = "¿Para qué sirve? Permite explorar un catálogo completo de smartphones de gama alta y media, consultar sus especificaciones técnicas, dimensiones milimétricas, alcance con el pulgar, dictamen de longevidad y cupones de descuento, o abrir directamente su análisis en el Scanner o en el Comparador."
                )
            }
        }

        // Buscador y Filtros
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Barra de búsqueda
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("catalog_search_field"),
                        placeholder = { Text("Buscar por modelo, marca o chip...", color = colors.textMuted, fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Buscar", tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Limpiar", tint = colors.textSecondary, modifier = Modifier.size(16.dp))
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
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Filtro de Marcas
                    Text(
                        text = "Marcas:",
                        color = colors.textMuted,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        brands.forEach { brand ->
                            val isSelected = selectedBrand == brand
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    selectedBrand = brand
                                },
                                label = { Text(brand, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal) },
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

                    Spacer(modifier = Modifier.height(10.dp))

                    // Ordenar por
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Ordenar por:",
                            color = colors.textMuted,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        listOf("Score", "Precio", "Thumb Reach", "Peso").forEach { opt ->
                            val isSelected = sortBy == opt
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    sortBy = opt
                                },
                                label = { Text(opt, fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = when(opt) {
                                            "Score" -> Icons.Default.Star
                                            "Precio" -> Icons.Default.TrendingDown
                                            "Peso" -> Icons.Default.Straighten
                                            else -> Icons.Default.Straighten
                                        },
                                        contentDescription = null,
                                        tint = if (isSelected) colors.textPrimary else colors.textMuted,
                                        modifier = Modifier.size(12.dp)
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
                }
            }
        }

        // Listado de Dispositivos
        if (filteredDevices.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, colors.borderSubtle)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = colors.textMuted,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No se encontraron smartphones",
                            color = colors.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Prueba con otro término de búsqueda o selecciona otra marca.",
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        } else {
            items(filteredDevices, key = { it.id }) { device ->
                CatalogDeviceDetailedCard(
                    device = device,
                    onInspect = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSelectDevice(device)
                    },
                    onCompare = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onCompareDevice?.invoke(device)
                    },
                    onCopyCoupon = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Cupón", device.discount_coupon))
                        Toast.makeText(context, "Cupón ${device.discount_coupon} copiado", Toast.LENGTH_SHORT).show()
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
fun CatalogDeviceDetailedCard(
    device: CatalogDevice,
    onInspect: () -> Unit,
    onCompare: () -> Unit,
    onCopyCoupon: () -> Unit
) {
    val colors = MaterialTheme.pimovilColors

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onInspect() },
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Fila superior: Marca, Nombre y Score Badge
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
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = device.name,
                        color = colors.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${device.screen_size_inches}\" • ${device.weight_g.toInt()}g • Bolsillo: ${device.pocket_fit}",
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surfaceElevated,
                    border = BorderStroke(1.dp, colors.borderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${device.hardware_score}",
                            color = colors.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "SCORE / 10",
                            color = colors.textMuted,
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Etiquetas de Especificaciones Físicas y Dimensiones
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SpecBadge(text = "${device.height_mm} x ${device.width_mm} mm")
                SpecBadge(text = "${device.thickness_mm} mm grosor")
                SpecBadge(text = "Cam: ${device.camera_bump_mm} mm")
                SpecBadge(text = "Mano: ${device.thumb_reach_percentage}%")
                SpecBadge(text = device.ip_rating.take(6))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Resumen de Hardware y Materiales
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.surfaceElevated,
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "CHIP: ${device.processor}",
                        color = colors.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${device.memory.split("|").firstOrNull()?.trim() ?: device.memory} • ${device.battery_mah} mAh • ${device.materials}",
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        maxLines = 2
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Fila de Precios, Cupón, Comparar y Botón de Análisis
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
                        text = "PVP: ${device.detected_price_eur.toInt()} €",
                        color = colors.textMuted,
                        fontSize = 11.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = onCopyCoupon,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.interactive,
                            contentColor = colors.textPrimary
                        ),
                        shape = CircleShape,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.LocalOffer, contentDescription = null, modifier = Modifier.size(11.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(device.discount_coupon, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }

                    OutlinedButton(
                        onClick = onCompare,
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.surfaceElevated,
                            contentColor = colors.textPrimary
                        ),
                        border = BorderStroke(1.dp, colors.borderSubtle),
                        shape = CircleShape,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Icon(Icons.Default.CompareArrows, contentDescription = null, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Comparar", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onInspect,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.textPrimary,
                            contentColor = colors.background
                        ),
                        shape = CircleShape,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp),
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
fun SpecBadge(text: String) {
    val colors = MaterialTheme.pimovilColors
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Text(
            text = text,
            color = colors.textSecondary,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
