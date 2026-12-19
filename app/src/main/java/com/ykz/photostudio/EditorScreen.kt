package com.ykz.photostudio

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt

private val TABS = listOf("Filter", "Light", "Crop", "Frame", "Stickers", "Text")
private val EMOJI = listOf("😀", "😎", "❤️", "⭐", "🔥", "🎉", "🌈", "🐱")

@Composable
fun EditorScreen(viewModel: EditorViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        uri?.let(viewModel::open)
    }

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val photo = state.photo
            if (photo == null) {
                Text("Choose a photo to start")
            } else {
                val box = cropBox(photo.width, photo.height, state.crop.ratio, state.quarterTurns)
                val (outW, outH) = outputSize(box, state.quarterTurns)
                Canvas(
                    Modifier
                        .aspectRatio(outW.toFloat() / outH)
                        .pointerInput(photo) {
                            detectDragGestures(
                                onDragStart = { viewModel.startDrag(it.x / size.width, it.y / size.height) },
                                onDrag = { change, drag ->
                                    change.consume()
                                    viewModel.dragBy(drag.x / size.width, drag.y / size.height)
                                },
                            )
                        },
                ) {
                    drawIntoCanvas { it.nativeCanvas.drawEdit(photo, state, size.width, size.height) }
                }
            }
            if (state.busy) CircularProgressIndicator()
        }

        if (state.photo != null) {
            ChipRow {
                TABS.forEachIndexed { index, label ->
                    FilterChip(selected = index == tab, onClick = { tab = index }, label = { Text(label) })
                }
            }
            ToolPanel(tab, state, viewModel)
        }

        state.message?.let { Text(it) }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                enabled = !state.busy,
                onClick = { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
            ) { Text("Choose photo") }
            Button(enabled = state.photo != null && !state.busy, onClick = viewModel::save) {
                Text("Save")
            }
        }
    }
}

@Composable
private fun ToolPanel(tab: Int, state: EditorState, vm: EditorViewModel) {
    when (tab) {
        0 -> ChipRow {
            PhotoFilter.entries.forEach { filter ->
                FilterChip(
                    selected = filter == state.filter,
                    onClick = { vm.setFilter(filter) },
                    label = { Text(filter.label) },
                )
            }
        }

        1 -> LabeledSlider(
            label = "Brightness ${(state.brightness * 200).roundToInt()}",
            value = state.brightness,
            range = -0.5f..0.5f,
            onChange = vm::setBrightness,
        )

        2 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipRow {
                CropAspect.entries.forEach { aspect ->
                    FilterChip(
                        selected = aspect == state.crop,
                        onClick = { vm.setCrop(aspect) },
                        label = { Text(aspect.label) },
                    )
                }
                OutlinedButton(onClick = vm::rotate90) { Text("Rotate 90°") }
            }
            LabeledSlider(
                label = "Straighten ${state.straighten.roundToInt()}°",
                value = state.straighten,
                range = -45f..45f,
                onChange = vm::setStraighten,
            )
        }

        3 -> ChipRow {
            Frame.entries.forEach { frame ->
                FilterChip(
                    selected = frame == state.frame,
                    onClick = { vm.setFrame(frame) },
                    label = { Text(frame.label) },
                )
            }
        }

        4 -> Column {
            Text("Tap to add, drag on the photo to move")
            ChipRow {
                EMOJI.forEach { emoji ->
                    FilledTonalButton(onClick = { vm.addSticker(emoji) }) { Text(emoji) }
                }
                TextButton(onClick = vm::removeLastSticker, enabled = state.stickers.isNotEmpty()) {
                    Text("Remove last")
                }
            }
        }

        else -> OutlinedTextField(
            value = state.caption,
            onValueChange = vm::setCaption,
            label = { Text("Caption (drag on the photo to move)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun LabeledSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(label)
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
internal fun ChipRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
