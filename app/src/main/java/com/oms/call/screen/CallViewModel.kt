package com.oms.call.screen

import android.Manifest
import android.annotation.SuppressLint
import android.app.Application
import android.content.Intent
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.CallLog
import android.provider.ContactsContract
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.os.postDelayed
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.oms.call.model.CallLogItem
import com.oms.call.model.dataEnum.CallLogType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.net.toUri
import com.oms.call.model.Contact

class CallViewModel(application: Application) : AndroidViewModel(application) {

    val context = getApplication<Application>().applicationContext

    private val _callLogs = MutableStateFlow<List<CallLogItem>>(emptyList())
    val callLogs: StateFlow<List<CallLogItem>> = _callLogs

    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts: StateFlow<List<Contact>> = _contacts

    var isAllPermissionsAllowed by mutableStateOf<Boolean?>(null)

    init {
        checkPermissions()
    }


    fun startCall(number: String) {
        if(number.isEmpty()) return
        val intent = Intent(Intent.ACTION_CALL).apply {
            data = "tel:$number".toUri()
            setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }


    private fun getCallLogs() : List<CallLogItem> {
        val list = mutableListOf<CallLogItem>()

        val cursor = context.contentResolver.query(
            CallLog.Calls.CONTENT_URI,
            null,
            null,
            null,
            CallLog.Calls.DATE + " DESC"
        )

        cursor?.use {

            val nameIndex = it.getColumnIndex(CallLog.Calls.CACHED_NAME)
            val numberIndex = it.getColumnIndex(CallLog.Calls.NUMBER)
            val typeIndex = it.getColumnIndex(CallLog.Calls.TYPE)
            val dateIndex = it.getColumnIndex(CallLog.Calls.DATE)
            val durationIndex = it.getColumnIndex(CallLog.Calls.DURATION)

            while (it.moveToNext()) {

                val name = if (nameIndex != -1) it.getString(nameIndex) else null
                val number = it.getString(numberIndex)
                val typeInt = it.getInt(typeIndex)
                val dateLong = it.getLong(dateIndex)
                val durationSec = it.getString(durationIndex)

                val type = when (typeInt) {
                    CallLog.Calls.OUTGOING_TYPE -> CallLogType.OUTGOING
                    CallLog.Calls.INCOMING_TYPE -> CallLogType.INCOMING
                    CallLog.Calls.MISSED_TYPE -> CallLogType.MISSED
                    else -> CallLogType.UNKNOWN
                }

                val date = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                    .format(Date(dateLong))

                list.add(
                    CallLogItem(
                        name = name,
                        number = number,
                        type = type,
                        date = date,
                        duration = getDurationText(durationSec.toLong())
                    )
                )
            }
        }

        return list
    }

    private fun getContacts(): List<Contact> {
        val contacts = mutableListOf<Contact>()

        val cursor = context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            null,
            null,
            null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        )

        cursor?.use {
            val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
            val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

            while (it.moveToNext()) {
                val name = it.getString(nameIndex)
                val number = it.getString(numberIndex)

                contacts.add(Contact(name, number))
            }
        }

        return contacts
    }

    fun loadCallLogs(){
        viewModelScope.launch {
            val callLogs = withContext(Dispatchers.IO){
                getCallLogs()
            }
            _callLogs.value = callLogs
        }
    }

    fun loadContacts(){
        viewModelScope.launch {
            val contacts = withContext(Dispatchers.IO){
                getContacts()
            }
            _contacts.value = contacts
        }
    }

    fun checkPermissions(){
        val isContactPermissionAllowed = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        val isCallPermissionAllowed = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED

        val isCallLogPermissionAllowed = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALL_LOG
        ) == PackageManager.PERMISSION_GRANTED

        isAllPermissionsAllowed = isContactPermissionAllowed && isCallPermissionAllowed && isCallLogPermissionAllowed
    }

    private fun formatDigit(digit: Long) : String{
        var res = digit.toString()

        if(res.length < 2) res = "0$res"

        return res
    }

    private fun getDurationText(timeInSec: Long) : String{
        var t = timeInSec
        val hour = t / (60 * 60)
        t %= (60 * 60)
        val minute = t / (60)
        t %= (60)
        val sec = t

        return "${if(hour != 0L) formatDigit(hour) + "hr " else ""}${if(minute != 0L) formatDigit(minute) + "min " else ""} ${formatDigit(sec)} sec"
    }
}
