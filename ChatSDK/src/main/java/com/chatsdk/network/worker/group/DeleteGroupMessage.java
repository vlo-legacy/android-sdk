package com.chatsdk.network.worker.group;

import com.chatsdk.R;
import com.chatsdk.business.GroupManager;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.UserInfoQueue;
import com.chatsdk.common.Utils;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

/**
 * 
 * @author Zaider
 *         DATA={"msgId":12,"from":1,"group":6}
 */
public class DeleteGroupMessage extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		packet.decodeJson();
		try {
			int id = packet.getFieldInt("msgId");
			int groupId = packet.getFieldInt("group");
			int fromUserId = packet.getFieldInt("from");

			// check group info
			if (!MakeChatGroupNotification.checkAndGetGroupInfo(groupId, packet))
				return;
			// check thang from co chua
			Group groupCheck = GroupManager.getInstance().getGroupOrMakeNewById(groupId);
			AzContact fromUser = UserManager.getInstance().getContactUserId(fromUserId);
			if (fromUser == null) {
				groupCheck.putUserId(fromUserId);
				WaitForUserInfoPacket.put(fromUserId, packet);
				return;
			} else {
				groupCheck.removeUserId(fromUserId);
			}

			// check group da san sang chua
			if (!MakeChatGroupNotification.checkGroupReady(groupId, packet))
				return;

			IMMessage message = Common.messageDb.getMessageFromByMsgId(id, groupId);
			if (message != null) {
				int type = message.getType();
				if (type == Constant.TYPE_PICTURE_INCOME || type == Constant.TYPE_AUDIO_INCOME
						|| type == Constant.TYPE_FILE_INCOME || type == Constant.TYPE_PICTURE_URL
						|| type == Constant.TYPE_AUDIO_URL) {
					Utils.deleteFile(message.getPath());
				}
				message.setType(Constant.TYPE_MESSAGE_INCOME);
				message.setText(Common.context.getString(R.string.chatsdk_msg_deleted_text));
				Common.messageDb.updateMessageCancel(message);

				Conversation conversation = Common.messageDb.getConversationByUserId(groupId, Constant.CHAT_TYPE_GROUP);
				if (conversation != null) {
					String msgTime = message.getDatetime();
					String conTime = conversation.getDatetime();
					if (msgTime.compareTo(conTime) >= 0) {
						Common.messageDb.updateConversationCancel(conversation);
						// Send Notify Broadcast to Update Conversation
						NotifyService.notifyUpdateConversation(conversation.getUserId(), conversation.getChatType());
					}
				}
			} else {
				UserInfoQueue.putMsgDeleteToQueue(groupId, id);
			}
			NotifyService.notifyCancelMessage(id, groupId);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
