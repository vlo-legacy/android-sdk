package com.chatsdk.network.worker.message;

import com.chatsdk.R;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.UserInfoQueue;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

public class DeleteMessage extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int id = packet.getFieldInt("id");
            int from = packet.getFieldInt("from");

            IMMessage message = Common.messageDb.getMessageFromByMsgId(id, from);
            if (message != null) {
                int type = message.getType();
                if (type == Constant.TYPE_PICTURE_INCOME || type == Constant.TYPE_AUDIO_INCOME
                        || type == Constant.TYPE_FILE_INCOME || type == Constant.TYPE_PICTURE_URL
                        || type == Constant.TYPE_AUDIO_URL) {
                    Utils.deleteFile(message.getPath());
                }
                message.setType(Constant.TYPE_MESSAGE_INCOME);
                message.setText(Common.context.getString(R.string.chatsdk_msg_deleted_text));
                Common.messageDb.updateMessageCancel(message);

                Conversation conversation = Common.messageDb.getConversationByUserId(from, Constant.CHAT_TYPE_PRIVATE);
                if (conversation != null) {
                    String msgTime = message.getDatetime();
                    String conTime = conversation.getDatetime();
                    if (msgTime.compareTo(conTime) >= 0) {
                        Common.messageDb.updateConversationCancel(conversation);
                        // Send Notify Broadcast to Update Conversation
                        NotifyService.notifyUpdateConversation(conversation.getUserId(), conversation.getChatType());
                    }
                }
            } else {
                UserInfoQueue.putMsgDeleteToQueue(from, id);
            }
            NotifyService.notifyCancelMessage(id, from);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
