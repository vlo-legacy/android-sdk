package com.chatsdk.database.model;

import android.os.Parcel;
import android.os.Parcelable;

public class AzContact implements Parcelable {
    private int id;// db ID
    private int userId;
    private String name;
    private String avatar = "";
    private String nameAscii;
    private int sex;
    private boolean isChecked;
    private int type; // 1: header other: contact
    private int privacyComment;
    private int privacyReceiveMessage;
    private int privacyPostProfile;
    private int privacyViewProfile;
    private int status;
    private int blockType;
    private long lastVisitDate;
    private String chatSdkUserId;

    private String strLastVisitDate;
    private boolean isAdmin;
    private double startTyping;

    // contact type
    public static final int TYPE_BLOCK_MESSAGE = 3;
    public static final int TYPE_UNBLOCK = 0;
    public static final int TYPE_AVAILABLE = -1;

    public AzContact() {
    }

    public AzContact(int userId) {
        this.userId = userId;
    }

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

    public String getName() {
        if (name == null) {
            name = "";
            //if name == null thi sent ban tin de cap nhat
//            if(chatSdkUserId!=null && chatSdkUserId.length()>0)
//            ChatSdkClient.getInstance().getUserListener().getUserInfo(chatSdkUserId, Constant.GET_USER_INFO_TO_CHAT);
        }
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameAscii = name;
    }

    public String getAvatar() {
        if (avatar == null)
            avatar = "";
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getNameAscii() {
        return nameAscii;
    }

    public void setNameAscii(String nameAscii) {
        this.nameAscii = nameAscii;
    }

    public int getSex() {
        return sex;
    }

    public void setSex(int sex) {
        this.sex = sex;
    }

    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean isChecked) {
        this.isChecked = isChecked;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getPrivacyComment() {
        return privacyComment;
    }

    public void setPrivacyComment(int privacyComment) {
        this.privacyComment = privacyComment;
    }

    public int getPrivacyReceiveMessage() {
        return privacyReceiveMessage;
    }

    public void setPrivacyReceiveMessage(int privacyReceiveMessage) {
        this.privacyReceiveMessage = privacyReceiveMessage;
    }

    public int getPrivacyPostProfile() {
        return privacyPostProfile;
    }

    public void setPrivacyPostProfile(int privacyPostProfile) {
        this.privacyPostProfile = privacyPostProfile;
    }

    public int getPrivacyViewProfile() {
        return privacyViewProfile;
    }

    public void setPrivacyViewProfile(int privacyViewProfile) {
        this.privacyViewProfile = privacyViewProfile;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getBlockType() {
        return blockType;
    }

    public void setBlockType(int blockType) {
        this.blockType = blockType;
    }

    public long getLastVisitDate() {
        return lastVisitDate;
    }

    public void setLastVisitDate(long lastVisitDate) {
        this.lastVisitDate = lastVisitDate;
    }

    public String getStrLastVisitDate() {
        return strLastVisitDate;
    }

    public void setStrLastVisitDate(String strLastVisitDate) {
        this.strLastVisitDate = strLastVisitDate;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean isAdmin) {
        this.isAdmin = isAdmin;
    }

    public double getStartTyping() {
        return startTyping;
    }

    public void setStartTyping(double startTyping) {
        this.startTyping = startTyping;
    }

    public String getChatSdkUserId() {
        return chatSdkUserId;
    }

    public void setChatSdkUserId(String chatSdkUserId) {
        this.chatSdkUserId = chatSdkUserId;
    }

    public int describeContents() {
        return 0;
    }

    public AzContact(Parcel in) {
        id = in.readInt();
        userId = in.readInt();
        name = in.readString();
        avatar = in.readString();
        nameAscii = in.readString();
        sex = in.readInt();
        int check = in.readInt();
        if (check == 1) {
            isChecked = true;
        } else {
            isChecked = false;
        }
        type = in.readInt();
        blockType = in.readInt();
        lastVisitDate = in.readLong();
        strLastVisitDate = in.readString();
        int admin = in.readInt();
        if (admin == 1) {
            isAdmin = true;
        } else {
            isAdmin = false;
        }
        chatSdkUserId = in.readString();
        status = in.readInt();
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeInt(userId);
        dest.writeString(name);
        dest.writeString(avatar);
        dest.writeString(nameAscii);
        dest.writeInt(sex);
        if (isChecked) {
            dest.writeInt(1);
        } else {
            dest.writeInt(0);
        }
        dest.writeInt(type);
        dest.writeInt(blockType);
        dest.writeLong(lastVisitDate);
        dest.writeString(strLastVisitDate);
        if (isAdmin) {
            dest.writeInt(1);
        } else {
            dest.writeInt(0);
        }
        dest.writeString(chatSdkUserId);
        dest.writeInt(status);
    }

    public static final Parcelable.Creator<AzContact> CREATOR = new Parcelable.Creator<AzContact>() {
        public AzContact createFromParcel(Parcel in) {
            return new AzContact(in);
        }

        public AzContact[] newArray(int size) {
            return new AzContact[size];
        }
    };
}
