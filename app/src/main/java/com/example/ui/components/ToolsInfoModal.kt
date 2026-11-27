package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.pimovilColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsInfoModal(
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.pimovilColors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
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
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colors.interactive),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "GUÍA DEL ECOSISTEMA πmovil",
                            color = colors.textMuted,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "¿Para qué sirve cada herramienta?",
                            color = colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.interactive)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    ToolInfoItem(
                        icon = Icons.Default.AutoAwesome,
                        title = "1. Descubrimiento y Rankings Curados",
                        badge = "FILTROS & RECOMENDACIONES",
                        purpose = "¿Para qué sirve?",
                        description = "Ofrece dos niveles de búsqueda asistida: 1) Rankings curados por criterios de ingeniería (Calidad-Precio, Mejor Cámara, Rendimiento/Gaming, Mejor Batería y Compactos) y 2) Un motor de búsqueda por presupuesto con deslizador interactivo y etiquetas técnicas avanzadas (Wi-Fi 7, LTPO, +80W, IP68, 5+ años de soporte)."
                    )
                }

                item {
                    ToolInfoItem(
                        icon = Icons.Default.Straighten,
                        title = "2. Ergonomía Física y Thumb Reach %",
                        badge = "BIOMECÁNICA",
                        purpose = "¿Para qué sirve?",
                        description = "Calcula el alcance biomecánico de la mano. Mide el resalte de la cámara ('camera bump'), el grosor total y el porcentaje de pantalla accesible con el pulgar a una sola mano sin deslizar la mano. Clasifica si el móvil cabe cómodo o ajustado en el bolsillo ('Pocket Fit')."
                    )
                }

                item {
                    ToolInfoItem(
                        icon = Icons.Default.Memory,
                        title = "3. Longevidad Térmica a 5 Años",
                        badge = "TERMODINÁMICA",
                        purpose = "¿Para qué sirve?",
                        description = "Evalúa si el procesador sufrirá estrangulamiento térmico ('Thermal Throttling') con el paso de los años. Modela el nodo de fabricación (3nm/4nm), la cámara de vapor LiquidCool y asigna una calificación de hardware objetiva del 1 al 10."
                    )
                }

                item {
                    ToolInfoItem(
                        icon = Icons.Default.LocalOffer,
                        title = "4. Arbitraje de Precios y Cupones",
                        badge = "AHORRO INTELIGENTE",
                        purpose = "¿Para qué sirve?",
                        description = "Compara el precio oficial detectado contra la oferta más baja disponible en la web. Genera un cupón ficticio exclusivo (ej. PIMOVILE70) con descuento directo que puedes copiar al portapapeles."
                    )
                }

                item {
                    ToolInfoItem(
                        icon = Icons.Default.PhoneAndroid,
                        title = "5. Catálogo Amplio de Dispositivos",
                        badge = "ESPECIFICACIONES",
                        purpose = "¿Para qué sirve?",
                        description = "Permite explorar un catálogo organizado de más de 100 smartphones con dimensiones milimétricas exactas (alto, ancho, grosor, peso, volumen), fichas técnicas oficiales, puntuaciones de hardware objetivas, métricas ergonómicas de alcance y cupones de descuento exclusivos verificados."
                    )
                }

                item {
                    ToolInfoItem(
                        icon = Icons.Default.CompareArrows,
                        title = "6. Comparador Cara a Cara de Smartphones",
                        badge = "COMPARATIVA BIOMÉTRICA & TÉCNICA",
                        purpose = "¿Para qué sirve?",
                        description = "Permite enfrentar dos smartphones cara a cara y contrastar en tiempo real todas sus especificaciones: dimensiones físicas milimétricas (alto, ancho, grosor, peso), ergonomía y alcance de pulgar (Thumb Reach %), pantalla, procesador, cámaras, batería, longevidad estimada a 5 años y cupones de descuento directos."
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
fun ToolInfoItem(
    icon: ImageVector,
    title: String,
    badge: String,
    purpose: String,
    description: String
) {
    val colors = MaterialTheme.pimovilColors

    Card(
        colors = CardDefaults.cardColors(containerColor = colors.surfaceElevated),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colors.interactive),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title,
                        color = colors.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = colors.interactive,
                    border = BorderStroke(1.dp, colors.borderSubtle)
                ) {
                    Text(
                        text = badge,
                        color = colors.textSecondary,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = purpose,
                color = colors.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = description,
                color = colors.textMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
fun TooltipInfoButton(
    title: String,
    explanation: String
) {
    val colors = MaterialTheme.pimovilColors
    var showDialog by remember { mutableStateOf(false) }

    IconButton(
        onClick = { showDialog = true },
        modifier = Modifier.size(28.dp)
    ) {
        Icon(
            imageVector = Icons.Default.HelpOutline,
            contentDescription = "Información sobre $title",
            tint = colors.textMuted,
            modifier = Modifier.size(16.dp)
        )
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(
                        text = "Entendido",
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            containerColor = colors.surfaceElevated,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        color = colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Text(
                    text = explanation,
                    color = colors.textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            },
            shape = RoundedCornerShape(20.dp)
        )
    }
}
