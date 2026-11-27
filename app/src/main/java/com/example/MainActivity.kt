package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.CatalogDevice
import com.example.ui.PimovilViewModel
import com.example.ui.components.ChatAdvisorScreen
import com.example.ui.components.DeviceCatalogScreen
import com.example.ui.components.DeviceComparatorScreen
import com.example.ui.components.DeviceDetailScreen
import com.example.ui.components.DiscoveryScreen
import com.example.ui.components.FloatingNavBar
import com.example.ui.components.ToolsInfoModal
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.pimovilColors

class MainActivity : ComponentActivity() {
    private val viewModel: PimovilViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isDarkTheme by remember { mutableStateOf(true) }

            MyApplicationTheme(darkTheme = isDarkTheme) {
                PimovilApp(
                    viewModel = viewModel,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { isDarkTheme = !isDarkTheme }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PimovilApp(
    viewModel: PimovilViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val colors = MaterialTheme.pimovilColors
    val haptic = LocalHapticFeedback.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var showInfoModal by remember { mutableStateOf(false) }

    // Dedicated Technical Specification Window State
    var selectedDeviceForDetail by remember { mutableStateOf<CatalogDevice?>(null) }

    // Pre-selection state when navigating into Comparator
    var comparatorDeviceAId by remember { mutableStateOf<Int?>(null) }
    var comparatorDeviceBId by remember { mutableStateOf<Int?>(null) }

    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()

    // Handle back button: return to Discovery (Home) tab if on any sub-tab
    BackHandler(enabled = selectedDeviceForDetail == null && selectedTab != 0) {
        selectedTab = 0
    }

    // Dedicated Full-Window / Detail View overlay
    if (selectedDeviceForDetail != null) {
        DeviceDetailScreen(
            device = selectedDeviceForDetail!!,
            onBack = { selectedDeviceForDetail = null },
            onCompare = { device ->
                selectedDeviceForDetail = null
                comparatorDeviceAId = device.id
                selectedTab = 2
            }
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = colors.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "π",
                                color = colors.textPrimary,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "movil",
                                color = colors.textPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(colors.statusGreen)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = "CORE AI API",
                                color = colors.textMuted,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 1.sp
                            )
                        }
                    },
                    actions = {
                        // Theme Mode Toggle (OLED Dark <-> Apple Clean Light)
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleTheme()
                            },
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceElevated)
                                .testTag("theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = if (isDarkTheme) "Cambiar a Modo Claro (Apple Clean)" else "Cambiar a Modo Oscuro (OLED Black)",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // System Guide Button
                        Surface(
                            shape = CircleShape,
                            color = colors.surfaceElevated,
                            border = BorderStroke(1.dp, colors.borderSubtle),
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    showInfoModal = true
                                }
                                .testTag("open_info_guide_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Guía de herramientas",
                                    tint = colors.textSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Guía Info",
                                    color = colors.textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colors.background,
                        titleContentColor = colors.textPrimary
                    )
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Screen transition with natural horizontal slide
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally(tween(250)) { it / 3 } + fadeIn(tween(250)))
                                .togetherWith(slideOutHorizontally(tween(250)) { -it / 3 } + fadeOut(tween(250)))
                        } else {
                            (slideInHorizontally(tween(250)) { -it / 3 } + fadeIn(tween(250)))
                                .togetherWith(slideOutHorizontally(tween(250)) { it / 3 } + fadeOut(tween(250)))
                        }
                    },
                    label = "screen_transition"
                ) { tab ->
                    when (tab) {
                        0 -> DiscoveryScreen(
                            onSelectDevice = { device ->
                                selectedDeviceForDetail = device
                            },
                            onCompareDevice = { device ->
                                comparatorDeviceAId = device.id
                                selectedTab = 2
                            }
                        )
                        1 -> DeviceCatalogScreen(
                            onSelectDevice = { device ->
                                selectedDeviceForDetail = device
                            },
                            onCompareDevice = { device ->
                                comparatorDeviceAId = device.id
                                selectedTab = 2
                            }
                        )
                        2 -> DeviceComparatorScreen(
                            initialDeviceAId = comparatorDeviceAId,
                            initialDeviceBId = comparatorDeviceBId,
                            onOpenDeviceDetail = { device ->
                                selectedDeviceForDetail = device
                            }
                        )
                        3 -> ChatAdvisorScreen(
                            messages = chatMessages,
                            onSendMessage = { query ->
                                viewModel.sendChatMessage(query)
                            }
                        )
                    }
                }

                // Floating Navigation Island anchored at bottom
                FloatingNavBar(
                    selectedTab = selectedTab,
                    onTabSelected = { tab ->
                        selectedTab = tab
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                )
            }
        }
    }

    if (showInfoModal) {
        ToolsInfoModal(onDismiss = { showInfoModal = false })
    }
}
