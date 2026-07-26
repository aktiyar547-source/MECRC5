package com.middleeastcontainer.ui.ocr

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.middleeastcontainer.ui.components.MecrcScaffold
import com.middleeastcontainer.ui.components.rememberCameraCapture

/**
 * "New Project" screen: scan/enter a container number, pick a type, create the
 * inspection. The type selector uses a plain DropdownMenu (the same stable pattern
 * as AddExtraScreen/PreviewScreen) rather than the experimental
 * ExposedDropdownMenuBox, whose scoped API varies between Material3 versions.
 */
@Composable
fun OcrScreen(
    onBack: () -> Unit,
    onCreated: (container: String, type: String) -> Unit,
    viewModel: OcrViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val launchCamera = rememberCameraCapture(viewModel::newCapture, viewModel::onPhotoCaptured)
    var typeExpanded by remember { mutableStateOf(false) }

    MecrcScaffold(title = "New Project", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Button(
                onClick = launchCamera,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Scan container number")
            }

            if (state.recognizing) {
                CircularProgressIndicator()
            }

            OutlinedTextField(
                value = state.containerNumber,
                onValueChange = { viewModel.onNumberChange(it) },
                label = { Text("Container No") },
                isError = state.error != null,
                modifier = Modifier.fillMaxWidth(),
            )

            state.error?.let { message ->
                Text(message)
            }

            // Container type selector.
            TextButton(onClick = { typeExpanded = true }) {
                Text("Type: " + state.selectedType)
            }
            DropdownMenu(
                expanded = typeExpanded,
                onDismissRequest = { typeExpanded = false },
            ) {
                state.types.forEach { type ->
                    DropdownMenuItem(
                        text = { Text(type) },
                        onClick = {
                            viewModel.onTypeChange(type)
                            typeExpanded = false
                        },
                    )
                }
            }

            Button(
                onClick = { viewModel.save(onCreated) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Save")
            }
        }
    }
}
