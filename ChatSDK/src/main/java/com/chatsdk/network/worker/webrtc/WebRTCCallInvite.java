package com.chatsdk.network.worker.webrtc;

import android.content.Intent;

import com.chatsdk.activity.CallToActivity;
import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.webrtc.libcall.WebRTCCallInfo;
import com.chatsdk.webrtc.libcall.WebRtcCallUtil;

import org.json.JSONObject;

/**
 * Created by tantn on 3/15/2016.
 * {"from": 778, "callId": 2234567,"sdp":{sdp json}} //khi la nguoi nghe, nhan ban tin ve
 */
public class WebRTCCallInvite extends ProcessorBase {
    @Override
    public void process(Packet packet) {
        try {
            packet.decodeJson();
            int from = packet.getFieldInt("from");
            int callId = packet.getFieldInt("callId");
            JSONObject sdpObject = (JSONObject) packet.getField("sdp");
            //luu thang sdp lai
            if (Common.isWebRTCCalling) {//busy
                SendPacketBusiness.webRTCCallStatusChange(from, callId, 600);
                return;
            } else {
                String azStacUserId = null;
                AzContact contact = UserManager.getInstance().getContactUserId(from);
                if (contact != null) {
                    azStacUserId = contact.getAzStackUserId();
                }
                if (azStacUserId != null && azStacUserId.length() > 0) {
                    WebRtcCallUtil.webRTCCallInfo = new WebRTCCallInfo();
                    WebRtcCallUtil.webRTCCallInfo.from = from;
                    WebRtcCallUtil.webRTCCallInfo.to = Common.userId;
                    WebRtcCallUtil.webRTCCallInfo.userId = from;
                    WebRtcCallUtil.webRTCCallInfo.callId = callId;
                    WebRtcCallUtil.webRTCCallInfo.status = 0;//start
                    WebRtcCallUtil.webRTCCallInfo.timeStartAnswer = 0;
                    WebRtcCallUtil.webRTCCallInfo.sdp = sdpObject;

                    Intent intent = new Intent(Common.context, CallToActivity.class);
                    intent.putExtra("userId", from);
                    intent.putExtra("callId", callId);
                    intent.putExtra("name", contact.getName());
                    intent.putExtra("avatar", contact.getAvatar());
                    intent.putExtra("azStackUserId", contact.getAzStackUserId());
                    intent.putExtra("mediaType", packet.optFieldInt("mediaType", 1));
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    Common.context.startActivity(intent);

                    Common.isWebRTCCalling = true;
                } else {
                    WaitForUserInfoPacket.put(from, packet);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
