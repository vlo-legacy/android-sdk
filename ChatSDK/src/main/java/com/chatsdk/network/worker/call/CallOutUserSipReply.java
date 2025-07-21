package com.chatsdk.network.worker.call;

import org.json.JSONException;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

/**
 * 
 * @author Zaider
 * CALLOUT_USER_SIP_REPLY | DATA={"code":404,"callId":40}
 * CALLOUT_USER_SIP_REPLY | DATA={"code":486,"callId":6}
 * code 486 - goi nhung user ben kia tat may
 * code 404 - ko co so nay
 * code 603 - goi nhung may kia dang ban
 * code 18x - đổ chuông
 * code 480 - không trả lời
 * 
 */
public class CallOutUserSipReply extends ProcessorBase {

	public static final Object waitingObj = new Object();

	@Override
	public void process(Packet packet) {
		packet.decodeJson();
		try {
			int code = packet.getFieldInt("code");
			int callId = packet.getFieldInt("callId");
			NotifyService.notifyCallOutUserSipReply(callId, code);
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}
}
