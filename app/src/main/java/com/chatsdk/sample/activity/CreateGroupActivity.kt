package com.chatsdk.sample.activity

import android.app.ProgressDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.chatsdk.AzStackClient
import com.chatsdk.sample.model.User
import com.chatsdk.sample.ui.screens.CreateGroupScreen
import com.chatsdk.sample.ui.theme.ChatSDKTheme

/**
 * Created by luannguyen on 12/10/2015.
 */
class CreateGroupActivity : ComponentActivity() {

    private var progressDialog: ProgressDialog? = null
    private var isInvite = false
    private var groupId = 0
    private var createGroupReceiver: BroadcastReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val extras = intent.extras
        if (extras != null) {
            isInvite = extras.getBoolean("is_invite")
            groupId = extras.getInt("groupId")
        } else if (savedInstanceState != null) {
            isInvite = savedInstanceState.getBoolean("is_invite")
            groupId = savedInstanceState.getInt("groupId")
        }

        val lstUsers = List(10) { i ->
            User("chatsdk_test${i + 1}", "User ${i + 1}")
        }

        setContent {
            ChatSDKTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    var selectedUsers by remember { mutableStateOf(listOf<String>()) }
                    
                    CreateGroupScreen(
                        users = lstUsers,
                        selectedUsers = selectedUsers,
                        onUserToggle = { user ->
                            selectedUsers = if (selectedUsers.contains(user.userId)) {
                                selectedUsers - user.userId
                            } else {
                                selectedUsers + user.userId
                            }
                        },
                        onContinueClick = {
                            if (selectedUsers.size > 1) {
                                progressDialog = ProgressDialog.show(this, "", "Executing...")
                                if (isInvite) {
                                    AzStackClient.getInstance().addUsersToGroup(groupId, selectedUsers)
                                } else {
                                    AzStackClient.getInstance().createGroup("Test", selectedUsers)
                                }
                            } else {
                                println("At least 2 users must be selected")
                            }
                        }
                    )
                }
            }
        }

        registerReceiver()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("is_invite", isInvite)
    }

    private fun registerReceiver() {
        val filter = IntentFilter("com.chatsdk.sample.group.create.done")
        filter.addAction("com.chatsdk.sample.group.invite.done")
        createGroupReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                finish()
            }
        }
        createGroupReceiver?.let { receiver ->
            LocalBroadcastManager.getInstance(this).registerReceiver(receiver, filter)
        }
    }
} 