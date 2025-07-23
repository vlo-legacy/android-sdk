package com.chatsdk;

/**
 * Created by Zaider
 */
public class ChatSdkContact {
    private String chatSdkUserId;
    private int userId;
    private String name;
    private String avatar;

    public String getChatSdkUserId() {
        return chatSdkUserId;
    }

    public void setChatSdkUserId(String chatSdkUserId) {
        this.chatSdkUserId = chatSdkUserId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}
