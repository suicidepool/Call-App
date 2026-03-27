package com.oms.call.model.dataEnum

enum class CallLogType(val text: String) {
    INCOMING("Incoming"),
    OUTGOING("Outgoing"),
    MISSED("Missed"),
    UNKNOWN("Unknown")
}