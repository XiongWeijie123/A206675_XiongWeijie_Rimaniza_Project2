package com.example.ecotrack.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// ===========================================================
// MATERIAL 3 SHAPES
// One shape scale, applied through MaterialTheme.shapes.*
// instead of `RoundedCornerShape(20.dp)` sprinkled everywhere.
// Cards use `large`, inputs use `medium`, chips/badges use the
// full `CircleShape` from MaterialTheme.shapes or CircleShape.
// ===========================================================

val Shapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(30.dp)
)
