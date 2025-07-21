package com.chatsdk.network.worker.broadcast;

import android.util.Log;

import com.chatsdk.R;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * @author Zaider
 *         <p>
 *         //		{"broadcastList":[{"members":[1234,3345,7689],"name":"broadcast 1","id":1},
 *         // 		{"members":[36487,36488,36503],"name":"nhom goki 2","id":1002},
 *         // 		{"members":[36487,36488,36491],"name":"broadcast 10","id":1001},
 *         // 		{"members":[86770,86775,36486],"name":"nhom goki 2","id":1000}]}
 */
public class BroadcastList extends ProcessorBase {

    @SuppressWarnings("rawtypes")
    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        try {
            JSONArray jsonBroadcastList = (JSONArray) packet.getField("broadcastList");
            List<Group> Broadcasts = Common.userDb.getAllBroadcastContainMe();
            Map<Integer, Group> mapBroadcasts = new HashMap<Integer, Group>();

            for (Group group : Broadcasts) {
                mapBroadcasts.put(group.getGroupId(), group);
            }

            for (int j = 0; j < jsonBroadcastList.length(); j++) {
                JSONObject jsonBroadcast = jsonBroadcastList.getJSONObject(j);

                JSONArray jsonMember = jsonBroadcast.getJSONArray(Constant.MEMBERS);
                String broadcastName = jsonBroadcast.getString(Constant.NAME);
                int broadcastId = jsonBroadcast.getInt("id");

                int memberOfBroadcast = Group.IS_MEMBER;
                boolean isGetBroadcastInfo = false;
                for (int i = 0; i < jsonMember.length(); i++) {
                    int userId = jsonMember.getInt(i);
                    if (userId == Common.userId) {
                        memberOfBroadcast = Group.IS_MEMBER;
                        break;
                    }

                    // check xem user nay da co chua
                    // chua co thi yeu cau lay thong tin group
                    if (UserManager.getInstance().getContactUserId(userId) == null)
                        isGetBroadcastInfo = true;
                }

                Group group = new Group(broadcastId, broadcastName, null, jsonMember.toString(), memberOfBroadcast);
                mapBroadcasts.put(broadcastId, group);

                //check vao tao conversaion
                Conversation conversation = Common.messageDb.getConversationByUserId(broadcastId, Constant.CHAT_TYPE_BROADCAST);
                if (conversation == null) {
                    conversation = new Conversation();
                    conversation.setUserId(broadcastId);
                    conversation.setChatType(Constant.CHAT_TYPE_BROADCAST);
                    conversation.setName(broadcastName);
                    conversation.setAvatar(null);
                    conversation.setState(Constant.TYPE_MESSAGE_UNKNOWN);
                    conversation.setType(Constant.TYPE_NOTIFICATION);
                    conversation.setTotalUnread(0);
                    Date date = new Date();
                    conversation.setDatetime(DateTimeUtils.getStringTime(date));
                    conversation.setShortDate(Utils.getConversationTime(conversation.getDatetime(), Common.context));
                    conversation.setMsgType(1);
                    conversation.setModified(0);
                    conversation.setFavorite(0);
                    conversation.setLastMsgId(0);
                    conversation.setText(Common.context.getString(R.string.chatsdk_no_messages));
                    Common.messageDb.insertConversation(conversation);
                }
            }

            Log.e("size map", mapBroadcasts.size() + "");

            // kiem tra de update va insert broadcast
            Iterator it = mapBroadcasts.entrySet().iterator();
            while (it.hasNext()) {
                Entry entry = (Entry) it.next();
                Group group = (Group) entry.getValue();
                if (Common.userDb.getBroadcastByBroadcastId(group.getGroupId()) != null) {
                    Group groupDb = Common.userDb.getBroadcastByBroadcastId(group.getGroupId());
                    group.setIsGetGroupInfo(groupDb.getIsGetGroupInfo());
                    Common.userDb.updateBroadcast(group);
                } else {
                    Common.userDb.insertBroadcast(group);
                }
            }

            NotifyService.notifyBroadcastList();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
