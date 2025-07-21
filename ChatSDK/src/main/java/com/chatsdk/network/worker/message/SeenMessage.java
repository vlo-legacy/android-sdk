package com.chatsdk.network.worker.message;

import android.app.NotificationManager;
import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.chatsdk.AzStackClient;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Notify;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ListConversation;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.Notification;

//{"chatId":70599,"msgId":144989,"type":1,"senderId":1233, "modified": 1449894536380}
public class SeenMessage extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int chatType = packet.optFieldInt("type", 0);
            chatType = ListConversation.getChatType(chatType);
            int chatId = packet.getFieldInt("chatId");
            Common.messageDb.updateAllMessagesRead(chatId);
            Common.messageDb.updateConversationRead(chatId, chatType);

            Intent intent1 = new Intent(Notify.UPDATE_CON_READ.getValue());
            intent1.putExtra(Constant.USER_ID, chatId);
            intent1.putExtra("chatType", chatType);
            LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent1);

            if (AzStackClient.getInstance().getCountNotifyListener() != null) {
                int countNotify = Common.messageDb.getCountMessageUnread();
                AzStackClient.getInstance().getCountNotifyListener().onUpdateCountNotify(countNotify);
            }

            if (AzStackClient.getInstance().getHomeIntent() != null) {
                if (PrefUtils.getBoolean(Constant.PREF_IS_NOTIFICATION_DISPLAY, false)) {
                    Notification.showSingleNotification(Common.context, null, true, false);
                }
            } else {
                NotificationManager nm = (NotificationManager) Common.context.getSystemService(Common.context.NOTIFICATION_SERVICE);
                nm.cancel(chatType);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
