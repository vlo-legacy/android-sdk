package com.chatsdk.business;

import java.text.SimpleDateFormat;
import java.util.Date;

import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMMessage;

public class SendPacketUtils {
	public static IMMessage createMessageLocation(int userId, double latitude, double longitude, String mAddress,
			int chatType) {
		// Save message
		Date date = new Date();
		SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
		String strTime = format.format(date);

		IMMessage imMessage = new IMMessage(Common.userId, userId, mAddress, strTime, Constant.TYPE_LOCATION_SENT,
				chatType);
		imMessage.setMsgId(++Common.messageId);
		imMessage.setState(Constant.MESSAGE_SENDING);
		imMessage.setIsRead(Constant.MESSAGE_READ);
		// imMessage.setPath(filePath);
		imMessage.setShortDate(DateTimeUtils.getTime(date));
		imMessage.setLatitude(String.valueOf(latitude));
		imMessage.setLongitude(String.valueOf(longitude));
		imMessage.setSenderId(Common.userId);
		mAddress.trim();
		if (mAddress == null || mAddress.equals("")) {
			mAddress = "Lat: " + String.format("%.2f", Double.parseDouble(String.valueOf(latitude))) + "-" + "Long: "
					+ String.format("%.2f", Double.parseDouble(String.valueOf(longitude)));
		} else {
		}
		imMessage.setAddress(mAddress);
		imMessage.setText(mAddress);

		int conId = 0;
		Conversation conversation = Common.messageDb.getConversationByUserId(userId, chatType);
		boolean isExist = false;
		if (conversation != null) {
			isExist = true;
			conId = conversation.getId();
		} else {
			isExist = false;
			conversation = new Conversation();
		}
		conversation.setUserId(userId);
		if (chatType == Constant.CHAT_TYPE_PRIVATE)
			conversation.setText(imMessage.getText());
		else
			conversation.setText(UserManager.getInstance().getContactUserId(Common.userId) + ": " + imMessage.getText());
		conversation.setDatetime(imMessage.getDatetime());
		conversation.setType(Constant.TYPE_LOCATION_SENT);
		conversation.setChatType(chatType);
		conversation.setLastMsgId(imMessage.getMsgId());
		conversation.setMsgType(Constant.CON_MSG_SEND);
		conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), Common.context));
		conversation.setState(Constant.MESSAGE_SENDING);
		AzContact contact = UserManager.getInstance().getContactUserId(userId);
		if (contact != null) {
			String name = contact.getName();

			conversation.setName(name);
			conversation.setAvatar(contact.getAvatar());
		}
		if (isExist) {
			Common.messageDb.updateConversation(conversation);
		} else {
			conId = Common.messageDb.insertConversation(conversation);
		}

		imMessage.setConversationId(conId);
		int id = Common.messageDb.insertMessage(imMessage);
		imMessage.setId(id);

		return imMessage;
	}
}
