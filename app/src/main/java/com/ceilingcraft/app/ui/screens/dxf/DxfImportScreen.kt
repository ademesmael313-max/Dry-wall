package com.ceilingcraft.app.ui.screens.dxf

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ceilingcraft.app.R
import com.ceilingcraft.app.domain.dxf.DrawingUnit
import com.ceilingcraft.app.domain.dxf.DxfDocument
import com.ceilingcraft.app.domain.dxf.DxfEntity
import com.ceilingcraft.app.ui.theme.LocalSpacing
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DxfImportScreen(
    onBack: () -> Unit,
    viewModel: DxfImportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val spacing = LocalSpacing.current

    var zoom by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var showCalibrateDialog by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            zoom = 1f
            panX = 0f
            panY = 0f
            viewModel.importFromUri(context, uri)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.dxf_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                actions = {
                    if (uiState.document != null) {
                        IconButton(
                            onClick = { showCalibrateDialog = true },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Straighten,
                                contentDescription = stringResource(R.string.dxf_calibrate)
                            )
                        }
                        IconButton(
                            onClick = {
                                zoom = 1f
                                panX = 0f
                                panY = 0f
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CenterFocusStrong,
                                contentDescription = stringResource(R.string.dxf_fit_screen)
                            )
                        }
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
        ) {
            when {
                uiState.isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(spacing.xl),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(
                                R.string.dxf_parsing_progress,
                                (uiState.progress * 100).toInt()
                            ),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(spacing.md))
                        LinearProgressIndicator(
                            progress = { uiState.progress },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(spacing.md))
                        OutlinedButton(onClick = viewModel::cancelImport) {
                            Text(stringResource(R.string.admin_cancel))
                        }
                    }
                }

                uiState.isBinaryOrDwg -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(spacing.xl),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.dxf_binary_title),
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(spacing.sm))
                        Text(
                            text = stringResource(R.string.dxf_binary_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(spacing.lg))
                        Button(onClick = { filePicker.launch(arrayOf("*/*")) }) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.dxf_pick_file))
                        }
                    }
                }

                uiState.document == null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(spacing.xl),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.dxf_empty_title),
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(spacing.sm))
                        Text(
                            text = stringResource(R.string.dxf_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        if (uiState.errorMessage != null) {
                            Spacer(modifier = Modifier.height(spacing.sm))
                            Text(
                                text = uiState.errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.height(spacing.lg))
                        Button(onClick = { filePicker.launch(arrayOf("*/*")) }) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.dxf_pick_file))
                        }
                    }
                }

                else -> {
                    val doc = uiState.document!!
                    // Unit confirmation row
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = spacing.md, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            Text(
                                text = stringResource(R.string.dxf_units_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(DrawingUnit.entries) { unit ->
                            FilterChip(
                                selected = uiState.selectedUnit == unit,
                                onClick = { viewModel.selectUnit(unit) },
                                label = { Text(unit.label) }
                            )
                        }
                    }

                    // Layer toggles
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = spacing.md, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            Text(
                                text = stringResource(R.string.dxf_layers_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(doc.layers) { layer ->
                            FilterChip(
                                selected = layer in uiState.visibleLayers,
                                onClick = { viewModel.toggleLayer(layer) },
                                label = { Text(layer) }
                            )
                        }
                    }

                    // Interactive pan/zoom canvas viewer
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(spacing.sm)
                            .background(MaterialTheme.colorScheme.surface)
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, gestureZoom, _ ->
                                    zoom = (zoom * gestureZoom).coerceIn(0.4f, 12f)
                                    panX += pan.x
                                    panY += pan.y
                                }
                            }
                    ) {
                        DxfCanvasViewer(
                            document = doc,
                            visibleLayers = uiState.visibleLayers,
                            zoom = zoom,
                            panX = panX,
                            panY = panY,
                            strokeColor = MaterialTheme.colorScheme.onSurface,
                            accentColor = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Footer info + skipped summary
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(spacing.md)) {
                            val widthM = doc.bounds.width * uiState.selectedUnit.toMetersFactor * uiState.scaleFactor
                            val heightM = doc.bounds.height * uiState.selectedUnit.toMetersFactor * uiState.scaleFactor
                            Text(
                                text = "${doc.fileName} • ${String.format(Locale.US, "%.2f × %.2f m", widthM, heightM)}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            if (doc.totalSkippedCount > 0) {
                                val summary = doc.skippedEntities.entries.joinToString { "${it.key}: ${it.value}" }
                                Text(
                                    text = stringResource(R.string.dxf_skipped_format, doc.totalSkippedCount, summary),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = stringResource(R.string.dxf_phase1_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCalibrateDialog) {
        var measuredInput by remember { mutableStateOf("") }
        var realMetersInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCalibrateDialog = false },
            title = { Text(stringResource(R.string.dxf_calibrate)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.dxf_calibrate_body),
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = measuredInput,
                        onValueChange = { measuredInput = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text(stringResource(R.string.dxf_calibrate_measured_label, uiState.selectedUnit.label)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = realMetersInput,
                        onValueChange = { realMetersInput = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text(stringResource(R.string.dxf_calibrate_real_label)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val m = measuredInput.toDoubleOrNull()
                        val r = realMetersInput.toDoubleOrNull()
                        if (m != null && r != null) {
                            viewModel.applyCalibration(m, r)
                        }
                        showCalibrateDialog = false
                    }
                ) {
                    Text(stringResource(R.string.dxf_calibrate_apply))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCalibrateDialog = false }) {
                    Text(stringResource(R.string.admin_cancel))
                }
            }
        )
    }
}

@Composable
private fun DxfCanvasViewer(
    document: DxfDocument,
    visibleLayers: Set<String>,
    zoom: Float,
    panX: Float,
    panY: Float,
    strokeColor: Color,
    accentColor: Color
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val bounds = document.bounds
        if (bounds.isEmpty) return@Canvas

        val pad = 40f
        val availW = (size.width - pad * 2).coerceAtLeast(1f)
        val availH = (size.height - pad * 2).coerceAtLeast(1f)
        val baseScale = minOf(
            availW / bounds.width.toFloat().coerceAtLeast(1e-4f),
            availH / bounds.height.toFloat().coerceAtLeast(1e-4f)
        )
        val scale = baseScale * zoom

        val centerWorldX = (bounds.minX + bounds.maxX) / 2.0
        val centerWorldY = (bounds.minY + bounds.maxY) / 2.0

        fun toScreen(wx: Double, wy: Double): Offset {
            val sx = size.width / 2f + ((wx - centerWorldX) * scale).toFloat() + panX
            val sy = size.height / 2f - ((wy - centerWorldY) * scale).toFloat() + panY
            return Offset(sx, sy)
        }

        document.entities.forEach { entity ->
            if (entity.layer !in visibleLayers) return@forEach
            val color = if (entity is DxfEntity.Polyline && entity.isClosed) accentColor else strokeColor

            when (entity) {
                is DxfEntity.Line -> {
                    drawLine(
                        color = color,
                        start = toScreen(entity.start.x, entity.start.y),
                        end = toScreen(entity.end.x, entity.end.y),
                        strokeWidth = 2.5f
                    )
                }

                is DxfEntity.Polyline -> {
                    if (entity.points.size >= 2) {
                        val path = Path().apply {
                            val first = toScreen(entity.points.first().x, entity.points.first().y)
                            moveTo(first.x, first.y)
                            for (i in 1 until entity.points.size) {
                                val p = toScreen(entity.points[i].x, entity.points[i].y)
                                lineTo(p.x, p.y)
                            }
                            if (entity.isClosed) close()
                        }
                        drawPath(path, color = color, style = Stroke(width = 3f))
                    }
                }

                is DxfEntity.Circle -> {
                    val c = toScreen(entity.center.x, entity.center.y)
                    val r = (entity.radius * scale).toFloat()
                    drawCircle(
                        color = color,
                        radius = r,
                        center = c,
                        style = Stroke(width = 2.5f)
                    )
                }

                is DxfEntity.Arc -> {
                    val c = toScreen(entity.center.x, entity.center.y)
                    val r = (entity.radius * scale).toFloat()
                    val sweep = ((entity.endAngleDeg - entity.startAngleDeg) + 360.0) % 360.0
                    drawArc(
                        color = color,
                        startAngle = -entity.startAngleDeg.toFloat(),
                        sweepAngle = -sweep.toFloat(),
                        useCenter = false,
                        topLeft = Offset(c.x - r, c.y - r),
                        size = Size(r * 2, r * 2),
                        style = Stroke(width = 2.5f)
                    )
                }
            }
        }
    }
}
