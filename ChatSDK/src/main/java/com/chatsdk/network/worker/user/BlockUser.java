package com.chatsdk.network.worker.user;

import org.json.JSONException;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;

public class BlockUser extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		packet.decodeJson();

		try {
			int r = packet.getFieldInt("r");
			// int type = packet.getFieldInt("type");
			int userId = packet.getFieldInt("targetUser");

			// NotifyService.notifyBlockUser(r, userId, type);
			AzContact contact = UserManager.getInstance().getContactUserId(userId);
			if (Common.userDb.getBlockType(userId) != AzContact.TYPE_BLOCK_MESSAGE) {
				if (contact != null) {
					contact.setBlockType(AzContact.TYPE_BLOCK_MESSAGE);
					Common.userDb.insertOrUpdateBlock(contact);
				}
			}
			if (contact != null && contact.getChatSdkUserId() != null && contact.getChatSdkUserId().length() > 0) {
				if (ChatSdkClient.getInstance().chatSdkBlockUserListener != null)
					ChatSdkClient.getInstance().chatSdkBlockUserListener.onBlockReceiver(contact.getChatSdkUserId(),
							true, r);
			}
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}

}
