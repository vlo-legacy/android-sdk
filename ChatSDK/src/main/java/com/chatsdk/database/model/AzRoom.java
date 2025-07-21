package com.chatsdk.database.model;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Created by VuVan on 08/04/2016.
 */
public class AzRoom implements Parcelable {

    private int roomId;
    private String roomName;
    private int totalMember;
    private String roomDescription;
    private String avatar;
    private int state;

    public AzRoom() {
    }

    public int getState() {
        return state;
    }

    public void setState(int state) {
        this.state = state;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public int getTotalMember() {
        return totalMember;
    }

    public void setTotalMember(int totalMember) {
        this.totalMember = totalMember;
    }

    public String getRoomDescription() {
        return roomDescription;
    }

    public void setRoomDescription(String roomDescription) {
        this.roomDescription = roomDescription;
    }

    public String getAvatar() {
        return this.avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    protected AzRoom(Parcel in) {
        roomId = in.readInt();
        roomName = in.readString();
        totalMember = in.readInt();
        roomDescription = in.readString();
        avatar = in.readString();
        state = in.readInt();
    }

    public static final Creator<AzRoom> CREATOR = new Creator<AzRoom>() {
        @Override
        public AzRoom createFromParcel(Parcel in) {
            return new AzRoom(in);
        }

        @Override
        public AzRoom[] newArray(int size) {
            return new AzRoom[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(roomId);
        dest.writeString(roomName);
        dest.writeInt(totalMember);
        dest.writeString(roomDescription);
        dest.writeString(avatar);
        dest.writeInt(state);
    }
}
