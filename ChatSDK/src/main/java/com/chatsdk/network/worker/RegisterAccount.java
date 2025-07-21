package com.chatsdk.network.worker;


import org.json.JSONException;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.service.NotifyService;


public class RegisterAccount extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		packet.decodeJson();

		try {
			int r = packet.getFieldInt("r");
			NotifyService.notifyRegister(r);

		} catch (JSONException e) {
			e.printStackTrace();
		}
	}

}
