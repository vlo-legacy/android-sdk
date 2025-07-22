package com.chatsdk;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Vibrator;
import androidx.core.app.NotificationCompat;

import com.chatsdk.activity.ChatActivity;
import com.chatsdk.common.Constant;
import com.chatsdk.network.packet.ServiceType;

public class AzGCM {
    public static void onMessage(Context context, Bundle data) {
        String strToUserId = data.getString("pushToId");
        int toUserId = Integer.parseInt(strToUserId);
        int myUserId = context.getSharedPreferences(Constant.PREF_APP, Context.MODE_PRIVATE).getInt(
                Constant.PREF_USER_ID, 0);
        if (toUserId != myUserId) {
            return;
        }
        String strUserId = data.getString("pushFromId");
        int userId = Integer.parseInt(strUserId);
        String message = data.getString("pushMessage").trim();
        String name = data.getString("pushFrom");
        String strPacketType = data.getString("pushPacketType");
        int pushPacketType = 0;
        try {
            pushPacketType = Integer.parseInt(strPacketType);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        if (pushPacketType == ServiceType.HAVE_MESSAGE.getValue()) {
            showNotification(context, userId, name, message);
        } else if (pushPacketType == ServiceType.CALL_INVITE.getValue()) {
            System.out.println("Push call");
        }
    }

    /**
     * Issues a notification to inform the user that server has sent a message.
     */
    public static void showNotification(Context context, int userId, String name, String message) {
        ((Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE)).vibrate(500);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context);
        builder.setSmallIcon(R.drawable.chatsdk_notify_icon);
        builder.setContentTitle(name);
        String text = message;
        SharedPreferences preferences = context.getSharedPreferences(Constant.PREF_APP, Context.MODE_PRIVATE);
        if (!preferences.getBoolean(Constant.PREF_NEW_MSG_PREVIEW, true)) {
            text = context.getString(R.string.chatsdk_have_new_message);
        }
        builder.setContentText(text);
        builder.setAutoCancel(true);
        if (preferences.getBoolean(Constant.PREF_NEW_MSG_SOUND, true)) {
            Uri soundUri;
            soundUri = Uri.parse("android.resource://" + context.getPackageName() + "/raw/chatsdk_msg_received");
            builder.setSound(soundUri);
        }
        builder.setLights(Color.RED, 300, 3000);

        Intent intent = new Intent(context, ChatActivity.class);
        intent.putExtra("userId", userId);

        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_CANCEL_CURRENT);
        builder.setContentIntent(pendingIntent);
        NotificationManager mNotificationManager = (NotificationManager) context
                .getSystemService(Context.NOTIFICATION_SERVICE);
        // mId allows you to update the notification later on.
        mNotificationManager.notify(userId, builder.build());
    }
}
