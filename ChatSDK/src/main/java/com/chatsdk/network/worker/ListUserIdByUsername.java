package com.chatsdk.network.worker;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.business.AppUserManager;
import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.GroupUtils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.listener.ChatSdkGroupListener;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.service.NotifyService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * LIST_USERINFO_BY_USERNAME | DATA={"r":1,"purpose":4,"userInfoList":[{"sex":1,"privacyComment":2,"privacyReceiveMessage":0,"type":0,"userId":36203,"avatarSmall":"","fullnameAscii":"Dau Ngoc Huy","modified":1454042566,"privacyPostProfile":2,"fullname":"Dau Ngoc Huy","privacyViewProfile":0,"username":"7","status":0},{"sex":1,"privacyComment":2,"privacyReceiveMessage":0,"type":0,"userId":36298,"avatarSmall":"","fullnameAscii":"Quang Mai Duy","modified":1454584621,"privacyPostProfile":2,"fullname":"Quang Mai Duy","privacyViewProfile":0,"username":"11","status":0},{"sex":1,"privacyComment":2,"privacyReceiveMessage":0,"type":0,"userId":36386,"avatarSmall":"","fullnameAscii":"Dhhn","modified":1456127061,"privacyPostProfile":2,"fullname":"Dhhn","privacyViewProfile":0,"username":"51","status":1}],"done":1}
 * LIST_USERINFO_BY_USERNAME | DATA={"r":1,"purpose":50,"userInfoList":[{"r":-2,"username":"1025"}],"done":1}
 */
public class ListUserIdByUsername extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int purpose = packet.getFieldInt("purpose");
            JSONArray jsonArray = (JSONArray) packet.getField("userInfoList");

            ArrayList<AzContact> contacts = new ArrayList<AzContact>();
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                final int result = jsonObject.optInt("r", 0);
                final int userId = jsonObject.optInt("userId", 0);
                final String chatSdkUserId = jsonObject.getString("username");

                if (result == 0) {
                    if (purpose == Constant.GET_USER_INFO_TO_LIST_CONTACT) {
                        AzContact contactDb = AppUserManager.getInstance().get(chatSdkUserId);
                        if (contactDb != null) {
                            contactDb.setUserId(userId);
                            contacts.add(contactDb);
                        }
                    } else {
                        AzContact contactDb = Common.userDb.getContactByUserId(userId);
                        if (contactDb == null) {
                            contactDb = new AzContact();
                            contactDb.setUserId(userId);
                            contactDb.setChatSdkUserId(chatSdkUserId);
                            Common.userDb.insertContact(contactDb);
                        } else {
                            contactDb.setChatSdkUserId(chatSdkUserId);
                            Common.userDb.updateContact(contactDb);
                        }
                        UserManager.getInstance().addContact(contactDb);

                        List<String> chatSdkUserIds = new ArrayList<>();
                        chatSdkUserIds.add(chatSdkUserId);
                        UserManager.getInstance().addContactNeedGetInfo(contactDb);
                        ChatSdkClient.getInstance().getUserListener().getUserInfo(chatSdkUserIds, purpose);
                    }
                }

                if (purpose == Constant.GET_USER_INFO_CREATE_GROUP || purpose == Constant.GET_USER_INFO_INVITE_GROUP) {
                    GroupUtils.lstUserIds.add(userId);
                }
            }
            if ((purpose == Constant.GET_USER_INFO_CREATE_GROUP || purpose == Constant.GET_USER_INFO_INVITE_GROUP) && GroupUtils.lstUserIds.size() == GroupUtils.membersNum) {
                for (int i = GroupUtils.lstUserIds.size() - 1; i >= 0; i--) {
                    if (GroupUtils.lstUserIds.get(i) == 0) {
                        GroupUtils.lstUserIds.remove(i);
                    }
                }

                if (purpose == Constant.GET_USER_INFO_CREATE_GROUP) {
                    if (GroupUtils.tag.equals("azcare-live-support-group")) {
                        SendPacketBusiness.sendMakeChatGroup(GroupUtils.groupName, GroupUtils.lstUserIds);
                    } else {
                        if (GroupUtils.lstUserIds.size() >= 2) {
                            SendPacketBusiness.sendMakeChatGroup(GroupUtils.groupName, GroupUtils.lstUserIds);
                        } else {
                            ChatSdkGroupListener groupListener = ChatSdkClient.getInstance().getGroupListener();
                            if (groupListener != null) {
                                groupListener.onCreateOrAddUsersToGroupError(Constant.CREATE_GROUP_USERID_NOT_ENOUGH);
                            }
                        }
                    }
                }

                if (purpose == Constant.GET_USER_INFO_INVITE_GROUP) {
                    if (GroupUtils.lstUserIds.size() >= 1) {
                        SendPacketBusiness.sendInviteChatGroup(GroupUtils.groupId, GroupUtils.lstUserIds);
                    } else {
                        ChatSdkGroupListener groupListener = ChatSdkClient.getInstance().getGroupListener();
                        if (groupListener != null) {
                            groupListener.onCreateOrAddUsersToGroupError(Constant.INVITE_GROUP_NO_USERID);
                        }
                    }
                }

            }
            if (purpose == Constant.GET_USER_INFO_TO_LIST_CONTACT) {
                NotifyService.notifyListUserIdByUserName(contacts);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

    }
}
