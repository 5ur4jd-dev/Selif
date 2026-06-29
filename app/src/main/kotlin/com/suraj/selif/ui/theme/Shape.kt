package com.suraj.selif.ui.theme

/**
 * Selif — Shape Definitions
 * Material 3 shape tokens
 */

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val SelifShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

// Component-specific shapes
val SongItemShape = RoundedCornerShape(8.dp)
val CardShape = RoundedCornerShape(12.dp)
val PlayerSheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
val BottomNavShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
val NowPlayingArtShape = RoundedCornerShape(16.dp)
val SearchBarShape = RoundedCornerShape(24.dp)
val ButtonShape = RoundedCornerShape(20.dp)
