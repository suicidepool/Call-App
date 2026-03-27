package com.oms.call.model

import com.oms.call.model.dataEnum.CallLogType

data class CallLogItem(
    val name: String?,
    val number: String,
    val type: CallLogType,
    val date: String,
    val duration: String
)
