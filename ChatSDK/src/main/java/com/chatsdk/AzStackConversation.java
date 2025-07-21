package com.chatsdk;

/**
 * Created by tantn on 3/24/2016.
 */
public class AzStackConversation {
    private int id;
    private String name;
    private String text;
    private long modified;
    private int totalUnreadMessage;
    private int lastMessageState;
    private int lastMessageType;//type msg
    private int groupId;

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public long getModified() {
        return modified;
    }

    public void setModified(long modified) {
        this.modified = modified;
    }

    public int getTotalUnreadMessage() {
        return totalUnreadMessage;
    }

    public void setTotalUnreadMessage(int totalUnreadMessage) {
        this.totalUnreadMessage = totalUnreadMessage;
    }

    public int getLastMessageState() {
        return lastMessageState;
    }

    public void setLastMessageState(int lastMessageState) {
        this.lastMessageState = lastMessageState;
    }

    public int getLastMessageType() {
        return lastMessageType;
    }

    public void setLastMessageType(int lastMessageType) {
        this.lastMessageType = lastMessageType;
    }
}
