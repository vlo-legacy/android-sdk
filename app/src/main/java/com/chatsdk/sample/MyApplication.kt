package com.chatsdk.sample

import androidx.multidex.MultiDexApplication
import com.chatsdk.sample.common.Config

/**
 * Created by luannguyen on 10/9/2015.
 */
class MyApplication : MultiDexApplication() {

    override fun onCreate() {
        super.onCreate()
        Config.mContext = applicationContext
    }
} 