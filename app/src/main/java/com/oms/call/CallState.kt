package com.oms.call

sealed class CallState {
    object Idle : CallState()
    data class Calling(val number: String, val name: String) : CallState()
    data class Ringing(val number: String, val name: String) : CallState()
    data class Active(val number: String,val name: String, val startTime: Long) : CallState()
    object Ended : CallState()
}