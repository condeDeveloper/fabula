package com.fabula.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Shape scale wired into [MaterialTheme.shapes].
 * Components reference MaterialTheme.shapes.* for consistency.
 */
val FabulaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small      = RoundedCornerShape(12.dp),
    medium     = RoundedCornerShape(16.dp),
    large      = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/** Direct corner radius values for when you need a Dp, not a Shape. */
object Radius {
    val xs   = 8.dp
    val sm   = 12.dp
    val md   = 16.dp
    val lg   = 24.dp
    val xl   = 32.dp
    val pill = 100.dp  // fully-rounded / stadium
}
