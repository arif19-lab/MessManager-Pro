package com.example.myfirstapp.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myfirstapp.data.entity.Member
import com.example.myfirstapp.data.entity.Payment
import com.example.myfirstapp.ui.components.DelayedAnimatedContainer
import com.example.myfirstapp.ui.components.StaggeredAnimatedItem
import com.example.myfirstapp.utils.AppStrings
import com.example.myfirstapp.viewmodel.MessViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsScreen(viewModel: MessViewModel, language: String) {
    val payments by viewModel.allPayments.collectAsState()
    val members by viewModel.allMembers.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var paymentToEdit by remember { mutableStateOf<Payment?>(null) }
    var paymentToDelete by remember { mutableStateOf<Payment?>(null) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    // Empty title to center the navigation icon and actions
                    Box(modifier = Modifier.fillMaxWidth()) {}
                },
                navigationIcon = {
                    // Payments title on the left side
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
                                text = AppStrings.get("payments", language),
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
                    // Total payments display with border box style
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
                                text = "${AppStrings.get("total", language)} = ${payments.sumOf { it.amount }.toInt()}",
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
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color.Black,
                contentColor = Color.White,
                text = {
                    Text(
                        text = AppStrings.get("add payment", language),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                },
                icon = { },
                modifier = Modifier
                    .border(
                        width = 2.dp,
                        color = Color.White.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(16.dp)
                    )
            )
        }
    ) { paddingValues ->
        DelayedAnimatedContainer {
            if (payments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = AppStrings.get("no payments", language),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp)
                        .padding(top = 8.dp, bottom = 80.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    payments.forEachIndexed { index, payment ->
                        val memberName = members.find { it.id == payment.memberId }?.name ?: AppStrings.get("unknown", language)
                        StaggeredAnimatedItem(index = index) {
                            PaymentCard(
                                payment = payment,
                                memberName = memberName,
                                onEdit = { paymentToEdit = payment },
                                onDelete = { paymentToDelete = payment }
                            )
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            PaymentDialog(
                members = members,
                language = language,
                onDismiss = { showAddDialog = false },
                onSave = { memberId, amount, month ->
                    viewModel.addPayment(
                        Payment(
                            id = UUID.randomUUID().toString(),
                            memberId = memberId,
                            amount = amount,
                            month = month,
                            date = System.currentTimeMillis()
                        )
                    )
                    showAddDialog = false
                }
            )
        }

        if (paymentToEdit != null) {
            PaymentDialog(
                members = members,
                language = language,
                initialPayment = paymentToEdit,
                onDismiss = { paymentToEdit = null },
                onSave = { memberId, amount, month ->
                    viewModel.updatePayment(
                        paymentToEdit!!.copy(
                            memberId = memberId,
                            amount = amount,
                            month = month
                        )
                    )
                    paymentToEdit = null
                }
            )
        }

        paymentToDelete?.let { payment ->
            val memberName = members.find { it.id == payment.memberId }?.name ?: AppStrings.get("unknown", language)
            AlertDialog(
                onDismissRequest = { paymentToDelete = null },
                title = { Text(AppStrings.get("confirm_delete", language)) },
                text = { Text("${AppStrings.get("delete_payment_confirm", language)} $memberName?") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deletePayment(payment)
                            paymentToDelete = null
                        },
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text(AppStrings.get("delete", language))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { paymentToDelete = null }) {
                        Text(AppStrings.get("cancel", language))
                    }
                },
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

@Composable
fun PaymentCard(
    payment: Payment,
    memberName: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),  // Reduced corner radius to match expense cards
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)  // Reduced padding to match expense cards
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left side: Avatar with first letter of member name (matching expense card size)
            Box(
                modifier = Modifier
                    .size(40.dp)  // Same size as expense card icon
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = memberName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,  // Appropriate size for 40.dp avatar
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))  // Same spacing as expense card

            // Member name and month
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = memberName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),  // Reduced text size
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))  // Reduced spacer height
                Text(
                    text = payment.month,
                    style = MaterialTheme.typography.bodySmall,  // Reduced text size
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Right side: Amount and buttons
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Amount display with border
                Card(
                    modifier = Modifier.padding(end = 12.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        1.5.dp,
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = String.format("%.0f", payment.amount),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),  // Reduced text size
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)  // Reduced spacing
                ) {
                    // Edit button card
                    Card(
                        modifier = Modifier.size(32.dp),  // Reduced button size
                        shape = RoundedCornerShape(8.dp),  // Reduced corner radius
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            1.5.dp,
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(onClick = onEdit, modifier = Modifier.size(20.dp)) {  // Reduced button size
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(14.dp)  // Reduced icon size
                                )
                            }
                        }
                    }
                    
                    // Delete button card
                    Card(
                        modifier = Modifier.size(32.dp),  // Reduced button size
                        shape = RoundedCornerShape(8.dp),  // Reduced corner radius
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            1.5.dp,
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            IconButton(onClick = onDelete, modifier = Modifier.size(20.dp)) {  // Reduced button size
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(14.dp)  // Reduced icon size
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentDialog(
    members: List<Member>,
    language: String,
    initialPayment: Payment? = null,
    onDismiss: () -> Unit,
    onSave: (String, Double, String) -> Unit
) {
    var selectedMemberId by remember { mutableStateOf(initialPayment?.memberId ?: if (members.isNotEmpty()) members.first().id else "") }
    var amount by remember { mutableStateOf(initialPayment?.amount?.toString() ?: "") }
    var month by remember { mutableStateOf(initialPayment?.month ?: "") }
    var expanded by remember { mutableStateOf(false) }

    if (members.isEmpty()) {
         AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(AppStrings.get("no members", language)) },
            text = { Text(AppStrings.get("please add members", language)) },
            confirmButton = {
                TextButton(onClick = onDismiss) { Text(AppStrings.get("ok", language)) }
            }
        )
        return
    }

    val title = if (initialPayment == null) AppStrings.get("Receive payment", language) else AppStrings.get("Edit payment", language)
    val buttonText = if (initialPayment == null) AppStrings.get("add", language) else AppStrings.get("save", language)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Member Dropdown
                Box(modifier = Modifier.fillMaxWidth()) {
                    val selectedMemberName = members.find { it.id == selectedMemberId }?.name ?: AppStrings.get("select_member", language)
                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(selectedMemberName, color = MaterialTheme.colorScheme.onSurface)
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.fillMaxWidth(0.7f).heightIn(max = 200.dp)
                    ) {
                        members.forEach { member ->
                            DropdownMenuItem(
                                text = { Text(member.name) },
                                onClick = {
                                    selectedMemberId = member.id
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text(AppStrings.get("amount", language)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = month,
                    onValueChange = { month = it },
                    label = { Text(AppStrings.get("for_month", language)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    amount.toDoubleOrNull()?.let {
                        onSave(selectedMemberId, it, month)
                    }
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(buttonText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(AppStrings.get("cancel", language))
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}
