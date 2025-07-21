package com.chatsdk.network.connect;

import java.nio.ByteBuffer;

import com.chatsdk.network.packet.Packet;

/**
 * 
 * @author Zaider
 */
public abstract class HandlerBase {

	public void havePacket(Packet packet, TcpClient tcpClient) {
		onMessageReceived(packet, tcpClient);
	}

	protected void onRead(TcpClient tcpClient, ByteBuffer buf) {
		while (buf.remaining() > 0) {
			// Doc header ------------------------- ->
			if (buf.remaining() < 6) {
				// Neu chua du 16 byte header
				return;
			}
			buf.mark();

			byte[] bytes = new byte[2];
			buf.get(bytes);//BC

			short length = buf.getShort();
			short service = buf.getShort();
			// Doc header ------------------------- <-

			Packet packet = new Packet(service);

			// Doc body
			if (length > 0) {
				if (buf.remaining() < length) {
					buf.reset();
					return;
				}
				byte[] data = new byte[length];
				if (length > 0) {
					buf.get(data);
				}

				packet.setData(data);
			}

			onMessageReceived(packet, tcpClient);
		}
	}

	protected abstract void onMessageReceived(Packet packet, TcpClient tcpClient);

	protected abstract void onConnected(TcpClient tcpClient);

	protected abstract void onDisconnected(TcpClient tcpClient);

	protected abstract void onWriteCompleted(Packet packet, TcpClient tcpClient);
}
