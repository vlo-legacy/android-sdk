package com.chatsdk.network.worker.room;

import com.chatsdk.database.model.AzRoom;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.ChatRoomNotifyService;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by VuVan on 07/04/2016.
 */
public class ListRoom extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();

        List<AzRoom> listRoom = new ArrayList<>();
        AzRoom room;
        try {
            JSONArray jsonRooms = (JSONArray) packet.getField("rooms");
            if (jsonRooms != null) {
                JSONObject objRoom;
                for (int i = 0; i < jsonRooms.length(); i++) {
                    room = new AzRoom();
                    objRoom = jsonRooms.getJSONObject(i);
                    int id = objRoom.getInt("id");
                    int member = objRoom.getInt("count");
                    String name = objRoom.getString("name");
                    String description = objRoom.getString("description");
                    String avatar = objRoom.optString("avatar");

                    room.setRoomId(id);
                    room.setRoomName(name);
                    room.setTotalMember(member);
                    room.setRoomDescription(description);
                    room.setAvatar(avatar);
                    listRoom.add(room);
                }
                ChatRoomNotifyService.notifyRoomList(listRoom);
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
