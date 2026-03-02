package com.example.myfirstapp.screens

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myfirstapp.utils.AppStrings
import com.example.myfirstapp.viewmodel.MemberReport
import com.example.myfirstapp.viewmodel.MessViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(viewModel: MessViewModel, language: String) {
    var showCycleMenu by remember { mutableStateOf(false) }
    
    val allCycles by viewModel.allCycles.collectAsState()
    val selectedCycleId by viewModel.selectedCycleId.collectAsState()
    
    // Current Cycle Data
    val currentTotalExpenses by viewModel.totalExpensesAll.collectAsState()
    val currentTotalMeals by viewModel.totalMealsAll.collectAsState()
    val currentTotalPayments by viewModel.totalPaymentsAll.collectAsState()
    val currentCostPerMeal by viewModel.costPerMealAll.collectAsState()
    val currentMemberReports by viewModel.memberReports.collectAsState()
    val currentTotalReceivables by viewModel.totalReceivables.collectAsState()
    val currentTotalPayables by viewModel.totalPayables.collectAsState()
    
    // Selected Cycle Data
    val selectedTotalExpenses by viewModel.selectedCycleTotalExpenses.collectAsState()
    val selectedTotalMeals by viewModel.selectedCycleTotalMeals.collectAsState()
    val selectedTotalPayments by viewModel.selectedCycleTotalPayments.collectAsState()
    val selectedCostPerMeal by viewModel.selectedCycleCostPerMeal.collectAsState()
    val selectedMemberReports by viewModel.selectedCycleMemberReports.collectAsState()
    val selectedTotalReceivables by viewModel.selectedCycleTotalReceivables.collectAsState()
    val selectedTotalPayables by viewModel.selectedCycleTotalPayables.collectAsState()
    
    // Use selected cycle data if a cycle is selected, otherwise use current
    val isCurrentCycle = selectedCycleId == null
    val totalExpenses = if (isCurrentCycle) currentTotalExpenses else selectedTotalExpenses
    val totalMeals = if (isCurrentCycle) currentTotalMeals else selectedTotalMeals
    val totalPayments = if (isCurrentCycle) currentTotalPayments else selectedTotalPayments
    val costPerMeal = if (isCurrentCycle) currentCostPerMeal else selectedCostPerMeal
    val memberReports = if (isCurrentCycle) currentMemberReports else selectedMemberReports
    val totalReceivables = if (isCurrentCycle) currentTotalReceivables else selectedTotalReceivables
    val totalPayables = if (isCurrentCycle) currentTotalPayables else selectedTotalPayables
    
    val selectedCycle = allCycles.find { it.id == selectedCycleId }
    val currentCycle = allCycles.firstOrNull { !it.isClosed }

    // PDF Generation Launcher
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf"),
        onResult = { uri ->
            uri?.let {
                generatePdf(
                    context = context,
                    uri = it,
                    monthName = "Current Cycle",
                    mealRate = costPerMeal,
                    totalMeals = totalMeals,
                    totalExpenses = totalExpenses,
                    receivables = totalReceivables,
                    payables = totalPayables,
                    reports = memberReports,
                    language = language
                )
            }
        }
    )

    // Close Cycle Confirmation Dialog
    var showCloseDialog by remember { mutableStateOf(false) }

    if (showCloseDialog) {
        AlertDialog(
            onDismissRequest = { showCloseDialog = false },
            title = { Text(AppStrings.get("confirm_close_cycle", language)) },
            text = { Text(AppStrings.get("close_cycle_message", language)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.closeCurrentCycle()
                    showCloseDialog = false
                }) {
                    Text(AppStrings.get("yes_close", language), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCloseDialog = false }) {
                    Text(AppStrings.get("no", language))
                }
            }
        )
    }


    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    // Empty title to center the navigation icon and actions
                    Box(modifier = Modifier.fillMaxWidth()) {}
                },
                navigationIcon = {
                    Box {
                        Card(
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .width(140.dp)
                                .height(50.dp)
                                .clickable { showCycleMenu = true },
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isCurrentCycle) 
                                        AppStrings.get("current_cycle", language) 
                                    else 
                                        "${AppStrings.get("cycle", language)} ${selectedCycle?.cycleNumber ?: ""}",
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = if (showCycleMenu) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Dropdown",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        
                        androidx.compose.material3.DropdownMenu(
                            expanded = showCycleMenu,
                            onDismissRequest = { showCycleMenu = false },
                            modifier = Modifier.width(140.dp)
                        ) {
                            // Current Cycle
                            currentCycle?.let {
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text(AppStrings.get("current_cycle", language)) },
                                    onClick = {
                                        viewModel.selectCycle(null)
                                        showCycleMenu = false
                                    }
                                )
                            }
                            
                            // Closed Cycles
                            allCycles.filter { it.isClosed }.forEach { cycle ->
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text("${AppStrings.get("cycle", language)} ${cycle.cycleNumber}") },
                                    onClick = {
                                        viewModel.selectCycle(cycle.id)
                                        showCycleMenu = false
                                    }
                                )
                            }
                        }
                    }
                },
                actions = {
                    Row {
                        // Close Cycle button - only show for current cycle
                        if (isCurrentCycle) {
                            Card(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp, vertical = 12.dp)
                                    .width(110.dp)
                                    .height(44.dp)
                                    .clickable {
                                        showCloseDialog = true
                                    },
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.8f)),
                                border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Close Cycle",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = AppStrings.get("close_meal", language),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Download PDF button - smaller
                        Card(
                            modifier = Modifier
                                .padding(horizontal = 4.dp, vertical = 12.dp)
                                .width(100.dp)
                                .height(44.dp)
                                .clickable {
                                    val fileName = "Cycle_Report_${SimpleDateFormat("yyyy_MM_dd", Locale.getDefault()).format(System.currentTimeMillis())}.pdf"
                                    launcher.launch(fileName)
                                },
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Black),
                            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.Download,
                                    contentDescription = "Download PDF",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = AppStrings.get("pdf", language),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                    navigationIconContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // Stylish Summary Cards
            item {
                 SummaryCardsSection(
                     costPerMeal = costPerMeal,
                     totalMeals = totalMeals,
                     totalPayments = totalPayments,
                     totalExpenses = totalExpenses,
                     totalReceivables = totalReceivables,
                     totalPayables = totalPayables,
                     language = language
                 )
            }

            // Table View (Monthly Summary) - Redesigned with modern styling
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(vertical = 16.dp)) {
                        Text(
                            text = AppStrings.get("current cycle report", language),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(bottom = 16.dp)
                        )

                        // Excel-style table
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            TableHeader(language)
                            
                            // Replaced manual forEach loop with lightweight efficient rendering
                            // Since this is inside a LazyColumn item, we shouldn't use another LazyColumn
                            // Instead we render rows directly but efficiently
                            memberReports.forEach { report ->
                                MemberReportRow(report)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryCardsSection(
    costPerMeal: Double,
    totalMeals: Double,
    totalPayments: Double,
    totalExpenses: Double,
    totalReceivables: Double,
    totalPayables: Double,
    language: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // First row: Current Meal Rate | Total Meals
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AnimatedStatCard(
                title = AppStrings.get("meal_rate", language),
                value = String.format(Locale.getDefault(), "%.2f", costPerMeal),
                cardIndex = 1,
                modifier = Modifier
                    .height(140.dp)
                    .weight(1f)
            )
            
            SmallSummaryCard(
                title = AppStrings.get("total_meals", language),
                value = AppStrings.formatMealCount(totalMeals),
                cardIndex = 2,
                modifier = Modifier
                    .height(140.dp)
                    .weight(1f)
            )
        }
        
        // Second row: Total Payment | Total Cost
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AnimatedStatCard(
                title = AppStrings.get("total_payments", language),
                value = String.format(Locale.getDefault(), "%.0f", totalPayments),
                cardIndex = 3,
                modifier = Modifier
                    .height(140.dp)
                    .weight(1f)
            )
            
            SmallSummaryCard(
                title = AppStrings.get("total_cost", language),
                value = String.format(Locale.getDefault(), "%.0f", totalExpenses),
                cardIndex = 4,
                modifier = Modifier
                    .height(140.dp)
                    .weight(1f)
            )
        }
        
        // Third row: Receivables | Payables
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SmallSummaryCard(
                title = AppStrings.get("receivables", language),
                value = String.format(Locale.getDefault(), "%.0f", totalReceivables),
                cardIndex = 5,
                modifier = Modifier
                    .height(140.dp)
                    .weight(1f)
            )

            SmallSummaryCard(
                title = AppStrings.get("payables", language),
                value = String.format(Locale.getDefault(), "%.0f", totalPayables),
                cardIndex = 6,
                modifier = Modifier
                    .height(140.dp)
                    .weight(1f)
            )
        }
    }
}

