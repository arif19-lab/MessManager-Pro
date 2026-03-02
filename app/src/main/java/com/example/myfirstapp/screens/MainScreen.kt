package com.example.myfirstapp.screens

// Import the extracted composables
import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.example.myfirstapp.R
import com.example.myfirstapp.utils.AppStrings
import com.example.myfirstapp.viewmodel.FriedFineViewModel
import com.example.myfirstapp.viewmodel.MainViewModel
import com.example.myfirstapp.viewmodel.MessViewModel
import kotlinx.coroutines.launch


// Custom function to remember current route
@Composable
fun rememberCurrentRoute(navController: NavController): String {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    return navBackStackEntry?.destination?.route ?: Screen.Dashboard.route
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavController,
    externalNavController: NavController,
    messViewModel: MessViewModel,
    friedFineViewModel: FriedFineViewModel,
    mainViewModel: MainViewModel,
    appLanguage: String
) {
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val uiState by mainViewModel.uiState.collectAsState()
    val isDarkThemeState: Boolean = uiState.isDarkMode ?: true
    val savedLogoUri: String? by mainViewModel.logoUri.collectAsState()
    val logoRefreshTrigger: Long by mainViewModel.logoRefreshTrigger.collectAsState()
    val appTitle: String by mainViewModel.appTitle.collectAsState(initial = "")
    var showProfileDialog by remember { mutableStateOf(false) }
    val internalNavController = rememberNavController()
    val currentRoute: String = rememberCurrentRoute(internalNavController)
    val rotation = remember { Animatable(0f) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        scrimColor = Color.Black.copy(alpha = 0.8f), // Blur effect like ProfileDialog
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp).padding(start = 16.dp),
                drawerShape = RoundedCornerShape(30.dp),
                drawerContainerColor = Color.Transparent,
                drawerTonalElevation = 0.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isDarkThemeState) Color(0xFF2D2D2D) else Color.White,
                            RoundedCornerShape(30.dp)
                        )
                ) {
                    DrawerPanelContent(
                        savedLogoUri = savedLogoUri,
                        appTitle = appTitle,
                        currentRoute = currentRoute,
                        navController = internalNavController,
                        onClose = { scope.launch { drawerState.close() } },
                        onShowProfileDialog = { showProfileDialog = true },
                        isDarkTheme = isDarkThemeState,
                        language = appLanguage,
                        logoRefreshTrigger = logoRefreshTrigger
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    navigationIcon = {
                        IconButton(onClick = {
                            scope.launch {
                                rotation.animateTo(rotation.value + 360f, tween(500))
                            }
                            scope.launch {
                                if (drawerState.isOpen) {
                                    drawerState.close()
                                } else {
                                    drawerState.open()
                                }
                            }
                        }) {
                            Icon(
                                Icons.Filled.Menu,
                                contentDescription = "Menu",
                                modifier = Modifier.graphicsLayer { rotationZ = rotation.value }
                            )
                        }
                    },
                    title = {
                        val title = when(currentRoute) {
                            Screen.Dashboard.route -> appTitle
                            Screen.Members.route -> AppStrings.get("members", appLanguage)
                            Screen.Meals.route -> AppStrings.get("meals", appLanguage)
                            Screen.Settings.route -> AppStrings.get("settings", appLanguage)
                            Screen.Expenses.route -> AppStrings.get("expenses", appLanguage)
                            Screen.Payments.route -> AppStrings.get("payments", appLanguage)
                            Screen.Summary.route -> AppStrings.get("summary", appLanguage)
                            Screen.FriedFine.route -> AppStrings.get("fried_fine_total", appLanguage)
                            Screen.Customize.route -> AppStrings.get("customize", appLanguage)
                            else -> appTitle
                        }
                        // Custom layout with logo and title for better positioning control
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Title card positioned slightly left of center
                            Card(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 16.dp)
                                    .border(
                                        BorderStroke(
                                            1.5.dp,
                                            if (isDarkThemeState) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.1f)
                                        ),
                                        RoundedCornerShape(20.dp)
                                    ),
                                shape = RoundedCornerShape(20.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.Transparent
                                )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = title,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                            
                            // Logo positioned to the right - Use custom logo if available with proper fallback and cache busting
                            val painter = if (!savedLogoUri.isNullOrEmpty()) {
                                rememberAsyncImagePainter(
                                    model = "${savedLogoUri}?t=${logoRefreshTrigger}",
                                    error = painterResource(id = R.drawable.ic_logo),
                                    fallback = painterResource(id = R.drawable.ic_logo)
                                )
                            } else {
                                painterResource(id = R.drawable.ic_logo)
                            }

                            Image(
                                painter = painter,
                                contentDescription = "App Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 16.dp)
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = 2.dp,
                                        color = if (isDarkThemeState) Color.White.copy(alpha = 0.3f) else Color.Black.copy(alpha = 0.3f),
                                        shape = CircleShape
                                    )
                                    .clickable { showProfileDialog = true }
                            )
                        }
                    },
                    actions = {
                        // Empty actions section
                    }
                )
            },
            bottomBar = {
                if (currentRoute != Screen.Customize.route) {
                    CustomBottomNavigation(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            internalNavController.navigate(route) {
                                popUpTo(internalNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        language = appLanguage
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                internalNavController,
                startDestination = Screen.Dashboard.route,
                Modifier
                    .padding(innerPadding)
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { _, dragAmount ->
                            when {
                                !drawerState.isOpen && dragAmount > 0 -> {
                                    // Swipe right to open drawer
                                    scope.launch { drawerState.open() }
                                }
                                drawerState.isOpen && dragAmount < 0 -> {
                                    // Swipe left to close drawer
                                    scope.launch { drawerState.close() }
                                }
                            }
                        }
                    }
            ) {
                composable(Screen.Dashboard.route) { DashboardScreen(internalNavController, messViewModel, friedFineViewModel, mainViewModel, appLanguage) }
                composable(Screen.Members.route) { MembersScreen(messViewModel, appLanguage) { internalNavController.popBackStack() } }
                composable(Screen.Meals.route) { MealsScreen(messViewModel, appLanguage, internalNavController) }
                composable("guest_meal") { 
                    GuestMealScreen(
                        viewModel = messViewModel,
                        language = appLanguage,
                        onNavigateBack = { internalNavController.popBackStack() }
                    )
                }
                composable(Screen.Expenses.route) { ExpensesScreen(messViewModel, appLanguage, internalNavController) }
                composable(Screen.Payments.route) { PaymentsScreen(messViewModel, appLanguage) }
                composable(Screen.Summary.route) { SummaryScreen(messViewModel, appLanguage) }
                composable(Screen.FriedFine.route) { FriedFineScreen(friedFineViewModel, appLanguage) }
                composable(Screen.Settings.route) { SettingsScreen(mainViewModel, appLanguage) }
                composable(Screen.Notifications.route) { NotificationsScreen(mainViewModel, appLanguage) }
                composable(Screen.Customize.route) { CustomizeScreen(mainViewModel) { internalNavController.popBackStack() } }
                composable(Screen.ShopDue.route) { ShopDueScreen(messViewModel, appLanguage, internalNavController) }
                composable(Screen.DashboardCustomize.route) { DashboardCustomizeScreen(mainViewModel) { internalNavController.popBackStack() } }
            }
        }

        // Profile Dialog
        if (showProfileDialog) {
            ProfileDialog(
                isUserLoggedIn = uiState.isUserLoggedIn,
                onDismiss = { showProfileDialog = false },
                onNavigateToProfile = {
                    showProfileDialog = false
                    externalNavController.navigate("profile") {
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onLogout = {
                    showProfileDialog = false
                    mainViewModel.logout()
                    externalNavController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onLogin = {
                    showProfileDialog = false
                    externalNavController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                language = appLanguage,
                savedLogoUri = savedLogoUri,
                logoRefreshTrigger = logoRefreshTrigger
            )
        }
    }
}
