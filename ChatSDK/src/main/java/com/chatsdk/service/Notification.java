package com.chatsdk.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import android.util.Log;

import com.chatsdk.AzStackClient;
import com.chatsdk.AzUI;
import com.chatsdk.R;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.database.model.NotificationInfo;

public class Notification {
    public static int notificationIdDef = 1357908642;
    public static int notificationIdDefCall = 1357908643;
    public static int notificationIdDefCallIn = 1357908644;
    public static long timeShowNotification;
    public static long TIME_BETWEEN_VIBRATION_AND_SOUND = 1000;

    public synchronized static void showNotification(Context context, IMMessage imMessage) {
        if (AzStackClient.getInstance().getHomeIntent() != null) {
            showSingleNotification(context, imMessage, false, false);
            return;
        }

        //check xem co show notification khong
        if (Utils.getMuteNotification(imMessage.getFromUserId(), imMessage.getChatType()) == Constant.NotificationSetting.MUTE)
            return;

        String tittle = "";
        int publicChat = 0;
        int totalUnread = 0;
        int notificationId = 0;
        Intent intent = new Intent();

        // Check message type
        int userId = imMessage.getFromUserId();
        notificationId = userId;
        if (imMessage.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
            AzContact contact = UserManager.getInstance().getContactUserId(userId);
            if (contact != null) {
                tittle = contact.getName();
            }
            intent = Utils.getChatIntent(Common.context, userId);
        } else if (imMessage.getChatType() == Constant.CHAT_TYPE_GROUP) {
            Group group = Common.userDb.getGroupByGroupId(userId);
            if (group != null) {
                tittle = group.getGroupName() + "";
                publicChat = group.getPublicChat();
            }
            intent = Utils.getChatGroupIntent(Common.context, userId, publicChat);
        } else {
            intent = Utils.getChatIntent(Common.context, userId);
        }

        totalUnread = Common.messageDb.getTotalUnreadByUserId(userId);
        intent.putExtra(Constant.FULL_NAME, tittle);

        String text = imMessage.getText();

        int msgType = imMessage.getType();
        if ((msgType == Constant.TYPE_PICTURE_INCOME || msgType == Constant.TYPE_PICTURE_URL)) {
            text = String.format(Common.context.getString(R.string.chatsdk_photo_message));
        } else if ((msgType == Constant.TYPE_AUDIO_URL)) {
            text = String.format(Common.context.getString(R.string.chatsdk_audio_message));
        } else if (msgType == Constant.TYPE_FILE_INCOME) {
            text = String.format(Common.context.getString(R.string.chatsdk_file));
        } else if (msgType == Constant.TYPE_LOCATION_INCOME) {
            text = String.format(Common.context.getString(R.string.chatsdk_location));
        } else if (msgType == Constant.TYPE_STICKER_INCOME) {
            text = String.format(Common.context.getString(R.string.chatsdk_sticker));
        }
//        else if (msgType == Constant.TYPE_VIDEO_INCOME) {
//            text = String.format(Common.context.getString(R.string.chatsdk_video));
//        }

        if (imMessage.getChatType() == Constant.CHAT_TYPE_GROUP) {
            AzContact contact = UserManager.getInstance().getContactUserId(imMessage.getSenderId());
            if (contact != null) {
                String name = contact.getName();
                if (name != null) {
                    text = name + ": " + text;
                }
            }
        }

        SharedPreferences preferences = Common.context.getSharedPreferences(Constant.PREF_APP, Context.MODE_PRIVATE);
        if (!preferences.getBoolean(Constant.PREF_NEW_MSG_PREVIEW, true)) {
            text = Common.context.getString(R.string.chatsdk_have_new_message);
        }
        final String ChannelID = "channel_chat";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(Common.context, ChannelID);
        String txtTicker = ": " + text;
        if (NotifyService.textNotify.equals(txtTicker)) {
            txtTicker = txtTicker + " ";
        }
        builder.setTicker(tittle + txtTicker);
        NotifyService.textNotify = txtTicker;
        builder.setSmallIcon(AzUI.getInstance(context).getNotificationIcon());
        builder.setLargeIcon(BitmapFactory.decodeResource(Common.context.getResources(), AzUI.getInstance(context).getNotificationIcon()));
        builder.setContentTitle(tittle);
        builder.setContentText(text);
        builder.setContentInfo(String.valueOf(totalUnread));
        builder.setAutoCancel(true);

        boolean isVibrateAndSound = false;
        long curTime = System.currentTimeMillis();
        long diffTime = curTime - timeShowNotification;
        Log.i("TAT", "time = " + diffTime);
        if (diffTime > TIME_BETWEEN_VIBRATION_AND_SOUND) {
            timeShowNotification = curTime;
            isVibrateAndSound = true;
        }

        NotificationManager mNotificationManager = (NotificationManager) Common.context
                .getSystemService(Context.NOTIFICATION_SERVICE);
        // new code show notification on android 8,9
        if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Chat";
            int imp = NotificationManager.IMPORTANCE_HIGH;

            NotificationChannel mChannel = new NotificationChannel(ChannelID, name, imp);
            mChannel.setDescription(text);
            mChannel.setLightColor(Color.CYAN);
            mChannel.canShowBadge();
            mChannel.setShowBadge(true);

            assert mNotificationManager != null;
            builder.setChannelId(ChannelID);
            mNotificationManager.createNotificationChannel(mChannel);
        }

        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (preferences.getBoolean(Constant.PREF_NEW_MSG_VIBRATE, true)
                && (audioManager.getRingerMode() != AudioManager.RINGER_MODE_SILENT) && isVibrateAndSound) {
            Common.vibrator.vibrate(300);
        }

