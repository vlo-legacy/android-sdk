package com.chatsdk.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.IBinder;
import androidx.core.app.NotificationCompat;

import com.chatsdk.R;
import com.chatsdk.activity.CallFromActivity;
import com.chatsdk.activity.CallToActivity;
import com.chatsdk.common.Constant;

import java.util.Objects;

public class CallNotificationService extends Service {
    public static final String ACTION = "NotifyServiceAction";
    public static final String STOP_SERVICE_BROADCAST_KEY = "StopServiceBroadcastCall";
    public static final int RQS_STOP_SERVICE = 1;
    CallNotificationService.NotifyServiceReceiver notifyServiceReceiver;

    public CallNotificationService() {
    }

    public void onCreate() {
        notifyServiceReceiver = new CallNotificationService.NotifyServiceReceiver();
        super.onCreate();
    }

    public int onStartCommand(Intent intent, int flags, int startId) {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(ACTION);
        registerReceiver(notifyServiceReceiver, intentFilter);

        int classActivity = intent.getIntExtra(Constant.AREA_NAME, -1);
        String name = intent.getStringExtra(Constant.NAME_CALL);

        if (classActivity > -1) {
            Intent myIntent;
            if (classActivity == 0) {
                myIntent = new Intent(this, CallFromActivity.class);
            } else {
                myIntent = new Intent(this, CallToActivity.class);
            }

            myIntent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            PendingIntent pendingIntent = PendingIntent.getActivity(getBaseContext(), 0, myIntent, PendingIntent.FLAG_ONE_SHOT);
            String CHANNEL_ID = "call_channel";
            NotificationCompat.Builder notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(R.drawable.azstack_ic_call_white)
                    .setContentTitle(name)
                    .setContentText("Tap to return to call")
                    .setVibrate(new long[]{200L, 300L})
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .setOngoing(true);

            NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (notificationManager != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    int importance = NotificationManager.IMPORTANCE_HIGH;
                    NotificationChannel mChannel = new NotificationChannel(CHANNEL_ID, "call", importance);
                    notification.setChannelId(CHANNEL_ID);
                    mChannel.enableVibration(true);
                    mChannel.setVibrationPattern(new long[]{200L, 300L});
                    notificationManager.createNotificationChannel(mChannel);
                }

                notificationManager.notify(0, notification.build());
            }
        }

        return super.onStartCommand(intent, flags, startId);
    }

    public void onDestroy() {
        this.unregisterReceiver(notifyServiceReceiver);
        super.onDestroy();
    }

    public IBinder onBind(Intent arg0) {
        return null;
    }

    public class NotifyServiceReceiver extends BroadcastReceiver {
        public NotifyServiceReceiver() {
        }

        public void onReceive(Context arg0, Intent arg1) {
            int rqs = arg1.getIntExtra(STOP_SERVICE_BROADCAST_KEY, 0);
            if (rqs == RQS_STOP_SERVICE) {
                CallNotificationService.this.stopSelf();
                ((NotificationManager) Objects.requireNonNull(CallNotificationService.this.getSystemService(NOTIFICATION_SERVICE))).cancelAll();
            }

        }
    }
}
