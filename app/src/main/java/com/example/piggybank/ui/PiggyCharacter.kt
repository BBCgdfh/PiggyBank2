package com.example.piggybank.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.piggybank.R

/**
 * One shared raster mascot asset, used everywhere the app renders Pinky.
 * Keeping the original render as an image avoids the flat vector redraw
 * that previously made the mascot look like a different character.
 */
@Composable
internal fun PiggyCharacter(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.pinky_reference),
        contentDescription = "Пинки — розовый 3D-поросёнок",
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}
