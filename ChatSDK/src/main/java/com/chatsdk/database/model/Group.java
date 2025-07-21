package com.chatsdk.database.model;

import android.annotation.SuppressLint;

import com.chatsdk.business.UserManager;
import com.chatsdk.common.Utils;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

public class Group {
    private int groupId;
    private String groupName = "";
    private int adminId;
    private String avatarSmall = "";
    private String stringUsers = "";
    private int publicChat = 0;
    private String tag;
    private int memberOfGroup = IS_MEMBER;// Xem minh co phai la member cua
    // group nay k
    private int isGetGroupInfo = IS_NOT_GET;
    private int count;

    public static int IS_LEAVE = 1;
    public static int IS_MEMBER = 0;

    public static int IS_GETTED = 1;
    public static int IS_NOT_GET = 0;

    private List<AzContact> users = new ArrayList<AzContact>();
    private List<Integer> allUserId = new ArrayList<Integer>();

    public Group() {
        super();
    }


    public Group(int groupId, String groupName, int adminId, String avatarSmall, String stringUsers, int memberOfGroup) {
        super();
        this.groupId = groupId;
        this.groupName = groupName;
        this.adminId = adminId;
        this.avatarSmall = avatarSmall;
        this.stringUsers = stringUsers;
        this.memberOfGroup = memberOfGroup;
    }

    public Group(int groupId, String groupName, String avatarSmall, String stringUsers, int memberOfGroup) {
        super();
        this.groupId = groupId;
        this.groupName = groupName;
        this.avatarSmall = avatarSmall;
        this.stringUsers = stringUsers;
        this.memberOfGroup = memberOfGroup;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public int getAdminId() {
        return adminId;
    }

    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }

    public String getAvatarSmall() {
        return avatarSmall;
    }

    public void setAvatarSmall(String avatarSmall) {
        this.avatarSmall = avatarSmall;
    }

    public String getStringUsers() {
        return stringUsers;
    }

    public void setStringUsers(String stringUsers) {
        this.stringUsers = stringUsers;
    }

    public int getMemberOfGroup() {
        return memberOfGroup;
    }

    public void setMemberOfGroup(int memberOfGroup) {
        this.memberOfGroup = memberOfGroup;
    }

    public int getIsGetGroupInfo() {
        return isGetGroupInfo;
    }

    public void setIsGetGroupInfo(int isGetGroupInfo) {
        this.isGetGroupInfo = isGetGroupInfo;
    }

    public int getPublicChat() {
        return publicChat;
    }

    public void setPublicChat(int publicChat) {
        this.publicChat = publicChat;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public boolean isContainMe() {
        if (memberOfGroup == IS_MEMBER)
            return true;
        return false;
    }

    public List<AzContact> getUsers() {
        if (users != null && users.size() > 0)
            return users;
        else {
            try {
                JSONArray jsonArray = new JSONArray(stringUsers);
                for (int i = 0; i < jsonArray.length(); i++) {
                    int userId = jsonArray.getInt(i);
                    AzContact userDB = UserManager.getInstance().getContactUserId(userId);
                    if (userDB != null) {
                        if (userDB.getUserId() == adminId) {
                            userDB.setAdmin(true);
                        }
                        users.add(userDB);
                    } else {
                        // send request to server
                        Utils.getUserInfoFromServerForChatting(userId);
                    }
                }
                return users;
            } catch (JSONException e) {
                e.printStackTrace();
                return users;
            }
        }
    }

    public void setUsers(List<AzContact> users) {
        this.users = users;
    }

    public void setAllUserId(List<Integer> allUserId) {
        this.allUserId = allUserId;
    }

    public List<Integer> getAllUserId() {
        return this.allUserId;
    }

    @SuppressLint("UseValueOf")
    public void putUserId(int userId) {
        Integer ob = new Integer(userId);
        if (!allUserId.contains(ob))
            allUserId.add(ob);
    }

    @SuppressLint("UseValueOf")
    public void removeUserId(int userId) {
        Integer ob = new Integer(userId);
        if (allUserId.contains(ob))
            allUserId.remove(ob);
    }

    public void generationStringUser() {
        if (users != null) {
            JSONArray jsonArray = new JSONArray();
            for (AzContact user : users) {
                jsonArray.put(user.getUserId());
            }
            stringUsers = jsonArray.toString();
        }
    }

    public void generationStringUser(List<AzContact> users) {
        if (users != null) {
            this.users = users;
            JSONArray jsonArray = new JSONArray();
            for (AzContact user : users) {
                jsonArray.put(user.getUserId());
            }
            stringUsers = jsonArray.toString();
        }
    }

    public int getNumMember() {
        if (count > 0) {
            return count;
        }
        try {
            JSONArray jsonArray = new JSONArray(stringUsers);
            return jsonArray.length();
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return count;
    }
}
