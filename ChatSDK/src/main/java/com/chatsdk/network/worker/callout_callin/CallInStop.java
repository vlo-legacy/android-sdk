package com.chatsdk.network.worker.callout_callin;

import android.util.Log;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

/**
 * Created by v2tien on 2018-01-21.
 */

public class CallInStop extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            Log.e("call-in-stop-notify", packet.getJsonData()+"");
            int code = packet.getFieldInt("code");
            int callId = packet.getFieldInt("callId");
            NotifyService.changeCallWebRTCStatus(callId, code);
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
