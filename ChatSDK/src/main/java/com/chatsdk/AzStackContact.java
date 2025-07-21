package com.chatsdk;

/**
 * Created by tantn on 3/29/2016.
 */
public class AzStackContact {
    private String azStackUserId;
    private int userId;
    private String name;
    private String avatar;

    public String getAzStackUserId() {
        return azStackUserId;
    }

    public void setAzStackUserId(String azStackUserId) {
        this.azStackUserId = azStackUserId;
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
