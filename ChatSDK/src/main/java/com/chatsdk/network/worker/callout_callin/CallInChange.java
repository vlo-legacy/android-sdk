package com.chatsdk.network.worker.callout_callin;

import android.util.Log;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

/**
 * Created by Zaider
 */

public class CallInChange extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            Log.e("call-in-change", packet.getJsonData()+"");
            int code = packet.getFieldInt("code");
            int callId = packet.getFieldInt("callId");
            NotifyService.changeCallWebRTCStatus(callId, code);
        }catch (Exception e){
            e.printStackTrace();
        }

    }
}
