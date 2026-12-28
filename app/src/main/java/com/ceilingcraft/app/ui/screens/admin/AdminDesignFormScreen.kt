package com.ceilingcraft.app.ui.screens.admin

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ceilingcraft.app.R
import com.ceilingcraft.app.data.local.SampleDesigns
import com.ceilingcraft.app.domain.model.CeilingStyle
import com.ceilingcraft.app.domain.model.Difficulty
import com.ceilingcraft.app.domain.model.RoomCategory
import com.ceilingcraft.app.ui.theme.LocalSpacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDesignFormScreen(
    designId: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val existing = remember(designId) {
        designId?.let { id -> SampleDesigns.all.firstOrNull { it.id == id } }
    }
    val spacing = LocalSpacing.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var estimatedTime by remember { mutableStateOf(existing?.estimatedTime ?: "1 day") }
    var selectedRoom by remember { mutableStateOf(existing?.room ?: RoomCategory.LIVING_ROOM) }
    var selectedStyle by remember { mutableStateOf(existing?.style ?: CeilingStyle.MODERN) }
    var selectedDifficulty by remember { mutableStateOf(existing?.difficulty ?: Difficulty.BEGINNER) }
    var materialsText by remember { mutableStateOf(existing?.materials?.joinToString("\n").orEmpty()) }
    var toolsText by remember { mutableStateOf(existing?.tools?.joinToString("\n").orEmpty()) }
    val steps = remember {
        mutableStateListOf<String>().apply {
            if (existing != null) {
                addAll(existing.steps.map { it.title })
            } else {
                add("Mark ceiling datum line")
                add("Install perimeter UD tracks")
            }
        }
    }
    var selectedPhotoUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }

    var isUploading by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableFloatStateOf(0f) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris ->
        selectedPhotoUris = uris
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedVideoUri = uri
    }

    val savedMessage = stringResource(R.string.admin_form_saved)
    val requiredError = stringResource(R.string.admin_form_error_required)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (existing == null) R.string.admin_add_design else R.string.admin_edit_design
                        )
                    )
                },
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
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    validationError = null
                },
                label = { Text(stringResource(R.string.admin_form_title_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                    validationError = null
                },
                label = { Text(stringResource(R.string.admin_form_desc_label)) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estimatedTime,
                onValueChange = { estimatedTime = it },
                label = { Text(stringResource(R.string.detail_estimated_time)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(stringResource(R.string.detail_room), style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(RoomCategory.entries) { room ->
                    FilterChip(
                        selected = selectedRoom == room,
                        onClick = { selectedRoom = room },
                        label = { Text(room.label) }
                    )
                }
            }

            Text(stringResource(R.string.detail_style), style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(CeilingStyle.entries) { style ->
                    FilterChip(
                        selected = selectedStyle == style,
                        onClick = { selectedStyle = style },
                        label = { Text(style.label) }
                    )
                }
            }

            Text(stringResource(R.string.detail_difficulty), style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Difficulty.entries) { difficulty ->
                    FilterChip(
                        selected = selectedDifficulty == difficulty,
                        onClick = { selectedDifficulty = difficulty },
                        label = { Text(difficulty.label) }
                    )
                }
            }

            OutlinedTextField(
                value = materialsText,
                onValueChange = { materialsText = it },
                label = { Text(stringResource(R.string.admin_form_materials_label)) },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = toolsText,
                onValueChange = { toolsText = it },
                label = { Text(stringResource(R.string.admin_form_tools_label)) },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            // Reorderable build steps
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.detail_steps), style = MaterialTheme.typography.titleSmall)
                TextButton(onClick = { steps.add("New build step") }) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Text(stringResource(R.string.admin_form_add_step))
                }
            }

            steps.forEachIndexed { index, stepTitle ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = stepTitle,
                            onValueChange = { steps[index] = it },
                            label = { Text("${index + 1}") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                if (index > 0) {
                                    val tmp = steps[index - 1]
                                    steps[index - 1] = steps[index]
                                    steps[index] = tmp
                                }
                            },
                            enabled = index > 0
                        ) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = null)
                        }
                        IconButton(
                            onClick = {
                                if (index < steps.lastIndex) {
                                    val tmp = steps[index + 1]
                                    steps[index + 1] = steps[index]
                                    steps[index] = tmp
                                }
                            },
                            enabled = index < steps.lastIndex
                        ) {
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = null)
                        }
                        IconButton(
                            onClick = { steps.removeAt(index) },
                            enabled = steps.size > 1
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = null)
                        }
                    }
                }
            }

            // Media pickers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        stringResource(
                            R.string.admin_form_pick_photos,
                            selectedPhotoUris.size
                        )
                    )
                }
                OutlinedButton(
                    onClick = {
                        videoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        stringResource(
                            if (selectedVideoUri == null) R.string.admin_form_pick_video
                            else R.string.admin_form_video_selected
                        )
                    )
                }
            }

            if (isUploading) {
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = stringResource(
                        R.string.admin_form_uploading,
                        (uploadProgress * 100).toInt()
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                LinearProgressIndicator(
                    progress = { uploadProgress },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(spacing.sm))

            Button(
                onClick = {
                    if (title.trim().length < 3 || description.trim().isEmpty()) {
                        validationError = requiredError
                    } else if (!isUploading) {
                        isUploading = true
                        scope.launch {
                            for (p in 1..5) {
                                uploadProgress = p / 5f
                                delay(160)
                            }
                            isUploading = false
                            Toast.makeText(context, savedMessage, Toast.LENGTH_SHORT).show()
                            onSaved()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) {
                Text(stringResource(R.string.admin_form_save))
            }

            Spacer(modifier = Modifier.height(spacing.xl))
        }
    }
}
