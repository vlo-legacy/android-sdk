package com.chatsdk.database.model;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.Comparator;

public class AzCallLog implements Parcelable {
    public long callId, recordTime;
    public int userId, duration, callType, status; //status 0: success, 1: rejected, 2: no answer
    public String from, to;

    public AzCallLog() {
    }

    protected AzCallLog(Parcel in) {
        callId = in.readLong();
        recordTime = in.readLong();
        userId = in.readInt();
        duration = in.readInt();
        callType = in.readInt();
        status = in.readInt();
        from = in.readString();
        to = in.readString();
    }

    public static final Creator<AzCallLog> CREATOR = new Creator<AzCallLog>() {
        @Override
        public AzCallLog createFromParcel(Parcel in) {
            return new AzCallLog(in);
        }

        @Override
        public AzCallLog[] newArray(int size) {
            return new AzCallLog[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeLong(callId);
        parcel.writeLong(recordTime);
        parcel.writeInt(userId);
        parcel.writeInt(duration);
        parcel.writeInt(callType);
        parcel.writeInt(status);
        parcel.writeString(from);
        parcel.writeString(to);
    }

    public static Comparator<AzCallLog> COMPARE_BY_TIME = new Comparator<AzCallLog>() {
        public int compare(AzCallLog one, AzCallLog other) {
            return Long.compare(other.recordTime, one.recordTime);
        }
    };
}
