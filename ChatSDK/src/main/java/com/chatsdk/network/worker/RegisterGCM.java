package com.chatsdk.network.worker;


import android.content.Context;
import android.content.SharedPreferences;

import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.network.packet.Packet;

public class RegisterGCM extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        int r = (Integer) packet.getField("r");
        SharedPreferences preferences = Common.context.getSharedPreferences(Constant.PREF_APP, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        if (r == 1) {
            editor.putBoolean(Constant.PREF_GCM_REGISTERED_APP_SERVER, true);
            editor.commit();
        }
    }

}
