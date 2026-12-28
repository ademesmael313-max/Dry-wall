package com.ceilingcraft.app.ui.screens.dxf

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceilingcraft.app.domain.dxf.DrawingUnit
import com.ceilingcraft.app.domain.dxf.DxfDocument
import com.ceilingcraft.app.domain.dxf.DxfParseResult
import com.ceilingcraft.app.domain.dxf.DxfParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DxfImportUiState(
    val isLoading: Boolean = false,
    val progress: Float = 0f,
    val document: DxfDocument? = null,
    val visibleLayers: Set<String> = emptySet(),
    val selectedUnit: DrawingUnit = DrawingUnit.M,
    val unitConfirmed: Boolean = false,
    val scaleFactor: Double = 1.0,
    val isBinaryOrDwg: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class DxfImportViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(DxfImportUiState())
    val uiState: StateFlow<DxfImportUiState> = _uiState.asStateFlow()

    private var parseJob: Job? = null

    fun importFromUri(context: Context, uri: Uri) {
        parseJob?.cancel()
        _uiState.value = DxfImportUiState(isLoading = true, progress = 0f)

        parseJob = viewModelScope.launch(Dispatchers.Default) {
            val fileName = resolveFileName(context, uri)
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()

            if (content == null) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Could not read the selected file.")
                }
                return@launch
            }

            val result = DxfParser.parse(
                content = content,
                fileName = fileName,
                onProgress = { p ->
                    _uiState.update { it.copy(progress = p) }
                },
                isCancelled = { !isActive }
            )

            when (result) {
                is DxfParseResult.Success -> {
                    val doc = result.document
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            progress = 1f,
                            document = doc,
                            visibleLayers = doc.layers.toSet(),
                            selectedUnit = doc.detectedUnit ?: DrawingUnit.M,
                            unitConfirmed = doc.detectedUnit != null,
                            scaleFactor = 1.0,
                            isBinaryOrDwg = false,
                            errorMessage = null
                        )
                    }
                }

                is DxfParseResult.BinaryOrDwg -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isBinaryOrDwg = true,
                            errorMessage = null
                        )
                    }
                }

                is DxfParseResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isBinaryOrDwg = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun cancelImport() {
        parseJob?.cancel()
        _uiState.update { it.copy(isLoading = false, progress = 0f) }
    }

    fun toggleLayer(layer: String) {
        _uiState.update { state ->
            val updated = if (layer in state.visibleLayers) {
                state.visibleLayers - layer
            } else {
                state.visibleLayers + layer
            }
            state.copy(visibleLayers = updated)
        }
    }

    fun selectUnit(unit: DrawingUnit) {
        _uiState.update { it.copy(selectedUnit = unit, unitConfirmed = true) }
    }

    fun applyCalibration(measuredDrawingDistance: Double, realLengthMeters: Double) {
        if (measuredDrawingDistance <= 0.0 || realLengthMeters <= 0.0) return
        val unitMeters = _uiState.value.selectedUnit.toMetersFactor
        val rawMeters = measuredDrawingDistance * unitMeters
        if (rawMeters <= 0.0) return
        val factor = realLengthMeters / rawMeters
        _uiState.update { it.copy(scaleFactor = factor) }
    }

    private fun resolveFileName(context: Context, uri: Uri): String {
        val cursor = runCatching {
            context.contentResolver.query(uri, null, null, null, null)
        }.getOrNull() ?: return "drawing.dxf"
        cursor.use {
            val nameIdx = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIdx >= 0 && it.moveToFirst()) {
                return it.getString(nameIdx) ?: "drawing.dxf"
            }
        }
        return "drawing.dxf"
    }
}
