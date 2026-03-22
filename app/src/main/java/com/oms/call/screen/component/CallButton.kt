package com.oms.call.screen.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun CallButton(
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int,
    text: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(
            modifier = Modifier
                .size(68.dp),
            onClick = onClick,
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = color,
                contentColor = MaterialTheme.colorScheme.background
            )
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = "dial",
                modifier = Modifier
                    .size(24.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        if(text.isNotEmpty())
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
    }

}