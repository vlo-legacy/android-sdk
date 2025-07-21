package com.chatsdk.network.worker;

import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;


/**
 *
 * @author Zaider
 * 
 * @version 1.0
 */
public class Ping extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		Packet responsePacket = new Packet(ServiceType.PING);
		PacketSenderThread.getInstance().send(responsePacket);
	}
}
