package com.oms.call

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.oms.call.screen.ActiveCallScreen
import com.oms.call.screen.CallViewModel
import com.oms.call.screen.CallingScreen
import com.oms.call.screen.DailPadScreen
import com.oms.call.screen.IncomingCallScreen
import com.oms.call.ui.theme.CallTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    lateinit var callViewModel: CallViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        callViewModel = ViewModelProvider(this)
            .get(CallViewModel::class.java)


        setContent {
            val currentState by callViewModel.callState.collectAsState()
            var number by remember { mutableStateOf("") }
            val onNumberChange = { it:String ->
                number += it
            }
            val onDial = {
                if(number.isNotEmpty()){
                    callViewModel.startCall(number)
                    number = ""
                } else {
                    Toast.makeText(
                        this,
                        "Enter Number Please",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            val deleteDigit = {
                if(number.isNotEmpty()){
                    number = number.dropLast(1)
                }
            }

            LaunchedEffect(Unit) {
                delay(5000)
                callViewModel.incomingCall(
                    number = "6767676767",
                    name = "Dolly Chai Wala"
                )
            }
            CallTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                        .background(color = MaterialTheme.colorScheme.background)
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                    ) {
                        AnimatedContent(
                            targetState = currentState,
                            transitionSpec = {
                                    slideInHorizontally { width -> width } + fadeIn() togetherWith
                                            slideOutHorizontally { width -> -width } + fadeOut()
                            },
                            label = ""
                        ) { state ->
                            when (currentState) {
                                CallState.Idle -> DailPadScreen(
                                    number = number,
                                    onDigitClick = onNumberChange,
                                    onDial = onDial,
                                    onDeleteDigit = deleteDigit
                                )
                                is CallState.Calling -> CallingScreen(
                                    number = (currentState as CallState.Calling).number,
                                    onEndCall = callViewModel::endCall
                                )
                                is CallState.Ringing -> IncomingCallScreen(
                                    number = (currentState as CallState.Ringing).number,
                                    name = (currentState as CallState.Ringing).name,
                                    onAccept = callViewModel::acceptCall,
                                    onDecline = callViewModel::endCall,
                                    onEndCall = callViewModel::endCall
                                )
                                is CallState.Active -> ActiveCallScreen(
                                    startTime = (currentState as CallState.Active).startTime,
                                    name = (currentState as CallState.Active).name,
                                    number = (currentState as CallState.Active).number,
                                    onCallEnd = callViewModel::endCall
                                )
                                CallState.Ended -> DailPadScreen(
                                    number = number,
                                    onDigitClick = onNumberChange,
                                    onDial = onDial,
                                    onDeleteDigit = deleteDigit
                                )
                            }
                        }
                    }

                }
            }
        }
    }
}