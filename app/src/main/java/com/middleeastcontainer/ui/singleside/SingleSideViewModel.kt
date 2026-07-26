package com.middleeastcontainer.ui.singleside

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.middleeastcontainer.data.camera.CaptureFileProvider
import com.middleeastcontainer.data.camera.WatermarkUtil
import com.middleeastcontainer.data.storage.ImageFileStore
import com.middleeastcontainer.domain.model.Side
import com.middleeastcontainer.domain.repository.SideCaptureRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class SingleSideUiState(
    val remark: String = "",
    val previewPath: String? = null,
    val saving: Boolean = false,
    /** True only when previewPath points at a freshly captured file not yet imported. */
    val isNewCapture: Boolean = false,
    val message: String? = null,
)

@HiltViewModel
class SingleSideViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val sideRepository: SideCaptureRepository,
    private val watermark: WatermarkUtil,
    private val captureFiles: CaptureFileProvider,
    private val fileStore: ImageFileStore,
) : ViewModel() {

    val container: String = savedStateHandle["container"] ?: ""
    private val sideDbName: String = savedStateHandle["side"] ?: ""
    val side: Side = Side.entries.first { it.dbName == sideDbName }

    private val _state = MutableStateFlow(SingleSideUiState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val existing = sideRepository.sidesFor(container).firstOrNull { it.side == side }
            _state.value = _state.value.copy(
                remark = existing?.remark.orEmpty(),
                previewPath = existing?.imagePath?.let { fileStore.absoluteFor(it).path },
            )
        }
    }

    fun onRemarkChange(v: String) { _state.value = _state.value.copy(remark = v) }

    fun newCapture(): Pair<File, Uri> {
        val file = captureFiles.newCaptureFile()
        return file to captureFiles.uriFor(file)
    }

    /** Watermark the shot and show it as the side preview (not yet persisted). */
    fun onPhotoCaptured(file: File) {
        viewModelScope.launch {
            watermark.applyTimestampWatermark(file)
            _state.value = _state.value.copy(previewPath = file.path, isNewCapture = true)
        }
    }

    fun onCameraUnavailable(reason: String) {
        _state.value = _state.value.copy(message = reason)
    }

    fun save(onDone: () -> Unit) {
        val current = _state.value
        val preview = current.previewPath
        if (preview == null) {
            _state.value = current.copy(message = "Capture a photo before saving.")
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(saving = true, message = null)
            val relPath = if (current.isNewCapture) {
                // Move the fresh capture into the container's dated folder.
                fileStore.importCapture(container, File(preview))
            } else {
                // Already stored - keep the existing file, just update the remark.
                fileStore.relativeOf(preview)
            }
            sideRepository.saveSide(container, side, relPath, current.remark)
            _state.value = _state.value.copy(saving = false, isNewCapture = false)
            onDone()
        }
    }
}
