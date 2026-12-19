package com.ykz.photostudio

/** [thickness] is a fraction of the shorter side of the picture. */
enum class Frame(val label: String, val color: Int, val thickness: Float) {
    NONE("None", 0, 0f),
    WHITE("White", 0xFFFFFFFF.toInt(), 0.05f),
    BLACK("Black", 0xFF000000.toInt(), 0.05f),
    GOLD("Gold", 0xFFD4AF37.toInt(), 0.04f),
}
