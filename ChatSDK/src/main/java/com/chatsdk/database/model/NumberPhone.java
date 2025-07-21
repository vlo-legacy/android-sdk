package com.chatsdk.database.model;

import android.os.Parcel;
import android.os.Parcelable;

public class NumberPhone implements Parcelable {
    public int id, block, callout, status, monthly;
    public long startFrom;
    public String number, phoneRegisterIn, phoneRegisterOut, configuration, locality, isoCountry;
    public boolean voice, sms, mms, fax;

    public NumberPhone() {
    }

    protected NumberPhone(Parcel in) {
        id = in.readInt();
        block = in.readInt();
        callout = in.readInt();
        status = in.readInt();
        monthly = in.readInt();
        startFrom = in.readLong();
        number = in.readString();
        phoneRegisterIn = in.readString();
        phoneRegisterOut = in.readString();
        configuration = in.readString();
        locality = in.readString();
        isoCountry = in.readString();
        voice = in.readByte() != 0;
        sms = in.readByte() != 0;
        mms = in.readByte() != 0;
        fax = in.readByte() != 0;
    }

    public static final Creator<NumberPhone> CREATOR = new Creator<NumberPhone>() {
        @Override
        public NumberPhone createFromParcel(Parcel in) {
            return new NumberPhone(in);
        }

        @Override
        public NumberPhone[] newArray(int size) {
            return new NumberPhone[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(id);
        parcel.writeInt(block);
        parcel.writeInt(callout);
        parcel.writeInt(status);
        parcel.writeInt(monthly);
        parcel.writeLong(startFrom);
        parcel.writeString(number);
        parcel.writeString(phoneRegisterIn);
        parcel.writeString(phoneRegisterOut);
        parcel.writeString(configuration);
        parcel.writeString(locality);
        parcel.writeString(isoCountry);
        parcel.writeByte((byte) (voice ? 1 : 0));
        parcel.writeByte((byte) (sms ? 1 : 0));
        parcel.writeByte((byte) (mms ? 1 : 0));
        parcel.writeByte((byte) (fax ? 1 : 0));
    }
}
