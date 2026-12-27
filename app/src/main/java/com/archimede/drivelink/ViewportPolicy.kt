package com.archimede.drivelink

/** All dimensions refer to the current inset-adjusted Compose viewport, in dp. */
internal data class ViewportPolicy(
    val wideBluetooth: Boolean,
    val scrollHeader: Boolean,
    val scrollDock: Boolean
)
internal fun viewportPolicy(width: Float, height: Float, fontScale: Float): ViewportPolicy {
    val scale = fontScale.coerceAtLeast(1f)
    val rows = 4 / dockColumns(width,scale)
    return ViewportPolicy(
        wideBluetooth = width >= 600f * scale,
        scrollHeader = height < 360f * scale,
        scrollDock = height < (150f + rows * 70f) * scale
    )
}
internal fun compactGtRow(width: Float, fontScale: Float): Boolean =
    width < 285f * fontScale.coerceAtLeast(1f)
internal fun dockColumns(width: Float, fontScale: Float): Int =
    if (width >= 300f * fontScale.coerceAtLeast(1f)) 4 else if (width >= 150f * fontScale.coerceAtLeast(1f)) 2 else 1
