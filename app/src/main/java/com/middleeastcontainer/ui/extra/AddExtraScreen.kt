package com.middleeastcontainer.ui.extra

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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
import com.middleeastcontainer.ui.components.FileImage
import com.middleeastcontainer.ui.components.MecrcScaffold
import com.middleeastcontainer.ui.components.rememberCameraCapture

@Composable
fun AddExtraScreen(
    container: String,
    type: String,
    onDone: () -> Unit,
    viewModel: AddExtraViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var expanded by remember { mutableStateOf(false) }
    val launchCamera = rememberCameraCapture(viewModel::newCapture, viewModel::onPhotoCaptured)

    MecrcScaffold(title = "Add extra image", onBack = onDone) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("$container • $type")
            FileImage(state.previewPath, "Extra image", Modifier.fillMaxWidth().height(220.dp))

            TextButton(onClick = { expanded = true }) {
                Text(if (state.category.isBlank()) "Choose category" else state.category)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                state.categories.forEach { c ->
                    DropdownMenuItem(
                        text = { Text(if (c.isBlank()) "(none)" else c) },
                        onClick = { viewModel.onCategoryChange(c); expanded = false },
                    )
                }
            }

            OutlinedTextField(
                value = state.remark,
                onValueChange = viewModel::onRemarkChange,
                label = { Text("Remark") },
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = launchCamera,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Capture") }
            Button(
                onClick = { viewModel.save(onDone) },
                enabled = !state.saving,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Save") }
        }
    }
}
