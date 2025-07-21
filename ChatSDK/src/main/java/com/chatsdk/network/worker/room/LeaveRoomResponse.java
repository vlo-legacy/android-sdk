package com.chatsdk.network.worker.room;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.ChatRoomNotifyService;

import org.json.JSONException;

/**
 * Created by VuVan on 08/04/2016.
 */
public class LeaveRoomResponse extends ProcessorBase {
    @Override
    public void process(Packet packet) {
//        LEAVE_ROOM_RESPONSE | DATA={"r":0,"room":8}
        packet.decodeJson();
        try {
            int r = packet.getFieldInt("r");
            int roomId = packet.getFieldInt("room");
            ChatRoomNotifyService.notifyLeaveRoomResponse(r, roomId);
            ChatRoomNotifyService.notifyUpdateMemberRoom(r, 3, roomId);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
