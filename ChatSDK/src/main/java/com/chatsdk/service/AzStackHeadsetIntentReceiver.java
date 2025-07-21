package com.chatsdk.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Created by tantn on 6/1/2016.
 */
public class AzStackHeadsetIntentReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction().equals(Intent.ACTION_HEADSET_PLUG)) {
            int state = intent.getIntExtra("state", -1);
            switch (state) {
                case 0:
                    NotifyService.notifyHeadset(false);
                    break;
                case 1:
                    NotifyService.notifyHeadset(true);
                    break;
            }
        }
    }
}
