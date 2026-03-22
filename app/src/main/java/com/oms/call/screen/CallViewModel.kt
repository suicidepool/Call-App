package com.oms.call.screen

import androidx.lifecycle.ViewModel
import com.oms.call.CallState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class CallViewModel : ViewModel() {
    private val _callState = MutableStateFlow<CallState>(CallState.Idle)
    val callState = _callState.asStateFlow()

    fun startCall(number: String) {
        _callState.value = CallState.Calling(number, name = "")
    }

    fun incomingCall(number: String, name: String){
        _callState.value = CallState.Ringing(number, name)
    }

    fun acceptCall(){
        val current = _callState.value
        if(current is CallState.Ringing) {
            _callState.value = CallState.Active(
                number = current.number,
                startTime = System.currentTimeMillis(),
                name = current.name
            )
        }
    }

    fun endCall(){
        _callState.value = CallState.Ended
    }
}