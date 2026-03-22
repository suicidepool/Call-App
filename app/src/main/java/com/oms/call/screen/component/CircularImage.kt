package com.oms.call.screen.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.oms.call.R

@Composable
fun CircularImage(
    @DrawableRes image:Int? = null,
    size: Dp
) {

    Card(
        modifier = Modifier
            .size(size),
        shape = CircleShape,
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Image(
            painter = painterResource(image ?: R.drawable.image_empty_profile),
            contentDescription = "profile picture",
            modifier = Modifier
                .fillMaxSize()
                .clip(shape = CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}