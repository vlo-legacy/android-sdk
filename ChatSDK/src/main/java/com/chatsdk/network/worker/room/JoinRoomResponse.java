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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Created by VuVan on 08/04/2016.
 */
public class JoinRoomResponse extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();

        List<AzContact> listRoomContact;
        AzContact contact = new AzContact();

        try {
            int r = packet.getFieldInt("r");
            int count = packet.getFieldInt("count");
            String description = packet.getFieldString("description");
            int roomId = packet.getFieldInt("roomId");
            String roomName = packet.getFieldString("roomName");

            AzContact user = UserManager.getInstance().getContactUserId(Common.userId);

            if (user == null) {
                WaitForUserInfoPacket.put(Common.userId, packet);
                return;
            }
            if(r == 0){
                String text = Common.context.getString(R.string.chatsdk_member_join_room, user.getName());
                Date date = new Date();
                SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
                String strTime = format.format(date);
                IMMessage imMessage = new IMMessage(roomId, Common.userId, text, strTime, Constant.TYPE_NOTIFICATION,
                        Constant.CHAT_TYPE_ROOM);
                imMessage.setMsgId(RoomManager.getInstance().getTmpMessageId());
                imMessage.setIsRead(Constant.MESSAGE_READ);
                imMessage.setShortDate(DateTimeUtils.getTime(date));

                HaveMessageRoom.addToList(imMessage);
//            AzRoom room = new AzRoom();
//            room.setRoomId(roomId);
//            room.setRoomName(roomName);
//            room.setRoomDescription(description);
//            room.setTotalMember(count);
//            RoomManager.getInstance().joinNewRoom(room);

//            String text = Common.context.getString(R.string.chatsdk_member_join_room, user.getName());
//            Date date = new Date();
//            SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
//            String strTime = format.format(date);
//            IMMessage imMessage = new IMMessage(roomId, Common.userId, text, strTime, Constant.TYPE_NOTIFICATION,
//                    Constant.CHAT_TYPE_ROOM);
//            imMessage.setMsgId(RoomManager.getInstance().getTmpMessageId());
//            imMessage.setIsRead(Constant.MESSAGE_READ);
//            imMessage.setShortDate(DateTimeUtils.getTime(date));

//            HaveMessageRoom.addToList(imMessage);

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
                ChatRoomNotifyService.notifyUpdateMemberRoom(r, 1, roomId);
            }
            ChatRoomNotifyService.notifyJoinRoomResponse(r, roomId);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
