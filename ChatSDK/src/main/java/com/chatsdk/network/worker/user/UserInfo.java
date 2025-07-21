package com.chatsdk.network.worker.user;

import org.json.JSONException;
import org.json.JSONObject;

import com.chatsdk.business.UserManager;
import com.chatsdk.common.Constant;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

/**
 * 
 * @author Zaider
 */
public class UserInfo extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		try {
			packet.decodeJson();
			JSONObject f = packet.getJsonData();
			int error = f.optInt("error", 0);
			int purpose = f.getInt("purpose");
			if (error == 0) {
				int userId = f.getInt("userId");
//				String aliasName = f.optString("aliasName").trim();
//				String aliasNameAscii = f.optString("aliasNameAscii").trim();
				String fullname = f.getString("fullname").trim();
//				int sex = f.getInt("sex");
//				String avatarSmall = f.getString("avatarSmall");
//				String avatar = "";
//				if (avatarSmall != null && avatarSmall.length() > 0) {
//					avatar = avatarSmall + ".150.jpg";
//				}
//				String fullnameAscii = f.getString("fullnameAscii").trim();
				int status = f.getInt("status");
//				int privacyComment = f.getInt("privacyComment");
//				int privacyReceiveMessage = f.getInt("privacyReceiveMessage");
//				int privacyPostProfile = f.getInt("privacyPostProfile");
//				int privacyViewProfile = f.getInt("privacyViewProfile");
//				int modified = f.getInt("modified");
				int lastVisitDate = f.optInt("lastVisitDate");
//				String statusMessage = f.optString("statusMessage");
//				int relType = Constant.REL_TYPE_USER;

				AzContact contact = UserManager.getInstance().getContactUserId(userId);
				if (contact != null && contact.getAzStackUserId() != null && contact.getAzStackUserId().length() > 0) {
					UserManager.getInstance().addContact(contact);
					contact.setStatus(status);
					contact.setLastVisitDate(lastVisitDate * 1000L);
				}

				if (purpose == Constant.GET_USER_INFO_TO_ADD_FRIEND) {
					NotifyService.notifySearchFriendDone(userId, fullname);
				} else if (purpose == Constant.GET_USER_INFO_HAVE_MSG) {
				} else if (purpose == Constant.GET_USER_INFO_TIMELINE || purpose == Constant.GET_USER_INFO_HAVE_MSG
						|| purpose == Constant.GET_USER_INFO_CONVERSATION || purpose == Constant.GET_USER_INFO_ACCOUNT) {
					NotifyService.notifyUserInfo(contact, purpose);
				}
			} else {
				if (purpose == Constant.GET_USER_INFO_TO_ADD_FRIEND) {
					NotifyService.notifySearchFriendFail(error);
				}
			}
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}
}
