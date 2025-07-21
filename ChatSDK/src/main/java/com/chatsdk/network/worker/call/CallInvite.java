package com.chatsdk.network.worker.call;

import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

import org.json.JSONException;

import vn.onchat.voip.CallUtil;

//callId, codec, relayServer, relayServerPort
public class CallInvite extends ProcessorBase {

    public static final Object waitingObj = new Object();

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            int userId = packet.getFieldInt("from");
            int callId = packet.getFieldInt("callId");
            CallUtil.selectedCodec = packet.getFieldString("codec");
            CallUtil.mEchoCancellationTailMs = packet.optFieldInt("echoTails", Constant.ECHO_CANCELLATION_TAIL);
            CallUtil.mVolume = packet.optFieldInt("volumeAdj", Constant.VOLUME);
            String relayServer = packet.getFieldString("relayServer");
            int port = packet.getFieldInt("relayServerPort");
            port += 2;
            String signature = packet.optFieldString("callSign", "");

            if ((!CallUtil.isInCall && !Common.isCalling)) { // Available
                AzContact contact = UserManager.getInstance().getContactUserId(userId);
                if (contact != null) {
                    Utils.log("callInvite: start incoming call");
                    if (CallUtil.currentCall != null && CallUtil.currentCall.getCallId() == callId) {
                        CallUtil.currentCall.setRelayPort(port);
                        CallUtil.currentCall.setRelayIp(relayServer);
                    }
                    NotifyService.notifyIncomeCall(userId, callId, relayServer, port, signature);
                } else {
                    Utils.log("callInvite: chua co info, cho chut");
                    WaitForUserInfoPacket.put(userId, packet);
                }
            } else { // Busy
                Packet packet1 = new Packet(ServiceType.CALL_STATUS_CHANGE);
                packet1.setField("to", userId);
                packet1.setField("callId", callId);
                packet1.setField("status", 600);
                PacketSenderThread.getInstance().send(packet1);
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

}
