package com.chatsdk.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.common.Utils;

/**
 * Created by tantn on 3/21/2016.
 */
public class AzStackNotificationReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Utils.log("delete notification nhe");
        if (Common.preferences == null) {
            Common.preferences = context.getSharedPreferences(Constant.PREF_APP, Context.MODE_PRIVATE);
        }
        PrefUtils.putBoolean(Constant.PREF_IS_NOTIFICATION_DISPLAY, false);
    }
}
