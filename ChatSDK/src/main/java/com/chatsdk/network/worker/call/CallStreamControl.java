package com.chatsdk.network.worker.call;

import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;

import org.json.JSONException;

import vn.onchat.voip.CallUtil;

/**
 * @author Zaider
 */
public class CallStreamControl extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int type = packet.getFieldInt("type");
            int callId = packet.getFieldInt("callId");
            if (callId == CallUtil.currentCall.getCallId()) {
                if (type == 0) {
                    if (CallUtil.currentCall != null && CallUtil.currentCall.getCurrentStatus() > 100) {
                        CallUtil.stopCall1();
                        try {
                            Thread.sleep(500);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        CallUtil.startCall1(CallUtil.mRelayIp, CallUtil.mRelayPort, CallUtil.mUsername, CallUtil.mPrivateIp, CallUtil.mPeerUsername, 2, CallUtil.mLogLevel, CallUtil.mCodec, CallUtil.mSrtpTxKey, CallUtil.mSrtpRxKey, CallUtil.mUseSrtp, CallUtil.mEchoCancellationTailMs, CallUtil.mVolume);

                        //send ban tin call stream control
                        SendPacketBusiness.callStreamControl(callId, CallUtil.currentCall.getUserId(), 1);
                    }
                } else {
                    CallUtil.setCalleeAnswered1();
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

}
