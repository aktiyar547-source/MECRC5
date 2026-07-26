package com.middleeastcontainer.ui.ocr

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.net.Uri
import com.middleeastcontainer.data.camera.CaptureFileProvider
import com.middleeastcontainer.data.camera.WatermarkUtil
import com.middleeastcontainer.domain.model.ContainerType
import com.middleeastcontainer.domain.ocr.ContainerOcrEngine
import com.middleeastcontainer.domain.usecase.CreateContainerUseCase
import com.middleeastcontainer.domain.usecase.ValidateContainerNumberUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class OcrUiState(
    val containerNumber: String = "",
    val types: List<String> = ContainerType.wireValues,
    val selectedType: String = ContainerType.wireValues.first(),
    val recognizing: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class OcrViewModel @Inject constructor(
    private val ocrEngine: ContainerOcrEngine,
    private val watermark: WatermarkUtil,
    private val createContainer: CreateContainerUseCase,
    private val captureFiles: CaptureFileProvider,
) : ViewModel() {

    /** Creates a capture target and its content Uri for the camera intent. */
    fun newCapture(): Pair<File, Uri> {
        val file = captureFiles.newCaptureFile()
        return file to captureFiles.uriFor(file)
    }

    private val _state = MutableStateFlow(OcrUiState())
    val state = _state.asStateFlow()

    fun onNumberChange(v: String) { _state.value = _state.value.copy(containerNumber = v.uppercase(), error = null) }
    fun onTypeChange(v: String) { _state.value = _state.value.copy(selectedType = v) }

    /** Called after a photo is taken; runs OCR and pre-fills the number field. */
    fun onPhotoCaptured(file: File) {
        viewModelScope.launch {
            _state.value = _state.value.copy(recognizing = true)
            // Watermark first (legacy parity), then recognize.
            watermark.applyTimestampWatermark(file)
            val candidate = ocrEngine.recognizeContainerNumber(file.path)
            _state.value = _state.value.copy(
                recognizing = false,
                containerNumber = candidate ?: _state.value.containerNumber,
            )
        }
    }

    fun save(onCreated: (container: String, type: String) -> Unit) {
        viewModelScope.launch {
            val name = _state.value.containerNumber.trim()
            when (val outcome = createContainer(name, _state.value.selectedType)) {
                CreateContainerUseCase.Outcome.Created -> onCreated(name, _state.value.selectedType)
                is CreateContainerUseCase.Outcome.InvalidNumber ->
                    _state.value = _state.value.copy(error = reasonText(outcome.reason))
                CreateContainerUseCase.Outcome.Duplicate ->
                    _state.value = _state.value.copy(error = "Project name should be unique")
            }
        }
    }

    private fun reasonText(reason: ValidateContainerNumberUseCase.Reason): String = "Enter Correct Container No"
}
