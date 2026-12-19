package com.ykz.photostudio

/** Each filter is a 4x5 colour matrix (RGBA rows, last column is an offset). */
enum class PhotoFilter(val label: String, val matrix: FloatArray) {
    ORIGINAL("Original", matrix(1f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f)),
    MONO("Mono", matrix(.213f, .715f, .072f, .213f, .715f, .072f, .213f, .715f, .072f)),
    SEPIA("Sepia", matrix(.393f, .769f, .189f, .349f, .686f, .168f, .272f, .534f, .131f)),
    WARM("Warm", matrix(1.1f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, .9f)),
    COOL("Cool", matrix(.9f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 1.1f)),
}

private fun matrix(vararg c: Float) = floatArrayOf(
    c[0], c[1], c[2], 0f, 0f,
    c[3], c[4], c[5], 0f, 0f,
    c[6], c[7], c[8], 0f, 0f,
    0f, 0f, 0f, 1f, 0f,
)
