package com.chatsdk.network.worker.call;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

import org.json.JSONException;

/**
 * @author Zaider
 * CALLOUT_BALANCE_FREE | DATA={"callId":123456, "to": "8473115553"}
 */
public class CallOutBalanceFree extends ProcessorBase {

    public static final Object waitingObj = new Object();

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int callId = packet.getFieldInt("callId");
            NotifyService.notifyCallOutBalanceFree(callId);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
