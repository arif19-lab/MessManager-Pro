package com.example.myfirstapp.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myfirstapp.data.AppDatabase
import com.example.myfirstapp.utils.AppStrings
import com.example.myfirstapp.utils.BackupHelper
import com.example.myfirstapp.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(mainViewModel: MainViewModel, language: String) {
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val backupHelper = remember { BackupHelper(context, database, null) }
    
    val uiState by mainViewModel.uiState.collectAsState()
    val isDarkMode = uiState.isDarkMode ?: isSystemInDarkTheme()
    val currentLanguage = uiState.appLanguage ?: "en"

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let { backupHelper.exportData(it) }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { mainViewModel.restoreBackupData(it) }
    }

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showClearLocalDataDialog by remember { mutableStateOf(false) }
    var showClearCloudDataDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        AppStrings.get("settings", currentLanguage),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    ) 
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Preferences Section
            item {
                SettingsSection(title = AppStrings.get("preferences", currentLanguage)) {
                    SettingsItem(
                        icon = Icons.Outlined.Language,
                        title = AppStrings.get("language", currentLanguage),
                        subtitle = if (currentLanguage == "bn") "বাংলা (Bangla)" else "English (US)",
                        iconColor = Color(0xFF5E5CE6),
                        onClick = { showLanguageDialog = true }
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 72.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsSwitchItem(
                        icon = Icons.Outlined.DarkMode,
                        title = AppStrings.get("dark_mode", currentLanguage),
                        checked = isDarkMode,
                        iconColor = Color(0xFF6C757D),
                        onCheckedChange = { mainViewModel.setDarkMode(it) }
                    )
                }
            }

            // Data & Backup Section
            item {
                SettingsSection(title = AppStrings.get("data_backup", currentLanguage)) {
                    SettingsItem(
                        icon = Icons.Outlined.Backup,
                        title = AppStrings.get("backup_data", currentLanguage),
                        subtitle = AppStrings.get("export_data_json", currentLanguage),
                        iconColor = Color(0xFF2E7D32),
                        onClick = { exportLauncher.launch("mess_backup_${System.currentTimeMillis()}.json") }
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 72.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    SettingsItem(
                        icon = Icons.Outlined.Restore,
                        title = AppStrings.get("restore_data", currentLanguage),
                        subtitle = AppStrings.get("restore_data_backup", currentLanguage),
                        iconColor = Color(0xFF0288D1),
                        onClick = { importLauncher.launch(arrayOf("application/json")) }
                    )
                }
            }

            // Danger Zone Section
            item {
                SettingsSection(title = AppStrings.get("danger_zone", currentLanguage)) {
                    SettingsItem(
                        icon = Icons.Outlined.DeleteForever,
                        title = AppStrings.get("clear_local_data", currentLanguage),
                        subtitle = AppStrings.get("remove_all_data_device", currentLanguage),
                        iconColor = MaterialTheme.colorScheme.error,
                        textColor = MaterialTheme.colorScheme.error,
                        onClick = { showClearLocalDataDialog = true }
                    )
                    
                    if (uiState.isUserLoggedIn) {
                        HorizontalDivider(modifier = Modifier.padding(start = 72.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        SettingsItem(
                            icon = Icons.Outlined.CloudOff,
                            title = AppStrings.get("clear_cloud_data", currentLanguage),
                            subtitle = AppStrings.get("remove_all_data_account", currentLanguage),
                            iconColor = MaterialTheme.colorScheme.error,
                            textColor = MaterialTheme.colorScheme.error,
                            onClick = { showClearCloudDataDialog = true }
                        )
                    }
                }
            }

            // Version info
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = AppStrings.get("version_text", currentLanguage),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }

    // Dialogs
    if (showLanguageDialog) {
        LanguageSelectionDialog(
            currentLanguage = currentLanguage,
            onDismiss = { showLanguageDialog = false },
            onSelect = { mainViewModel.setLanguage(it) }
        )
    }

    if (showClearLocalDataDialog) {
        AlertDialog(
            onDismissRequest = { showClearLocalDataDialog = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(AppStrings.get("are_you_sure", currentLanguage)) },
            text = { Text(AppStrings.get("all_mess_data_deleted", currentLanguage)) },
            confirmButton = {
                TextButton(onClick = { 
                    mainViewModel.clearLocalData()
                    showClearLocalDataDialog = false 
                }) {
                    Text(AppStrings.get("delete", currentLanguage), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearLocalDataDialog = false }) { Text(AppStrings.get("cancel", currentLanguage)) }
            }
        )
    }
    
    if (showClearCloudDataDialog) {
        AlertDialog(
            onDismissRequest = { showClearCloudDataDialog = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(AppStrings.get("are_you_absolutely_sure", currentLanguage)) },
            text = { Text(AppStrings.get("all_data_synced_deleted", currentLanguage)) },
            confirmButton = {
                TextButton(onClick = { 
                    mainViewModel.clearCloudData()
                    showClearCloudDataDialog = false 
                }) {
                    Text(AppStrings.get("delete_cloud_data", currentLanguage), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearCloudDataDialog = false }) { Text(AppStrings.get("cancel", currentLanguage)) }
            }
        )
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column {
                content()
            }
        }
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = textColor
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        )
    }
}

@Composable
fun SettingsSwitchItem(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    iconColor: Color = MaterialTheme.colorScheme.primary,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun LanguageSelectionDialog(currentLanguage: String, onDismiss: () -> Unit, onSelect: (String) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        title = { Text(AppStrings.get("select_language", currentLanguage)) },
        text = {
            Column {
                listOf("en" to "English", "bn" to "বাংলা").forEach { (code, label) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onSelect(code); onDismiss() }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = currentLanguage == code, onClick = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(label)
                    }
                }
            }
        }
    )
}
