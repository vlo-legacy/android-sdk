package com.chatsdk.common;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;

/**
 *
 * @author Zaider
 */
public class UserInfoQueue {

	/**
	 * Hang doi cac goi tin chua xu ly, luc nhan dc UserInfo se xu ly
	 */
	public final static Map<String, Object> queue = new HashMap<String, Object>();
	public final static Map<String, List<Integer>> deleteQueue = new HashMap<String, List<Integer>>();

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static void putMessageToQueue(String message, int msgId, int fromUserId, Date time, int cateId,
			String stickerName) {
		if (time == null) {
			time = new Date();
		}

		ArrayList<HaveMessageInQueue> waitingMessages = (ArrayList<HaveMessageInQueue>) queue.get("have_msg_"
				+ fromUserId);
		if (waitingMessages == null) {
			waitingMessages = new ArrayList();
			queue.put("have_msg_" + fromUserId, waitingMessages);

			// gui yeu cau lay userInfo
			Packet userInfoPacket = new Packet(ServiceType.USER_INFO);
			userInfoPacket.setField("purpose", Constant.GET_USER_INFO_HAVE_MSG);
			userInfoPacket.setField("userId", fromUserId);
			PacketSenderThread.getInstance().send(userInfoPacket);
		}

		HaveMessageInQueue messageInQueue = new HaveMessageInQueue(message, fromUserId, msgId, time, cateId,
				stickerName);
		waitingMessages.add(messageInQueue);
	}

	@SuppressWarnings("unchecked")
	public static ArrayList<HaveMessageInQueue> getAndRemoveMessageFromQueue(int fromUserId) {
		ArrayList<HaveMessageInQueue> waitingMessages = (ArrayList<HaveMessageInQueue>) queue.get("have_msg_"
				+ fromUserId);
		if (waitingMessages != null) {
			queue.remove("have_msg_" + fromUserId);
		}
		return waitingMessages;
	}

	public static void putMsgDeleteToQueue(int fromUserId, int msgId) {
		List<Integer> deleteMessages = deleteQueue.get("del_msg_" + fromUserId);
		if (deleteMessages == null) {
			deleteMessages = new ArrayList<Integer>();
			deleteQueue.put("del_msg_" + fromUserId, deleteMessages);
		}
		deleteMessages.add(msgId);
	}

	public static List<Integer> getAndRemoveDeleteMessageFromQueue(int fromUserId) {
		List<Integer> delMessages = deleteQueue.get("del_msg_" + fromUserId);
		if (delMessages != null) {
			deleteQueue.remove("del_msg_" + fromUserId);
		}
		return delMessages;
	}
}
