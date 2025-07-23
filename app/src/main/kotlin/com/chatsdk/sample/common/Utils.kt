package com.chatsdk.sample.common

import android.app.Activity
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.util.Log
import android.view.inputmethod.InputMethodManager
import com.chatsdk.ChatSdkClient
import com.chatsdk.common.Common
import com.chatsdk.exception.ChatSdkException
import com.chatsdk.listener.ChatSdkClickBackCallListener
import com.chatsdk.listener.ChatSdkConnectListener
import com.chatsdk.listener.ChatSdkCountNotifyListener
import com.chatsdk.listener.ChatSdkUserListener
import com.chatsdk.listener.ChatSdkUserPageListener
import com.chatsdk.sample.R
import com.chatsdk.sample.activity.ChatWithActivity
import com.chatsdk.sample.activity.MainActivity
import me.leolin.shortcutbadger.ShortcutBadger
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.regex.Pattern

object Utils {

    private val USERNAME_PATTERN = Pattern.compile("[a-zA-Z0-9\\._\\-]{5,}")

    fun isValidUserName(username: String): Boolean {
        return USERNAME_PATTERN.matcher(username).matches()
    }

    fun hideKeyboard(activity: Activity) {
        try {
            val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            activity.currentFocus?.let { focus ->
                imm.hideSoftInputFromWindow(focus.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    fun connectAZStack(
        chatSdkClient: ChatSdkClient,
        context: Context,
        appUserId: String,
        userCredentials: String,
        name: String,
        handler: Handler,
        dialog: ProgressDialog
    ) {
        context.getSharedPreferences(Constants.PREF_CHATSDK_SAMPlE, Context.MODE_PRIVATE)
            .edit()
            .putString(Constants.PREF_APP_USERID, appUserId)
            .apply()

        ChatSdkClient.getInstance().registerConnectionListenter(object : ChatSdkConnectListener {
            override fun onConnectionConnected(client: ChatSdkClient) { // step 2
                // Connect and authenticate successfully, can start chatting, calling from here
                println("++++++++++onConnectionConnected")
                handler.post {
                    dialog.dismiss()
                    context.startActivity(Intent(context, ChatWithActivity::class.java))
                    (context as MainActivity).finish()
                }
            }

            override fun onConnectionDisconnected(client: ChatSdkClient) {
                //
            }

            override fun onConnectionError(client: ChatSdkClient, e: ChatSdkException) {
                println("++++++++++onConnectionError: ${e.message}")
                handler.post {
                    dialog.dismiss()
                    val builder = AlertDialog.Builder(context)
                    builder.setTitle("Error")
                    builder.setMessage(e.message)
                    builder.setNeutralButton("Ok") { dialog, _ ->
                        dialog.dismiss()
                    }
                    val alertDialog = builder.create()
                    alertDialog.show()
                }
            }
        })

        chatSdkClient.registerUserListener(object : ChatSdkUserListener {
            override fun getUserInfo(chatSdkUserIds: List<String>, purpose: Int) { // step 3
                // This code implemention is only for testing purpose
                // When going into production, you have to implement your own
                // web service to get your app's user info
                val jsonArray = JSONArray()
                Log.e("getUserInfo", chatSdkUserIds.toString())
                for (chatSdkUserId in chatSdkUserIds) {
                    val obContact = getUserInfo(chatSdkUserId)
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

        ChatSdkClient.getInstance().registerUserPageListener(object : ChatSdkUserPageListener {
            override fun getListFriendPage(page: Int) {
                val done = 1
                val arrayContact = JSONArray()
                try {
                    for (i in 1..9) {
                        val obContact = JSONObject()
                        obContact.put("chatSdkUserId", "chatsdk_test$i")
                        obContact.put("name", "User $i")
                        obContact.put("avatar", "")
                        arrayContact.put(obContact)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                ChatSdkClient.getInstance().getListFriendPageComplete(arrayContact, done)
            }

            override fun searchListFriendPage(page: Int, name: String, position: String) {
                //
            }
        })

        ChatSdkClient.getInstance().registerCountNotifyListener(object : ChatSdkCountNotifyListener {
            override fun onUpdateCountNotify(countNotify: Int) {
                ShortcutBadger.applyCount(Config.mContext, Common.badgeNumber)
            }
        })

        ChatSdkClient.getInstance().registerClickBackCallListener(object : ChatSdkClickBackCallListener {
            override fun onClick() {
                context.startActivity(Intent(context, ChatWithActivity::class.java))
            }
        })

        chatSdkClient.connect(appUserId, userCredentials, name) // step 1
    }

    fun connectAZStackForGCM(
        chatSdkClient: ChatSdkClient,
        context: Context,
        appUserId: String,
        userCredentials: String,
        name: String
    ) {
        ChatSdkClient.getInstance().registerConnectionListenter(object : ChatSdkConnectListener {
            override fun onConnectionConnected(client: ChatSdkClient) {
                println(context.getString(R.string.authen_success))
            }

            override fun onConnectionDisconnected(client: ChatSdkClient) {
                println("++++++++++onConnectionDisconnected")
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
            }

            override fun viewUserInfo(chatSdkUserId: String) {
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

        chatSdkClient.connect(appUserId, userCredentials, name)
    }

    fun getUserInfo(chatSdkUserId: String): JSONObject {
        val obContact = JSONObject()
        try {
            obContact.put("chatSdkUserId", chatSdkUserId)
            obContact.put("name", chatSdkUserId)
            obContact.put("avatar", "https://cdn1.iconfinder.com/data/icons/user-pictures/100/male3-512.png")
        } catch (ex: JSONException) {
            ex.printStackTrace()
        }
        return obContact
    }
} 