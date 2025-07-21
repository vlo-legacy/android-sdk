package com.chatsdk.service;

import android.content.Intent;
import android.os.Parcelable;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Notify;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.AzRoom;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by VuVan on 07/04/2016.
 */
public class ChatRoomNotifyService {

    public static void notifyRoomList(List<AzRoom> listRoom){
        Intent intent = new Intent(Notify.LOAD_ROOM.getValue());
        intent.putParcelableArrayListExtra(Constant.LIST_ROOM, (ArrayList<? extends Parcelable>) listRoom);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyRoomListContact(List<AzContact> listMember) {
        Intent intent = new Intent(Notify.JOIN_ROOM.getValue());
        intent.putParcelableArrayListExtra(Constant.ROOM_CONTACT, (ArrayList<? extends Parcelable>) listMember);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyJoinRoomResponse(int r, int roomId) {
        Intent intent = new Intent(Notify.JOIN_ROOM_RESPONE.getValue());
        intent.putExtra("r", r);
        intent.putExtra("roomId", roomId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyJoinRoom() {
        Intent intent = new Intent(Notify.JOIN_ROOM_INFO.getValue());
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyLeaveRoomResponse(int r, int roomId) {
        Intent intent = new Intent(Notify.LEAVE_ROOM_RESPONSE.getValue());
        intent.putExtra("r", r);
        intent.putExtra("roomId", roomId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyLeaveRoom(AzContact member) {
        Intent intent = new Intent(Notify.LEAVE_ROOM.getValue());
        intent.putExtra("member", member);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyMessageRoom(int r, int roomId, int tmpId) {
        Intent intent = new Intent(Notify.MESSAGE_SENT.getValue());
        intent.putExtra(Constant.RESULT, r);
        intent.putExtra(Constant.ROOM_ID, roomId);
        intent.putExtra(Constant.MESSAGE_ID, tmpId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyHaveMessageRoom(String message) {
        Intent intent = new Intent(Notify.HAVE_MESSAGE_ROOM.getValue());
        intent.putExtra(Constant.MESSAGE, message);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyUpdateMemberRoom(int r, int type, int roomId) {
        Intent intent = new Intent(Notify.UPDATE_MEMBER_ROOM.getValue());
        intent.putExtra("r", r);
        intent.putExtra("type", type);
        intent.putExtra("roomId", roomId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }
}
