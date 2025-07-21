package com.chatsdk.network.worker.room;

import com.chatsdk.R;
import com.chatsdk.business.RoomManager;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.ChatRoomNotifyService;
import com.chatsdk.service.NotifyService;

import org.json.JSONException;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Created by VuVan on 08/04/2016.
 */
public class LeaveRoom extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
//        LEAVE_ROOM | DATA={"fullname":"Nguyen A","userId":36206,"room":8,"username":"5"}
        packet.decodeJson();
        try {
            int userId = packet.getFieldInt("userId");
            int roomId = packet.getFieldInt("room");
            String fullname = packet.getFieldString("fullname");
            String username = packet.getFieldString("username");

            AzContact user = null;
            if (userId > 0) {
                user = UserManager.getInstance().getContactUserId(userId);
                if (user == null) {
                    WaitForUserInfoPacket.put(userId, packet);
                    return;
                }
            }

            RoomManager.getInstance().removeMemberRoom(user);
            ChatRoomNotifyService.notifyUpdateMemberRoom(0, 2, roomId);

            String text = Common.context.getString(R.string.chatsdk_member_leave_room, user.getName());
            // add message to list
            Date date = new Date();
            SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
            String strTime = format.format(date);
            IMMessage imMessage = new IMMessage(roomId, Common.userId, text, strTime, Constant.TYPE_NOTIFICATION,
                    Constant.CHAT_TYPE_ROOM);
            imMessage.setFullname(fullname);
            imMessage.setMsgId(RoomManager.getInstance().getTmpMessageId());
            imMessage.setIsRead(Constant.MESSAGE_READ);
            imMessage.setShortDate(DateTimeUtils.getTime(date));
            imMessage.setCreated(date.getTime());

            HaveMessageRoom.addToList(imMessage);

            //update conversation
            Conversation conversation = RoomManager.getInstance().conversation;
            conversation.setUserId(imMessage.getToUserId());
            conversation.setText(user.getName() + ": " + text);
            conversation.setDatetime(strTime);
            conversation.setType(Constant.TYPE_NOTIFICATION);
            conversation.setChatType(Constant.CHAT_TYPE_ROOM);
            conversation.setLastMsgId(imMessage.getMsgId());
            conversation.setMsgType(Constant.CON_MSG_NOTIFICATION);
            conversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
            conversation.setName(RoomManager.getInstance().getCurrentRoom().getRoomName());
            conversation.setAvatar(RoomManager.getInstance().getCurrentRoom().getAvatar());

            NotifyService.notifyHaveMessage(imMessage, false);

            ChatRoomNotifyService.notifyLeaveRoom(user);
        } catch (JSONException e) {
            e.printStackTrace();
        }

    }
}
