package com.chatsdk.network.worker;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.business.BlockListManager;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Constant;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.network.connect.ConnectionManager;
import com.chatsdk.network.packet.Packet;

/**
 * LIST_USERINFO_BY_USERID | DATA=
 * {"userInfoList":[{"sex":1,"avatarSmall":"","status":0,"type":0,"privacyViewProfile":0,
 * "fullnameAscii":"phunv","modified":1449031415,"username":"phunv","userId":35668,
 * "privacyComment":2,"privacyReceiveMessage":0,"privacyPostProfile":2,"fullname":"phunv"}],
 * "r":1,"done":1,"purpose":3}
 * <p>
 * LIST_USERINFO_BY_USERID | DATA={"userInfoList":[{"sex":1,"avatarSmall":"","status":0,"type":0,"privacyViewProfile":0,"fullnameAscii":"Nguyen Van Phu","modified":1452932824,"username":"5","userId":36055,"privacyComment":2,"privacyReceiveMessage":0,"privacyPostProfile":2,"fullname":"Nguyen Van Phu"}],"r":1,"done":1,"purpose":3}
 */
public class ListUserNameByUserId extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            List<String> chatSdkUserIds = new ArrayList<>();
            int purpose = packet.getFieldInt("purpose");
            JSONArray arrUserInfoGetted = new JSONArray();
            JSONArray arrayUserInfo = (JSONArray) packet.getField("userInfoList");
            for (int i = 0; i < arrayUserInfo.length(); i++) {
                JSONObject jsonObject = arrayUserInfo.getJSONObject(i);
                final int result = jsonObject.optInt("r", 0);
                final int userId = jsonObject.getInt("userId");
                long lastVisitDate = jsonObject.optLong("lastVisitDate") * 1000L;
                int status = jsonObject.optInt("status");
                String chatSdkUserId = jsonObject.optString("username", "0");
                String fullname = jsonObject.optString("fullname", null);
                String fullnameAscii = jsonObject.optString("fullnameAscii", null);
                if (result == -2 && purpose == Constant.GET_USER_INFO_HAVE_MSG) {
                    //tao user virtual
                    AzContact contact = new AzContact();
                    contact.setName("User");
                    contact.setUserId(userId);
                    contact.setChatSdkUserId(chatSdkUserId);
                    contact.setLastVisitDate(lastVisitDate);
                    contact.setStatus(status);
                    UserManager.getInstance().addContact(contact);

                    ListConversation.mapPacketConversation.remove(userId + "_" + Constant.CHAT_TYPE_PRIVATE);
                    // kiem tra xem co packet nao dang cho` dc xu ly voi user nay ko
                    Queue<Packet> queue = WaitForUserInfoPacket.get(userId);
                    if (queue != null) {
                        while (!queue.isEmpty()) {
                            Packet p1 = queue.remove();
                            p1.setField("list", new JSONArray());
                            ConnectionManager.slaveClient.getHandler().havePacket(p1, ConnectionManager.slaveClient);
                        }
                        // remove
                        WaitForUserInfoPacket.remove(userId);
                    }
                }
                if (result != 0)
                    continue;

                if (purpose == Constant.GET_USER_INFO_BLOCK_LIST) {
                    BlockListManager.getInstance().addBlock(userId, chatSdkUserId);
                    if (i == arrayUserInfo.length() - 1) {
                        BlockListManager.getInstance().checkGetListBlockComplete();
                    }
                    continue;
                }
                AzContact contact = UserManager.getInstance().getContactUserId(userId);
                if (contact == null) {
                    contact = new AzContact();
                    contact.setUserId(userId);
                    contact.setChatSdkUserId(chatSdkUserId);
                    contact.setLastVisitDate(lastVisitDate);
                    contact.setStatus(status);
                } else {
                    contact.setChatSdkUserId(chatSdkUserId);
                    contact.setLastVisitDate(lastVisitDate);
                    contact.setStatus(status);
                }

                if (fullname != null && fullname.length() > 0) {
                    contact.setName(fullname);
                    contact.setNameAscii(fullnameAscii);
//                    contact.setAvatar(avatar);

                    JSONObject ob = new JSONObject();
                    ob.put("chatSdkUserId", chatSdkUserId);
                    ob.put("userId", userId);
                    ob.put("name", fullname);
                    arrUserInfoGetted.put(ob);
                }
                UserManager.getInstance().addContactNeedGetInfo(contact);
                chatSdkUserIds.add(chatSdkUserId);
            }
            if (arrUserInfoGetted.length() > 0 && ChatSdkClient.getInstance() != null) {
                ChatSdkClient.getInstance().getUserInfoComplete(arrUserInfoGetted, purpose);
            }
            if (ChatSdkClient.getInstance().getUserListener() != null) {
                ChatSdkClient.getInstance().getUserListener().getUserInfo(chatSdkUserIds, purpose);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
