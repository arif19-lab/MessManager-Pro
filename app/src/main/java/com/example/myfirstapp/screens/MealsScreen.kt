package com.example.myfirstapp.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myfirstapp.data.entity.Meal
import com.example.myfirstapp.data.entity.Member
import com.example.myfirstapp.utils.AppStrings
import com.example.myfirstapp.viewmodel.MessViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealsScreen(viewModel: MessViewModel, language: String, navController: androidx.navigation.NavController? = null) {
    val members by viewModel.allMembers.collectAsState()
    
    // Using ViewModel's cached state instead of local state
    val selectedDate by viewModel.selectedDate.collectAsState()
    val currentMeals by viewModel.currentDayMeals.collectAsState()
    val totalMeals by viewModel.currentDayTotalMeals.collectAsState()
    
    // Calculate how many members have meal entries for the SELECTED date
    val membersWithMealEntries by remember {
        derivedStateOf {
            currentMeals.filter { meal ->
                meal.breakfast > 0 || meal.lunch > 0 || meal.dinner > 0 // Only count if they have any meal
            }.distinctBy { it.memberId }.size // Ensure unique member count
        }
    }
    val totalMembers = members.size

    var showDatePicker by remember { mutableStateOf(false) }

    // Check if all members have full meals for the day - Fixed logic
    val areAllFull by remember {
        derivedStateOf {
            members.isNotEmpty() && members.all { member ->
                val meal = currentMeals.find { it.memberId == member.id }
                meal != null && meal.breakfast > 0 && meal.lunch > 0 && meal.dinner > 0
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    // Empty title to center the navigation icon and actions
                    Box(modifier = Modifier.fillMaxWidth()) {}
                },
                navigationIcon = {
                    // Meal entries count on the left side
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .width(120.dp)
                            .height(50.dp),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (membersWithMealEntries == totalMembers && totalMembers > 0) 
                                Color(0xFF228B22) else Color(0xFFCD5C5C)
                        ),
                        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.3f))
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$membersWithMealEntries/$totalMembers",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (membersWithMealEntries == totalMembers && totalMembers > 0) Color.White else Color.White,
                                maxLines = 1
                            )
                        }
                    }
                },
                actions = {
                    // Total meals display on the right side with same style as mark/unmark button
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .width(120.dp)
                            .height(50.dp),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Black),
                        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.3f))
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${AppStrings.get("total", language)} = ${AppStrings.formatMealCount(totalMeals)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Date Selector + Guest Button + Mark All Button in one row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Compact Date Selector Card - Left side, smaller box
                Card(
                    modifier = Modifier
                        .width(120.dp) // Reduced width to make space for guest button
                        .height(50.dp), // Match height of other buttons
                    shape = RoundedCornerShape(20.dp), // Match corner radius of other buttons
                    colors = CardDefaults.cardColors(containerColor = Color.Black),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(2.dp, Color.White.copy(alpha = 0.3f)), // Add border to match other buttons
                    onClick = { showDatePicker = !showDatePicker }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize() // Fill the parent card
                            .padding(horizontal = 8.dp), // Reduce padding for a more compact look
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(selectedDate)),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White, // Changed to white for contrast on black background
                                maxLines = 1,
                                fontSize = 16.sp // Smaller font
                            )
                        }
                        Row {
                            Icon(
                                imageVector = if (showDatePicker) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = Color.White, // Changed to white for contrast on black background
                                modifier = Modifier.size(18.dp) // Bigger icon
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                    }
                }

                // Guest Button - Center
                Card(
                    modifier = Modifier
                        .width(140.dp)
                        .height(50.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Transparent // Transparent background
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)),
                    onClick = {
                        navController?.navigate("guest_meal")
                    }
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Guest Meal",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            fontSize = 16.sp

                        )
                    }
                }

                // Spacer to push the mark button to the right
                Spacer(modifier = Modifier.weight(1f))

                // Mark All Button - Right side, smaller box with black background
                Card(
                    modifier = Modifier
                        .width(120.dp) // Reduced width
                        .height(50.dp), // Match height of other buttons
                    shape = RoundedCornerShape(20.dp), // Match corner radius of other buttons
                    colors = CardDefaults.cardColors(
                        containerColor = if (areAllFull) Color(0xFF228B22) else Color(0xFFCD5C5C)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(2.dp, Color.White.copy(alpha = 0.3f)), // White border for contrast
                    onClick = {
                        if (areAllFull) {
                            // Unmark All
                            val mealsToUpdate = members.map { member ->
                                val existingMeal = currentMeals.find { it.memberId == member.id }
                                Meal(
                                    id = existingMeal?.id ?: UUID.randomUUID().toString(),
                                    memberId = member.id,
                                    date = selectedDate,
                                    breakfast = 0.0,
                                    lunch = 0.0,
                                    dinner = 0.0
                                )
                            }
                            viewModel.addMeals(mealsToUpdate)
                        } else {
                            // Mark All Full Day
                            val mealsToInsert = members.map { member ->
                                val existingMeal = currentMeals.find { it.memberId == member.id }
                                Meal(
                                    id = existingMeal?.id ?: UUID.randomUUID().toString(),
                                    memberId = member.id,
                                    date = selectedDate,
                                    breakfast = 1.0,
                                    lunch = 1.0,
                                    dinner = 1.0
                                )
                            }
                            viewModel.addMeals(mealsToInsert)
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            if (areAllFull) Icons.Default.Clear else Icons.Default.DoneAll,
                            contentDescription = null,
                            tint = if (areAllFull) Color.White else Color.White, // Changed to white for contrast on black background
                            modifier = Modifier.size(14.dp) // Smaller icon
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (areAllFull) AppStrings.get("unmark_all", language) else AppStrings.get("mark_all", language),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (areAllFull) Color.White else Color.White,
                            fontSize = 10.sp, // Smaller font for Bengali text
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Embedded Calendar
            if (showDatePicker) {
                // Convert Local Date to UTC Midnight for DatePicker
                val utcDate = convertLocalToUtcMidnight(selectedDate)
                val datePickerState = rememberDatePickerState(initialSelectedDateMillis = utcDate)
                
                // Sync changes instantly
                LaunchedEffect(datePickerState.selectedDateMillis) {
                    datePickerState.selectedDateMillis?.let { utcTimestamp ->
                        // Convert UTC selection back to Local Date
                        val newDate = convertUtcToLocalMidnight(utcTimestamp)
                        if (newDate != selectedDate) {
                            viewModel.setSelectedDate(newDate)
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    DatePicker(
                        state = datePickerState,
                        title = null,
                        headline = null,
                        showModeToggle = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Members List
            if (members.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = AppStrings.get("no_members", language),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    itemsIndexed(members) { index: Int, member: Member ->
                        // Lookup optimized as list is small, or could be optimized further with a map if needed
                        val meal = currentMeals.find { it.memberId == member.id }
                        MealEntryCard(
                            index = index,
                            member = member,
                            meal = meal,
                            onUpdate = { updatedMeal ->
                                viewModel.addMeal(updatedMeal.copy(date = selectedDate))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MealEntryCard(
    index: Int,
    member: Member,
    meal: Meal?,
    onUpdate: (Meal) -> Unit
) {
    val mealId = meal?.id ?: UUID.randomUUID().toString()
    val breakfast = meal?.breakfast ?: 0.0
    val lunch = meal?.lunch ?: 0.0
    val dinner = meal?.dinner ?: 0.0
    val total = breakfast + lunch + dinner
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isSystemInDarkTheme()) {
                // Dark mode: Alternate White/Blue with reduced opacity
                if (index % 2 == 0) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
            } else {
                // Light mode: Alternate Black/Blue with reduced opacity
                if (index % 2 == 0) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Member avatar (ICON) - LEFTMOST
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = member.name.take(1).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            
            // Member name in a border box (UNIFORM WIDTH)
            Box(
                modifier = Modifier
                    .width(120.dp)  // Fixed width for uniformity
                    .border(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = member.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis  // Handle long names
                )
            }
            
            // Spacer to push name box left (CONTENT-WIDTH behavior)
            Spacer(modifier = Modifier.weight(1f, fill = false))
            
            // Meal checkboxes - compact
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // All Button (LEFTMOST) - Smaller box
                Card(
                    modifier = Modifier
                        .size(28.dp) // Smaller size
                        .clickable {
                            // Set all meals to 1.0 if any is 0, else set all to 0
                            val newValue = if (breakfast > 0 || lunch > 0 || dinner > 0) 0.0 else 1.0
                            onUpdate(Meal(id = mealId, memberId = member.id, date = 0L, breakfast = newValue, lunch = newValue, dinner = newValue))
                        },
                    shape = RoundedCornerShape(6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (breakfast > 0 && lunch > 0 && dinner > 0) 
                            MaterialTheme.colorScheme.primary 
                        else 
                            MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "All",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (breakfast > 0 && lunch > 0 && dinner > 0) 
                                MaterialTheme.colorScheme.onPrimary 
                            else 
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp // Smaller font
                        )
                    }
                }
                    
                // Breakfast
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "B",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Checkbox(
                        checked = breakfast > 0,
                        onCheckedChange = {
                            onUpdate(Meal(id = mealId, memberId = member.id, date = 0L, breakfast = if (it) 1.0 else 0.0, lunch = lunch, dinner = dinner))
                        },
                        modifier = Modifier.size(28.dp) // Smaller size
                    )
                }
                    
                // Lunch
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "L",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Checkbox(
                        checked = lunch > 0,
                        onCheckedChange = {
                            onUpdate(Meal(id = mealId, memberId = member.id, date = 0L, breakfast = breakfast, lunch = if (it) 1.0 else 0.0, dinner = dinner))
                        },
                        modifier = Modifier.size(28.dp) // Smaller size
                    )
                }
                    
                // Dinner
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "D",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Checkbox(
                        checked = dinner > 0,
                        onCheckedChange = {
                            onUpdate(Meal(id = mealId, memberId = member.id, date = 0L, breakfast = breakfast, lunch = lunch, dinner = if (it) 1.0 else 0.0))
                        },
                        modifier = Modifier.size(28.dp) // Smaller size
                    )
                }
            }

            // Total badge - compact
            Box(
                modifier = Modifier
                    .background(
                        color = if (total > 0) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = AppStrings.formatMealCount(total),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (total > 0) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun MealToggleButton(
    label: String,
    isSelected: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable { onToggle(!isSelected) }
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .widthIn(min = 60.dp), // Ensure consistent width
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
            if (isSelected) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// Helper Functions

// Convert UTC Timestamp (from DatePicker) to Local Midnight Timestamp (for DB)
fun convertUtcToLocalMidnight(utcTimestamp: Long): Long {
    val utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    utcCalendar.timeInMillis = utcTimestamp
    val year = utcCalendar.get(Calendar.YEAR)
    val month = utcCalendar.get(Calendar.MONTH)
    val day = utcCalendar.get(Calendar.DAY_OF_MONTH)

    val localCalendar = Calendar.getInstance()
    localCalendar.clear()
    localCalendar.set(year, month, day, 0, 0, 0)
    localCalendar.set(Calendar.MILLISECOND, 0)
    return localCalendar.timeInMillis
}

// Convert Local Midnight Timestamp (from DB/ViewModel) to UTC Timestamp (for DatePicker)
fun convertLocalToUtcMidnight(localTimestamp: Long): Long {
    val localCalendar = Calendar.getInstance()
    localCalendar.timeInMillis = localTimestamp
    val year = localCalendar.get(Calendar.YEAR)
    val month = localCalendar.get(Calendar.MONTH)
    val day = localCalendar.get(Calendar.DAY_OF_MONTH)

    val utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    utcCalendar.clear()
    utcCalendar.set(year, month, day, 0, 0, 0)
    utcCalendar.set(Calendar.MILLISECOND, 0)
    return utcCalendar.timeInMillis
}
