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
import com.chatsdk.AzStackClient
import com.chatsdk.exception.AzStackException
import com.chatsdk.listener.AzStackConnectListener
import com.chatsdk.listener.AzStackUserListener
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
        val azStackClient = AzStackClient.newInstance(this, Constants.appId, Constants.public_key)
        
        AzStackClient.getInstance().registerConnectionListenter(object : AzStackConnectListener {
            override fun onConnectionConnected(client: AzStackClient) {
                // Connect and authenticate successfully, can start chatting, calling from here
                println("++++++++++onConnectionConnected")
            }

            override fun onConnectionDisconnected(client: AzStackClient) {
                //
            }

            override fun onConnectionError(client: AzStackClient, e: AzStackException) {
                println("++++++++++onConnectionError: ${e.message}")
            }
        })

        azStackClient.registerUserListener(object : AzStackUserListener {
            override fun getUserInfo(azStackUserIds: List<String>, purpose: Int) {
                // This code implemention is only for testing purpose
                // When going into production, you have to implement your own
                // web service to get your app's user info
                val jsonArray = JSONArray()
                for (azStackUserId in azStackUserIds) {
                    val obContact = Utils.getUserInfo(azStackUserId)
                    jsonArray.put(obContact)
                }
                azStackClient.getUserInfoComplete(jsonArray, purpose)
            }

            override fun viewUserInfo(appUserId: String) {
                //
            }

            override fun getListFriend(): JSONArray {
                val jsonArray = JSONArray()
                for (i in 1..9) {
                    try {
                        val user = JSONObject()
                        user.put("azStackUserId", "chatsdk_test$i")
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
        
        AzStackClient.getInstance().showNotification(this, data)
    }
} 