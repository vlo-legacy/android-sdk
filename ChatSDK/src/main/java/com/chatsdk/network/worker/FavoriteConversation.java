package com.chatsdk.network.worker;


import com.chatsdk.R;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.service.NotifyService;

import org.json.JSONException;

import java.util.List;

/**
 * Response: {"r":0,"chatId":36010,"type":1,"addOrRemove":2}
 * - Note:
 * + addOrRemove: 1: add, 2: remove
 * + type: 1: private chat, 2: group chat
 * + r: 0: successful, 1: conversation not exists, 2: da add/remove roi, -1: system error, -2: addOrRemove is invalid
 */
public class FavoriteConversation extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int r = packet.getFieldInt("r");
            int type = packet.getFieldInt("type");
            int addOrRemove = packet.getFieldInt("addOrRemove");
            int chatId = packet.getFieldInt("chatId");
            if (r == 0) {
                if (type == 1) type = Constant.CHAT_TYPE_PRIVATE;
                else type = Constant.CHAT_TYPE_GROUP;
                Conversation conversation = Common.messageDb.getConversationByUserId(chatId, type);
                if (addOrRemove == 1) {
                    conversation.setFavorite(1);
                } else if (addOrRemove == 2) {
                    conversation.setFavorite(0);
                }
                Common.messageDb.updateConversationFavorite(conversation);
                NotifyService.favoriteConversation(r, chatId, addOrRemove, type);
            } else {
                NotifyService.favoriteConversation(r, chatId, addOrRemove, type);
            }

            //xoa packet trong pref
            List<Packet> packets = Common.messageDb.getListPacket();
            for (Packet packet1 : packets) {
                if (packet.getService() == packet1.getService()) {
                    int type2 = packet.getFieldInt("type");
                    int addOrRemove2 = packet.getFieldInt("addOrRemove");
                    int chatId2 = packet.getFieldInt("chatId");
                    if (type == type2 && addOrRemove == addOrRemove2 && chatId == chatId2) {
                        Common.messageDb.deletePacket(packet1.getId());
                        return;
                    }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

}
