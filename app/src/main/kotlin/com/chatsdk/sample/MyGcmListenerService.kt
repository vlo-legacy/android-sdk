/*
 * Copyright 2012 Google Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.chatsdk.sample

import android.os.Bundle
import com.chatsdk.ChatSdkClient
import com.chatsdk.exception.ChatSdkException
import com.chatsdk.listener.ChatSdkConnectListener
import com.chatsdk.listener.ChatSdkUserListener
import com.chatsdk.sample.common.Constants
import com.chatsdk.sample.common.Utils
import com.google.android.gms.gcm.GcmListenerService
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * IntentService responsible for handling GCM messages.
 */
class MyGcmListenerService : GcmListenerService() {

    override fun onMessageReceived(from: String, data: Bundle) {
        // Implement connect ChatSDK service here
        val chatSdkClient = ChatSdkClient.newInstance(this, Constants.appId, Constants.public_key)
        
        ChatSdkClient.getInstance().registerConnectionListenter(object : ChatSdkConnectListener {
            override fun onConnectionConnected(client: ChatSdkClient) {
                // Connect and authenticate successfully, can start chatting, calling from here
                println("++++++++++onConnectionConnected")
            }

            override fun onConnectionDisconnected(client: ChatSdkClient) {
                //
            }

            override fun onConnectionError(client: ChatSdkClient, e: ChatSdkException) {
                println("++++++++++onConnectionError: ${e.message}")
            }
        })

        chatSdkClient.registerUserListener(object : ChatSdkUserListener {
            override fun getUserInfo(chatSdkUserIds: List<String>, purpose: Int) {
                // This code implemention is only for testing purpose
                // When going into production, you have to implement your own
                // web service to get your app's user info
                val jsonArray = JSONArray()
                for (chatSdkUserId in chatSdkUserIds) {
                    val obContact = Utils.getUserInfo(chatSdkUserId)
                    jsonArray.put(obContact)
                }
                chatSdkClient.getUserInfoComplete(jsonArray, purpose)
            }

            override fun viewUserInfo(appUserId: String) {
                //
            }

            override fun getListFriend(): JSONArray {
                val jsonArray = JSONArray()
                for (i in 1..9) {
                    try {
                        val user = JSONObject()
                        user.put("chatSdkUserId", "chatsdk_test$i")
                        user.put("name", "User $i")
                        user.put("avatar", "")
                        jsonArray.put(user)
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                }
                return jsonArray
            }
        })
        
        ChatSdkClient.getInstance().showNotification(this, data)
    }
} 