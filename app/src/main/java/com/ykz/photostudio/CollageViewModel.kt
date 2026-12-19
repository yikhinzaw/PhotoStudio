package com.ykz.photostudio

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** [ratio] is width / height. */
enum class CollageShape(val label: String, val ratio: Float) {
    SQUARE("Square", 1f),
    PORTRAIT("Portrait", 0.8f),
    LANDSCAPE("Landscape", 1.5f),
}

enum class CollageBackground(val label: String, val color: Int) {
    WHITE("White", 0xFFFFFFFF.toInt()),
    BLACK("Black", 0xFF000000.toInt()),
    GREY("Grey", 0xFF9E9E9E.toInt()),
    BLUSH("Blush", 0xFFF4C7C3.toInt()),
}

data class CollageState(
    val photos: List<Bitmap> = emptyList(),
    val layoutIndex: Int = 0,
    val spacing: Float = 0.02f,   // fraction of the width, 0 .. 0.08
    val corners: Float = 0f,      // fraction of the shorter side, 0 .. 0.1
    val shape: CollageShape = CollageShape.SQUARE,
    val background: CollageBackground = CollageBackground.WHITE,
    val busy: Boolean = false,
    val message: String? = null,
) {
    val layout: CollageLayout? get() = collageLayouts(photos.size).getOrNull(layoutIndex)
}

class CollageViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = PhotoRepository(app.contentResolver)
    private val _state = MutableStateFlow(CollageState())
    val state = _state.asStateFlow()

    fun open(uris: List<Uri>) {
        if (uris.size < 2) {
            _state.update { it.copy(message = "Pick at least 2 photos") }
            return
        }
        runTask("Could not open the photos") {
            val photos = uris.take(MAX_COLLAGE_PHOTOS).map { repository.load(it, LOAD_SIDE) }
            _state.update { it.copy(photos = photos, layoutIndex = 0) }
        }
    }

    fun save() = runTask("Could not save the collage") {
        val current = _state.value
        if (current.layout == null) return@runTask
        val width = OUTPUT_WIDTH
        val height = (width / current.shape.ratio).toInt()
        val bitmap = withContext(Dispatchers.Default) {
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also {
                Canvas(it).drawCollage(current, width.toFloat(), height.toFloat())
            }
        }
        repository.save(bitmap)
        _state.update { it.copy(message = "Saved to Pictures/PhotoStudio") }
    }

    fun setLayout(index: Int) = _state.update { it.copy(layoutIndex = index) }
    fun setSpacing(value: Float) = _state.update { it.copy(spacing = value) }
    fun setCorners(value: Float) = _state.update { it.copy(corners = value) }
    fun setShape(shape: CollageShape) = _state.update { it.copy(shape = shape) }
    fun setBackground(background: CollageBackground) = _state.update { it.copy(background = background) }
    fun shuffle() = _state.update { it.copy(photos = it.photos.shuffled()) }

    private fun runTask(error: String, block: suspend () -> Unit) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true, message = null) }
        viewModelScope.launch {
            try {
                block()
            } catch (e: Exception) {
                _state.update { it.copy(message = error) }
            } finally {
                _state.update { it.copy(busy = false) }
            }
        }
    }

    private companion object {
        const val LOAD_SIDE = 1536     // smaller copies keep six photos within memory
        const val OUTPUT_WIDTH = 2048
    }
}
