package com.chatsdk.network.worker;

import android.app.NotificationManager;
import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.chatsdk.AzStackClient;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Notify;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.service.Notification;

/**
 * Created by tantn on 4/7/2016.\
 * Service=SEEN_MESSAGES | DATA={"r":0,"lastMsgCreated":1461225161246,"chatId":72,"modified":1461228246308,"list":[{"sender":86737,"msgId":1461225090},{"sender":86770,"msgId":1461225032},{"sender":86770,"msgId":1461225031},{"sender":86889,"msgId":111615647},{"sender":86889,"msgId":111615646},{"sender":86770,"msgId":1461224449},{"sender":86889,"msgId":111615645}],"type":2}
 */
public class SeenMessages extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int chatType = packet.getFieldInt("type");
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
