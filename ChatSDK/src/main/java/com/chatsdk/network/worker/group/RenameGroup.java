package com.chatsdk.network.worker.group;

import org.json.JSONException;

import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.database.model.Group;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.GroupNotifyService;

/**
 * 
 * @author Zaider
 * 
 */
public class RenameGroup extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		// CHAT_GROUP_RENAME | DATA={"r":0,"name":"thu ten moi","group":6}

		packet.decodeJson();

		try {
			int r = packet.getFieldInt("r");
			String newGroupName = packet.getFieldString(Constant.ChatGroup.Data.GROUP_NAME);
			int groupId = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_ID);

			if (r == 0) {
				// dau tien check de lay groupinfo truoc da
				if (!MakeChatGroupNotification.checkAndGetGroupInfo(groupId, packet))
					return;
				Group groupDb = Common.userDb.getGroupByGroupId(groupId);
				groupDb.setGroupName(newGroupName);
				Common.userDb.updateGroup(groupDb);
			} else {
				// khong thanh cong
			}

			GroupNotifyService.notifyRenameGroup(r, groupId, newGroupName);
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}
}