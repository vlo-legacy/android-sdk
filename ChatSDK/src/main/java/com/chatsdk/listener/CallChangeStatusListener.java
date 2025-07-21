package com.chatsdk.listener;

public interface CallChangeStatusListener {

    //chargingError: dung tron callout: mã lỗi khi tính cước
    public void onChangeStatus(int callId, int status, String signature, int chargingError);

    public void onHaveRingtone(int callId, int rbt);

}
