package com.ceilingcraft.app.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ceilingcraft.app.R
import com.ceilingcraft.app.data.contact.ContactSettings
import com.ceilingcraft.app.domain.model.CeilingDesign
import com.ceilingcraft.app.domain.request.DesignRequestFormatter
import com.ceilingcraft.app.ui.theme.LocalSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestDesignBottomSheet(
    design: CeilingDesign,
    contactSettings: ContactSettings,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val spacing = LocalSpacing.current

    var customerName by remember { mutableStateOf("") }
    var roomLength by remember { mutableStateOf("") }
    var roomWidth by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    var fallbackChannelName by remember { mutableStateOf<String?>(null) }
    var pendingMessage by remember { mutableStateOf("") }

    val copiedToast = stringResource(R.string.request_copied_toast)
    val dialerUnavailableToast = stringResource(R.string.request_dialer_unavailable)

    fun buildCurrentMessage(): String = DesignRequestFormatter.buildMessage(
        title = design.title,
        code = design.code,
        customerName = customerName,
        roomLengthM = roomLength,
        roomWidthM = roomWidth,
        location = location,
        note = note
    )

    fun openExternalUrl(url: String, channelLabel: String, message: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        val launched = runCatching {
            context.startActivity(intent)
        }.isSuccess
        if (!launched) {
            pendingMessage = message
            fallbackChannelName = channelLabel
        }
    }

    fun openDialer() {
        val telIntent = Intent(
            Intent.ACTION_DIAL,
            Uri.parse(DesignRequestFormatter.buildTelUri(contactSettings.phoneNumber))
        )
        val launched = runCatching {
            context.startActivity(telIntent)
        }.isSuccess
        if (!launched) {
            Toast.makeText(context, dialerUnavailableToast, Toast.LENGTH_SHORT).show()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.md)
                .padding(bottom = spacing.xl)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                CeilingDesignArtwork(
                    style = design.style,
                    showSampleBadge = false,
                    modifier = Modifier
                        .size(width = 76.dp, height = 60.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.width(spacing.sm))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = design.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.request_code_format, design.code),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.xs))
            Text(
                text = stringResource(R.string.request_privacy_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(spacing.md))

            OutlinedTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text(stringResource(R.string.request_name_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(spacing.xs))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                OutlinedTextField(
                    value = roomLength,
                    onValueChange = { roomLength = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(stringResource(R.string.request_length_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = roomWidth,
                    onValueChange = { roomWidth = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(stringResource(R.string.request_width_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(spacing.xs))

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text(stringResource(R.string.request_location_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(spacing.xs))

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.request_note_label)) },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(spacing.md))

            if (contactSettings.hasWhatsApp) {
                val waLabel = stringResource(R.string.request_whatsapp)
                val waDesc = stringResource(R.string.cd_request_whatsapp)
                Button(
                    onClick = {
                        val msg = buildCurrentMessage()
                        val url = DesignRequestFormatter.buildWhatsAppUrl(
                            number = contactSettings.whatsappNumber,
                            message = msg
                        )
                        openExternalUrl(url, waLabel, msg)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .springPressFeedback()
                        .semantics { contentDescription = waDesc }
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(waLabel)
                }
                Spacer(modifier = Modifier.height(spacing.xs))
            }

            if (contactSettings.hasTelegram) {
                val tgLabel = stringResource(R.string.request_telegram)
                val tgDesc = stringResource(R.string.cd_request_telegram)
                OutlinedButton(
                    onClick = {
                        val msg = buildCurrentMessage()
                        val url = DesignRequestFormatter.buildTelegramUrl(
                            username = contactSettings.telegramUsername,
                            message = msg
                        )
                        openExternalUrl(url, tgLabel, msg)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .springPressFeedback()
                        .semantics { contentDescription = tgDesc }
                ) {
                    Icon(Icons.Rounded.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tgLabel)
                }
                Spacer(modifier = Modifier.height(spacing.xs))
            }

            if (contactSettings.hasPhone) {
                val callLabel = stringResource(R.string.request_phone_call)
                val callDesc = stringResource(R.string.cd_request_phone)
                OutlinedButton(
                    onClick = { openDialer() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .springPressFeedback()
                        .semantics { contentDescription = callDesc }
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(callLabel)
                }
            }
        }
    }

    fallbackChannelName?.let { channel ->
        AlertDialog(
            onDismissRequest = { fallbackChannelName = null },
            title = { Text(stringResource(R.string.request_app_missing_title, channel)) },
            text = { Text(stringResource(R.string.request_app_missing_body, channel)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val clipboard =
                            context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("design_request", pendingMessage))
                        Toast.makeText(context, copiedToast, Toast.LENGTH_SHORT).show()
                        fallbackChannelName = null
                    }
                ) {
                    Text(stringResource(R.string.request_copy_message))
                }
            },
            dismissButton = {
                Row {
                    if (contactSettings.hasPhone) {
                        TextButton(
                            onClick = {
                                fallbackChannelName = null
                                openDialer()
                            }
                        ) {
                            Text(stringResource(R.string.request_phone_call))
                        }
                    }
                    TextButton(onClick = { fallbackChannelName = null }) {
                        Text(stringResource(R.string.admin_cancel))
                    }
                }
            }
        )
    }
}
