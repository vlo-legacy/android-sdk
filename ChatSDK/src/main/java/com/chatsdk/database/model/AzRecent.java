package com.chatsdk.database.model;

import com.chatsdk.business.UserManager;
import com.chatsdk.common.Constant;

public class AzRecent {
    private int id;
    private int userId;
    private String appUserId;
    private String avatar;
    private String shortDate;
    private String name;
    private String nameAscii;
    private String phoneNumberRaw;
    private int type;
    private int state;
    private int numCall;
    private String phoneNumber;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getAppUserId() {
        return appUserId;
    }

    public void setAppUserId(String appUserId) {
        this.appUserId = appUserId;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getShortDate() {
        return shortDate;
    }

    public void setShortDate(String shortDate) {
        this.shortDate = shortDate;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNameAscii() {
        return nameAscii;
    }

    public void setNameAscii(String nameAscii) {
        this.nameAscii = nameAscii;
    }

    public String getPhoneNumberRaw() {
        return phoneNumberRaw;
    }

    public void setPhoneNumberRaw(String phoneNumberRaw) {
        this.phoneNumberRaw = phoneNumberRaw;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public int getNumCall() {
        return numCall;
    }

    public void setNumCall(int numCall) {
        this.numCall = numCall;
    }

    public void setRecentFromMessage(IMMessage imMessage, int numCall) {
        this.id = imMessage.getId();
        if (imMessage.getType() == Constant.TYPE_CALL_SENT) {
            this.userId = imMessage.getToUserId();
        } else {
            this.userId = imMessage.getFromUserId();
        }
        this.avatar = imMessage.getAvatarSmall();
        this.shortDate = imMessage.getShortDate();
        this.type = imMessage.getType();
        this.state = imMessage.getState();
        this.numCall = numCall;
        if (type != Constant.TYPE_CALL_OUT && type != Constant.TYPE_CALL_IN) {
            AzContact contact = UserManager.getInstance().getContactUserId(this.userId);
            if (contact != null) {
                this.name = contact.getName();
                this.nameAscii = contact.getNameAscii();
                // this.phoneNumberRaw =
                // ChatSdkClient.getInstance().getContactListener()
                // .getPhoneNumberOfContact(contact.getChatSdkUserId());
                this.avatar = contact.getAvatar();
                this.appUserId = contact.getChatSdkUserId();
            } else {
                this.name = imMessage.getFullname();
                this.phoneNumber = imMessage.getPhoneNumber();
                this.phoneNumberRaw = imMessage.getPhoneNumber();
            }
        } else {
            this.name = imMessage.getFullname();
            this.phoneNumber = imMessage.getPhoneNumber();
            this.phoneNumberRaw = imMessage.getPhoneNumber();
        }
    }
}
