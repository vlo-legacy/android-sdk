package com.chatsdk.network.worker.message;

import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

import org.json.JSONArray;

//DELIVERED_MESSAGES | DATA={"r":0,"list":[{"sender":35864,"msgId":100566983}],"type":1,"lastMsgCreated":0,"chatId":35864,"modified":1450173776405}
//DELIVERED_MESSAGES | DATA={"msgIds":[55588947,55588948,55588949,55588950],"senderId":35940,"from":35864,"type":1,"chatId":35940,"modified":1450172257887}
public class DeliveredMessages extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int from = packet.getFieldInt("from");
            int chatId = packet.getFieldInt("chatId");

            JSONArray msgIds = (JSONArray) packet.getField("msgIds");
            for (int i = 0; i < msgIds.length(); i++) {
                int msgId = msgIds.getInt(i);
                IMMessage imMessage = Common.messageDb.getMessageByMsgId(msgId, from);
                if (imMessage != null && imMessage.getState() != Constant.MESSAGE_DELETED) {
                    imMessage.setState(Constant.MESSAGE_DELIVERED);
                    Common.messageDb.updateMessageState(imMessage);

                    // Update conversation delivered
                    Conversation conversation = Common.messageDb
                            .getConversationByUserId(from, Constant.CHAT_TYPE_PRIVATE);
                    if (conversation != null) {
                        String msgTime = imMessage.getDatetime();
                        String conTime = conversation.getDatetime();
                        if (msgTime.compareTo(conTime) >= 0) {
                            conversation.setState(Constant.MESSAGE_DELIVERED);
                            Common.messageDb.updateConversationState(conversation);
                        }
                    }
                    NotifyService.notifyMessageDelivered(msgId, from);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