        if ((isVibrateAndSound && preferences.getBoolean(Constant.PREF_NEW_MSG_SOUND, true) && audioManager
                .getRingerMode() == AudioManager.RINGER_MODE_NORMAL) || (!Common.isMainScreen && !Common.isInActivity)) {
            Uri soundUri;
            soundUri = Uri.parse("android.resource://" + Common.context.getPackageName() + "/raw/chatsdk_msg_received");
            builder.setSound(soundUri);
        }
        builder.setLights(Color.RED, 300, 3000);

        PendingIntent pendingIntent = PendingIntent.getActivity(Common.context, notificationId, intent,
                PendingIntent.FLAG_ONE_SHOT);
        builder.setContentIntent(pendingIntent);

        // mId allows you to update the notification later on.
        assert mNotificationManager != null;
        mNotificationManager.notify(notificationId, builder.build());

        // update badge
//        updateBadgeNumber();
    }

    public synchronized static void showSingleNotification(Context context, IMMessage imMessage, boolean isUpdate, boolean isPushNotificaion) {
        if (imMessage != null && imMessage.getType() == Constant.TYPE_NOTIFICATION
                && AzStackClient.getInstance() != null && !AzStackClient.getInstance().isEnableNotifyGroupEven())
            return;
        //add total unread + 1 vao conversation
        if (imMessage != null && isPushNotificaion) {
            Conversation conversation = Common.messageDb.getConversationByUserId(imMessage.getFromUserId(), imMessage.getChatType());
            if (conversation != null) {
                conversation.setTotalUnread(conversation.getTotalUnread() + 1);
                conversation.setText(conversation.getText());
                conversation.setMsgType(imMessage.getType());
                Common.messageDb.updateConversationWhenReceiverPush(conversation);
            }
        }

        final String ChannelID = "channel_chat";

        // Check message type
        NotificationInfo notificationInfo = Common.messageDb.getNotificationInfo(context, imMessage, isPushNotificaion);
        Common.notificationInfo = notificationInfo;

        if (notificationInfo.totalMessageUnread == 0) {
            NotificationManager nm = (NotificationManager) context.getSystemService(context.NOTIFICATION_SERVICE);
            nm.cancel(notificationIdDef);
            return;
        }

        //check xem co cho bat notification toan app ko
        if (Utils.getMuteNotificationApp() == 1) {//off notification app
            return;
        }

        //check xem co show notification khong
        if (imMessage != null && Utils.getMuteNotification(imMessage.getFromUserId(), imMessage.getChatType()) == Constant.NotificationSetting.MUTE)
            return;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(Common.context, ChannelID);
        builder.setSmallIcon(AzUI.getInstance(context).getNotificationIcon());
        builder.setLargeIcon(BitmapFactory.decodeResource(Common.context.getResources(), AzUI.getInstance(context).getNotificationIcon()));
        builder.setContentTitle(notificationInfo.title);
        builder.setContentInfo(String.valueOf(notificationInfo.totalMessageUnread));
        NotificationCompat.InboxStyle inboxStyle = new NotificationCompat.InboxStyle();
        inboxStyle.setBigContentTitle(notificationInfo.title);
        inboxStyle.setSummaryText(notificationInfo.sum);
        for (int i = 0; i < notificationInfo.contents.size(); i++) {
            inboxStyle.addLine(notificationInfo.contents.get(i));
        }
        builder.setStyle(inboxStyle);

        NotificationManager mNotificationManager = (NotificationManager) Common.context
                .getSystemService(Context.NOTIFICATION_SERVICE);
        // new code show notification on android 8,9
        if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Chat";
            int imp = NotificationManager.IMPORTANCE_HIGH;

            NotificationChannel mChannel = new NotificationChannel(ChannelID, name, imp);
            mChannel.setDescription(notificationInfo.title);
            mChannel.setLightColor(Color.CYAN);
            mChannel.canShowBadge();
            mChannel.setShowBadge(true);

            assert mNotificationManager != null;
            builder.setChannelId(ChannelID);
            mNotificationManager.createNotificationChannel(mChannel);
        }

        builder.setAutoCancel(true);
        if (isUpdate) {
            builder.setTicker(null);
        } else {
            builder.setTicker(notificationInfo.ticker);
            boolean isVibrateAndSound = false;
            long curTime = System.currentTimeMillis();
            long diffTime = curTime - timeShowNotification;
            Log.i("TAT", "time = " + diffTime);
            long timeBetweenVibrationAndSound = TIME_BETWEEN_VIBRATION_AND_SOUND;
            if (isPushNotificaion) {
                timeBetweenVibrationAndSound = 10 * timeBetweenVibrationAndSound;//10s
            }
            if (diffTime > timeBetweenVibrationAndSound) {
                timeShowNotification = curTime;
                isVibrateAndSound = true;
            }

            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if ((isVibrateAndSound && audioManager.getRingerMode() == AudioManager.RINGER_MODE_NORMAL) || (!Common.isMainScreen && !Common.isInActivity)) {
                Uri soundUri = Uri.parse("android.resource://" + Common.context.getPackageName() + "/raw/chatsdk_msg_received");
                builder.setSound(soundUri);
            }
            builder.setLights(Color.RED, 300, 3000);
        }

        PrefUtils.putBoolean(Constant.PREF_IS_NOTIFICATION_DISPLAY, true);
        notificationInfo.intent.putExtra("isNotificationDisplay", true);
        PendingIntent pendingIntent = PendingIntent.getActivity(Common.context, notificationIdDef, notificationInfo.intent,
                PendingIntent.FLAG_UPDATE_CURRENT);
        builder.setContentIntent(pendingIntent);

        Intent intent = new Intent(Common.context, AzStackNotificationReceiver.class);
        intent.setAction("chatsdk_notification_cancelled");
        PendingIntent deleteIntent = PendingIntent.getBroadcast(Common.context, notificationIdDef, intent, PendingIntent.FLAG_CANCEL_CURRENT);
        builder.setDeleteIntent(deleteIntent);

