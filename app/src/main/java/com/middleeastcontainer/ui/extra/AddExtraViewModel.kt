package com.middleeastcontainer.ui.extra

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.middleeastcontainer.data.camera.CaptureFileProvider
import com.middleeastcontainer.data.camera.WatermarkUtil
import com.middleeastcontainer.data.storage.ImageFileStore
import com.middleeastcontainer.domain.model.ExtraImageCategory
import com.middleeastcontainer.domain.repository.ExtraImageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class AddExtraUiState(
    val categories: List<String> = ExtraImageCategory.values,
    val category: String = ExtraImageCategory.values.first(),
    val remark: String = "",
    val previewPath: String? = null,
    val saving: Boolean = false,
)

@HiltViewModel
class AddExtraViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val extraRepository: ExtraImageRepository,
    private val watermark: WatermarkUtil,
    private val captureFiles: CaptureFileProvider,
    private val fileStore: ImageFileStore,
) : ViewModel() {

    val container: String = savedStateHandle["container"] ?: ""

    private val _state = MutableStateFlow(AddExtraUiState())
    val state = _state.asStateFlow()

    fun onCategoryChange(v: String) {
        // Legacy pre-filled the remark with the chosen category label.
        _state.value = _state.value.copy(category = v, remark = v)
    }

    fun onRemarkChange(v: String) { _state.value = _state.value.copy(remark = v) }

    fun newCapture(): Pair<File, Uri> {
        val file = captureFiles.newCaptureFile()
        return file to captureFiles.uriFor(file)
    }

    fun onPhotoCaptured(file: File) = viewModelScope.launch {
        watermark.applyTimestampWatermark(file)
        _state.value = _state.value.copy(previewPath = file.path)
    }

    fun save(onDone: () -> Unit) {
        val preview = _state.value.previewPath ?: run { onDone(); return }
        viewModelScope.launch {
            _state.value = _state.value.copy(saving = true)
            val rel = fileStore.importCapture(container, File(preview))
            extraRepository.add(container, rel, _state.value.remark, _state.value.category)
            _state.value = _state.value.copy(saving = false)
            onDone()
        }
    }
}
