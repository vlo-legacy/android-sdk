package com.chatsdk.network.worker.call;

import org.json.JSONException;

import vn.onchat.voip.CallUtil;

import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

/**
 * 
 * @author Zaider
 *         "speex\/16000;speex\/8000;pcmu;speex\/32000"}
 */
public class CallOutInvite extends ProcessorBase {

	public static final Object waitingObj = new Object();

	@Override
	public void process(Packet packet) {
		packet.decodeJson();
		try {
			int userId = packet.getFieldInt("from");
			int callId = packet.getFieldInt("callId");
			CallUtil.selectedCodec = packet.getFieldString("codec");
			String relayServer = packet.getFieldString("relayServer");
			int port = packet.getFieldInt("relayServerPort");
			String signature = packet.optFieldString("callSign", "");

			if (!CallUtil.isInCall && !Common.isCalling) { // Available
				String appUserId = null;
				AzContact contact = UserManager.getInstance().getContactUserId(userId);
				if (contact != null) {
					appUserId = contact.getAzStackUserId();
				}
				if (appUserId != null && appUserId.length() > 0) {
					NotifyService.notifyIncomeCall(userId, callId, relayServer, port, signature);
				} else {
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
