package com.chatsdk.network.worker;


import org.json.JSONException;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.service.NotifyService;


public class ChangePrivacy extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		packet.decodeJson();
		try {
			int r = packet.getFieldInt("r");

			NotifyService.notifyChangePrivacy(r);
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}

}
