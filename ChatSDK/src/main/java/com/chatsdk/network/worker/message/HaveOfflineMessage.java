package com.chatsdk.network.worker.message;

import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.util.Date;
import java.util.List;

import com.chatsdk.R;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.UserInfoQueue;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;

/**
 * @author Zaider
 */
public class HaveOfflineMessage extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		// HAVE_MESSAGE BODY = 4byte timestamp (int); 4byte msgId (int); 4byte
		// fromUserId (int); message (string)
		if (packet.getLength() <= 12) {
			return;
		}

		ByteBuffer buffer = ByteBuffer.allocate(packet.getLength());
		buffer.put(packet.getData());
		buffer.flip();

		int timestamp = buffer.getInt();
		int msgId = buffer.getInt();
		int fromUserId = buffer.getInt();
		if (Common.messageDb.isMessageExist(String.valueOf(msgId), String.valueOf(fromUserId))) {
			return;
		}
		byte[] messageBytes = new byte[packet.getLength() - 12];
		buffer.get(messageBytes);
		String msg;
		try {
			msg = new String(messageBytes, "UTF-8");
		} catch (UnsupportedEncodingException ex) {
			msg = new String(messageBytes);
		}

		// gui bao cao nhan dc
		HaveMessage.sendReport(msgId, fromUserId);

		// Neu user chua co trong map thi lay thong tin
		AzContact fromUser = UserManager.getInstance().getContactUserId(fromUserId);
		if (fromUser != null) {
			List<Integer> delMessages = UserInfoQueue.getAndRemoveDeleteMessageFromQueue(fromUserId);
			if (delMessages != null) {
				for (int i = 0; i < delMessages.size(); i++) {
					if (msgId == delMessages.get(i)) {
						msg = (Common.context.getString(R.string.chatsdk_msg_deleted_text));
						break;
					}
				}
			}
			// Hien thi tin nhan len giao dien
			HaveMessage.haveMsg(msg, msgId, fromUserId, new Date(timestamp * 1000L), Constant.TYPE_MESSAGE_INCOME);
		} else {
			// // luu tin nhan vao mang cac tin nhan dang cho` xu ly voi
			// fromUserId
			// UserInfoQueue.putMessageToQueue(msg, msgId, fromUserId, new Date(
			// timestamp * 1000L), -1, null);
			WaitForUserInfoPacket.put(fromUserId, packet);
		}
	}
}
