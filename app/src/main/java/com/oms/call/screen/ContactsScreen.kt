package com.oms.call.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ContactsScreen(
    modifier: Modifier = Modifier,
    callViewModel: CallViewModel
) {
    val contacts by callViewModel.contacts.collectAsState()
    LazyColumn(
        modifier = modifier
            .fillMaxSize(),
    ) {

        items(contacts){ callLog ->
            ContactItem (
                number = callLog.number,
                name =  callLog.name,
                onClick = {
                    callViewModel.startCall(callLog.number)
                }
            )
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun ContactItem(
    modifier: Modifier = Modifier,
    name: String?,
    number: String,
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
                    text = name ?: "Unknown",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = number,
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}