package com.chatsdk.business;

import com.chatsdk.activity.ChatRoomActivity;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.AzRoom;
import com.chatsdk.database.model.Conversation;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Created by VuVan on 12/04/2016.
 */
public class RoomManager {
    private RoomManager() {
    }

    public static RoomManager getInstance() {
        return RoomManagerHolder.INSTANCE;
    }

    private static class RoomManagerHolder {
        private static final RoomManager INSTANCE = new RoomManager();
    }

    private Map<Integer, AzContact> members = new HashMap<>();

    private AzRoom currentRoom;
    private List<AzContact> listMember = new ArrayList<>();
    public Conversation conversation;
    public AtomicInteger tmpMessageId = new AtomicInteger(1);

    public List<AzRoom> listRoom = new ArrayList<>();

    public List<AzRoom> getListRoom() {
        return listRoom;
    }

    public void setListRoom(List<AzRoom> listRoom) {
        this.listRoom = listRoom;
    }

    public Integer countMemberRoom(int state, int roomId){
        int number = 0;
        for (int i = 0; i< listRoom.size(); i++){
            if(listRoom.get(i).getRoomId() == roomId){
                if(state == 1){
                    number++;
                }else if(state == 2){
                    number--;
                }
            }
        }
        return number;
    }

    public int getTmpMessageId() {
        return tmpMessageId.getAndIncrement();
    }

    public void joinNewRoom(AzRoom room) {
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String datetime = format.format(date);

        //gan room
        this.currentRoom = room;

        //tao conversation moi
        this.conversation = new Conversation();
        this.conversation.setUserId(room.getRoomId());
        this.conversation.setText(room.getRoomDescription());
        this.conversation.setDatetime(datetime);
        this.conversation.setType(Constant.TYPE_MESSAGE_SENT);
        this.conversation.setChatType(Constant.CHAT_TYPE_ROOM);
        this.conversation.setMsgType(Constant.CON_MSG_SEND);
        this.conversation.setShortDate(Utils.getConversationTime(datetime, Common.context));
        this.conversation.setName(RoomManager.getInstance().getCurrentRoom().getRoomName());
        this.conversation.setAvatar(RoomManager.getInstance().getCurrentRoom().getAvatar());

        //new list message
        ChatRoomActivity.lstMessages = new ArrayList<>();
    }

    public AzRoom getCurrentRoom() {
        return this.currentRoom;
    }

    public List<AzContact> getListMembers() {
        return listMember;
    }

    public void addMemberRoom(AzContact member) {
        boolean isExist = false;
        for (AzContact contact : listMember) {
            if (contact.getUserId() == member.getUserId()) {
                isExist = true;
                break;
            }
        }
        if (!isExist)
            listMember.add(member);
    }

    public AzContact get(int memberId) {
        return members.get(Integer.valueOf(memberId));
    }

    public void removeMemberRoom(AzContact member) {
        for (int i = 0; i < listMember.size(); i++) {
            if (listMember.get(i).getUserId() == member.getUserId()) {
                listMember.remove(listMember.get(i));
            }
        }
    }

//    public ArrayList<AzContact> getListMember() {
//        return new ArrayList<>(members.values());
//    }

    public void clearAll() {
        listMember.clear();
    }

    public void leaveRoom() {
        try {
            currentRoom = null;
//            listMember.clear();
            conversation = null;
            ChatRoomActivity.lstMessages.clear();
        } catch (Exception e) {
        }
    }
}
