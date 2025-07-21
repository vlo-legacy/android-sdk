package com.chatsdk.sample.common

import android.app.Activity
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.util.Log
import android.view.inputmethod.InputMethodManager
import com.chatsdk.AzStackClient
import com.chatsdk.common.Common
import com.chatsdk.exception.AzStackException
import com.chatsdk.listener.AzStackClickBackCallListener
import com.chatsdk.listener.AzStackConnectListener
import com.chatsdk.listener.AzStackCountNotifyListener
import com.chatsdk.listener.AzStackUserListener
import com.chatsdk.listener.AzStackUserPageListener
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
        azStackClient: AzStackClient,
        context: Context,
        appUserId: String,
        userCredentials: String,
        name: String,
        handler: Handler,
        dialog: ProgressDialog
    ) {
        context.getSharedPreferences(Constants.PREF_AZSTACK_SAMPlE, Context.MODE_PRIVATE)
            .edit()
            .putString(Constants.PREF_APP_USERID, appUserId)
            .apply()

        AzStackClient.getInstance().registerConnectionListenter(object : AzStackConnectListener {
            override fun onConnectionConnected(client: AzStackClient) { // step 2
                // Connect and authenticate successfully, can start chatting, calling from here
                println("++++++++++onConnectionConnected")
                handler.post {
                    dialog.dismiss()
                    context.startActivity(Intent(context, ChatWithActivity::class.java))
                    (context as MainActivity).finish()
                }
            }

            override fun onConnectionDisconnected(client: AzStackClient) {
                //
            }

            override fun onConnectionError(client: AzStackClient, e: AzStackException) {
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

        azStackClient.registerUserListener(object : AzStackUserListener {
            override fun getUserInfo(azStackUserIds: List<String>, purpose: Int) { // step 3
                // This code implemention is only for testing purpose
                // When going into production, you have to implement your own
                // web service to get your app's user info
                val jsonArray = JSONArray()
                Log.e("getUserInfo", azStackUserIds.toString())
                for (azStackUserId in azStackUserIds) {
                    val obContact = getUserInfo(azStackUserId)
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

        AzStackClient.getInstance().registerUserPageListener(object : AzStackUserPageListener {
            override fun getListFriendPage(page: Int) {
                val done = 1
                val arrayContact = JSONArray()
                try {
                    for (i in 1..9) {
                        val obContact = JSONObject()
                        obContact.put("azStackUserId", "chatsdk_test$i")
                        obContact.put("name", "User $i")
                        obContact.put("avatar", "")
                        arrayContact.put(obContact)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                AzStackClient.getInstance().getListFriendPageComplete(arrayContact, done)
            }

            override fun searchListFriendPage(page: Int, name: String, position: String) {
                //
            }
        })

        AzStackClient.getInstance().registerCountNotifyListener(object : AzStackCountNotifyListener {
            override fun onUpdateCountNotify(countNotify: Int) {
                ShortcutBadger.applyCount(Config.mContext, Common.badgeNumber)
            }
        })

        AzStackClient.getInstance().registerClickBackCallListener(object : AzStackClickBackCallListener {
            override fun onClick() {
                context.startActivity(Intent(context, ChatWithActivity::class.java))
            }
        })

        azStackClient.connect(appUserId, userCredentials, name) // step 1
    }

    fun connectAZStackForGCM(
        azStackClient: AzStackClient,
        context: Context,
        appUserId: String,
        userCredentials: String,
        name: String
    ) {
        AzStackClient.getInstance().registerConnectionListenter(object : AzStackConnectListener {
            override fun onConnectionConnected(client: AzStackClient) {
                println(context.getString(R.string.authen_success))
            }

            override fun onConnectionDisconnected(client: AzStackClient) {
                println("++++++++++onConnectionDisconnected")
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
            }

            override fun viewUserInfo(azStackUserId: String) {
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

        azStackClient.connect(appUserId, userCredentials, name)
    }

    fun getUserInfo(azStackUserId: String): JSONObject {
        val obContact = JSONObject()
        try {
            obContact.put("azStackUserId", azStackUserId)
            obContact.put("name", azStackUserId)
            obContact.put("avatar", "https://cdn1.iconfinder.com/data/icons/user-pictures/100/male3-512.png")
        } catch (ex: JSONException) {
            ex.printStackTrace()
        }
        return obContact
    }
} 