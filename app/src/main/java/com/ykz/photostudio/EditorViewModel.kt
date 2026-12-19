package com.ykz.photostudio

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val CAPTION_ID = 0

/** Positions are fractions (0..1) of the finished picture; [size] is a fraction of its width. */
data class Sticker(val id: Int, val emoji: String, val x: Float, val y: Float, val size: Float = 0.15f)

data class EditorState(
    val photo: Bitmap? = null,
    val filter: PhotoFilter = PhotoFilter.ORIGINAL,
    val brightness: Float = 0f,          // -0.5 .. 0.5
    val crop: CropAspect = CropAspect.FULL,
    val quarterTurns: Int = 0,           // 0..3, each is 90 degrees clockwise
    val straighten: Float = 0f,          // -45 .. 45 degrees
    val frame: Frame = Frame.NONE,
    val stickers: List<Sticker> = emptyList(),
    val caption: String = "",
    val captionX: Float = 0.5f,
    val captionY: Float = 0.85f,
    val selectedId: Int? = null,         // what the current drag is moving
    val busy: Boolean = false,
    val message: String? = null,
)

class EditorViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = PhotoRepository(app.contentResolver)
    private val _state = MutableStateFlow(EditorState())
    val state = _state.asStateFlow()
    private var nextStickerId = 1

    fun open(uri: Uri) = runTask("Could not open the photo") {
        val photo = repository.load(uri)
        nextStickerId = 1
        _state.update { EditorState(photo = photo, busy = true) }
    }

    fun save() = runTask("Could not save the photo") {
        val current = _state.value
        val photo = current.photo ?: return@runTask
        repository.save(withContext(Dispatchers.Default) { renderEdit(photo, current) })
        _state.update { it.copy(message = "Saved to Pictures/PhotoStudio") }
    }

    fun setFilter(filter: PhotoFilter) = _state.update { it.copy(filter = filter) }
    fun setBrightness(value: Float) = _state.update { it.copy(brightness = value) }
    fun setCrop(crop: CropAspect) = _state.update { it.copy(crop = crop) }
    fun rotate90() = _state.update { it.copy(quarterTurns = (it.quarterTurns + 1) % 4) }
    fun setStraighten(degrees: Float) = _state.update { it.copy(straighten = degrees) }
    fun setFrame(frame: Frame) = _state.update { it.copy(frame = frame) }
    fun setCaption(text: String) = _state.update { it.copy(caption = text) }

    fun addSticker(emoji: String) = _state.update {
        it.copy(stickers = it.stickers + Sticker(nextStickerId++, emoji, 0.5f, 0.5f))
    }

    fun removeLastSticker() = _state.update { it.copy(stickers = it.stickers.dropLast(1)) }

    /** Called when a drag starts: picks the sticker or caption nearest the finger. */
    fun startDrag(x: Float, y: Float) = _state.update { s ->
        val anchors = buildList {
            if (s.caption.isNotBlank()) add(Anchor(CAPTION_ID, s.captionX, s.captionY))
            s.stickers.forEach { add(Anchor(it.id, it.x, it.y)) }
        }
        s.copy(selectedId = nearestAnchor(anchors, x, y))
    }

    /** [dx] and [dy] are fractions of the picture size. */
    fun dragBy(dx: Float, dy: Float) = _state.update { s ->
        val id = s.selectedId ?: return@update s
        if (id == CAPTION_ID) {
            s.copy(
                captionX = (s.captionX + dx).coerceIn(0f, 1f),
                captionY = (s.captionY + dy).coerceIn(0f, 1f),
            )
        } else {
            s.copy(stickers = s.stickers.map {
                if (it.id == id) it.copy(x = (it.x + dx).coerceIn(0f, 1f), y = (it.y + dy).coerceIn(0f, 1f)) else it
            })
        }
    }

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
}
