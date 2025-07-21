package com.chatsdk.network.worker.group;

import com.chatsdk.business.UserManager;
import com.chatsdk.common.Constant;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

import org.json.JSONException;

/**
 * 
 * @author Zaider
 * 
 * @version 1.0
 * mota CHAT_GROUP_TYPING | DATA={"from":1,"group":6}
 */
public class ReceiverGroupTyping extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		packet.decodeJson();
		try {
			int groupId = packet.getFieldInt("group");
			int userId = packet.getFieldInt("from");
			NotifyService.notifyPresence(userId, Constant.STATUS_ONLINE, 0);

			AzContact user = UserManager.getInstance().getContactUserId(userId);
			if(user == null) {
				WaitForUserInfoPacket.put(userId, packet);
			}
			NotifyService.notifyReceiverGroupTyping(groupId, userId);
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}
}
