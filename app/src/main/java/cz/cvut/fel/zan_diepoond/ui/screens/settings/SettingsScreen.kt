package cz.cvut.fel.zan_diepoond.ui.screens.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.cvut.fel.zan_diepoond.MovieWatchlistApp
import cz.cvut.fel.zan_diepoond.R
import cz.cvut.fel.zan_diepoond.notifications.ReminderScheduler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as MovieWatchlistApp
    val reminderScheduler = remember { ReminderScheduler(app) }

    val viewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.provideFactory(
            preferencesRepository = app.container.userPreferencesRepository,
            reminderScheduler = reminderScheduler
        )
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Permission dialog state
    var showPermissionDialog by remember { mutableStateOf(false) }

    // Naplánuje test notifikaci a dá uživateli vědět Toastem.
    val fireTest: () -> Unit = {
        viewModel.sendTestNotification()
        Toast.makeText(
            context,
            context.getString(R.string.settings_test_notification_scheduled),
            Toast.LENGTH_SHORT
        ).show()
    }

    // Launcher pro oprávnění při zapínání týdenní připomínky.
    val reminderPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setWeeklyReminder(true)
        } else {
            showPermissionDialog = true
        }
    }

    // Samostatný launcher pro test tlačítko - po udělení pošle test, ne reminder.
    val testPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fireTest()
        } else {
            showPermissionDialog = true
        }
    }

    // Toggle týdenní připomínky - před zapnutím zkontroluje oprávnění.
    val onReminderToggle: (Boolean) -> Unit = { enabled ->
        if (!enabled) {
            viewModel.setWeeklyReminder(false)
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val hasPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

                if (hasPermission) {
                    viewModel.setWeeklyReminder(true)
                } else {
                    reminderPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } else {
                viewModel.setWeeklyReminder(true)
            }
        }
    }

    // Test tlačítko - taky potřebuje oprávnění, aby se notifikace zobrazila.
    val onSendTest: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                fireTest()
            } else {
                testPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            fireTest()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.tab_settings)) })
        }
    ) { innerPadding ->
        SettingsContent(
            uiState = uiState,
            onDarkThemeChange = viewModel::setDarkTheme,
            onReminderChange = onReminderToggle,
            onSendTest = onSendTest,
            contentPadding = innerPadding
        )
    }

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text(stringResource(R.string.permission_dialog_title)) },
            text = { Text(stringResource(R.string.permission_dialog_message)) },
            confirmButton = {
                TextButton(onClick = { showPermissionDialog = false }) {
                    Text(stringResource(R.string.action_ok))
                }
            }
        )
    }
}

@Composable
private fun SettingsContent(
    uiState: SettingsUiState,
    onDarkThemeChange: (Boolean) -> Unit,
    onReminderChange: (Boolean) -> Unit,
    onSendTest: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_section_preferences),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        SettingToggleRow(
            icon = Icons.Outlined.Notifications,
            title = stringResource(R.string.settings_reminder_title),
            subtitle = stringResource(R.string.settings_reminder_subtitle),
            checked = uiState.weeklyReminderEnabled,
            onCheckedChange = onReminderChange
        )

        SettingToggleRow(
            icon = Icons.Outlined.DarkMode,
            title = stringResource(R.string.settings_dark_theme_title),
            subtitle = stringResource(R.string.settings_dark_theme_subtitle),
            checked = uiState.darkThemeEnabled,
            onCheckedChange = onDarkThemeChange
        )

        // Test notifikace - jednorázová notifikace cca za 10 s.
        Button(
            onClick = onSendTest,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.settings_test_notification))
        }
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}