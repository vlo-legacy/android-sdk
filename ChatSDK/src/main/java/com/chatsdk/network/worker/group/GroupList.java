package com.chatsdk.network.worker.group;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.chatsdk.business.UserManager;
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
public class GroupList extends ProcessorBase {

	@SuppressWarnings("rawtypes")
	@Override
	public void process(Packet packet) {
		// GET_LIST_CHAT_GROUP | DATA=[{"getGroupIdOfSupport":3,
		// "members":[{"fullnameAscii":"BomChat","avatar90":"http://s0.bomchat.com/avatar/2014/07/16/1405491166321_ios_file0.jpg","sex":2,"online":0,"fullname":"BomChat","lastVisitDate":1422007687,"userId":1},{"fullnameAscii":"Dau Ngoc Huy","avatar90":"http://s0.bomchat.com/avatar/2014/12/16/1418749096370_ios_file0.jpg","sex":2,"online":1,"fullname":"Đậu Ngọc Huy","lastVisitDate":1422091177,"userId":3},{"fullnameAscii":"Viet Ha","avatar90":"","sex":1,"online":0,"fullname":"Việt Hà","lastVisitDate":1422007626,"userId":1020}],"name":"nhom chat 1","admin":1020},
		// {"getGroupIdOfSupport":4,"members":[{"fullnameAscii":"Dau Ngoc Huy","avatar90":"http://s0.bomchat.com/avatar/2014/12/16/1418749096370_ios_file0.jpg","sex":2,"online":1,"fullname":"Đậu Ngọc Huy","lastVisitDate":1422091177,"userId":3},{"fullnameAscii":"Phuong Le","avatar90":"http://s0.bomchat.com/avatar/2014/06/23/1403514196332.jpg","sex":1,"online":0,"fullname":"Phương Lê","lastVisitDate":1408299062,"userId":10},{"fullnameAscii":"Hai Linh","avatar90":"http://s0.bomchat.com/avatar/2014/06/23/1403517523838.jpg","sex":1,"online":0,"fullname":"Hải Linh","lastVisitDate":1413163913,"userId":30}],"name":"nhom chat 2","admin":3}]
		try {
			JSONArray jsonGroups = new JSONArray(new String(packet.getData()));

			List<Group> groups = Common.userDb.getAllGroupPrivateContainMe();
			Map<Integer, Group> mapGroups = new HashMap<Integer, Group>();
			for (Group group : groups) {
				group.setMemberOfGroup(Group.IS_LEAVE);// tam thoi set leave tat
														// ca group
				mapGroups.put(group.getGroupId(), group);
			}

			for (int j = 0; j < jsonGroups.length(); j++) {
				JSONObject jsonGroup = jsonGroups.getJSONObject(j);

				JSONArray jsonMember = jsonGroup.getJSONArray(Constant.ChatGroup.Data.GROUP_MEMBER);
				String groupName = jsonGroup.getString(Constant.ChatGroup.Data.GROUP_NAME);
				int adminId = jsonGroup.getInt(Constant.ChatGroup.Data.GROUP_ADMIN);
				int groupId = jsonGroup.getInt("groupId");

				int memberOfGroup = Group.IS_LEAVE;
				boolean isGetGroupInfo = false;
				for (int i = 0; i < jsonMember.length(); i++) {
					int userId = jsonMember.getInt(i);
					if (userId == Common.userId) {
						memberOfGroup = Group.IS_MEMBER;
						break;
					}

					// check xem user nay da co chua
					// chua co thi yeu cau lay thong tin group
					if (UserManager.getInstance().getContactUserId(userId) == null)
						isGetGroupInfo = true;
				}

				if (isGetGroupInfo) {
					Common.mSendPacketBusiness.getGroupInfoFromServer(groupId);
				}

				Group group = new Group(groupId, groupName, adminId, null, jsonMember.toString(), memberOfGroup);
				group.setCount(jsonMember.length());
				mapGroups.put(groupId, group);
			}

			// kiem tra de update va insert group
			Iterator it = mapGroups.entrySet().iterator();
			while (it.hasNext()) {
				Entry entry = (Entry) it.next();
				Group group = (Group) entry.getValue();
				if (Common.userDb.getGroupByGroupId(group.getGroupId()) != null) {
					Group groupDb = Common.userDb.getGroupByGroupId(group.getGroupId());
					group.setIsGetGroupInfo(groupDb.getIsGetGroupInfo());
					Common.userDb.updateGroup(group);
				} else {
					Common.userDb.insertGroup(group);
				}
			}

			GroupNotifyService.notifyGroupList();
		} catch (JSONException e) {
			e.printStackTrace();
		}
	}
}
