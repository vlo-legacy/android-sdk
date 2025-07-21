package com.chatsdk.service;

import android.content.Intent;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Notify;
import com.chatsdk.database.model.IMMessage;

public class GroupNotifyService {
    public static void notifyCreateGroupSuccesfully(int groupId, int r) {
        Intent intent = new Intent(Notify.MAKE_NEW_GROUP.getValue());
        intent.putExtra(Constant.GROUP_ID, groupId);
        intent.putExtra(Constant.RESULT, r);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyMakeChatGroup(int groupId) {
        Intent intent = new Intent(Notify.MAKE_CHAT_GROUP_NOTIFICATION.getValue());
        intent.putExtra(Constant.GROUP_ID, groupId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyHaveMessageChatGroup(IMMessage imMessage) {
        Intent intent = new Intent(Notify.HAVE_MESSAGE_CHAT_GROUP.getValue());
        intent.putExtra(Constant.IM_MESSAGE, imMessage);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);

        Intent intent1 = new Intent(Notify.UPDATE_NOTIFY.getValue());
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent1);

        if (!Common.isChatting) {
            Notification.showNotification(Common.context, imMessage);
        }
    }

    public static void notifyMessageGroupDelivered(int messageId, int fromUserId, int numDilivery) {
        Intent intent = new Intent(Notify.MESSAGE_GROUP_DELIVER.getValue());
        intent.putExtra(Constant.MESSAGE_ID, messageId);
        intent.putExtra(Constant.USER_ID, fromUserId);
        intent.putExtra(Constant.GROUP_NUM_DILIVERY, numDilivery);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyInviteChatGroup(int result, int groupId) {
        Intent intent = new Intent(Notify.INVITE_CHAT_GROUP.getValue());
        intent.putExtra(Constant.RESULT, result);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyInviteChatGroupNotify(int groupId) {
        Intent intent = new Intent(Notify.INVITE_CHAT_GROUP_NOTIFY.getValue());
        intent.putExtra(Constant.GROUP_ID, groupId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyGroupInfo(int groupId) {
        Intent intent = new Intent(Notify.GROUP_INFO.getValue());
        intent.putExtra(Constant.GROUP_ID, groupId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyJoinGroup(int groupId, int r, int from) {
        Intent intent = new Intent(Notify.JOIN_GROUP.getValue());
        intent.putExtra(Constant.GROUP_ID, groupId);
        intent.putExtra("r", r);
        intent.putExtra("from", from);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }


    public static void notifyLeaveGroup(int groupId) {
        Intent intent = new Intent(Notify.LEAVE_CHAT_GROUP.getValue());
        intent.putExtra(Constant.GROUP_ID, groupId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyLeaveGroupAndFinish(int groupId) {
        Intent intent = new Intent(Notify.LEAVE_CHAT_GROUP.getValue());
        intent.putExtra(Constant.GROUP_ID, groupId);
        intent.putExtra("finish_chat", 1);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);

        Intent intent1 = new Intent(Notify.UPDATE_NOTIFY.getValue());
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent1);
    }

    public static void notifyGroupList() {
        Intent intent = new Intent(Notify.GROUP_LIST.getValue());
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyRenameGroup(int result, int groupId, String name) {
        Intent intent = new Intent(Notify.CHAT_GROUP_RENAME.getValue());
        intent.putExtra(Constant.RESULT, result);
        intent.putExtra(Constant.GROUP_ID, groupId);
        intent.putExtra(Constant.GROUP_NAME, name);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyRenameGroupNotify(int groupId, String name) {
        Intent intent = new Intent(Notify.CHAT_GROUP_RENAME_NOTIFICATION.getValue());
        intent.putExtra(Constant.GROUP_ID, groupId);
        intent.putExtra(Constant.GROUP_NAME, name);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }
}
