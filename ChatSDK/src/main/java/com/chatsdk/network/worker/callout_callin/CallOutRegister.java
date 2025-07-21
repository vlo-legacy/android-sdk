package com.chatsdk.network.worker.callout_callin;

import android.util.Log;

import com.chatsdk.common.Constant;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

/**
 * Created by v2tien on 2018-01-14.
 */

public class CallOutRegister extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            Log.e("data", packet.getJsonData() + "");
            int code = packet.getFieldInt("code");
            int callId = packet.getFieldInt("callId");
            String obIceServer = packet.optFieldString("turn_server", null);
            Log.e("turn_server", obIceServer + "");
            PrefUtils.putString(Constant.PREF_ICE_SERVER, obIceServer);
            NotifyService.notifyCallOutRegister(callId, code, 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
