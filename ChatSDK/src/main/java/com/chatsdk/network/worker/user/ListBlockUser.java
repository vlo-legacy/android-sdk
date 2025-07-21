package com.chatsdk.network.worker.user;

import org.json.JSONArray;
import org.json.JSONObject;

import com.chatsdk.business.BlockListManager;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;

public class ListBlockUser extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		packet.decodeJson();
		boolean isNoMore = false;
		try {
			JSONArray jsonFriends = (JSONArray) packet.getField("friends");
			isNoMore = packet.getBoolean("noMore");
			if (jsonFriends != null && jsonFriends.length() > 0) {
				int length = jsonFriends.length();
				for (int i = 0; i < length; i++) {
					JSONObject jsonObject = jsonFriends.getJSONObject(i);
					int userId = jsonObject.getInt("userId");
					BlockListManager.getInstance().addBlock(userId, null);
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		if (isNoMore) {
			BlockListManager.getInstance().checkGetListBlockComplete();
		}
	}

}
