package com.example.myfirstapp.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.myfirstapp.components.AdBanner
import com.example.myfirstapp.data.DashboardStatItemData
import com.example.myfirstapp.ui.theme.DashboardColors
import com.example.myfirstapp.utils.AppStrings
import com.example.myfirstapp.viewmodel.MainViewModel
import com.example.myfirstapp.viewmodel.MessViewModel
import kotlinx.coroutines.delay

@Composable
fun DashboardScreen(
    navController: NavController,
    messViewModel: MessViewModel,
    friedFineViewModel: com.example.myfirstapp.viewmodel.FriedFineViewModel,
    mainViewModel: MainViewModel,
    language: String
) {
    val isDarkTheme = isSystemInDarkTheme()
    val totalMeals by messViewModel.totalMealsInCurrentCycle.collectAsState()
    val totalExpenses by messViewModel.totalExpensesInCurrentCycle.collectAsState()
    val totalPayments by messViewModel.totalPaymentsInCurrentCycle.collectAsState()
    val activeMembers by messViewModel.activeMembersCount.collectAsState()
    val mealRate by messViewModel.mealRate.collectAsState()
    val currentDayMeals by messViewModel.currentDayTotalMeals.collectAsState()
    val dailyMealEntriesCount by messViewModel.dailyMealEntriesCount.collectAsState()
    val friedFineTotal by friedFineViewModel.totalFriedFine.collectAsState(initial = 0.0)
    val mealBalance = totalPayments - (totalMeals * mealRate)
    val totalShopDue by messViewModel.totalShopDueInCurrentCycle.collectAsState()

    var showCards by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(300)
        showCards = true
    }

    val selectedCards by mainViewModel.dashboardPreferencesRepository.selectedCards.collectAsState(initial = emptyList())

    val allGridStats: List<Pair<DashboardStatItemData, String>> = listOf(
        DashboardStatItemData(AppStrings.get("meal_rate", language), String.format("%.2f৳", mealRate)) to "meal_rate",
        DashboardStatItemData(AppStrings.get("active_members", language), activeMembers.toString(), dailyMealEntriesCount.toString()) to "active_members", // Added daily entries count
        DashboardStatItemData(AppStrings.get("meals_today", language), AppStrings.formatMealCount(currentDayMeals)) to "meals_today",
        DashboardStatItemData(AppStrings.get("total_meals_month", language), AppStrings.formatMealCount(totalMeals)) to "total_meals_month",
        DashboardStatItemData(AppStrings.get("total_expenses_month", language), String.format("%.0f৳", totalExpenses)) to "total_expenses_month",
        DashboardStatItemData(AppStrings.get("total_payments_month", language), String.format("%.0f৳", totalPayments)) to "total_payments_month",
        DashboardStatItemData(AppStrings.get("meal_balance", language), String.format("%.0f৳", mealBalance)) to "meal_balance",
        DashboardStatItemData(AppStrings.get("shop_due", language), String.format("%.0f৳", totalShopDue)) to "shop_due",
        DashboardStatItemData(AppStrings.get("fried_fine_total", language), String.format("%.0f৳", friedFineTotal)) to "fried_fine_total"
    )

    val gridStats: List<DashboardStatItemData> = allGridStats.filter { pair ->
        selectedCards.any { it.id == pair.second && it.isSelected }
    }.map { it.first }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
        ) {
            DashboardHeader(
                title = AppStrings.get("dashboard", language),
                subtitle = AppStrings.get("welcome_to_mess_manager", language)
            )

            Spacer(Modifier.height(10.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                itemsIndexed(gridStats) { index, stat ->
                    SequentialStatCard(stat = stat, cardNumber = index, showCards = showCards, language = language)
                }
                
                // Add AdBanner at the bottom of the grid
                item(span = { GridItemSpan(2) }) {
                    AdBanner(modifier = Modifier.padding(top = 16.dp))
                }
            }
        }
    }
}

@Composable
fun SequentialStatCard(
    stat: DashboardStatItemData,
    cardNumber: Int,
    showCards: Boolean,
    language: String,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    var isVisible by remember { mutableStateOf(false) }
    val scale = remember { Animatable(0.8f) }
    val currentGradient = DashboardColors.getGradient(cardNumber, isDarkTheme)

    LaunchedEffect(showCards) {
        if (showCards) {
            delay(if (cardNumber <= 1) 200L else 200L + (cardNumber * 80L))
            isVisible = true
            scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
        }
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn() + scaleIn(initialScale = 0.8f)
    ) {
        Card(
            modifier = modifier
                .height(140.dp)
                .scale(scale.value)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(20.dp),
                    ambientColor = currentGradient[1]
                ),
            shape = RoundedCornerShape(20.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.linearGradient(colors = currentGradient)
                    )
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.Start
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = stat.title,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            style = TextStyle(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f))
                        ) {
                            // Show "Total" label only for Members card
                            if (stat.secondaryValue != null) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = AppStrings.get("total", language),
                                        style = TextStyle(
                                            fontWeight = FontWeight.Medium,
                                            color = Color.White,
                                            fontSize = 10.sp
                                        )
                                    )
                                    Text(
                                        text = stat.value,
                                        style = TextStyle(
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                            fontSize = 20.sp,
                                            shadow = Shadow(
                                                color = Color.Black.copy(alpha = 0.3f),
                                                offset = Offset(2f, 4f),
                                                blurRadius = 8f
                                            )
                                        )
                                    )
                                }
                            } else {
                                Text(
                                    text = stat.value,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    style = TextStyle(
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        fontSize = 24.sp,
                                        shadow = Shadow(
                                            color = Color.Black.copy(alpha = 0.3f),
                                            offset = Offset(2f, 4f),
                                            blurRadius = 8f
                                        )
                                    )
                                )
                            }
                        }
                        
                        // Show secondary value if available
                        stat.secondaryValue?.let { secondaryValue ->
                            Surface(
                                color = Color.White.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.6f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = AppStrings.get("active", language),
                                        style = TextStyle(
                                            fontWeight = FontWeight.Medium,
                                            color = Color.White,
                                            fontSize = 10.sp
                                        )
                                    )
                                    Text(
                                        text = secondaryValue,
                                        style = TextStyle(
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            fontSize = 20.sp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardHeader(title: String, subtitle: String) {
    val isDarkTheme = isSystemInDarkTheme()
    val headerBg = if (isDarkTheme) Color(0xFF252525) else Color(0xFFBBDEFB)
    val contentColor = if (isDarkTheme) Color.White else Color(0xFF1A1A1A)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .shadow(elevation = if (isDarkTheme) 0.dp else 4.dp, shape = RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = headerBg),
        border = BorderStroke(1.dp, if (isDarkTheme) Color.White.copy(0.1f) else Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Black, fontSize = 24.sp, color = contentColor)
                Text(text = subtitle, fontSize = 12.sp, color = contentColor.copy(alpha = 0.7f), fontWeight = FontWeight.Medium)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(contentColor.copy(alpha = 0.1f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                RealTimeDate(contentColor)
            }
        }
    }
}

@Composable
fun RealTimeDate(textColor: Color) {
    var currentTime by remember { mutableStateOf(java.util.Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            currentTime = java.util.Calendar.getInstance()
        }
    }
    val timeFormat = java.text.SimpleDateFormat("hh:mm:ss a", java.util.Locale.getDefault())
    val dateFormat = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(timeFormat.format(currentTime.time), fontWeight = FontWeight.Bold, color = textColor, fontSize = 16.sp)
        Text(dateFormat.format(currentTime.time), color = textColor.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}