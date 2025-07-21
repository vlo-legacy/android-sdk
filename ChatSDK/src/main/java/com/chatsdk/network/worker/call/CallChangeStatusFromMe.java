package com.chatsdk.network.worker.call;

import com.chatsdk.common.Common;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;

/**
 * CALL_STATUS_CHANGE |
 * DATA={"status":100,"relayServerPort":"","relayServer"
 * :"","rbt":1,"codec"
 * :"pcmu","rel":"INVITE","from":"84986776707","callId":39} //truong hop
 * callout thi relayport vs relayserver null
 */
public class CallChangeStatusFromMe extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int callId = packet.getFieldInt("callId");
            final String signature = packet.optFieldString("callSign", "");
            int chargingError = packet.optFieldInt("chargingError", 0);
            //ngat luon cuoc goi
            if (Common.incomeCallChangeStatusListener != null) {
                Common.incomeCallChangeStatusListener.onChangeStatus(callId, 701, signature, chargingError);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