//        NotificationManager mNotificationManager = (NotificationManager) Common.context
//                .getSystemService(Context.NOTIFICATION_SERVICE);
        // mId allows you to update the notification later on.
        android.app.Notification notification = builder.build();
        notification.flags |= android.app.Notification.FLAG_AUTO_CANCEL;

        assert mNotificationManager != null;
        mNotificationManager.notify(notificationIdDef, notification);
    }

    public synchronized static void showSingleCallNotification(Context context) {
        NotificationInfo notificationInfo = Common.messageDb.getNotificationInfoCall();

        if (notificationInfo.numContact == 0) {
            NotificationManager nm = (NotificationManager) context.getSystemService(context.NOTIFICATION_SERVICE);
            nm.cancel(notificationIdDefCall);
            return;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(Common.context);
        builder.setVisibility(NotificationCompat.VISIBILITY_PUBLIC);
        builder.setSmallIcon(AzUI.getInstance(context).getNotificationIcon());
        builder.setLargeIcon(BitmapFactory.decodeResource(Common.context.getResources(), AzUI.getInstance(context).getNotificationIcon()));
        builder.setContentText(notificationInfo.sum);
        builder.setContentTitle(Common.context.getString(R.string.chatsdk_miss_call));
        builder.setContentInfo(String.valueOf(notificationInfo.totalMessageUnread));
        builder.setAutoCancel(true);
        builder.setTicker(Common.context.getString(R.string.chatsdk_miss_call));
        boolean isVibrateAndSound = false;

        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if ((isVibrateAndSound && audioManager.getRingerMode() == AudioManager.RINGER_MODE_NORMAL) || (!Common.isMainScreen && !Common.isInActivity)) {
            Uri soundUri = Uri.parse("android.resource://" + Common.context.getPackageName() + "/raw/chatsdk_msg_received");
            builder.setSound(soundUri);
        }
        builder.setLights(Color.RED, 300, 3000);

        PrefUtils.putBoolean(Constant.PREF_IS_NOTIFICATION_DISPLAY, true);


        if (notificationInfo.numContact == 1 && notificationInfo.oneContact != null) {
            Intent callIntent = Utils.getCallIntent(Common.context, notificationInfo.oneContact.getAzStackUserId(),
                    notificationInfo.oneContact.getName(), notificationInfo.oneContact.getAvatar());
            callIntent.putExtra("isNotificationDisplay", true);
            PendingIntent pendingCallback = PendingIntent.getActivity(Common.context, notificationIdDefCall,
                    callIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            builder.addAction(R.drawable.azstack_ic_notification_call, Common.context.getString(R.string.chatsdk_call_back), pendingCallback);

            Intent messageIntent = Utils.getChatIntent(Common.context, notificationInfo.oneContact.getUserId());
            messageIntent.putExtra("isNotificationDisplay", true);
            PendingIntent pendingMessage = PendingIntent.getActivity(Common.context, notificationIdDefCall,
                    messageIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            builder.addAction(R.drawable.azstack_ic_notification_message, Common.context.getString(R.string.chatsdk_message), pendingMessage);
            builder.setContentIntent(pendingMessage);
        } else if (AzStackClient.getInstance().getHomeIntent() != null) {
            Intent homeIntent = AzStackClient.getInstance().getHomeIntent();
            homeIntent.putExtra("isNotificationDisplay", true);
            PendingIntent pendingIntent = PendingIntent.getActivity(Common.context, notificationIdDef, homeIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT);
            builder.setContentIntent(pendingIntent);
        }

        Intent intent = new Intent(Common.context, AzStackNotificationReceiver.class);
        intent.setAction("chatsdk_notification_cancelled");
        PendingIntent deleteIntent = PendingIntent.getBroadcast(Common.context, notificationIdDefCall, intent, PendingIntent.FLAG_CANCEL_CURRENT);
        builder.setDeleteIntent(deleteIntent);

        NotificationManager mNotificationManager = (NotificationManager) Common.context
                .getSystemService(Context.NOTIFICATION_SERVICE);
        // mId allows you to update the notification later on.
        android.app.Notification notification = builder.build();
        notification.flags |= android.app.Notification.FLAG_AUTO_CANCEL;
        mNotificationManager.notify(notificationIdDefCall, notification);
    }

    public synchronized static void showSingleCallInNotification(Context context) {
        NotificationInfo notificationInfo = Common.messageDb.getNotificationInfoCall();

        if (notificationInfo.numContact == 0) {
            NotificationManager nm = (NotificationManager) context.getSystemService(context.NOTIFICATION_SERVICE);
            nm.cancel(notificationIdDefCallIn);
            return;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(Common.context);
        builder.setVisibility(NotificationCompat.VISIBILITY_PUBLIC);
        builder.setSmallIcon(AzUI.getInstance(context).getNotificationIcon());
        builder.setLargeIcon(BitmapFactory.decodeResource(Common.context.getResources(), AzUI.getInstance(context).getNotificationIcon()));
        builder.setContentText(notificationInfo.sum);
        builder.setContentTitle(Common.context.getString(R.string.chatsdk_miss_call));
        builder.setContentInfo(String.valueOf(notificationInfo.totalMessageUnread));
        builder.setAutoCancel(true);
        builder.setTicker(Common.context.getString(R.string.chatsdk_miss_call));
        boolean isVibrateAndSound = false;

        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if ((isVibrateAndSound && audioManager.getRingerMode() == AudioManager.RINGER_MODE_NORMAL)
                || (!Common.isMainScreen && !Common.isInActivity)) {
            Uri soundUri = Uri.parse("android.resource://" + Common.context.getPackageName() + "/raw/chatsdk_msg_received");
            builder.setSound(soundUri);
        }
        builder.setLights(Color.RED, 300, 3000);

        PrefUtils.putBoolean(Constant.PREF_IS_NOTIFICATION_DISPLAY, true);

        Intent intent = new Intent(Common.context, AzStackNotificationReceiver.class);
        intent.setAction("chatsdk_notification_cancelled");
        PendingIntent deleteIntent = PendingIntent.getBroadcast(Common.context,
                notificationIdDefCallIn, intent, PendingIntent.FLAG_CANCEL_CURRENT);
        builder.setDeleteIntent(deleteIntent);

        NotificationManager mNotificationManager = (NotificationManager) Common.context
                .getSystemService(Context.NOTIFICATION_SERVICE);
        // mId allows you to update the notification later on.
        android.app.Notification notification = builder.build();
        notification.flags |= android.app.Notification.FLAG_AUTO_CANCEL;
        if (mNotificationManager != null) {
            mNotificationManager.notify(notificationIdDefCallIn, notification);
        }
    }

    /**
     * @param context
     * @param text
     */
    public static void showNotificationStatusMessage(Context context, AzContact contact, String text) {
        Intent intent = new Intent();
//        intent = Utils.getChatGroupIntent(Common.context, contact.getUserId());

        SharedPreferences preferences = Common.context.getSharedPreferences(Constant.PREF_APP, Context.MODE_PRIVATE);
        if (!preferences.getBoolean(Constant.PREF_NEW_MSG_PREVIEW, true)) {
            text = Common.context.getString(R.string.chatsdk_have_new_message);
        }
        NotificationCompat.Builder builder = new NotificationCompat.Builder(Common.context);
        String txtTicker = ": " + text;
        if (NotifyService.textNotify.equals(txtTicker)) {
            txtTicker = txtTicker + " ";
        }
        builder.setTicker(contact.getName() + txtTicker);
        NotifyService.textNotify = txtTicker;
        builder.setSmallIcon(AzUI.getInstance(context).getNotificationIcon());
        builder.setLargeIcon(BitmapFactory.decodeResource(Common.context.getResources(), AzUI.getInstance(context).getNotificationIcon()));
        builder.setContentTitle(contact.getName());
        builder.setContentText(text);
        builder.setAutoCancel(true);

        boolean isVibrateAndSound = false;
        long curTime = System.currentTimeMillis();
        long diffTime = curTime - timeShowNotification;
        Log.i("TAT", "time = " + diffTime);
        if (diffTime > TIME_BETWEEN_VIBRATION_AND_SOUND) {
            timeShowNotification = curTime;
            isVibrateAndSound = true;
        }

        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (preferences.getBoolean(Constant.PREF_NEW_MSG_VIBRATE, true)
                && (audioManager.getRingerMode() != AudioManager.RINGER_MODE_SILENT) && isVibrateAndSound) {
            Common.vibrator.vibrate(300);
        }

        if ((isVibrateAndSound && preferences.getBoolean(Constant.PREF_NEW_MSG_SOUND, true) && audioManager
                .getRingerMode() == AudioManager.RINGER_MODE_NORMAL) || (!Common.isMainScreen && !Common.isInActivity)) {
            Uri soundUri;
            soundUri = Uri.parse("android.resource://" + Common.context.getPackageName() + "/raw/chatsdk_msg_received");
            builder.setSound(soundUri);
        }
        builder.setLights(Color.RED, 300, 3000);

        PendingIntent pendingIntent = PendingIntent.getActivity(Common.context, contact.getUserId(), intent,
                PendingIntent.FLAG_ONE_SHOT);
        builder.setContentIntent(pendingIntent);
        NotificationManager mNotificationManager = (NotificationManager) Common.context
                .getSystemService(Context.NOTIFICATION_SERVICE);

        // mId allows you to update the notification later on.
        mNotificationManager.notify(contact.getUserId(), builder.build());
    }

    public static void showNotification(String text, Intent intent) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(Common.context);
        builder.setSmallIcon(AzUI.getInstance(Common.context).getNotificationIcon());
        builder.setLargeIcon(BitmapFactory.decodeResource(Common.context.getResources(), AzUI.getInstance(Common.context).getNotificationIcon()));
        builder.setContentTitle(AzStackClient.getInstance().getAppName());
        builder.setContentText(text);
        builder.setAutoCancel(true);
        builder.setTicker(text);

        boolean isVibrateAndSound = false;
        long curTime = System.currentTimeMillis();
        long diffTime = curTime - timeShowNotification;
        if (diffTime > TIME_BETWEEN_VIBRATION_AND_SOUND) {
            timeShowNotification = curTime;
            isVibrateAndSound = true;
        }

        SharedPreferences preferences = Common.context.getSharedPreferences(Constant.PREF_APP, Context.MODE_PRIVATE);
        AudioManager audioManager = (AudioManager) Common.context.getSystemService(Context.AUDIO_SERVICE);
        if (preferences.getBoolean(Constant.PREF_NEW_MSG_VIBRATE, true)
                && (audioManager.getRingerMode() != AudioManager.RINGER_MODE_SILENT) && isVibrateAndSound) {
            Common.vibrator.vibrate(300);
        }

        if ((isVibrateAndSound && preferences.getBoolean(Constant.PREF_NEW_MSG_SOUND, true) && audioManager
                .getRingerMode() == AudioManager.RINGER_MODE_NORMAL) || (!Common.isMainScreen)) {
            Uri soundUri;
            soundUri = Uri.parse("android.resource://" + Common.context.getPackageName() + "/raw/chatsdk_msg_received");
            builder.setSound(soundUri);
        }
        builder.setLights(Color.RED, 300, 3000);

        PendingIntent pendingIntent = PendingIntent.getActivity(Common.context, 0, intent,
                PendingIntent.FLAG_CANCEL_CURRENT);
        builder.setContentIntent(pendingIntent);
        NotificationManager mNotificationManager = (NotificationManager) Common.context
                .getSystemService(Context.NOTIFICATION_SERVICE);

        // mId allows you to update the notification later on.
        mNotificationManager.notify(Constant.NEW_NOTIFICATION_ID, builder.build());

        // update badge
//        updateBadgeNumber();
    }

    public static void clearBadgeNumber() {
        // if (Common.badgeNumber == 0)
        // return;

        if (Common.numFriendRequest < 0)
            Common.numFriendRequest = 0;
        Common.badgeNumber = Common.numFriendRequest + Common.numFriendSuggest + Common.numMessageUnread;
        if (Common.badgeNumber < 0)
            Common.badgeNumber = 0;
        setBadgeSony(Common.badgeNumber);
        setBadgeSamsung(Common.badgeNumber);
    }

    public static void updateBadgeNumber() {
        if (Common.numFriendRequest < 0)
            Common.numFriendRequest = 0;
        Common.badgeNumber = Common.numFriendRequest + Common.numFriendSuggest + Common.numMessageUnread;
        if (Common.badgeNumber < 0)
            Common.badgeNumber = 0;

        setBadgeSony(Common.badgeNumber);
        setBadgeSamsung(Common.badgeNumber);
    }

    private static void setBadgeSamsung(int count) {
        Intent intent = new Intent("android.intent.action.BADGE_COUNT_UPDATE");
        intent.putExtra("badge_count", count);
        intent.putExtra("badge_count_package_name", Common.context.getPackageName());
        intent.putExtra("badge_count_class_name", "com.bomchat.activity.StartSplashActivity");
        Common.context.sendBroadcast(intent);
    }

    private static void setBadgeSony(int count) {
        Intent intent = new Intent();
        intent.setAction("com.sonyericsson.home.action.UPDATE_BADGE");
        intent.putExtra("com.sonyericsson.home.intent.extra.badge.ACTIVITY_NAME",
                "com.bomchat.activity.StartSplashActivity");
        if (count == 0)
            intent.putExtra("com.sonyericsson.home.intent.extra.badge.SHOW_MESSAGE", false);
        else
            intent.putExtra("com.sonyericsson.home.intent.extra.badge.SHOW_MESSAGE", true);
        intent.putExtra("com.sonyericsson.home.intent.extra.badge.MESSAGE", Common.badgeNumber + "");
        intent.putExtra("com.sonyericsson.home.intent.extra.badge.PACKAGE_NAME", Common.context.getPackageName());
        Common.context.sendBroadcast(intent);
    }

    public synchronized static void showPushNotification(Context context, int userId, int groupId, int chatType, int msgType, String text, String name, String groupName) {
        if (AzStackClient.getInstance().getHomeIntent() != null) {
            IMMessage message = new IMMessage();
            message.setChatType(chatType);
            if ((msgType == Constant.TYPE_PICTURE_INCOME || msgType == Constant.TYPE_PICTURE_URL)) {
                text = String.format(Common.context.getString(R.string.chatsdk_photo_message));
            } else if (msgType == Constant.TYPE_AUDIO_URL) {
                text = String.format(Common.context.getString(R.string.chatsdk_audio_message));
            } else if (msgType == Constant.TYPE_FILE_INCOME) {
                text = String.format(Common.context.getString(R.string.chatsdk_file));
            } else if (msgType == Constant.TYPE_LOCATION_INCOME) {
                text = String.format(Common.context.getString(R.string.chatsdk_location));
            } else if (msgType == Constant.TYPE_STICKER_INCOME) {
                text = String.format(Common.context.getString(R.string.chatsdk_sticker));
            }
//            else if (msgType == Constant.TYPE_VIDEO_INCOME) {
//                text = String.format(Common.context.getString(R.string.chatsdk_video));
//            }
            message.setType(msgType);
            message.setText(text);
            message.setFromUserId(userId);

            if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                message.setFromUserId(userId);
                message.setConversationId(userId);
            } else {
                message.setFromUserId(groupId);
                message.setConversationId(groupId);
                message.setSenderId(userId);
            }
            showSingleNotification(context, message, false, true);
            return;
        }

        String tittle = "";
        int publicChat = 0;
        int totalUnread = 0;
        int notificationId = 0;
        Intent intent = new Intent();

        // Check message type
        notificationId = userId;
        if (groupId > 0)
            notificationId = groupId;
        if (chatType == Constant.CHAT_TYPE_PRIVATE) {
            tittle = name;
            intent = Utils.getChatIntent(Common.context, userId);
        } else if (chatType == Constant.CHAT_TYPE_GROUP) {
            Group group = Common.userDb.getGroupByGroupId(userId);
            if (group != null) {
                publicChat = group.getPublicChat();
            }
            tittle = groupName;
            intent = Utils.getChatGroupIntent(Common.context, groupId, publicChat);
        } else {
            intent = Utils.getChatIntent(Common.context, userId);
        }

        totalUnread = Common.messageDb.getTotalUnreadByUserId(userId);
        intent.putExtra(Constant.FULL_NAME, tittle);

        if ((msgType == Constant.TYPE_PICTURE_INCOME || msgType == Constant.TYPE_PICTURE_URL)) {
            text = String.format(Common.context.getString(R.string.chatsdk_photo_message));
        } else if (msgType == Constant.TYPE_AUDIO_URL) {
            text = String.format(Common.context.getString(R.string.chatsdk_audio_message));
        } else if (msgType == Constant.TYPE_FILE_INCOME) {
            text = String.format(Common.context.getString(R.string.chatsdk_file));
        } else if (msgType == Constant.TYPE_LOCATION_INCOME) {
            text = String.format(Common.context.getString(R.string.chatsdk_location));
        } else if (msgType == Constant.TYPE_STICKER_INCOME) {
            text = String.format(Common.context.getString(R.string.chatsdk_sticker));
        }
//        else if (msgType == Constant.TYPE_VIDEO_INCOME) {
//            text = String.format(Common.context.getString(R.string.chatsdk_video));
//        }

        if (chatType == Constant.CHAT_TYPE_GROUP) {
            text = name + ": " + text;
        }

        SharedPreferences preferences = Common.context.getSharedPreferences(Constant.PREF_APP, Context.MODE_PRIVATE);
        if (!preferences.getBoolean(Constant.PREF_NEW_MSG_PREVIEW, true)) {
            text = Common.context.getString(R.string.chatsdk_have_new_message);
        }

        final String ChannelID = "channel_chat";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(Common.context, ChannelID);
        String txtTicker = ": " + text;
        if (NotifyService.textNotify.equals(txtTicker)) {
            txtTicker = txtTicker + " ";
        }
        builder.setTicker(tittle + txtTicker);
        NotifyService.textNotify = txtTicker;
        builder.setSmallIcon(AzUI.getInstance(context).getNotificationIcon());
        builder.setLargeIcon(BitmapFactory.decodeResource(Common.context.getResources(), AzUI.getInstance(context).getNotificationIcon()));
        builder.setContentTitle(tittle);
        builder.setContentText(text);
        if (totalUnread > 0) {
            builder.setContentInfo(String.valueOf(totalUnread));
        }
        builder.setAutoCancel(true);

        NotificationManager mNotificationManager = (NotificationManager) Common.context
                .getSystemService(Context.NOTIFICATION_SERVICE);
        // new code show notification on android 8,9
        if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence nameChannel = "Chat";
            int imp = NotificationManager.IMPORTANCE_HIGH;

            NotificationChannel mChannel = new NotificationChannel(ChannelID, nameChannel, imp);
            mChannel.setDescription(text);
            mChannel.setLightColor(Color.CYAN);
            mChannel.canShowBadge();
            mChannel.setShowBadge(true);

            assert mNotificationManager != null;
            builder.setChannelId(ChannelID);
            mNotificationManager.createNotificationChannel(mChannel);
        }

        boolean isVibrateAndSound = false;
        long curTime = System.currentTimeMillis();
        long diffTime = curTime - timeShowNotification;
        Log.i("TAT", "time = " + diffTime);
        if (diffTime > TIME_BETWEEN_VIBRATION_AND_SOUND) {
            timeShowNotification = curTime;
            isVibrateAndSound = true;
        }

        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (preferences.getBoolean(Constant.PREF_NEW_MSG_VIBRATE, true)
                && (audioManager.getRingerMode() != AudioManager.RINGER_MODE_SILENT) && isVibrateAndSound) {
            Common.vibrator.vibrate(300);
        }

        if ((isVibrateAndSound && preferences.getBoolean(Constant.PREF_NEW_MSG_SOUND, true) && audioManager
                .getRingerMode() == AudioManager.RINGER_MODE_NORMAL) || (!Common.isMainScreen && !Common.isInActivity)) {
            Uri soundUri;
            soundUri = Uri.parse("android.resource://" + Common.context.getPackageName() + "/raw/chatsdk_msg_received");
            builder.setSound(soundUri);
        }
        builder.setLights(Color.RED, 300, 3000);

        PendingIntent pendingIntent = PendingIntent.getActivity(Common.context, notificationId, intent,
                PendingIntent.FLAG_ONE_SHOT);
        builder.setContentIntent(pendingIntent);
//        NotificationManager mNotificationManager = (NotificationManager) Common.context
//                .getSystemService(Context.NOTIFICATION_SERVICE);

        // mId allows you to update the notification later on.

        assert mNotificationManager != null;
        mNotificationManager.notify(notificationId, builder.build());

        // update badge
        updateBadgeNumber();
    }
}