@Composable
fun TableHeader(language: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF217346)) // Excel green header
            .border(1.dp, Color.Black),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HeaderCell(text = AppStrings.get("member", language), weight = 2f)
        HeaderCell(text = AppStrings.get("meals", language), weight = 1f)
        HeaderCell(text = AppStrings.get("bill", language), weight = 1f)
        HeaderCell(text = AppStrings.get("paid", language), weight = 1f)
        HeaderCell(text = AppStrings.get("due", language), weight = 1f)
    }
}

@Composable
fun RowScope.HeaderCell(text: String, weight: Float) {
    Box(
        modifier = Modifier
            .weight(weight)
            .border(0.5.dp, Color.Black)
            .padding(horizontal = 8.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = if (weight == 2f) TextAlign.Start else TextAlign.Center,
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun MemberReportRow(report: MemberReport) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .border(1.dp, Color.Black),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Member Name Cell
        Box(
            modifier = Modifier
                .weight(2f)
                .border(0.5.dp, Color.Black)
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            Text(
                text = report.member.name,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                color = Color.Black
            )
        }

        // Meals Count Cell
        DataCell(text = String.format(Locale.getDefault(), "%.0f", report.meals))

        // Bill Amount Cell
        DataCell(text = String.format(Locale.getDefault(), "%.0f", report.totalBill))

        // Paid Amount Cell
        DataCell(text = String.format(Locale.getDefault(), "%.0f", report.paid))

        // Due Amount Cell with color coding
        Box(
            modifier = Modifier
                .weight(1f)
                .border(0.5.dp, Color.Black)
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            val dueColor = if (report.due > 0)
                Color.Red // Red for amounts owed
            else
                Color(0xFF4CAF50) // Green for amounts overpaid

            Text(
                text = String.format(Locale.getDefault(), "%.0f", kotlin.math.abs(report.due)),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                color = dueColor,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun RowScope.DataCell(text: String) {
    Box(
        modifier = Modifier
            .weight(1f)
            .border(0.5.dp, Color.Black)
            .padding(horizontal = 8.dp, vertical = 12.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = Color.Black,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun SmallSummaryCard(
    title: String,
    value: String,
    cardIndex: Int = 0,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    
    // Define different background colors for each card
    val backgroundColor = when (cardIndex % 9) {
        1 -> Color(0xFFE3F2FD)  // Light Blue
        2 -> Color(0xFFF3E5F5)  // Light Purple
        3 -> Color(0xFFE8F5E8)  // Light Green
        4 -> Color(0xFFFFF3E0)  // Light Orange
        5 -> Color(0xFFFFEBEE)  // Light Red
        6 -> Color(0xFFE0F2F1)  // Light Teal
        7 -> Color(0xFFFBE9E7)  // Light Deep Orange
        8 -> Color(0xFFECEFF1)  // Light Blue Gray
        else -> Color(0xFFE3F2FD)  // Default to Light Blue
    }
    
    // Adjust colors for dark theme
    val adjustedBackgroundColor = if (isDarkTheme) {
        when (cardIndex % 9) {
            1 -> Color(0xFF1565C0)  // Darker Blue
            2 -> Color(0xFF6A1B9A)  // Darker Purple
            3 -> Color(0xFF2E7D32)  // Darker Green
            4 -> Color(0xFFEF6C00)  // Darker Orange
            5 -> Color(0xFFC62828)  // Darker Red
            6 -> Color(0xFF00695C)  // Darker Teal
            7 -> Color(0xFFBF360C)  // Darker Deep Orange
            8 -> Color(0xFF37474F)  // Darker Blue Gray
            else -> Color(0xFF1565C0)  // Default to Darker Blue
        }
    } else {
        backgroundColor
    }
    
    val elevation = remember { Animatable(0f) }
    
    LaunchedEffect(Unit) {
        elevation.animateTo(
            targetValue = 8f,
            animationSpec = tween(durationMillis = 500)
        )
    }
    
    Card(
        modifier = modifier
            .height(140.dp),  // Fixed height for consistency with dashboard cards
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = adjustedBackgroundColor.copy(alpha = if (isDarkTheme) 0.3f else 0.2f)
        ),
        elevation = CardDefaults.cardElevation(elevation.value.toFloat().dp),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Title in a rounded box with border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f), // Reduced opacity for more transparency
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    maxLines = 1
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Value in a rounded box with border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f), // Reduced opacity for more transparency
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                // Determine color based on value type
                val valueColor = when {
                    title.contains("Rate", ignoreCase = true) -> Color(0xFF2196F3)  // Blue for rates
                    title.contains("Meal", ignoreCase = true) -> Color(0xFF4CAF50)   // Green for meals
                    title.contains("Payment", ignoreCase = true) -> Color(0xFF9C27B0) // Purple for payments
                    title.contains("Cost", ignoreCase = true) || title.contains("Expense", ignoreCase = true) -> Color(0xFFFF5722) // Red for costs/expenses
                    title.contains("Receivable", ignoreCase = true) -> Color(0xFF4CAF50) // Green for receivables
                    title.contains("Payable", ignoreCase = true) -> Color(0xFFFF5722)   // Red for payables
                    title.contains("Due", ignoreCase = true) -> Color(0xFFFF5722)      // Red for due amounts
                    else -> MaterialTheme.colorScheme.primary  // Default to primary color
                }
                
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = valueColor,
                        fontSize = 20.sp
                    )
                )
            }
            
            // Spacer to push content to top
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun AnimatedStatCard(
    title: String,
    value: String,
    cardIndex: Int = 0,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = isSystemInDarkTheme()
    
    // Define different background colors for each card
    val backgroundColor = when (cardIndex % 9) {
        1 -> Color(0xFFE3F2FD)  // Light Blue
        2 -> Color(0xFFF3E5F5)  // Light Purple
        3 -> Color(0xFFE8F5E8)  // Light Green
        4 -> Color(0xFFFFF3E0)  // Light Orange
        5 -> Color(0xFFFFEBEE)  // Light Red
        6 -> Color(0xFFE0F2F1)  // Light Teal
        7 -> Color(0xFFFBE9E7)  // Light Deep Orange
        8 -> Color(0xFFECEFF1)  // Light Blue Gray
        else -> Color(0xFFE3F2FD)  // Default to Light Blue
    }
    
    // Adjust colors for dark theme
    val adjustedBackgroundColor = if (isDarkTheme) {
        when (cardIndex % 9) {
            1 -> Color(0xFF1565C0)  // Darker Blue
            2 -> Color(0xFF6A1B9A)  // Darker Purple
            3 -> Color(0xFF2E7D32)  // Darker Green
            4 -> Color(0xFFEF6C00)  // Darker Orange
            5 -> Color(0xFFC62828)  // Darker Red
            6 -> Color(0xFF00695C)  // Darker Teal
            7 -> Color(0xFFBF360C)  // Darker Deep Orange
            8 -> Color(0xFF37474F)  // Darker Blue Gray
            else -> Color(0xFF1565C0)  // Default to Darker Blue
        }
    } else {
        backgroundColor
    }
    
    val elevation = remember { Animatable(0f) }
    
    LaunchedEffect(Unit) {
        elevation.animateTo(
            targetValue = 8f,
            animationSpec = tween(durationMillis = 500)
        )
    }
    
    Card(
        modifier = modifier
            .height(140.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = adjustedBackgroundColor.copy(alpha = if (isDarkTheme) 0.3f else 0.2f)
        ),
        elevation = CardDefaults.cardElevation(elevation.value.toFloat().dp),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Title in a rounded box with border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f), // Reduced opacity for more transparency
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    ),
                    maxLines = 1
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Value in a rounded box with border
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f), // Reduced opacity for more transparency
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                // Determine color based on value type
                val valueColor = when {
                    title.contains("Rate", ignoreCase = true) -> Color(0xFF2196F3)  // Blue for rates
                    title.contains("Meal", ignoreCase = true) -> Color(0xFF4CAF50)   // Green for meals
                    title.contains("Payment", ignoreCase = true) -> Color(0xFF9C27B0) // Purple for payments
                    title.contains("Cost", ignoreCase = true) || title.contains("Expense", ignoreCase = true) -> Color(0xFFFF5722) // Red for costs/expenses
                    title.contains("Receivable", ignoreCase = true) -> Color(0xFF4CAF50) // Green for receivables
                    title.contains("Payable", ignoreCase = true) -> Color(0xFFFF5722)   // Red for payables
                    title.contains("Due", ignoreCase = true) -> Color(0xFFFF5722)      // Red for due amounts
                    else -> MaterialTheme.colorScheme.primary  // Default to primary color
                }
                
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = valueColor,
                        fontSize = 20.sp
                    )
                )
            }
            
            // Spacer to push content to top
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}


