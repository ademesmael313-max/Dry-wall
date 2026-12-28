package com.ceilingcraft.app.ui.screens.admin

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ceilingcraft.app.R
import com.ceilingcraft.app.data.contact.ContactSettings
import com.ceilingcraft.app.ui.theme.LocalSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminContactSettingsScreen(
    onBack: () -> Unit,
    viewModel: AdminContactSettingsViewModel = hiltViewModel()
) {
    val current by viewModel.contactSettings.collectAsStateWithLifecycle()
    val spacing = LocalSpacing.current
    val context = LocalContext.current

    var whatsappNumber by remember { mutableStateOf(current.whatsappNumber) }
    var whatsappEnabled by remember { mutableStateOf(current.whatsappEnabled) }
    var telegramUsername by remember { mutableStateOf(current.telegramUsername) }
    var telegramEnabled by remember { mutableStateOf(current.telegramEnabled) }
    var phoneNumber by remember { mutableStateOf(current.phoneNumber) }
    var phoneEnabled by remember { mutableStateOf(current.phoneEnabled) }

    LaunchedEffect(current) {
        whatsappNumber = current.whatsappNumber
        whatsappEnabled = current.whatsappEnabled
        telegramUsername = current.telegramUsername
        telegramEnabled = current.telegramEnabled
        phoneNumber = current.phoneNumber
        phoneEnabled = current.phoneEnabled
    }

    val savedMsg = stringResource(R.string.contact_settings_saved)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.contact_settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.md)
        ) {
            Text(
                text = stringResource(R.string.contact_settings_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ContactChannelCard(
                title = stringResource(R.string.request_whatsapp),
                enabled = whatsappEnabled,
                onEnabledChange = { whatsappEnabled = it },
                value = whatsappNumber,
                onValueChange = { whatsappNumber = it },
                fieldLabel = stringResource(R.string.contact_whatsapp_label),
                keyboardType = KeyboardType.Phone
            )

            ContactChannelCard(
                title = stringResource(R.string.request_telegram),
                enabled = telegramEnabled,
                onEnabledChange = { telegramEnabled = it },
                value = telegramUsername,
                onValueChange = { telegramUsername = it },
                fieldLabel = stringResource(R.string.contact_telegram_label),
                keyboardType = KeyboardType.Text
            )

            ContactChannelCard(
                title = stringResource(R.string.request_phone_call),
                enabled = phoneEnabled,
                onEnabledChange = { phoneEnabled = it },
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                fieldLabel = stringResource(R.string.contact_phone_label),
                keyboardType = KeyboardType.Phone
            )

            Spacer(modifier = Modifier.height(spacing.xs))

            Button(
                onClick = {
                    viewModel.save(
                        ContactSettings(
                            whatsappNumber = whatsappNumber,
                            whatsappEnabled = whatsappEnabled,
                            telegramUsername = telegramUsername,
                            telegramEnabled = telegramEnabled,
                            phoneNumber = phoneNumber,
                            phoneEnabled = phoneEnabled
                        )
                    ) {
                        Toast.makeText(context, savedMsg, Toast.LENGTH_SHORT).show()
                        onBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {
                Text(stringResource(R.string.contact_settings_save))
            }
        }
    }
}

@Composable
private fun ContactChannelCard(
    title: String,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    value: String,
    onValueChange: (String) -> Unit,
    fieldLabel: String,
    keyboardType: KeyboardType
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Switch(checked = enabled, onCheckedChange = onEnabledChange)
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text(fieldLabel) },
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                singleLine = true,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
