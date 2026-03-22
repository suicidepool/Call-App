package com.oms.call.screen

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toString
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.oms.call.R
import com.oms.call.screen.component.CallButton
import com.oms.call.screen.component.CircularImage
import com.oms.call.ui.theme.EndCallRed
import kotlinx.coroutines.delay

@Composable
fun ActiveCallScreen(
    modifier: Modifier = Modifier,
    startTime: Long,
    name: String = "",
    number: String,
    onCallEnd: () -> Unit
) {
    var timer by remember { mutableStateOf(0L) }
    var isCallOngoing by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var isOnSpeaker by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (isCallOngoing){
            delay(1000)
            timer = System.currentTimeMillis() - startTime
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        //contact details section
        Column(
            modifier = Modifier
                .weight(3f)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        )
        {
            Text(
                text = getTimerText(timer),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = name.ifEmpty { "Unknown" },
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Mobile $number",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(22.dp))
            CircularImage(
                size = 90.dp
            )
        }

        //buttons section
        Column(
            modifier = Modifier
                .weight(2f)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecondaryButton(
                    icon = R.drawable.outline_volume_mute_24,
                    text = "Mute",
                    activeState = isMuted,
                    onClick = {isMuted = !isMuted}
                )
                Spacer(Modifier.width(32.dp))
                SecondaryButton(
                    icon = R.drawable.outline_mobile_speaker_24,
                    text = "Speaker",
                    activeState = isOnSpeaker,
                    onClick = {isOnSpeaker = !isOnSpeaker}
                )
            }
        }

        //end call
        Column(
            modifier = Modifier
                .weight(2f)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CallButton(
                icon = R.drawable.outline_call_end_24,
                text = "",
                color = EndCallRed,
                onClick = onCallEnd
            )
        }
    }
}

@Composable
private fun SecondaryButton(
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int,
    text: String,
    activeState: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .size(52.dp)
            .clickable(
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = if(activeState) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if(activeState) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

fun formatDigit(digit: Long) : String{
    var res = digit.toString()

    if(res.length < 2) res = "0$res"

    return res
}

fun getTimerText(time: Long) : String{
    var t = time
    val hour = t / (1000 * 60 * 60)
    t %= (1000 * 60 * 60)
    val minute = t / (1000 * 60)
    t %= (1000 * 60)
    val sec = t / 1000

    return "${if(hour != 0L) formatDigit(hour) + ":" else ""}${formatDigit(minute)}:${formatDigit(sec)}"
}


