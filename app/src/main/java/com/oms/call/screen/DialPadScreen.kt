package com.oms.call.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.oms.call.R
import com.oms.call.screen.component.CallButton

@Composable
fun DailPadScreen(
    modifier: Modifier = Modifier,
    number: String,
    onDigitClick: (String) -> Unit,
    onDeleteDigit: () -> Unit,
    onDial: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {

        //to show contacts
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {

        }

        //dail pad
        DialPad(
            number = number,
            onDial = onDial,
            onDigitClick = onDigitClick,
            onDeleteDigit = onDeleteDigit
        )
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