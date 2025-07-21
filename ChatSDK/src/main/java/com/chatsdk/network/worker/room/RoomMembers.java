package com.chatsdk.network.worker.room;

import com.chatsdk.business.RoomManager;
import com.chatsdk.business.UserManager;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.ChatRoomNotifyService;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by VuVan on 08/04/2016.
 * Service=ROOM_MEMBERS | DATA={"members":[{"joinTime":1460450062169,"fullname":"name_1024","userId":36484,"username":"1024"}],"done":1}
 */
public class RoomMembers extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();

        List<AzContact> listMember = new ArrayList<>();
        Map<Integer, AzContact> mapRoom = new HashMap<>();

        try {
            int done = packet.getFieldInt("done");

            JSONArray jsonInfoRooms = (JSONArray) packet.getField("members");
            if (jsonInfoRooms != null) {
                RoomManager.getInstance().clearAll();
                JSONObject objRoom;
                for (int i = 0; i < jsonInfoRooms.length(); i++) {
                    objRoom = jsonInfoRooms.getJSONObject(i);
                    int userId = objRoom.getInt("userId");
                    AzContact member = UserManager.getInstance().getContactUserId(userId);
                    if (member == null) {
                        member = new AzContact();
                    }
                    long joinTime = objRoom.getInt("joinTime");
                    String fullname = objRoom.getString("fullname");
                    String username = objRoom.getString("username");
                    member.setUserId(userId);
                    member.setNameAscii(fullname);
                    member.setName(fullname);
                    member.setAzStackUserId(username);

                    listMember.add(member);
                    RoomManager.getInstance().addMemberRoom(member);
                }
            }
            if (done == 1) {
                ChatRoomNotifyService.notifyRoomListContact(listMember);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
