package com.example.myfirstapp.screens

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.myfirstapp.R
import com.example.myfirstapp.utils.AppStrings

// Screen Sealed Class
sealed class Screen(
    val route: String,
    val labelKey: String, // Changed from label to labelKey
    val selectedIconVector: ImageVector? = null,
    val unselectedIconVector: ImageVector? = null,
    val selectedIconDrawable: Int? = null,
    val unselectedIconDrawable: Int? = null,
) {
    // Function to get translated label
    fun getLabel(language: String): String = AppStrings.get(labelKey, language)
    
    object Dashboard : Screen("dashboard", "home", selectedIconDrawable = R.drawable.ic_home, unselectedIconDrawable = R.drawable.ic_home)
    object Members : Screen("members", "people", selectedIconDrawable = R.drawable.ic_members, unselectedIconDrawable = R.drawable.ic_members)
    object Meals : Screen("meals", "meals", selectedIconDrawable = R.drawable.ic_meal, unselectedIconDrawable = R.drawable.ic_meal)
    object Expenses : Screen("expenses", "expenses", selectedIconDrawable = R.drawable.expenses, unselectedIconDrawable = R.drawable.expenses)
    object Payments : Screen("payments", "payments", selectedIconDrawable = R.drawable.payment, unselectedIconDrawable = R.drawable.payment)
    object Summary : Screen("summary", "reports", selectedIconDrawable = R.drawable.reports, unselectedIconDrawable = R.drawable.reports)
    object FriedFine : Screen("friedfine", "fried_fine", selectedIconDrawable = R.drawable.fried_fine, unselectedIconDrawable = R.drawable.fried_fine)
    object Settings : Screen("settings", "settings", selectedIconDrawable = R.drawable.ic_settings, unselectedIconDrawable = R.drawable.ic_settings)
    object Notifications : Screen("notifications", "notifications", selectedIconDrawable = R.drawable.notifications, unselectedIconDrawable = R.drawable.notifications)
    object Customize : Screen("customize", "customize_app", selectedIconDrawable = R.drawable.customize, unselectedIconDrawable = R.drawable.customize)
    object DashboardCustomize : Screen("dashboard_customize", "customize_home", selectedIconDrawable = R.drawable.cusomize_home, unselectedIconDrawable = R.drawable.cusomize_home)
    object ShopDue : Screen("shopdue", "shop_due", selectedIconDrawable = R.drawable.ic_meal, unselectedIconDrawable = R.drawable.ic_meal)
    object Profile : Screen("profile", "my_profile", selectedIconDrawable = R.drawable.myprofile, unselectedIconDrawable = R.drawable.myprofile)
}

val bottomNavItems = listOf(
    Screen.Dashboard,
    Screen.Meals,
    Screen.Members,
    Screen.Settings
)

val menuItems = listOf(
    Screen.Expenses,
    Screen.Payments,
    Screen.Summary,
    Screen.FriedFine
)