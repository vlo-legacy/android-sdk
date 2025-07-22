package com.chatsdk.sample.activity

import android.app.Activity
import android.app.ProgressDialog
import android.os.Bundle
import android.os.Handler
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.chatsdk.AzOptions
import com.chatsdk.ChatSdkClient
import com.chatsdk.sample.R
import com.chatsdk.sample.common.Constants
import com.chatsdk.sample.common.Utils
import com.chatsdk.sample.ui.screens.MainScreen
import com.chatsdk.sample.ui.theme.ChatSDKTheme

class MainActivity : ComponentActivity() {
    private var dialog: ProgressDialog? = null
    private var chatSdkClient: ChatSdkClient? = null
    private val handler = Handler()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChatSDKTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    MainScreen(
                        onContinueClick = { username ->
                            connect(username, "", username)
                        }
                    )
                }
            }
        }
    }

    private fun connect(chatSdkUserId: String, userCredentials: String, name: String) {
        dialog = ProgressDialog.show(this, "", getString(R.string.connecting))
        dialog?.setCancelable(false)
        dialog?.show()
        
        if (chatSdkClient == null) {
            val azOptions = AzOptions()
//            azOptions.setChatSdkServerType(AzOptions.TYPE_CHATSDK_SERVER_PRODUCTION)
            azOptions.sdkId = 1
            azOptions.googleCloudMessagingId = Constants.senderId
            chatSdkClient = ChatSdkClient.newInstance(this, Constants.appId,
                    Constants.public_key, azOptions)
            chatSdkClient?.setUseSsl(false)
        }
        chatSdkClient?.let { client ->
            dialog?.let { dlg ->
                Utils.connectAZStack(client, this, chatSdkUserId, userCredentials, name, handler, dlg)
            }
        }
    }
} 