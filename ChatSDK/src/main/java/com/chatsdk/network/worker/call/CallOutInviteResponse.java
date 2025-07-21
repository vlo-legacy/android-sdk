package com.chatsdk.network.worker.call;

import vn.onchat.voip.CallUtil;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;

/**
 * 
 * @author Zaider
 *         DATA={"rtpIp":"104.155.210.93","callId":40,"rtpPort":10120}
 */
public class CallOutInviteResponse extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		packet.decodeJson();
		try {
			String rtpIp = packet.getFieldString("rtpIp");
			int callId = packet.getFieldInt("callId");
			int rtpPort = packet.getFieldInt("rtpPort");

			if (CallUtil.currentCall != null && CallUtil.currentCall.getCallId() == callId
					&& CallUtil.currentCall.getCurrentStatus() < 200) {
				CallUtil.hasRingbackTone1(rtpIp, rtpPort);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
