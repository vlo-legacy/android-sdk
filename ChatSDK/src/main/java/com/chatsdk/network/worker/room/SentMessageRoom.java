package com.chatsdk.network.worker.room;

import com.chatsdk.activity.ChatRoomActivity;
import com.chatsdk.business.RoomManager;
import com.chatsdk.common.Constant;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.ChatRoomNotifyService;

import org.json.JSONException;

/**
 * @author Zaider
 *         MESSAGE_ROOM | DATA={"r":0,"room":2, "tmpId":1234}
 */
public class SentMessageRoom extends ProcessorBase {
    @Override
    public void process(Packet packet) {

        packet.decodeJson();
        try {
            int r = packet.getFieldInt(Constant.RESULT);
            int roomId = packet.getFieldInt(Constant.ROOM_ID);
            int tmpId = packet.getFieldInt("tmpId");

            if (r != 0)
                return;
            Conversation conversation = RoomManager.getInstance().conversation;
            conversation.setState(Constant.MESSAGE_SENDING);
            if (ChatRoomActivity.lstMessages != null && ChatRoomActivity.lstMessages.size() > 0) {
                for (int i = 0; i < ChatRoomActivity.lstMessages.size(); i++) {
                    IMMessage imMessage = ChatRoomActivity.lstMessages.get(i);
                    if (imMessage != null && imMessage.getMsgId() == tmpId) {
                        imMessage.setState(Constant.MESSAGE_SENT);
                        break;
                    }
                }
            }
            if (tmpId == conversation.getLastMsgId()) {
                conversation.setState(Constant.MESSAGE_SENT);
            }
            ChatRoomNotifyService.notifyMessageRoom(r, roomId, tmpId);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
