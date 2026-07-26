package com.middleeastcontainer.ui.dimension

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.middleeastcontainer.ui.components.ContainerCode
import com.middleeastcontainer.ui.components.Eyebrow
import com.middleeastcontainer.ui.components.FileImage
import com.middleeastcontainer.ui.components.MecrcScaffold
import com.middleeastcontainer.ui.components.StatefulScaffold

@Composable
fun DimensionScreen(
    container: String,
    type: String,
    onBackToMenu: () -> Unit,
    onOpenSide: (sideDbName: String) -> Unit,
    onAddExtra: () -> Unit,
    onViewExtra: () -> Unit,
    viewModel: DimensionViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    MecrcScaffold(title = container, onBack = onBackToMenu) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp)) {
                ContainerCode(container)
                Eyebrow(type, Modifier.padding(top = 8.dp))
            }

            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(onClick = onAddExtra, modifier = Modifier.weight(1f)) { Text("Add extra") }
                Button(onClick = onViewExtra, modifier = Modifier.weight(1f)) { Text("View extra") }
                Button(onClick = onBackToMenu, modifier = Modifier.weight(1f)) { Text("Save") }
            }

            StatefulScaffold(
                state = state,
                onRetry = { viewModel.load() },
                emptyMessage = "No sides to capture.",
            ) { rows ->
                LazyColumn(
                    Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(rows) { row ->
                        Card(
                            Modifier.fillMaxWidth().clickable { onOpenSide(row.side.dbName) }
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                // Thumbnail of the captured photo (legacy parity).
                                if (row.absolutePath != null) {
                                    FileImage(
                                        absolutePath = row.absolutePath,
                                        contentDescription = "${row.side.label} photo",
                                        modifier = Modifier.size(72.dp),
                                    )
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(row.side.label, fontWeight = FontWeight.Medium)
                                    Text(
                                        if (row.captured) "Captured — tap to retake" else "Not captured — tap to capture",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                    row.remark?.takeIf { it.isNotBlank() }?.let {
                                        Text("Remark: $it", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
