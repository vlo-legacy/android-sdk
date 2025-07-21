package com.chatsdk.network.worker.user;

import org.json.JSONException;

import com.chatsdk.AzStackClient;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;

public class UnlockUser extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		packet.decodeJson();
		try {
			int r = packet.optFieldInt("r", 0);
			int userId = packet.getFieldInt("targetUser");
			if (userId > 0) {
				// NotifyService.notifyBlockUser(r, userId, type);
				AzContact contact = UserManager.getInstance().getContactUserId(userId);
				if (Common.userDb.getBlockType(userId) != AzContact.TYPE_UNBLOCK) {
					if (contact != null) {
						Common.userDb.removeBlock(contact);
					}
				}
				if (contact != null && contact.getAzStackUserId() != null && contact.getAzStackUserId().length() > 0) {
					if (AzStackClient.getInstance().azStackBlockUserListener != null)
						AzStackClient.getInstance().azStackBlockUserListener.onBlockReceiver(
								contact.getAzStackUserId(), false, r);
				}
			}
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}

}
