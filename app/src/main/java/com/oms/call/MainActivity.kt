package com.oms.call

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.oms.call.screen.CallViewModel
import com.oms.call.screen.ContactsScreen
import com.oms.call.screen.DailPadScreen
import com.oms.call.ui.theme.CallTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    lateinit var callViewModel: CallViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        callViewModel = ViewModelProvider(this)
            .get(CallViewModel::class.java)


        setContent {

            var currentScreen by remember { mutableStateOf<Screen>(Screen.DIAL) }
            val scope = rememberCoroutineScope()

            val multiplePermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { permissions ->

                    val callGranted = permissions[Manifest.permission.CALL_PHONE] == true
                    val contactsGranted = permissions[Manifest.permission.READ_CONTACTS] == true
                    val logsGranted = permissions[Manifest.permission.READ_CALL_LOG] == true

                    if(callGranted &&  contactsGranted && logsGranted){
                        scope.launch {
                            callViewModel.loadCallLogs()
                            callViewModel.loadContacts()
                            currentScreen = Screen.DIAL
                        }
                    }

                    callViewModel.checkPermissions()
                }

            LaunchedEffect(Unit) {
                multiplePermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.CALL_PHONE,
                        Manifest.permission.READ_CONTACTS,
                        Manifest.permission.READ_CALL_LOG
                    )
                )
            }



            CallTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color = MaterialTheme.colorScheme.background),
                    bottomBar = {
                        BottomNavBar(
                            selectedNav = currentScreen,
                            onSwitchNav = {
                                currentScreen = it
                            }
                        )
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                    ) {

                        if(callViewModel.isAllPermissionsAllowed == true)
                            AnimatedContent(
                                targetState = currentScreen,
                                transitionSpec = {
                                        slideInHorizontally { width -> width } + fadeIn() togetherWith
                                                slideOutHorizontally { width -> -width } + fadeOut()
                                },
                                label = ""
                            ) { screen ->
                                when (screen) {
                                    Screen.DIAL -> DailPadScreen(
                                        callVM = callViewModel
                                    )
                                    Screen.CONTACTS -> {
                                        ContactsScreen(
                                            callViewModel = callViewModel
                                        )
                                    }
                                }
                            }
                        else if(callViewModel.isAllPermissionsAllowed == false)
                            Column(
                                modifier = Modifier
                                    .fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ){
                                Button(
                                    onClick = {
                                        scope.launch {
                                            val intent = Intent(
                                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.fromParts("package", packageName, null)
                                            )
                                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            startActivity(intent)
                                        }
                                    }
                                ){
                                    Text(
                                        text = "Allow Permission to Continue"
                                    )
                                }
                            }
                    }

                }
            }
        }
    }

    override fun onResume() {
        super.onResume()

        if(callViewModel.isAllPermissionsAllowed == true){
            callViewModel.loadCallLogs()
            callViewModel.loadContacts()
        }
    }
}


@Composable
fun BottomNavBar(
    modifier: Modifier = Modifier,
    selectedNav: Screen?,
    onSwitchNav: (Screen) -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NavButton(
            icon = R.drawable.outline_call_24,
            text = "Dial",
            activeState = selectedNav == Screen.DIAL,
            onClick = {
                if(selectedNav != Screen.DIAL)
                onSwitchNav(Screen.DIAL)
            }
        )
        Spacer(Modifier.width(32.dp))
        NavButton(
            icon = R.drawable.icon_profile,
            text = "Contacts",
            activeState = selectedNav == Screen.CONTACTS,
            onClick = {
                if(selectedNav != Screen.CONTACTS)
                    onSwitchNav(Screen.CONTACTS)
            }
        )
    }
}

@Composable
private fun NavButton(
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