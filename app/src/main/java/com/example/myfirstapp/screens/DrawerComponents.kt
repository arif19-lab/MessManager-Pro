package com.example.myfirstapp.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import coil.compose.rememberAsyncImagePainter
import com.example.myfirstapp.R
import com.example.myfirstapp.utils.AppStrings

@Composable
fun DrawerPanelContent(
    savedLogoUri: String?,
    appTitle: String,
    currentRoute: String?,
    navController: NavController,
    onClose: () -> Unit,
    onShowProfileDialog: () -> Unit,
    isDarkTheme: Boolean,
    language: String,
    logoRefreshTrigger: Long
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Scrollable content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Logo and Title in a transparent card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)),
                colors = CardDefaults.cardColors(containerColor = if (isDarkTheme) Color(0xFF3D3D3D) else Color(0xFFF5F5F5))
            ) {
                Column(
                    modifier = Modifier.padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 0.dp)
                ) {
                    // Logo - Use custom logo if available, with proper fallback and cache busting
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
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(
                                width = 2.dp,
                                color = if (isDarkTheme) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.15f),
                                shape = CircleShape
                            )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Title with border on left, right, top only (bottom uses main card border)
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .wrapContentWidth()
                                .border(
                                    width = 2.dp,
                                    color = if (isDarkTheme) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(
                                        topStart = 12.dp,
                                        topEnd = 12.dp,
                                        bottomStart = 0.dp,
                                        bottomEnd = 0.dp
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = appTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Main menu items
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                DrawerMenuGroup(title = AppStrings.get("menu", language), isDarkTheme = isDarkTheme) {
                    menuItems.forEach { screen ->
                        DrawerMenuItem(
                            screen = screen,
                            isSelected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                                onClose()
                            },
                            isDarkTheme = isDarkTheme,
                            language = language
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Options items (moved inside scrollable content)
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                DrawerMenuGroup(title = AppStrings.get("options", language), isDarkTheme = isDarkTheme) {
                    DrawerMenuItem(
                        screen = Screen.Notifications,
                        isSelected = currentRoute == Screen.Notifications.route,
                        onClick = {
                            navController.navigate(Screen.Notifications.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                            onClose()
                        },
                        isDarkTheme = isDarkTheme,
                        language = language
                    )
                    DrawerMenuItem(
                        screen = Screen.Customize,
                        isSelected = currentRoute == Screen.Customize.route,
                        onClick = {
                            navController.navigate(Screen.Customize.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                            onClose()
                        },
                        isDarkTheme = isDarkTheme,
                        language = language
                    )
                    DrawerMenuItem(
                        screen = Screen.DashboardCustomize,
                        isSelected = currentRoute == Screen.DashboardCustomize.route,
                        onClick = {
                            navController.navigate(Screen.DashboardCustomize.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                            onClose()
                        },
                        isDarkTheme = isDarkTheme,
                        language = language
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Version at bottom of scrollable content
            Text(
                text = "v1.0.0",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentWidth(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun DrawerMenuGroup(
    title: String,
    isDarkTheme: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 20.dp, bottom = 8.dp, top = 8.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkTheme) Color(0xFF3D3D3D) else Color(0xFFF5F5F5)
            )
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                content()
            }
        }
    }
}

@Composable
fun DrawerMenuItem(screen: Screen, isSelected: Boolean, onClick: () -> Unit, isDarkTheme: Boolean, language: String) {
    // Remove color animation - use consistent colors
    val contentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
    val indicatorHeight by animateDpAsState(
        targetValue = if (isSelected) 24.dp else 0.dp,
        animationSpec = tween(durationMillis = 300)
    )

    // Define different active colors for each menu item
    val activeBorderColor = when(screen) {
        Screen.Dashboard -> Color(0xFF2196F3)  // Blue
        Screen.Members -> Color(0xFF4CAF50)     // Green
        Screen.Meals -> Color(0xFFFF9800)       // Orange
        Screen.Expenses -> Color(0xFFF44336)    // Red
        Screen.Payments -> Color(0xFF9C27B0)    // Purple
        Screen.Summary -> Color(0xFF00BCD4)     // Cyan
        Screen.FriedFine -> Color(0xFFFF5722)   // Deep Orange
        Screen.Settings -> Color(0xFF607D8B)    // Blue Gray
        Screen.Customize -> Color(0xFF795548)   // Brown
        Screen.DashboardCustomize -> Color(0xFFCDDC39) // Lime
        else -> Color(0xFF8A2BE2)              // Violet (default)
    }

    val idleBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)  // Much more transparent border for subtle appearance

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(20.dp))  // Increased corner radius to match cards
            .clickable(onClick = onClick)
            .background(Color.Transparent)
            .border(
                BorderStroke(
                    1.dp,  // Thinner border for more subtle appearance
                    if (isSelected) activeBorderColor else idleBorderColor  // Violet when active, always visible when idle
                ),
                RoundedCornerShape(20.dp)
            )
            .padding(start = 12.dp, end = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Vertical indicator line on the left side
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(indicatorHeight)
                    .background(if (isSelected) activeBorderColor else Color.Transparent, RoundedCornerShape(2.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Handle icons properly
            if (isSelected) {
                if (screen.selectedIconVector != null) {
                    Icon(
                        imageVector = screen.selectedIconVector!!,
                        contentDescription = screen.getLabel(language),
                        tint = contentColor,
                        modifier = Modifier.size(26.dp)
                    )
                } else if (screen.selectedIconDrawable != null) {
                    Icon(
                        painter = painterResource(id = screen.selectedIconDrawable!!),
                        contentDescription = screen.getLabel(language),
                        tint = contentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            } else {
                if (screen.unselectedIconVector != null) {
                    Icon(
                        imageVector = screen.unselectedIconVector!!,
                        contentDescription = screen.getLabel(language),
                        tint = contentColor,
                        modifier = Modifier.size(26.dp)
                    )
                } else if (screen.unselectedIconDrawable != null) {
                    Icon(
                        painter = painterResource(id = screen.unselectedIconDrawable!!),
                        contentDescription = screen.getLabel(language),
                        tint = contentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = screen.getLabel(language),
                color = contentColor,  // Consistent color
                fontWeight = FontWeight.Medium,  // Consistent weight
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp)
            )

            // Vertical indicator line on the right side
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(indicatorHeight)
                    .background(if (isSelected) activeBorderColor else Color.Transparent, RoundedCornerShape(2.dp))
            )
        }
    }
}