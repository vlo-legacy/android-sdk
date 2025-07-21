package com.chatsdk.database.model;

import android.os.Parcel;
import android.os.Parcelable;

public class Conversation implements Parcelable {
    private int id;
    private int userId;
    private int roomId;
    private String text;
    private String datetime;
    private int type;
    private int chatType = 1; // 1:private 2:room 3:group
    private int lastMsgId;
    private int msgType = 2; // 1:send 2:receive
    private int groupId;
    private String shortDate;
    private int totalUnread;
    private String name;
    private String avatar;
    private int contactNum;
    private int state;
    private long modified;
    private long modifiedMsg;
    private int favorite;
    private long lastMsgUnread;

    public Conversation() {
    }

    public Conversation(Conversation conversation) {
        id = conversation.getId();
        userId = conversation.getUserId();
        roomId = conversation.getRoomId();
        text = conversation.getText();
        datetime = conversation.getDatetime();
        type = conversation.getType();
        chatType = conversation.getChatType();
        lastMsgId = conversation.getLastMsgId();
        msgType = conversation.getMsgType();
        groupId = conversation.getGroupId();
        shortDate = conversation.getShortDate();
        totalUnread = conversation.getTotalUnread();
        name = conversation.getName();
        avatar = conversation.getAvatar();
        contactNum = conversation.getContactNum();
        state = conversation.getState();
        favorite = conversation.getFavorite();
        lastMsgUnread = conversation.getLastMsgUnread();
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

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getDatetime() {
        return datetime;
    }

    public void setDatetime(String datetime) {
        this.datetime = datetime;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getChatType() {
        return chatType;
    }

    public void setChatType(int chatType) {
        this.chatType = chatType;
    }

    public int getLastMsgId() {
        return lastMsgId;
    }

    public void setLastMsgId(int lastMsgId) {
        this.lastMsgId = lastMsgId;
    }

    public int getMsgType() {
        return msgType;
    }

    public void setMsgType(int msgType) {
        this.msgType = msgType;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public String getShortDate() {
        return shortDate;
    }

    public void setShortDate(String shortDate) {
        this.shortDate = shortDate;
    }

    public int getTotalUnread() {
        if (totalUnread < 0)
            totalUnread = 0;
        return totalUnread;
    }

    public void setTotalUnread(int totalUnread) {
        if (totalUnread < 0)
            totalUnread = 0;
        this.totalUnread = totalUnread;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public int getContactNum() {
        return contactNum;
    }

    public void setContactNum(int contactNum) {
        this.contactNum = contactNum;
    }

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getModified() {
        return modified;
    }

    public void setModified(long modified) {
        this.modified = modified;
    }

    public long getModifiedMsg() {
        return modifiedMsg;
    }

    public void setModifiedMsg(long modifiedMsg) {
        this.modifiedMsg = modifiedMsg;
    }

    public int getFavorite() {
        return favorite;
    }

    public void setFavorite(int favorite) {
        this.favorite = favorite;
    }

    public long getLastMsgUnread() {
        return lastMsgUnread;
    }

    public void setLastMsgUnread(long lastMsgUnread) {
        this.lastMsgUnread = lastMsgUnread;
    }

    public int describeContents() {
        return 0;
    }

    public Conversation(Parcel in) {
        id = in.readInt();
        userId = in.readInt();
        roomId = in.readInt();
        text = in.readString();
        datetime = in.readString();
        type = in.readInt();
        chatType = in.readInt();
        lastMsgId = in.readInt();
        msgType = in.readInt();
        groupId = in.readInt();
        shortDate = in.readString();
        totalUnread = in.readInt();
        name = in.readString();
        avatar = in.readString();
        contactNum = in.readInt();
        state = in.readInt();
        modified = in.readLong();
        modifiedMsg = in.readLong();
        favorite = in.readInt();
        lastMsgUnread = in.readLong();
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeInt(userId);
        dest.writeInt(roomId);
        dest.writeString(text);
        dest.writeString(datetime);
        dest.writeInt(type);
        dest.writeInt(chatType);
        dest.writeInt(lastMsgId);
        dest.writeInt(msgType);
        dest.writeInt(groupId);
        dest.writeString(shortDate);
        dest.writeInt(totalUnread);
        dest.writeString(name);
        dest.writeString(avatar);
        dest.writeInt(contactNum);
        dest.writeInt(state);
        dest.writeLong(modified);
        dest.writeLong(modifiedMsg);
        dest.writeInt(favorite);
        dest.writeLong(lastMsgUnread);
    }

    public static final Parcelable.Creator<Conversation> CREATOR = new Parcelable.Creator<Conversation>() {
        public Conversation createFromParcel(Parcel in) {
            return new Conversation(in);
        }

        public Conversation[] newArray(int size) {
            return new Conversation[size];
        }
    };
}
