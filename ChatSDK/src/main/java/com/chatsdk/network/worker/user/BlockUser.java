package com.chatsdk.network.worker.user;

import org.json.JSONException;

import com.chatsdk.AzStackClient;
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
			if (contact != null && contact.getAzStackUserId() != null && contact.getAzStackUserId().length() > 0) {
				if (AzStackClient.getInstance().azStackBlockUserListener != null)
					AzStackClient.getInstance().azStackBlockUserListener.onBlockReceiver(contact.getAzStackUserId(),
							true, r);
			}
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}

}
