package com.chatsdk.sample

import androidx.multidex.MultiDexApplication
import com.chatsdk.sample.common.Config

/**
 * Created by Zaider
 */
class MyApplication : MultiDexApplication() {

    override fun onCreate() {
        super.onCreate()
        Config.mContext = applicationContext
    }
} 