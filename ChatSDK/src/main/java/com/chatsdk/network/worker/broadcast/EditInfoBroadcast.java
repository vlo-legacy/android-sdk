package com.chatsdk.network.worker.broadcast;

import com.chatsdk.R;
import com.chatsdk.business.BroadcastManager;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

import org.json.JSONArray;
import org.json.JSONException;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 
 * @author Zaider
 * 
 */
public class EditInfoBroadcast extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		// CHAT_BROADCAST_EDIT_LIST | DATA={"r":0,"removeUsers":[],"name":"Abcd","id":1001,"addUsers":[]}

		packet.decodeJson();

		try {
			String newBroadcastName = "";
			int r = packet.optFieldInt("r", 1);
			int broadcastId = packet.getFieldInt("id");
			JSONArray removeMembers = (JSONArray) packet.getField("removeUsers");
			JSONArray addUsers = (JSONArray) packet.getField("addUsers");
			Group BroadcastDb = Common.userDb.getBroadcastByBroadcastId(broadcastId);

			if (r == 0 || r == 1) {
				// dau tien check de lay groupinfo truoc da
//				if (!MakeChatGroupNotification.checkAndGetGroupInfo(broadcastId, packet))
//					return;

				if(removeMembers.length() > 0 && removeMembers != null) {
					int leaveUserId = 0;
					Group groupCheck = BroadcastManager.getInstance().getGroupOrMakeNewById(broadcastId);
					for (int i = 0; i < removeMembers.length(); i++) {
						leaveUserId = removeMembers.getInt(i);
					}
					AzContact leaveUser = UserManager.getInstance().getContactUserId(leaveUserId);
					if (leaveUser == null) {
						groupCheck.putUserId(leaveUserId);
						WaitForUserInfoPacket.put(leaveUserId, packet);
						return;
					} else {
						groupCheck.removeUserId(leaveUserId);
					}
					List<AzContact> users = BroadcastDb.getUsers();
					for (AzContact user : users) {
						if (leaveUserId == user.getUserId()) {
							users.remove(user);
							BroadcastDb.generationStringUser(users);
							break;
						}
					}
					if (leaveUserId == Common.userId) {
						BroadcastDb.setMemberOfGroup(Group.IS_LEAVE);
					}
				}else if(addUsers != null && addUsers.length() > 0){
					if (BroadcastDb != null) {
						String strUser = BroadcastDb.getStringUsers();
						JSONArray jsonUser = new JSONArray(strUser);
						int userId;
						for (int i = 0; i < addUsers.length(); i++) {
							userId = addUsers.getInt(i);
							// them thanh cong
							jsonUser.put(userId);
						}
						// update to db
						BroadcastDb.setStringUsers(jsonUser.toString());
						BroadcastDb.setMemberOfGroup(Group.IS_MEMBER);
					}
				}else{
					newBroadcastName= packet.getFieldString(Constant.NAME);
					BroadcastDb.setGroupName(newBroadcastName);
				}
				Common.userDb.updateBroadcast(BroadcastDb);
			} else {
				// khong thanh cong
			}

			if(removeMembers.length() > 0 && removeMembers != null) {
				NotifyService.notifyRemoveMemberBroadcast(broadcastId);
//				makeMsgRemoveMemberSuccessfully(BroadcastDb, removeMembers);
			}else if(addUsers != null && addUsers.length() > 0){
				NotifyService.notifyAddChatBroadcast(r, broadcastId);
//				notifyMessageAddMemeber(BroadcastDb, addUsers);
			}else{
				NotifyService.notifyRenameBroadcast(r, broadcastId, newBroadcastName);
//				makeMsgRenameSuccessfully(BroadcastDb);
			}
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}
	private void notifyMessageAddMemeber(Group group, JSONArray jsonInvited) {
		// tao msg
		AzContact fromUser = UserManager.getInstance().getContactUserId(Common.userId);
		String text = fromUser.getName() + " " + Common.context.getString(R.string.chatsdk_invited_the_group);

		for (int i = 0; i < jsonInvited.length(); i++) {
			int userId;
			try {
				userId = jsonInvited.getInt(i);
				// new khong co check trong database user
				AzContact userDb = UserManager.getInstance().getContactUserId(userId);
				if (userDb != null) {
					String name = userDb.getName();
					text = text + " " + name;
				}
				if (i < jsonInvited.length() - 1) {
					text = text + ",";
				}
			} catch (JSONException e) {
				e.printStackTrace();
			}
		}

		if (text.charAt(text.length() - 1) == ',') {
			text = text.substring(0, text.length() - 1);
		}

		text = text + " " + Common.context.getString(R.string.chatsdk_to_broadcast);

		// tao tin nhan notify va insert vao database
		int fromId = group.getGroupId();
		Date date = new Date();
		SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
		String strTime = format.format(date);

		IMMessage imMessage = new IMMessage(fromId, Common.userId, text, strTime, Constant.TYPE_NOTIFICATION,
				Constant.CHAT_TYPE_BROADCAST);
//		imMessage.setIsRead(Constant.MESSAGE_UNREAD);
//		if (fromUser.getUserId() == Common.userId)
//		imMessage.setIsRead(Constant.MESSAGE_READ);
//		imMessage.setShortDate(DateTimeUtils.getTime(date));
//		imMessage.setMsgId(Common.messageId);
//		imMessage.setId(Common.messageId);
		Common.messageDb.insertMessage(imMessage);

		// tao va update conversation moi
		Conversation conversation = Common.messageDb.getConversationByUserId(fromId, Constant.CHAT_TYPE_BROADCAST);
		boolean isExist;
		boolean isUpdate = true;
		int conId = 0;
//		int totalUnread = imMessage.getIsRead() == Constant.MESSAGE_READ ? 0 : 1;
		if (conversation != null) {
			conId = conversation.getId();
			String conTime = conversation.getDatetime();
			if (strTime.compareTo(conTime) < 0) {
				isUpdate = false;
			}
			isExist = true;
//			totalUnread = totalUnread + conversation.getTotalUnread();
		} else {
			isExist = false;
			conversation = new Conversation();
		}
		if (isUpdate) {
			conversation.setUserId(fromId);
			conversation.setText(text);
			conversation.setDatetime(strTime);
			conversation.setMsgType(Constant.CON_MSG_NOTIFICATION);
			conversation.setType(Constant.TYPE_NOTIFICATION);
			conversation.setChatType(Constant.CHAT_TYPE_BROADCAST);
			conversation.setTotalUnread(0);
			conversation.setName(group.getGroupName());
			conversation.setAvatar(group.getAvatarSmall());
			conversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
			if (isExist) {
				Common.messageDb.updateConversation(conversation);
			} else {
				conId = Common.messageDb.insertConversation(conversation);
			}
		}

		imMessage.setConversationId(conId);
		Common.messageDb.updateConversationId(imMessage);
//		NotifyService.notifyHaveMessage(imMessage, fromUser.getUserId() != Common.userId);
	}

	private void makeMsgRenameSuccessfully(Group group) {
		// tao msg
		AzContact fromUser = UserManager.getInstance().getContactUserId(Common.userId);
		String text = fromUser.getName() + " " + Common.context.getString(R.string.chatsdk_rename_broadcast_to) + " "
				+ group.getGroupName();

		// tao tin nhan notify va insert vao database
		int fromId = group.getGroupId();
		Date date = new Date();
		SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
		String strTime = format.format(date);

		IMMessage imMessage = new IMMessage(fromId, Common.userId, text, strTime, Constant.TYPE_NOTIFICATION,
				Constant.CHAT_TYPE_BROADCAST);
//		imMessage.setIsRead(Constant.MESSAGE_UNREAD);
//		if (contact.getUserId() == Common.userId)
//		imMessage.setIsRead(Constant.MESSAGE_READ);
//		imMessage.setShortDate(DateTimeUtils.getTime(date));
//		imMessage.setId(Common.messageId);
		Common.messageDb.insertMessage(imMessage);

		// tao va update conversation moi
		Conversation conversation = Common.messageDb.getConversationByUserId(fromId, Constant.CHAT_TYPE_BROADCAST);
		boolean isExist;
		boolean isUpdate = true;
		int conId = 0;
//		int totalUnread = imMessage.getIsRead() == Constant.MESSAGE_READ ? 0 : 1;
		if (conversation != null) {
			conId = conversation.getId();
			String conTime = conversation.getDatetime();
			if (strTime.compareTo(conTime) < 0) {
				isUpdate = false;
			}
			isExist = true;
//			totalUnread = totalUnread + conversation.getTotalUnread();
		} else {
			isExist = false;
			conversation = new Conversation();
		}
		if (isUpdate) {
			conversation.setUserId(fromId);
			conversation.setText(text);
			conversation.setDatetime(strTime);
			conversation.setMsgType(Constant.CON_MSG_NOTIFICATION);
			conversation.setType(Constant.TYPE_NOTIFICATION);
			conversation.setChatType(Constant.CHAT_TYPE_BROADCAST);
			conversation.setTotalUnread(0);
			conversation.setName(group.getGroupName());
			conversation.setAvatar(group.getAvatarSmall());
			conversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
			if (isExist) {
				Common.messageDb.updateConversation(conversation);
			} else {
				conId = Common.messageDb.insertConversation(conversation);
			}
		}

		imMessage.setConversationId(conId);
		Common.messageDb.updateConversationId(imMessage);
//		NotifyService.notifyHaveMessage(imMessage, fromUser.getId() != Common.userId);
	}

	private void makeMsgRemoveMemberSuccessfully(Group group, JSONArray jsonRemove) {

		AzContact fromUser = UserManager.getInstance().getContactUserId(Common.userId);
		String text = fromUser.getName() + " " + Common.context.getString(R.string.chatsdk_kick_member);

		for (int i = 0; i < jsonRemove.length(); i++) {
			int userId;
			try {
				userId = jsonRemove.getInt(i);
				// new khong co check trong database user
				AzContact userDb = UserManager.getInstance().getContactUserId(userId);
				if (userDb != null) {
					String name = userDb.getName();
					text = text + " " + name;
				}
				if (i < jsonRemove.length() - 1) {
					text = text + ",";
				}
			} catch (JSONException e) {
				e.printStackTrace();
			}
		}

		if (text.charAt(text.length() - 1) == ',') {
			text = text.substring(0, text.length() - 1);
		}

		text = text + " " + Common.context.getString(R.string.chatsdk_to_broadcast);
		// tao tin nhan notify va insert vao database
		int fromId = group.getGroupId();
		Date date = new Date();
		SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
		String strTime = format.format(date);

		IMMessage imMessage = new IMMessage(fromId, Common.userId, text, strTime, Constant.TYPE_NOTIFICATION,
				Constant.CHAT_TYPE_BROADCAST);
//		imMessage.setIsRead(Constant.MESSAGE_UNREAD);
//		if (requestUserId == Common.userId)
		imMessage.setIsRead(Constant.MESSAGE_READ);
		imMessage.setShortDate(DateTimeUtils.getTime(date));
		imMessage.setMsgId(Common.messageId);
		Common.messageDb.insertMessage(imMessage);

		// tao va update conversation moi
		Conversation conversation = Common.messageDb.getConversationByUserId(fromId, Constant.CHAT_TYPE_GROUP);
		boolean isExist;
		boolean isUpdate = true;
		int conId = 0;
//		int totalUnread = imMessage.getIsRead() == Constant.MESSAGE_READ ? 0 : 1;
		if (conversation != null) {
			conId = conversation.getId();
			String conTime = conversation.getDatetime();
			if (strTime.compareTo(conTime) < 0) {
				isUpdate = false;
			}
			isExist = true;
//			totalUnread = totalUnread + conversation.getTotalUnread();
		} else {
			isExist = false;
			conversation = new Conversation();
		}
		if (isUpdate) {
			conversation.setUserId(fromId);
			conversation.setText(text);
			conversation.setDatetime(strTime);
			conversation.setMsgType(Constant.CON_MSG_NOTIFICATION);
			conversation.setType(Constant.TYPE_NOTIFICATION);
			conversation.setChatType(Constant.CHAT_TYPE_BROADCAST);
			conversation.setTotalUnread(0);
			conversation.setName(group.getGroupName());
			conversation.setAvatar(group.getAvatarSmall());
			conversation.setShortDate(Utils.getConversationTime(strTime, Common.context));
			if (isExist) {
				Common.messageDb.updateConversation(conversation);
			} else {
				conId = Common.messageDb.insertConversation(conversation);
			}
		}

		imMessage.setConversationId(conId);
		Common.messageDb.updateConversationId(imMessage);
//		NotifyService.notifyHaveMessage(imMessage, fromUser.getId() != Common.userId);
	}
}