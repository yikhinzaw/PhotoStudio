package com.ykz.photostudio

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt

private val COLLAGE_TABS = listOf("Layout", "Style", "Canvas")

@Composable
fun CollageScreen(viewModel: CollageViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val picker = rememberLauncherForActivityResult(PickMultipleVisualMedia(MAX_COLLAGE_PHOTOS)) { uris ->
        if (uris.isNotEmpty()) viewModel.open(uris)
    }

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (state.layout == null) {
                Text("Choose 2 to $MAX_COLLAGE_PHOTOS photos to start")
            } else {
                Canvas(Modifier.aspectRatio(state.shape.ratio)) {
                    drawIntoCanvas { it.nativeCanvas.drawCollage(state, size.width, size.height) }
                }
            }
            if (state.busy) CircularProgressIndicator()
        }

        if (state.layout != null) {
            ChipRow {
                COLLAGE_TABS.forEachIndexed { index, label ->
                    FilterChip(selected = index == tab, onClick = { tab = index }, label = { Text(label) })
                }
            }
            CollageTools(tab, state, viewModel)
        }

        state.message?.let { Text(it) }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                enabled = !state.busy,
                onClick = { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
            ) { Text("Choose photos") }
            Button(enabled = state.layout != null && !state.busy, onClick = viewModel::save) {
                Text("Save")
            }
        }
    }
}

@Composable
private fun CollageTools(tab: Int, state: CollageState, vm: CollageViewModel) {
    when (tab) {
        0 -> ChipRow {
            collageLayouts(state.photos.size).forEachIndexed { index, layout ->
                FilterChip(
                    selected = index == state.layoutIndex,
                    onClick = { vm.setLayout(index) },
                    label = { Text(layout.name) },
                )
            }
            OutlinedButton(onClick = vm::shuffle) { Text("Shuffle photos") }
        }

        1 -> Column {
            LabeledSlider(
                label = "Spacing ${(state.spacing * 100).roundToInt()}",
                value = state.spacing,
                range = 0f..0.08f,
                onChange = vm::setSpacing,
            )
            LabeledSlider(
                label = "Rounded corners ${(state.corners * 100).roundToInt()}",
                value = state.corners,
                range = 0f..0.1f,
                onChange = vm::setCorners,
            )
        }

        else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipRow {
                CollageShape.entries.forEach { shape ->
                    FilterChip(
                        selected = shape == state.shape,
                        onClick = { vm.setShape(shape) },
                        label = { Text(shape.label) },
                    )
                }
            }
            ChipRow {
                CollageBackground.entries.forEach { background ->
                    FilterChip(
                        selected = background == state.background,
                        onClick = { vm.setBackground(background) },
                        label = { Text(background.label) },
                    )
                }
            }
        }
    }
}
