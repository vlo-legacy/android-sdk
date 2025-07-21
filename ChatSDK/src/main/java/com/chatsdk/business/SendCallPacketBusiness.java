package com.chatsdk.business;

import android.util.Log;

import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;

public class SendCallPacketBusiness {
	// callId o day la messageId
	public static void inviteCall(int userId, int callId) {
		Log.i("SendCallPacketBusiness", "inviteCall: userId = " + userId);
		Packet packet = new Packet(ServiceType.CALL_INVITE);
		packet.setField("to", userId);
		packet.setField("callId", callId);
		packet.setField("codec", "");
		PacketSenderThread.getInstance().send(packet);
	}
}
