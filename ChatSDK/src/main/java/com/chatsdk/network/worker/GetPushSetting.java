package com.chatsdk.network.worker;

import org.json.JSONException;

import com.chatsdk.common.Constant;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.service.NotifyService;


public class GetPushSetting extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		packet.decodeJson();

		try {
			NotifyService.notifyPushSetting(
					packet.getBoolean(Constant.PUSH_NOTI_POST),
					packet.getBoolean(Constant.PUSH_NOTI_COMMENT),
					packet.getBoolean(Constant.PUSH_NOTI_LIKE),
					packet.getBoolean(Constant.PUSH_NOTI_COMMENT_WALL),
					packet.getBoolean(Constant.PUSH_NOTI_ADD_FRIEND),
					packet.getBoolean(Constant.PUSH_NOTI_ACCEPT_FRIEND),
					packet.getBoolean(Constant.PUSH_NOTI_REJECT_FRIEND),
					packet.getBoolean(Constant.PUSH_NOTI_COMMENT_AFTER_ME));
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}
}
