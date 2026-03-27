package com.oms.call.screen

import android.Manifest
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.oms.call.R
import com.oms.call.model.CallLogItem
import com.oms.call.model.dataEnum.CallLogType
import com.oms.call.screen.component.CallButton
import com.oms.call.ui.theme.EndCallRed
import kotlinx.coroutines.launch
import kotlin.math.log

@Composable
fun DailPadScreen(
    modifier: Modifier = Modifier,
    callVM: CallViewModel,
) {

    var number by remember { mutableStateOf("") }
    val callLogs by callVM.callLogs.collectAsState()

    val onDigitClick = { it:String ->
        number += it
    }
    val onDial = {
        if(number.isNotEmpty()){
            callVM.startCall(number)
            number = ""
        } else {
            Toast.makeText(
                callVM.context,
                "Enter Number Please",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val onDeleteDigit = {
        if(number.isNotEmpty()){
            number = number.dropLast(1)
        }
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            DialPad(
                number = number,
                onDial = onDial,
                onDigitClick = onDigitClick,
                onDeleteDigit = onDeleteDigit
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
        ) {

            items(callLogs){ callLog ->
                CallLogItemCard(
                    number = callLog.number,
                    name =  callLog.name,
                    type = callLog.type,
                    date = callLog.date,
                    duration = callLog.duration,
                    onClick = {
                        callVM.startCall(callLog.number)
                    }
                )
                Spacer(Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun CallLogItemCard(
    modifier: Modifier = Modifier,
    name: String?,
    number: String,
    type: CallLogType,
    date: String,
    duration: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .padding(horizontal = 22.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
            ) {
                Text(
                    text = date,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = name ?: "Unknown",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = number,
                    style = MaterialTheme.typography.titleSmall
                )
            }

            Column(
                modifier = Modifier
            ){
                Text(
                    text = type.text,
                    style = MaterialTheme.typography.titleSmall,
                    color = if(type == CallLogType.MISSED) EndCallRed else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (type != CallLogType.MISSED)
                Text(
                    text =  duration,
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
    }
}

@Composable
fun DialPad(
    modifier: Modifier = Modifier,
    number: String,
    onDial: () -> Unit,
    onDeleteDigit: () -> Unit,
    onDigitClick: (String) -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    )
    {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if(number.isNotEmpty())
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(10f),
                    textAlign = TextAlign.End
                )

                IconButton(
                    modifier = Modifier.weight(1f),
                    onClick = onDeleteDigit
                ) {
                    Icon(
                        painter = painterResource(R.drawable.icon_delete),
                        contentDescription = "delete",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                modifier = Modifier,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val digitList = listOf(
                    listOf("1","2","3"),
                    listOf("4","5","6"),
                    listOf("7","8","9"),
                    listOf("*","0","#")
                )


                digitList.forEach{ row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        row.forEach { digit ->
                            DigitButton(
                                digit = digit
                            ) {
                                onDigitClick(digit)
                            }
                        }
                    }

                }
            }

            CallButton(
                icon = R.drawable.outline_call_24,
                text = "",
                color = MaterialTheme.colorScheme.primary,
                onClick = onDial
            )
        }
    }
}

@Composable
private fun DigitButton(
    modifier: Modifier = Modifier,
    digit: String,
    onClick: () -> Unit
) {
    Button(
        modifier = modifier
            .size(62.dp),
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Text(
            text = digit,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1
        )
    }
}