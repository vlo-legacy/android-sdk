package com.chatsdk.network.worker.message;

import org.json.JSONException;

import com.chatsdk.common.Constant;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

/**
 * 
 * @author Zaider
 * 
 * @version 1.0
 */
public class ReceiverTyping extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		packet.decodeJson();
		try {
			int userId = packet.getFieldInt("from");
			NotifyService.notifyPresence(userId, Constant.STATUS_ONLINE, 0);
			NotifyService.notifyReceiverTyping(userId);
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}
}
