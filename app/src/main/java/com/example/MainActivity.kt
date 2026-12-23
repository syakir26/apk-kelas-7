package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.ClassAdminRepository
import com.example.ui.AppModule
import com.example.ui.ClassAdminUiState
import com.example.ui.ClassAdminViewModel
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.CashScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandEmeraldDark
import com.example.ui.theme.BrandMintPale
import com.example.ui.theme.BrandMintSoft
import com.example.ui.theme.SurfaceCanvas
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.WaliKelasTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "walikelas_vii9.db"
        ).fallbackToDestructiveMigration(true).build()
        val repository = ClassAdminRepository(db.dao())

        setContent {
            WaliKelasTheme {
                val vm: ClassAdminViewModel = viewModel(
                    factory = ClassAdminViewModel.Factory(repository)
                )
                WaliKelasApp(viewModel = vm)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaliKelasApp(viewModel: ClassAdminViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var currentModule by remember { mutableStateOf(AppModule.DASHBOARD) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back handler returns to Dashboard from secondary modules
    if (currentModule != AppModule.DASHBOARD) {
        BackHandler {
            currentModule = AppModule.DASHBOARD
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(SurfaceCanvas)) {
        val isWide = maxWidth >= 700.dp

        if (isWide) {
            // Permanent Sidebar Layout for tablets / landscape laptops
            Row(modifier = Modifier.fillMaxSize()) {
                SidebarContent(
                    state = state,
                    currentModule = currentModule,
                    onSelect = { currentModule = it },
                    modifier = Modifier
                        .width(260.dp)
                        .fillMaxHeight()
                        .background(Color.White)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(BorderHairline)
                )
                Scaffold(
                    containerColor = SurfaceCanvas,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = BrandEmeraldDark,
                                contentColor = Color.White,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    },
                    topBar = {
                        TopAppBar(
                            title = {
                                Column {
                                    Text(
                                        text = currentModule.label,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${state.settings.schoolName} • Kelas ${state.settings.className} • TA ${state.settings.academicYear}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                        )
                    }
                ) { padding ->
                    ModuleHost(
                        module = currentModule,
                        state = state,
                        viewModel = viewModel,
                        onNavigate = { currentModule = it },
                        modifier = Modifier.padding(padding)
                    )
                }
            }
        } else {
            // Phone layout with Modal Drawer + Bottom Navigation Bar
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(drawerContainerColor = Color.White) {
                        SidebarContent(
                            state = state,
                            currentModule = currentModule,
                            onSelect = {
                                currentModule = it
                                scope.launch { drawerState.close() }
                            },
                            modifier = Modifier.fillMaxHeight()
                        )
                    }
                }
            ) {
                Scaffold(
                    containerColor = SurfaceCanvas,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = BrandEmeraldDark,
                                contentColor = Color.White,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    },
                    topBar = {
                        TopAppBar(
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("drawer_menu_button")
                                ) {
                                    Icon(Icons.Outlined.Menu, contentDescription = "Buka menu navigasi", tint = TextPrimary)
                                }
                            },
                            title = {
                                Column {
                                    Text(
                                        text = currentModule.label,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Kelas ${state.settings.className} • ${state.settings.schoolName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = Color.White,
                            tonalElevation = 0.dp
                        ) {
                            val quickItems = listOf(
                                AppModule.DASHBOARD,
                                AppModule.STUDENTS,
                                AppModule.ATTENDANCE,
                                AppModule.CASH
                            )
                            quickItems.forEach { mod ->
                                val selected = currentModule == mod
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentModule = mod },
                                    icon = {
                                        Icon(
                                            imageVector = moduleIcon(mod, selected),
                                            contentDescription = mod.label
                                        )
                                    },
                                    label = { Text(mod.shortLabel, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = BrandEmeraldDark,
                                        selectedTextColor = BrandEmeraldDark,
                                        indicatorColor = BrandMintSoft,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    )
                                )
                            }
                            NavigationBarItem(
                                selected = currentModule !in quickItems,
                                onClick = { scope.launch { drawerState.open() } },
                                icon = {
                                    Icon(Icons.Outlined.Menu, contentDescription = "Menu lainnya")
                                },
                                label = { Text("Lainnya", maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BrandEmeraldDark,
                                    selectedTextColor = BrandEmeraldDark,
                                    indicatorColor = BrandMintSoft,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                ) { padding ->
                    ModuleHost(
                        module = currentModule,
                        state = state,
                        viewModel = viewModel,
                        onNavigate = { currentModule = it },
                        modifier = Modifier.padding(padding)
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarContent(
    state: ClassAdminUiState,
    currentModule: AppModule,
    onSelect: (AppModule) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
    ) {
        Surface(
            color = BrandMintPale,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BrandEmerald),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.School, contentDescription = "Logo", tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Wali Kelas ${state.settings.className}",
                        style = MaterialTheme.typography.titleMedium,
                        color = BrandEmeraldDark
                    )
                    Text(
                        text = state.settings.schoolName,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = "MENU ADMINISTRASI",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = TextMuted,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
        Spacer(Modifier.height(4.dp))

        AppModule.entries.forEach { mod ->
            val selected = currentModule == mod
            NavigationDrawerItem(
                label = { Text(mod.label, style = MaterialTheme.typography.labelLarge) },
                selected = selected,
                onClick = { onSelect(mod) },
                icon = {
                    Icon(
                        imageVector = moduleIcon(mod, selected),
                        contentDescription = mod.label
                    )
                },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = BrandMintSoft,
                    selectedIconColor = BrandEmeraldDark,
                    selectedTextColor = BrandEmeraldDark,
                    unselectedContainerColor = Color.Transparent,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .testTag("nav_${mod.name.lowercase()}")
            )
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = BorderHairline)
        Spacer(Modifier.height(10.dp))
        Column(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "Penyimpanan Lokal Aktif",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = BrandEmerald
            )
            Text(
                text = "Tanpa login • Backup JSON siap cloud",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun ModuleHost(
    module: AppModule,
    state: ClassAdminUiState,
    viewModel: ClassAdminViewModel,
    onNavigate: (AppModule) -> Unit,
    modifier: Modifier = Modifier
) {
    when (module) {
        AppModule.DASHBOARD -> DashboardScreen(state = state, onNavigate = onNavigate, modifier = modifier)
        AppModule.STUDENTS -> StudentsScreen(
            state = state,
            onSaveStudent = viewModel::saveStudent,
            onDeleteStudent = viewModel::deleteStudent,
            onSaveOfficer = viewModel::saveOfficer,
            onDeleteOfficer = viewModel::deleteOfficer,
            modifier = modifier
        )
        AppModule.ATTENDANCE -> AttendanceScreen(
            state = state,
            onChangeDate = viewModel::setAttendanceDate,
            onChangeMonth = viewModel::setSelectedMonth,
            onSetStatus = viewModel::setStudentAttendance,
            onMarkAllPresent = viewModel::markAllPresent,
            modifier = modifier
        )
        AppModule.SCHEDULE -> ScheduleScreen(
            state = state,
            onSaveSlot = viewModel::saveScheduleSlot,
            onDeleteSlot = viewModel::deleteScheduleSlot,
            onSavePicket = viewModel::savePicket,
            modifier = modifier
        )
        AppModule.CASH -> CashScreen(
            state = state,
            onSaveTransaction = viewModel::saveCashTransaction,
            onDeleteTransaction = viewModel::deleteCashTransaction,
            modifier = modifier
        )
        AppModule.NOTES -> NotesScreen(
            state = state,
            onSaveNote = viewModel::saveStudentNote,
            onToggleResolved = viewModel::toggleNoteResolved,
            onDeleteNote = viewModel::deleteStudentNote,
            modifier = modifier
        )
        AppModule.JOURNAL -> JournalScreen(
            state = state,
            onSaveEntry = viewModel::saveJournalEntry,
            onToggleDone = viewModel::toggleJournalDone,
            onDeleteEntry = viewModel::deleteJournalEntry,
            modifier = modifier
        )
        AppModule.REPORTS -> ReportsScreen(
            state = state,
            onSaveSettings = viewModel::saveSettings,
            onResetSeed = viewModel::resetToSeedData,
            onClearAll = viewModel::clearAllData,
            onRequestBackupJson = viewModel::getBackupJson,
            onRestoreJson = viewModel::restoreFromJson,
            onRequestStudentsCsv = viewModel::getStudentsCsv,
            onRequestAttendanceCsv = viewModel::getAttendanceCsv,
            onRequestCashCsv = viewModel::getCashCsv,
            onToast = viewModel::emitToast,
            modifier = modifier
        )
    }
}

private fun moduleIcon(module: AppModule, selected: Boolean): ImageVector = when (module) {
    AppModule.DASHBOARD -> if (selected) Icons.Filled.Dashboard else Icons.Outlined.Dashboard
    AppModule.STUDENTS -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
    AppModule.ATTENDANCE -> if (selected) Icons.Filled.FactCheck else Icons.Outlined.FactCheck
    AppModule.SCHEDULE -> if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth
    AppModule.CASH -> if (selected) Icons.Filled.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
    AppModule.NOTES -> if (selected) Icons.Filled.Psychology else Icons.Outlined.Psychology
    AppModule.JOURNAL -> if (selected) Icons.Filled.MenuBook else Icons.Outlined.MenuBook
    AppModule.REPORTS -> if (selected) Icons.Filled.Print else Icons.Outlined.Print
}
