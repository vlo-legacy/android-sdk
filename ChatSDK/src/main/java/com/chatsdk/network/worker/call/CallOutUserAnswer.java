package com.chatsdk.network.worker.call;

import org.json.JSONException;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

/**
 * 
 * @author Zaider
 */
public class CallOutUserAnswer extends ProcessorBase {

	public static final Object waitingObj = new Object();

	@Override
	public void process(Packet packet) {
		packet.decodeJson();
		try {
			int callId = packet.getFieldInt("callId");
			NotifyService.notifyCallOutUserAnswer(callId);
		} catch (JSONException e) {
			e.printStackTrace();
		}

	}

}
