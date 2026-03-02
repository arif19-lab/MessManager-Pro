package com.example.myfirstapp.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myfirstapp.data.entity.FriedFine
import com.example.myfirstapp.ui.components.StaggeredAnimatedItem
import com.example.myfirstapp.utils.AppStrings
import com.example.myfirstapp.viewmodel.FriedFineViewModel
import java.util.UUID

data class MemberFriedFine(
    val memberName: String,
    val amounts: List<Double>,
    val total: Double
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriedFineScreen(friedFineViewModel: FriedFineViewModel, language: String) {
    val friedFines by friedFineViewModel.allFriedFine.collectAsState(initial = emptyList())
    val totalFriedFine by friedFineViewModel.totalFriedFine.collectAsState(initial = 0.0)
    val isLoading by friedFineViewModel.isLoading.collectAsState()
    val error by friedFineViewModel.error.collectAsState()
    val success by friedFineViewModel.success.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var memberName by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
            friedFineViewModel.clearMessages()
        }
    }

    LaunchedEffect(success) {
        success?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
            friedFineViewModel.clearMessages()
        }
    }

    // Group FriedFines by member name and calculate totals
    val memberBreakdowns = friedFines
        .filter { it.memberId.isNotBlank() }
        .groupBy { it.memberId }
        .map { (member, fines) ->
            MemberFriedFine(
                memberName = member,
                amounts = fines.map { it.amount },
                total = fines.sumOf { it.amount }
            )
        }

    val overallTotal = memberBreakdowns.sumOf { it.total }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Box(modifier = Modifier.fillMaxWidth()) {} },
                navigationIcon = {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .width(140.dp)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = AppStrings.get("fried_fine", language),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .width(140.dp)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${AppStrings.get("total", language)} = $overallTotal",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    memberName = ""
                    amount = ""
                    showDialog = true
                },
                containerColor = Color.Black,
                contentColor = Color.White,
                text = {
                    Text(
                        text = AppStrings.get("add_meal_amount", language),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                icon = { },
                modifier = Modifier.border(
                    width = 2.dp,
                    color = Color.White.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp)
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 80.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                memberBreakdowns.forEachIndexed { index, breakdown ->
                    StaggeredAnimatedItem(index = index) {
                        MemberBreakdownCard(
                            memberName = breakdown.memberName,
                            amounts = breakdown.amounts,
                            total = breakdown.total,
                            onAddAmount = { member ->
                                memberName = member
                                amount = ""
                                showDialog = true
                            },
                            onRemoveAmount = { member, amountIndex ->
                                // Find and delete the specific FriedFine
                                val memberFines = friedFines.filter { it.memberId == member }
                                if (amountIndex < memberFines.size) {
                                    friedFineViewModel.deleteFriedFine(memberFines[amountIndex])
                                }
                            },
                            onRemoveMember = { member ->
                                // Delete all FriedFines for this member
                                friedFines.filter { it.memberId == member }
                                    .forEach { friedFineViewModel.deleteFriedFine(it) }
                            },
                            language = language
                        )
                    }
                }

                // Empty state
                if (memberBreakdowns.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            modifier = Modifier
                                .padding(16.dp)
                                .width(140.dp)
                                .height(50.dp),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = AppStrings.get("no_breakdown", language),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddAmountDialog(
            memberName = memberName,
            amount = amount,
            onDismiss = { showDialog = false },
            onMemberChange = { memberName = it },
            onAmountChange = { amount = it },
            onSave = {
                val amountDouble = amount.toDoubleOrNull() ?: 0.0
                val friedFine = FriedFine(
                    id = UUID.randomUUID().toString(),
                    memberId = memberName,
                    amount = amountDouble,
                    reason = "Fried Fine",
                    date = System.currentTimeMillis(),
                    settled = false
                )
                friedFineViewModel.insertFriedFine(friedFine)
                showDialog = false
            },
            language = language
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAmountDialog(
    memberName: String,
    amount: String,
    onDismiss: () -> Unit,
    onMemberChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onSave: () -> Unit,
    language: String
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(AppStrings.get("add_meal_amount", language)) },
        text = {
            Column {
                OutlinedTextField(
                    value = memberName,
                    onValueChange = onMemberChange,
                    label = { Text(AppStrings.get("member_name", language)) },
                    placeholder = { Text(AppStrings.get("enter_member_name", language)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = amount,
                    onValueChange = onAmountChange,
                    label = { Text(AppStrings.get("amount", language)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onSave) {
                Text(AppStrings.get("add", language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.get("cancel", language))
            }
        }
    )
}

@Composable
fun MemberBreakdownCard(
    memberName: String,
    amounts: List<Double>,
    total: Double,
    onAddAmount: (String) -> Unit,
    onRemoveAmount: (String, Int) -> Unit,
    onRemoveMember: (String) -> Unit,
    language: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Member name and total
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$memberName :",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "= $total",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Delete member button
                    IconButton(
                        onClick = { onRemoveMember(memberName) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Remove member",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Amounts as badges with always visible add button
            Column {
                // Always show add button at the top right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left side: "Amounts" label
                    Text(
                        text = AppStrings.get("amounts", language),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Right side: Add button
                    IconButton(
                        onClick = { onAddAmount(memberName) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Add amount",
                        )
                    }
                }

                // Show amounts in a wrapped row using LazyRow for better performance
                if (amounts.isNotEmpty()) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(amounts.size) { index ->
                            val amount = amounts[index]
                            AssistChip(
                                onClick = { onRemoveAmount(memberName, index) },
                                label = { Text(amount.toString()) },
                                trailingIcon = {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Remove",
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }
                } else {
                    // Show "No amounts yet" text when there are no amounts
                    Text(
                        text = AppStrings.get("no_amounts", language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}