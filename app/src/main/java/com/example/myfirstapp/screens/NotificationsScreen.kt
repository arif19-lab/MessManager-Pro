package com.example.myfirstapp.screens

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myfirstapp.viewmodel.MainViewModel
import com.example.myfirstapp.utils.AlarmScheduler
import com.example.myfirstapp.utils.NotificationHelper
import java.util.Calendar

// Colors are now handled by MaterialTheme.colorScheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(mainViewModel: MainViewModel, language: String) {
    val context = LocalContext.current
    val isNotificationsEnabled by mainViewModel.isNotificationsEnabled.collectAsState()

    // ViewModel States
    val mealEnabled by mainViewModel.isMealReminderEnabled.collectAsState()
    val mealTime by mainViewModel.mealReminderTime.collectAsState()
    val mealMsg by mainViewModel.mealCustomMessage.collectAsState()

    val expenseEnabled by mainViewModel.isExpenseReminderEnabled.collectAsState()
    val expenseTime by mainViewModel.expenseReminderTime.collectAsState()
    val expenseMsg by mainViewModel.expenseCustomMessage.collectAsState()

    val payEnabled by mainViewModel.isPaymentReminderEnabled.collectAsState()
    val payTime by mainViewModel.paymentReminderTime.collectAsState()
    val payMsg by mainViewModel.paymentCustomMessage.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        mainViewModel.setNotificationsEnabled(isGranted)

        // টগল অন করার পর মেসেজ শো করা
        if (isGranted) {
            Toast.makeText(context, "Notifications Turned On! 🔔", Toast.LENGTH_SHORT).show()
            // এই লাইনটি সুইচ অন করার সাথে সাথে ওপরের প্যানেলে নোটিফিকেশন পাঠাবে
            NotificationHelper.showNotification(
                context,
                "Notifications Enabled",
                "Your reminders are now active! 🔔",
                100
            )
        } else {
            Toast.makeText(context, "Permission Denied ❌", Toast.LENGTH_SHORT).show()
        }
    }

    // --- এই অংশটুকু নোটিফিকেশন পাঠানোর জন্য অত্যন্ত জরুরি ---

    // ১. Meal Reminder Logic
    LaunchedEffect(isNotificationsEnabled, mealEnabled, mealTime, mealMsg) {
        if (isNotificationsEnabled && mealEnabled) {
            val h = (mealTime / 60).toInt()
            val m = (mealTime % 60).toInt()
            AlarmScheduler.scheduleReminder(context, 2001, h, m, "Meal Reminder", mealMsg.ifBlank { "সময় হয়ে গেছে!" })
        } else {
            AlarmScheduler.cancelReminder(context, 2001)
        }
    }

    // ২. Expense Reminder Logic
    LaunchedEffect(isNotificationsEnabled, expenseEnabled, expenseTime, expenseMsg) {
        if (isNotificationsEnabled && expenseEnabled) {
            val h = (expenseTime / 60).toInt()
            val m = (expenseTime % 60).toInt()
            AlarmScheduler.scheduleReminder(context, 2002, h, m, "Expense Tracker", expenseMsg.ifBlank { "আজকের খরচ লিখে রাখুন" })
        } else {
            AlarmScheduler.cancelReminder(context, 2002)
        }
    }

    // ৩. Payment Reminder Logic
    LaunchedEffect(isNotificationsEnabled, payEnabled, payTime, payMsg) {
        if (isNotificationsEnabled && payEnabled) {
            val h = (payTime / 60).toInt()
            val m = (payTime % 60).toInt()
            AlarmScheduler.scheduleReminder(context, 2003, h, m, "Payment Alert", payMsg.ifBlank { "পেমেন্ট চেক করুন" })
        } else {
            AlarmScheduler.cancelReminder(context, 2003)
        }
    }

    // --- লজিক শেষ ---

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ১. বড় নোটিফিকেশন বেল আইকন (ইমেজের মতো)
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    modifier = Modifier.size(60.dp),
                    tint = Color.White
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Notifications", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(32.dp))

            // ২. মেইন টগল কার্ড
            ToggleCard(
                checked = isNotificationsEnabled,
                onCheckedChange = {
                    if (it) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else mainViewModel.setNotificationsEnabled(false)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ৩. এনিমেটেড রিমাইন্ডার লিস্ট
            AnimatedVisibility(
                visible = isNotificationsEnabled,
                enter = fadeIn() + expandVertically(animationSpec = spring()),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Reminders", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    
                    ModernReminderCard("Meal Reminder", Icons.Default.Restaurant, mealEnabled, mealTime, mealMsg,
                        { mainViewModel.setMealReminderEnabled(it) }, { mainViewModel.setMealReminderTime(it) }, { mainViewModel.setMealCustomMessage(it) })
                    
                    ModernReminderCard("Expense Tracking", Icons.Default.AccountBalanceWallet, expenseEnabled, expenseTime, expenseMsg,
                        { mainViewModel.setExpenseReminderEnabled(it) }, { mainViewModel.setExpenseReminderTime(it) }, { mainViewModel.setExpenseCustomMessage(it) })
                    
                    ModernReminderCard("Payment Alert", Icons.Default.Payment, payEnabled, payTime, payMsg,
                        { mainViewModel.setPaymentReminderEnabled(it) }, { mainViewModel.setPaymentReminderTime(it) }, { mainViewModel.setPaymentCustomMessage(it) })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModernReminderCard(
    title: String, icon: ImageVector, enabled: Boolean, time: Long, message: String,
    onEnabledChange: (Boolean) -> Unit, onTimeChange: (Long) -> Unit, onMessageChange: (String) -> Unit
) {
    val context = LocalContext.current
    val showTimePicker = remember { mutableStateOf(false) }
    val hour = (time / 60).toInt(); val minute = (time % 60).toInt()
    val timeString = android.text.format.DateFormat.getTimeFormat(context).format(Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute) }.time)

    ElevatedCard(
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (enabled) Text("Set for $timeString", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                }
                Switch(checked = enabled, onCheckedChange = onEnabledChange, colors = SwitchDefaults.colors(uncheckedTrackColor = Color.Red))
            }

            AnimatedVisibility(visible = enabled) {
                Column {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                    Row(
                        modifier = Modifier.width(140.dp).clip(RoundedCornerShape(12.dp)).background(Color.Transparent).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)).clickable { showTimePicker.value = true }.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Change Time", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                        Icon(Icons.Default.AccessTime, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = message, onValueChange = onMessageChange,
                        label = { Text("Custom Message", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true
                    )
                }
            }
        }
    }

    if (showTimePicker.value) {
        MyMaterial3TimePicker(hour, minute, { h, m -> onTimeChange((h * 60 + m).toLong()); showTimePicker.value = false }, { showTimePicker.value = false })
    }
}

@Composable
fun ToggleCard(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    OutlinedCard(
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors()
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Notifications Toggle", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Enable to receive updates", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primaryContainer))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyMaterial3TimePicker(initialHour: Int, initialMinute: Int, onConfirm: (Int, Int) -> Unit, onDismiss: () -> Unit) {
    val state = rememberTimePickerState(initialHour, initialMinute, is24Hour = false)
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { onConfirm(state.hour, state.minute) }) { Text("OK", color = MaterialTheme.colorScheme.primary) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        text = { TimePicker(state = state) }
    )
}