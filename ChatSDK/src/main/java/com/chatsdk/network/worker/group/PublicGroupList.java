package com.chatsdk.network.worker.group;

import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.database.model.Group;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.GroupNotifyService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

/**
 * @author Zaider
 *         Response: CHAT_GROUP_GET_LIST_PUBLIC | {"type":1, "done":0, "list":[{"getGroupIdOfSupport":123, "groupAvatar":”...”, "admin":5456, "count":10, }]}
 *         Note:
 *         Type: 0: private, 1: public.
 *         done: 1: hết list
 */
public class PublicGroupList extends ProcessorBase {

    @SuppressWarnings("rawtypes")
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            JSONArray jsonGroups = (JSONArray) packet.getField("list");

            Map<Integer, Group> mapGroups = new HashMap<>();

            for (int j = 0; j < jsonGroups.length(); j++) {
                JSONObject jsonGroup = jsonGroups.getJSONObject(j);

                JSONArray jsonMember = jsonGroup.optJSONArray(Constant.ChatGroup.Data.GROUP_MEMBER);
                if (jsonMember == null) {
                    jsonMember = new JSONArray();
                }
                String groupName = jsonGroup.getString(Constant.ChatGroup.Data.GROUP_NAME);
                int adminId = jsonGroup.getInt(Constant.ChatGroup.Data.GROUP_ADMIN);
                int groupId = jsonGroup.getInt("groupId");
                int inGroup = jsonGroup.getInt("inGroup");
                int count = jsonGroup.getInt("count");

                int memberOfGroup = Group.IS_LEAVE;

                Group group = new Group(groupId, groupName, adminId, null, jsonMember.toString(), memberOfGroup);
                group.setCount(count);
                group.setPublicChat(1);
                if (inGroup == 1) {
                    group.setMemberOfGroup(Group.IS_MEMBER);
                } else {
                    group.setMemberOfGroup(Group.IS_LEAVE);
                }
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
