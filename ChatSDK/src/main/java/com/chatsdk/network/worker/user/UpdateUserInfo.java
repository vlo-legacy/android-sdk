package com.chatsdk.network.worker.user;

import org.json.JSONException;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

public class UpdateUserInfo extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		packet.decodeJson();
		try {
			int r = packet.getFieldInt("r");
			NotifyService.notifyUpdateUser(r);
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}
}