@Composable
fun VerticalDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    thickness: Dp = 1.dp
) {
    Box(
        modifier = modifier
            .width(thickness)
            .fillMaxHeight()
            .background(color)
    )
}

private fun generatePdf(
    context: Context,
    uri: android.net.Uri,
    monthName: String,
    mealRate: Double,
    totalMeals: Double,
    totalExpenses: Double,
    receivables: Double,
    payables: Double,
    reports: List<MemberReport>,
    language: String
) {
    try {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 1000, 1).create() // Increased height from 842 to 1000
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint()
        
        // Colors
        val primaryColor = android.graphics.Color.rgb(103, 80, 164) 
        val textColor = android.graphics.Color.BLACK
        val greenColor = android.graphics.Color.rgb(76, 175, 80)
        val redColor = android.graphics.Color.rgb(244, 67, 54)
        val blueColor = android.graphics.Color.rgb(33, 150, 243)
        val orangeColor = android.graphics.Color.rgb(255, 152, 0)

        // Fonts
        val titlePaint = Paint().apply {
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            color = textColor
        }
        val subtitlePaint = Paint().apply {
             textSize = 14f
             color = android.graphics.Color.GRAY
             textAlign = Paint.Align.CENTER
        }
        
        val cardTitlePaint = Paint().apply {
            textSize = 10f
            color = android.graphics.Color.DKGRAY
        }
        val cardValuePaint = Paint().apply {
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = textColor
        }
        
        val tableHeaderPaint = Paint().apply {
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = android.graphics.Color.DKGRAY
        }
        val tableTextPaint = Paint().apply {
            textSize = 11f
            color = textColor
        }
        val tableRightAlignPaint = Paint().apply {
            textSize = 11f
            color = textColor
            textAlign = Paint.Align.RIGHT
        }
        val tableCenterAlignPaint = Paint().apply {
            textSize = 11f
            color = textColor
            textAlign = Paint.Align.CENTER
        }

        var y = 50f

        // 1. Title
        canvas.drawText(AppStrings.get("monthly_report", language), 297.5f, y, titlePaint)
        y += 25f
        canvas.drawText(monthName, 297.5f, y, subtitlePaint)
        y += 40f

        // 2. Summary Section - Matching on-screen card design exactly
        y += 40f
        
        // Helper function to draw cards matching Compose UI style with different background colors
        fun drawSummaryCard(x: Float, y: Float, width: Float, height: Float, title: String, value: String, valueColor: Int = textColor, cardIndex: Int = 0) {
            // Define different background colors for each card (matching Compose UI)
            val backgroundColor = when (cardIndex % 9) {
                1 -> android.graphics.Color.rgb(227, 242, 253)  // Light Blue
                2 -> android.graphics.Color.rgb(243, 229, 245)  // Light Purple
                3 -> android.graphics.Color.rgb(232, 245, 232)  // Light Green
                4 -> android.graphics.Color.rgb(255, 243, 224)  // Light Orange
                5 -> android.graphics.Color.rgb(255, 235, 238)  // Light Red
                6 -> android.graphics.Color.rgb(224, 242, 241)  // Light Teal
                7 -> android.graphics.Color.rgb(251, 233, 231)  // Light Deep Orange
                8 -> android.graphics.Color.rgb(236, 239, 241)  // Light Blue Gray
                else -> android.graphics.Color.rgb(227, 242, 253)  // Default to Light Blue
            }
            
            // Card background with transparency like Compose (alpha = 0.2f for light theme)
            paint.color = android.graphics.Color.argb(51, android.graphics.Color.red(backgroundColor), android.graphics.Color.green(backgroundColor), android.graphics.Color.blue(backgroundColor)) // 0.2f alpha
            paint.style = Paint.Style.FILL
            canvas.drawRoundRect(x, y, x + width, y + height, 20f, 20f, paint)
            
            // Card border like Compose (width = 1.dp, alpha = 0.3f)
            paint.color = android.graphics.Color.argb(76, 0, 0, 0) // Medium transparency black
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            canvas.drawRoundRect(x, y, x + width, y + height, 20f, 20f, paint)
            
            // Title in a rounded box with border like Compose
            val titleBoxLeft = x + 16f
            val titleBoxTop = y + 16f
            val titleBoxRight = x + width - 16f
            val titleBoxBottom = titleBoxTop + 20f
            
            // Title box border
            paint.color = android.graphics.Color.BLACK
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            canvas.drawRoundRect(titleBoxLeft, titleBoxTop, titleBoxRight, titleBoxBottom, 12f, 12f, paint)
            
            // Title text
            paint.style = Paint.Style.FILL
            paint.color = android.graphics.Color.BLACK
            paint.textSize = 10f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(title, titleBoxLeft + 12f, titleBoxTop + 13f, paint)
            
            // Value in a rounded box with border like Compose
            val valueBoxLeft = x + 16f
            val valueBoxTop = titleBoxBottom + 8f
            val valueBoxRight = x + width - 16f
            val valueBoxBottom = valueBoxTop + 28f
            
            // Value box border
            paint.color = android.graphics.Color.BLACK
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            canvas.drawRoundRect(valueBoxLeft, valueBoxTop, valueBoxRight, valueBoxBottom, 12f, 12f, paint)
            
            // Value text
            paint.style = Paint.Style.FILL
            paint.color = valueColor
            paint.textSize = 16f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(value, valueBoxLeft + 12f, valueBoxTop + 18f, paint)
        }
        
        // All cards with same width (smaller than before) and no dollar signs
        val cardWidth = 120f  // Same width for all cards
        val cardHeight = 80f  // Smaller height
        
        // Calculate total payments (sum of all paid amounts)
        val totalPayments = reports.sumOf { it.paid }
        
        // Meal Rate Card (same size as other cards now, no dollar sign)
        drawSummaryCard(40f, y, cardWidth, cardHeight, AppStrings.get("meal_rate", language), String.format(Locale.US, "%.2f", mealRate), primaryColor, 1)

        // Small Stats Cards (same size as meal rate card, no dollar signs)
        val gap = 10f
        val col2 = 40f + cardWidth + gap
        val col3 = col2 + cardWidth + gap
        val col4 = col3 + cardWidth + gap

        drawSummaryCard(col2, y, cardWidth, cardHeight, AppStrings.get("total_meals", language), AppStrings.formatMealCount(totalMeals), blueColor, 2)
        drawSummaryCard(col3, y, cardWidth, cardHeight, AppStrings.get("total_cost", language), String.format(Locale.US, "%.0f", totalExpenses), orangeColor, 3)
        drawSummaryCard(col4, y, cardWidth, cardHeight, AppStrings.get("total_payments", language), String.format(Locale.US, "%.0f", totalPayments), greenColor, 4)
        y += cardHeight + 20f // Move to next row

        drawSummaryCard(40f, y, cardWidth, cardHeight, AppStrings.get("receivables", language), String.format(Locale.US, "%.0f", receivables), greenColor, 5)
        drawSummaryCard(col2, y, cardWidth, cardHeight, AppStrings.get("payables", language), String.format(Locale.US, "%.0f", payables), redColor, 6)
        
        y += cardHeight + 40f // Increased spacing for table

        // 3. Excel-style Table View - Matching on-screen Excel sheet style
        // Define column positions to match Excel table weights
        // Member: weight 2, Meals: weight 1, Bill: weight 1, Paid: weight 1, Due: weight 1
        // Total weight = 2 + 1 + 1 + 1 + 1 = 6
        val totalWidth = 515f // 555f - 40f
        val memberWidth = (2f / 6f) * totalWidth
        val columnWidth = (1f / 6f) * totalWidth

        val xMemberStart = 40f
        val xMemberEnd = xMemberStart + memberWidth
        val xMealsStart = xMemberEnd
        val xMealsEnd = xMealsStart + columnWidth
        val xBillStart = xMealsEnd
        val xBillEnd = xBillStart + columnWidth
        val xPaidStart = xBillEnd
        val xPaidEnd = xPaidStart + columnWidth
        val xDueStart = xPaidEnd
        val xDueEnd = xDueStart + columnWidth

        // Draw Excel-style header with green background
        paint.color = android.graphics.Color.rgb(33, 115, 70) // Excel green header
        paint.style = Paint.Style.FILL
        canvas.drawRect(40f, y - 10f, 555f, y + 15f, paint)

        // Header border
        paint.color = android.graphics.Color.BLACK
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        canvas.drawRect(40f, y - 10f, 555f, y + 15f, paint)

        // Draw column headers with white text - perfectly centered
        val headerPaint = Paint(tableHeaderPaint).apply {
            color = android.graphics.Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = 9f // Slightly smaller for better fit
        }

        // Member header - centered in its box
        canvas.drawText(AppStrings.get("member", language), (xMemberStart + xMemberEnd) / 2, y + 5f, headerPaint)

        // Meals header - centered in its box
        canvas.drawText(AppStrings.get("meals", language), (xMealsStart + xMealsEnd) / 2, y + 5f, headerPaint)

        // Bill header - centered in its box
        canvas.drawText(AppStrings.get("bill", language), (xBillStart + xBillEnd) / 2, y + 5f, headerPaint)

        // Paid header - centered in its box
        canvas.drawText(AppStrings.get("paid", language), (xPaidStart + xPaidEnd) / 2, y + 5f, headerPaint)

        // Due header - centered in its box
        canvas.drawText(AppStrings.get("due", language), (xDueStart + xDueEnd) / 2, y + 5f, headerPaint)

        // Draw vertical dividers for header
        paint.color = android.graphics.Color.BLACK
        paint.strokeWidth = 0.5f
        canvas.drawLine(xMemberEnd, y - 10f, xMemberEnd, y + 15f, paint)
        canvas.drawLine(xMealsEnd, y - 10f, xMealsEnd, y + 15f, paint)
        canvas.drawLine(xBillEnd, y - 10f, xBillEnd, y + 15f, paint)
        canvas.drawLine(xPaidEnd, y - 10f, xPaidEnd, y + 15f, paint)

        y += 25f

        // Data rows with Excel-style white background and borders
        for (report in reports) {
            if (y > 950) break // Increased cutoff from 800 to 950 to match new page height

            // Row background (white)
            paint.color = android.graphics.Color.WHITE
            paint.style = Paint.Style.FILL
            canvas.drawRect(40f, y - 15f, 555f, y + 10f, paint)

            // Row border
            paint.color = android.graphics.Color.BLACK
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            canvas.drawRect(40f, y - 15f, 555f, y + 10f, paint)

            // Member name - left aligned, black text
            val memberPaint = Paint(tableTextPaint).apply {
                color = android.graphics.Color.BLACK
                textAlign = Paint.Align.LEFT
            }
            canvas.drawText(report.member.name, xMemberStart + 8f, y, memberPaint)

            // Meals count - center aligned, black text
            val mealsPaint = Paint(tableCenterAlignPaint).apply {
                color = android.graphics.Color.BLACK
            }
            val mealsValue = String.format(Locale.US, "%.0f", report.meals)
            canvas.drawText(mealsValue, (xMealsStart + xMealsEnd) / 2, y, mealsPaint)

            // Bill amount - center aligned, black text
            val billPaint = Paint(tableCenterAlignPaint).apply {
                color = android.graphics.Color.BLACK
            }
            val billValue = String.format(Locale.US, "%.0f", report.totalBill)
            canvas.drawText(billValue, (xBillStart + xBillEnd) / 2, y, billPaint)

            // Paid amount - center aligned, black text
            val paidPaint = Paint(tableCenterAlignPaint).apply {
                color = android.graphics.Color.BLACK
            }
            val paidValue = String.format(Locale.US, "%.0f", report.paid)
            canvas.drawText(paidValue, (xPaidStart + xPaidEnd) / 2, y, paidPaint)

            // Due amount - center aligned with color coding
            val dueValue = String.format(Locale.US, "%.0f", kotlin.math.abs(report.due))
            val duePaint = Paint(tableCenterAlignPaint).apply {
                color = if (report.due > 0) android.graphics.Color.RED else android.graphics.Color.rgb(76, 175, 80)
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText(dueValue, (xDueStart + xDueEnd) / 2, y, duePaint)

            // Draw vertical dividers for data rows
            paint.color = android.graphics.Color.BLACK
            paint.strokeWidth = 0.5f
            canvas.drawLine(xMemberEnd, y - 15f, xMemberEnd, y + 10f, paint)
            canvas.drawLine(xMealsEnd, y - 15f, xMealsEnd, y + 10f, paint)
            canvas.drawLine(xBillEnd, y - 15f, xBillEnd, y + 10f, paint)
            canvas.drawLine(xPaidEnd, y - 15f, xPaidEnd, y + 10f, paint)

            y += 20f // Reduced spacing between rows
        }

        pdfDocument.finishPage(page)
        
        context.contentResolver.openOutputStream(uri)?.use {
            pdfDocument.writeTo(it)
        }
        pdfDocument.close()
        Toast.makeText(context, AppStrings.get("pdf_saved", language), Toast.LENGTH_LONG).show()
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "${AppStrings.get("pdf_error", language)} ${e.message}", Toast.LENGTH_LONG).show()
    }
}
