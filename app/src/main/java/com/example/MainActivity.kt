package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.KelasKitaViewModel
import com.example.ui.MainTab
import com.example.ui.components.AmbientMeshBackdrop
import com.example.ui.screens.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    private val viewModel: KelasKitaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        setContent {
            KelasKitaTheme {
                KelasKitaApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun KelasKitaApp(viewModel: KelasKitaViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            viewModel.clearSnackbar()
        }
    }

    if (!state.isReady) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Slate950),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Cyan400)
        }
        return
    }

    if (state.currentUser == null) {
        LoginScreen(
            namaKelas = state.namaKelas,
            tahunAjaran = state.tahunAjaran,
            errorMessage = state.loginError,
            onLogin = viewModel::login
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientMeshBackdrop(modifier = Modifier.fillMaxSize())

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = Slate900,
                        contentColor = Slate100,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            topBar = {
                if (!state.showSettings) {
                    TopAppBarContent(
                        namaKelas = state.namaKelas,
                        activeTab = state.activeTab,
                        isOnline = state.isOnlineConnected,
                        pendingCount = state.pendingSyncCount,
                        isSyncing = state.isSyncing,
                        onOpenSettings = { viewModel.setSettingsVisible(true) },
                        onSyncClick = {
                            if (state.gasUrl.isBlank()) viewModel.setSettingsVisible(true)
                            else viewModel.pushToGoogleSheets()
                        }
                    )
                }
            },
            bottomBar = {
                if (!state.showSettings) {
                    KelasKitaBottomBar(
                        activeTab = state.activeTab,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (state.showSettings) {
                    SettingsScreen(
                        state = state,
                        onBack = { viewModel.setSettingsVisible(false) },
                        onSaveGasUrl = viewModel::saveGasUrl,
                        onTestConnection = viewModel::testGasConnection,
                        onPushSync = viewModel::pushToGoogleSheets,
                        onPullSync = viewModel::pullFromGoogleSheets,
                        onSaveNominalKas = viewModel::saveNominalKas,
                        onAddHoliday = viewModel::addHoliday,
                        onDeleteHoliday = viewModel::deleteHoliday,
                        onShowMessage = viewModel::showMessage,
                        onLogout = viewModel::logout
                    )
                } else {
                    when (state.activeTab) {
                        MainTab.DASHBOARD -> DashboardScreen(
                            state = state,
                            onNavigateTab = viewModel::selectTab,
                            onSyncNow = viewModel::pushToGoogleSheets,
                            onOpenSettings = { viewModel.setSettingsVisible(true) }
                        )
                        MainTab.ABSENSI -> AbsensiScreen(
                            state = state,
                            onShiftDate = viewModel::shiftAbsensiDate,
                            onShiftMonth = viewModel::shiftRekapMonth,
                            onSetStatus = viewModel::setAttendanceStatus,
                            onSetAllPresent = viewModel::setAllPresent
                        )
                        MainTab.KAS -> KasScreen(
                            state = state,
                            onBayarRapel = viewModel::bayarRapel,
                            onCatatPengeluaran = viewModel::catatPengeluaran,
                            onDeleteKas = viewModel::deleteKas
                        )
                        MainTab.KELAS -> KelasScreen(
                            state = state,
                            onUpdateJadwal = viewModel::updateJadwalPiket,
                            onAssignSeat = viewModel::assignSeat,
                            onSavePengumuman = viewModel::savePengumuman,
                            onDeletePengumuman = viewModel::deletePengumuman
                        )
                        MainTab.DISIPLIN -> DisiplinScreen(
                            state = state,
                            onSaveDisiplin = viewModel::saveDisiplin,
                            onDeleteDisiplin = viewModel::deleteDisiplin
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopAppBarContent(
    namaKelas: String,
    activeTab: MainTab,
    isOnline: Boolean,
    pendingCount: Int,
    isSyncing: Boolean,
    onOpenSettings: () -> Unit,
    onSyncClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (activeTab == MainTab.DASHBOARD) "KelasKita $namaKelas" else activeTab.label,
                style = MaterialTheme.typography.titleLarge,
                color = Slate100,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (activeTab == MainTab.DASHBOARD) "SMP · Portal Manajemen Kelas" else "Kelas $namaKelas · Offline-First",
                style = MaterialTheme.typography.labelSmall,
                color = Slate400
            )
        }

        // Sync Indicator Pill
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(50))
                .background((if (isOnline) Emerald500 else Amber500).copy(alpha = 0.14f))
                .border(
                    1.dp,
                    (if (isOnline) Emerald400 else Amber400).copy(alpha = 0.4f),
                    RoundedCornerShape(50)
                )
                .clickable(onClick = onSyncClick)
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("top_sync_pill"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isOnline) Emerald400 else Amber400)
            )
            Text(
                text = when {
                    isSyncing -> "Sync..."
                    isOnline -> "Online"
                    pendingCount > 0 -> "Lokal ($pendingCount)"
                    else -> "Lokal"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isOnline) Emerald400 else Amber400
            )
        }

        Spacer(modifier = Modifier.width(2.dp))

        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier.testTag("open_settings_button")
        ) {
            Icon(
                imageVector = Icons.Outlined.Settings,
                contentDescription = stringResource(R.string.cd_settings),
                tint = Slate300
            )
        }
    }
}

private data class NavItemSpec(
    val tab: MainTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
private fun KelasKitaBottomBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit
) {
    val items = listOf(
        NavItemSpec(MainTab.DASHBOARD, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
        NavItemSpec(MainTab.ABSENSI, Icons.Filled.HowToReg, Icons.Outlined.HowToReg),
        NavItemSpec(MainTab.KAS, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
        NavItemSpec(MainTab.KELAS, Icons.Filled.GridView, Icons.Outlined.GridView),
        NavItemSpec(MainTab.DISIPLIN, Icons.Filled.Star, Icons.Outlined.StarOutline)
    )

    NavigationBar(
        containerColor = Slate900.copy(alpha = 0.94f),
        contentColor = Slate100,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        items.forEach { spec ->
            val selected = activeTab == spec.tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(spec.tab) },
                modifier = Modifier.testTag("nav_${spec.tab.name.lowercase()}"),
                icon = {
                    Icon(
                        imageVector = if (selected) spec.selectedIcon else spec.unselectedIcon,
                        contentDescription = spec.tab.label
                    )
                },
                label = {
                    Text(
                        text = spec.tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Slate950,
                    selectedTextColor = Cyan400,
                    indicatorColor = Cyan500,
                    unselectedIconColor = Slate400,
                    unselectedTextColor = Slate400
                )
            )
        }
    }
}
