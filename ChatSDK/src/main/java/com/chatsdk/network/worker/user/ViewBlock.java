package com.chatsdk.network.worker.user;

import org.json.JSONException;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;

public class ViewBlock extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		packet.decodeJson();

		try {
			// int r = packet.getFieldInt("r");
			int userId = packet.getFieldInt("targetUser");
			int blockType = packet.getFieldInt("blockType");

			// NotifyService.viewBlockUser(r, userId, blockType);
			AzContact contact = UserManager.getInstance().getContactUserId(userId);
			if (Common.userDb.getBlockType(userId) != blockType) {
				if (contact == null) {
					contact = new AzContact();
					contact.setUserId(userId);
				}
				if (contact != null)
					contact.setBlockType(blockType);
				Common.userDb.insertOrUpdateBlock(contact);
			}
			if (contact != null && contact.getChatSdkUserId() != null && contact.getChatSdkUserId().length() > 0) {
				if (ChatSdkClient.getInstance().chatSdkBlockTypeListener != null)
					ChatSdkClient.getInstance().chatSdkBlockTypeListener.onBlockTypeReceiver(
							contact.getChatSdkUserId(), blockType);
			}
		} catch (JSONException e) {
			e.printStackTrace();
		}

	}
}
