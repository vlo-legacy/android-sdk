package com.chatsdk.network.worker.callout_callin;

import android.util.Log;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

/**
 * Created by v2tien on 2018-01-19.
 */

public class CallOutError extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            Log.e("error", packet.getJsonData()+"");
            int status = packet.getFieldInt("status");
            int callId = packet.getFieldInt("callId");
            int chargingError = packet.getFieldInt("chargingError");
            NotifyService.notifyCallOutRegister(callId, status, chargingError);
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
