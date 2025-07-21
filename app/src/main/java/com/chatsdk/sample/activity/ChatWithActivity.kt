package com.chatsdk.sample.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.chatsdk.AzStackClient
import com.chatsdk.activity.ConversationActivity
import com.chatsdk.activity.RecentActivity
import com.chatsdk.sample.model.User
import com.chatsdk.sample.ui.screens.ChatWithScreen
import com.chatsdk.sample.ui.theme.ChatSDKTheme

class ChatWithActivity : ComponentActivity() {

    private val lstUsers = listOf(
        User("ios_user1", "User 1"),
        User("hi", "User 2"),
        User("chatsdk_test3", "User 3"),
        User("user4", "User 4")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChatSDKTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    ChatWithScreen(
                        users = lstUsers,
                        onUserClick = { user ->
                            AzStackClient.getInstance().startChat(this, user.userId, user.name, "")
                        },
                        onConversationsClick = {
                            startActivity(Intent(this, ConversationActivity::class.java))
                        },
                        onCreateGroupClick = {
                            startActivity(Intent(this, RecentActivity::class.java))
                        },
                        onCallOutClick = { phoneNumber ->
                            AzStackClient.getInstance().startNewCallOut(this, null,
                                    phoneNumber, "", phoneNumber, "")
                        }
                    )
                }
            }
        }
    }
} 