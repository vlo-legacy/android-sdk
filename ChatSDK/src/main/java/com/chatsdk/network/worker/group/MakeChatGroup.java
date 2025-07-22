package com.chatsdk.network.worker.group;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.business.GroupManager;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Constant;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Group;
import com.chatsdk.listener.ChatSdkGroupListener;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.GroupNotifyService;

/**
 * @author Zaider
 */
public class MakeChatGroup extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();

        try {
            int r = packet.optFieldInt(Constant.ChatGroup.Data.RESULT, 0);
            String groupName = packet.optFieldString(Constant.ChatGroup.Data.GROUP_NAME, "");
            int groupId = packet.optFieldInt(Constant.ChatGroup.Data.GROUP_ID, 0);
            int adminId = packet.optFieldInt(Constant.ChatGroup.Data.GROUP_ADMIN, 0);
            String tag = packet.optFieldString(Constant.ChatGroup.Data.GROUP_TAG, "");

            // Neu chua co group thi lay thong tin
            // Cho` cho den khi co thong tin group thi moi put tin nhan
            // dau tien check de lay groupinfo truoc da
            if (!MakeChatGroupNotification.checkAndGetGroupInfo(groupId, packet))
                return;

            // check xem thang from co khong
            Group groupCheck = GroupManager.getInstance().getGroupOrMakeNewById(groupId);
            AzContact fromUser = UserManager.getInstance().getContactUserId(adminId);
            if (fromUser == null) {
                groupCheck.putUserId(adminId);
                WaitForUserInfoPacket.put(adminId, packet);
                return;
            } else {
                groupCheck.removeUserId(adminId);
            }

            if (r == 2) {
                GroupNotifyService.notifyCreateGroupSuccesfully(groupId, 2);
                ChatSdkGroupListener groupListener = ChatSdkClient.getInstance().getGroupListener();
                if (groupListener != null) {
                    groupListener.onDoneCreateGroup(groupId, r, tag);
                }
            }
            if (ChatSdkClient.getInstance().getChatSdkMakeChatGroupListener() != null)
                ChatSdkClient.getInstance().getChatSdkMakeChatGroupListener().onMakeChatGroupComplete(r, groupId, groupName, null, tag);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
