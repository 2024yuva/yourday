package com.example.yourday

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.yourday.audio.VoicePlayer
import com.example.yourday.data.ApiService
import com.example.yourday.data.AppPreferences
import com.example.yourday.data.stringsForLanguage
import com.example.yourday.ui.chat.ChatScreen
import com.example.yourday.ui.chat.ChatViewModel
import com.example.yourday.ui.onboarding.OnboardingScreen
import com.example.yourday.ui.screens.CalendarScreen
import com.example.yourday.ui.screens.FocusScreen
import com.example.yourday.ui.screens.HomeDashboardScreen
import com.example.yourday.ui.screens.ProgressScreen
import com.example.yourday.ui.screens.SettingsScreen
import com.example.yourday.ui.screens.TasksScreen
import com.example.yourday.ui.theme.MatterMonoFont
import com.example.yourday.ui.theme.SarvamColors
import com.example.yourday.ui.theme.SeasonMixFont
import com.example.yourday.ui.theme.YourdayTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val apiService = ApiService.create()
    private lateinit var chatViewModel: ChatViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = AppPreferences(applicationContext)
        val voicePlayer = VoicePlayer(applicationContext)
        chatViewModel = ViewModelProvider(
            this,
            ChatViewModel.Factory(apiService, prefs, voicePlayer)
        )[ChatViewModel::class.java]

        setContent {
            YourdayTheme {
                val uiState by chatViewModel.uiState.collectAsState()
                if (!uiState.onboardingCompleted) {
                    OnboardingScreen(chatViewModel)
                } else {
                    MainScreen(chatViewModel)
                }
            }
        }
    }
}

sealed class Screen(val route: String, val icon: ImageVector) {
    object Home : Screen("home", Icons.Default.Home)
    object Calendar : Screen("calendar", Icons.Default.DateRange)
    object Tasks : Screen("tasks", Icons.Default.CheckCircle)
    object Chat : Screen("chat", Icons.Default.Star)
    object Focus : Screen("focus", Icons.Default.PlayArrow)
    object Progress : Screen("progress", Icons.Default.Info)
    object Settings : Screen("settings", Icons.Default.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(chatViewModel: ChatViewModel) {
    val uiState by chatViewModel.uiState.collectAsState()
    val strings = stringsForLanguage(uiState.languageCode)
    var selectedScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val drawerItems = listOf(
        Screen.Home to strings.homeTab,
        Screen.Calendar to strings.calendarTab,
        Screen.Tasks to strings.tasksTab,
        Screen.Focus to strings.focusTab,
        Screen.Progress to strings.progressTab,
        Screen.Settings to strings.settingsTab
    )

    val bottomItems = listOf(
        Screen.Home to strings.homeTab,
        Screen.Tasks to strings.tasksTab,
        Screen.Chat to strings.chatTab,
        Screen.Focus to strings.focusTab,
        Screen.Settings to strings.settingsTab
    )

    val userInitial = uiState.userName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "Y"

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = SarvamColors.PureWhite,
                modifier = Modifier.width(260.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "yourday",
                        fontFamily = SeasonMixFont,
                        fontSize = 26.sp,
                        color = SarvamColors.SarvamInk
                    )
                    Text(
                        text = "SARVAM AI · ${uiState.languageCode}",
                        fontFamily = MatterMonoFont,
                        fontSize = 10.sp,
                        color = SarvamColors.CobaltBlue
                    )
                }
                Divider(color = SarvamColors.BorderHairline)
                Spacer(modifier = Modifier.height(8.dp))
                drawerItems.forEach { (screen, label) ->
                    NavigationDrawerItem(
                        icon = { Icon(screen.icon, contentDescription = label) },
                        label = { Text(label) },
                        selected = selectedScreen == screen,
                        onClick = {
                            selectedScreen = screen
                            scope.launch { drawerState.close() }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = SarvamColors.PeriwinkleSoft,
                            selectedIconColor = SarvamColors.CobaltBlue,
                            selectedTextColor = SarvamColors.SarvamInk,
                            unselectedIconColor = SarvamColors.MutedText,
                            unselectedTextColor = SarvamColors.Charcoal
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            containerColor = SarvamColors.PureWhite,
            topBar = {
                Column(modifier = Modifier.background(SarvamColors.PureWhite)) {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Menu",
                                    tint = SarvamColors.SarvamInk
                                )
                            }
                        },
                        title = {
                            Text(
                                text = "yourday",
                                fontFamily = SeasonMixFont,
                                fontSize = 23.sp,
                                color = SarvamColors.SarvamInk
                            )
                        },
                        actions = {
                            IconButton(onClick = { selectedScreen = Screen.Calendar }) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Schedule",
                                    tint = SarvamColors.SarvamInk
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = SarvamColors.PeriwinkleSoft,
                                border = BorderStroke(1.dp, SarvamColors.Periwinkle),
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable { selectedScreen = Screen.Settings }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = userInitial,
                                        fontFamily = SeasonMixFont,
                                        fontWeight = FontWeight.Medium,
                                        color = SarvamColors.SarvamInk
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = SarvamColors.PureWhite,
                            titleContentColor = SarvamColors.SarvamInk
                        )
                    )
                    Divider(color = SarvamColors.BorderHairline, thickness = 1.dp)
                }
            },
            bottomBar = {
                // Floating pill navigation bar matching the bottom of the user's sketch
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SarvamColors.PureWhite)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SarvamColors.SoftSurface,
                        border = BorderStroke(1.dp, SarvamColors.BorderHairline),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            bottomItems.forEach { (screen, label) ->
                                val selected = selectedScreen == screen
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (selected) SarvamColors.SarvamInk
                                            else SarvamColors.SoftSurface
                                        )
                                        .clickable { selectedScreen = screen }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = screen.icon,
                                        contentDescription = label,
                                        tint = if (selected) SarvamColors.PureWhite else SarvamColors.MutedText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .background(SarvamColors.PureWhite)
            ) {
                when (selectedScreen) {
                    Screen.Home -> HomeDashboardScreen(
                        chatViewModel = chatViewModel,
                        onOpenChat = { selectedScreen = Screen.Chat },
                        onOpenCalendar = { selectedScreen = Screen.Calendar },
                        onOpenFocus = { selectedScreen = Screen.Focus }
                    )
                    Screen.Chat -> ChatScreen(chatViewModel)
                    Screen.Tasks -> TasksScreen(chatViewModel)
                    Screen.Focus -> FocusScreen()
                    Screen.Calendar -> CalendarScreen()
                    Screen.Progress -> ProgressScreen(chatViewModel)
                    Screen.Settings -> SettingsScreen(chatViewModel)
                }
            }
        }
    }
}
