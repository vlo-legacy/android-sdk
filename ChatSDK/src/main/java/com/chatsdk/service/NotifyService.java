package com.chatsdk.service;

import android.content.Intent;
import android.os.Parcelable;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.chatsdk.activity.IncomingCallActivity;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Notify;
import com.chatsdk.database.model.AzCallLog;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMFile;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.database.model.StickerSet;

import java.util.ArrayList;
import java.util.List;

public class NotifyService {

    public static void loginSuccess() {
        Intent intent = new Intent(Notify.LOGIN_SUCESS.getValue());
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void loginFail(String text) {
        Intent intent = new Intent(Notify.LOGIN_FAIL.getValue());
        intent.putExtra(Constant.TEXT, text);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyLoadFriend() {
        Intent intent = new Intent(Notify.LOAD_FRIEND.getValue());
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyUpdateInfo(int userId, boolean refreshGroupList) {
        Intent intent = new Intent(Notify.UPDATE_INFO.getValue());
        intent.putExtra(Constant.USER_ID, userId);
        intent.putExtra(Constant.REFRESH_GROUP_LIST, refreshGroupList);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyPresence(int userId, int status, long lastVisitDate) {
        Intent intent = new Intent(Notify.PRESENCE.getValue());
        intent.putExtra("userId", userId);
        intent.putExtra("status", status);
        intent.putExtra("lastVisitDate", lastVisitDate);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyHaveMessage(IMMessage message) {
        // Log.i("TAG", "notifyHaveMessage: " + message.getText());
        Intent intent = new Intent(Notify.MESSAGE_INCOME.getValue());
        intent.putExtra(Constant.IM_MESSAGE, message);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);

        Intent intent1 = new Intent(Notify.UPDATE_NOTIFY.getValue());
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent1);

        NotifyService.notifyUpdateConversation(message.getFromUserId() == Common.userId ? message.getToUserId() : message.getFromUserId(), message.getChatType());

        if (!Common.isChatting) {
            Notification.showNotification(Common.context, message);
        }
    }

    public static void notifyHaveMessage(IMMessage message, boolean showNotification) {
        // Log.i("TAG", "notifyHaveMessage: " + message.getText());
        Intent intent = new Intent(Notify.MESSAGE_INCOME.getValue());
        intent.putExtra(Constant.IM_MESSAGE, message);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);

        Intent intent1 = new Intent(Notify.UPDATE_NOTIFY.getValue());
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent1);

        NotifyService.notifyUpdateConversation(message.getFromUserId() == Common.userId ? message.getToUserId() : message.getFromUserId(), message.getChatType());

        if (!Common.isChatting && showNotification) {
            Notification.showNotification(Common.context, message);
        }
    }

    public static void notifyHaveMessageFromMe(IMMessage message) {
        // Log.i("TAG", "notifyHaveMessage: " + message.getText());
        Intent intent = new Intent(Notify.MESSAGE_INCOME.getValue());
        intent.putExtra(Constant.IM_MESSAGE, message);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);

        NotifyService.notifyUpdateConversation(message.getFromUserId() == Common.userId ? message.getToUserId() : message.getFromUserId(), message.getChatType());
    }

    static String textNotify = "";

    public static void notifyMessageSent(int r, int messageId, int from, int state) {
        Intent intent = new Intent(Notify.MESSAGE_SENT.getValue());
        intent.putExtra(Constant.RESULT_CODE, r);
        intent.putExtra(Constant.MESSAGE_ID, messageId);
        intent.putExtra(Constant.USER_ID, from);
        intent.putExtra(Constant.STATE, state);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyMessageSent(int r, int messageId, int from, int state, IMMessage message) {
        Intent intent = new Intent(Notify.MESSAGE_SENT.getValue());
        intent.putExtra(Constant.RESULT_CODE, r);
        intent.putExtra(Constant.MESSAGE_ID, messageId);
        intent.putExtra(Constant.USER_ID, from);
        intent.putExtra(Constant.STATE, state);
        intent.putExtra("message", message);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyMessageDelivered(int messageId, int fromUserId) {
        Intent intent = new Intent(Notify.MESSAGE_DELIVER.getValue());
        intent.putExtra(Constant.MESSAGE_ID, messageId);
        intent.putExtra(Constant.USER_ID, fromUserId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyMessageSeen() {
        Intent intent = new Intent(Notify.MESSAGE_SEEN.getValue());
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyRegister(int r) {
        Intent intent = new Intent(Notify.REGISTER.getValue());
        intent.putExtra("r", r);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyUpdateUser(int r) {
        Intent intent = new Intent(Notify.UPDATE_USER_INFO.getValue());
        intent.putExtra(Constant.RESULT_CODE, r);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyChangePassword(int resultCode) {
        Intent intent = new Intent(Notify.CHANGE_PASSWORD.getValue());
        intent.putExtra(Constant.RESULT_CODE, resultCode);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyConnected() {
        Intent intent = new Intent(Notify.CONNECTED.getValue());
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyDiconnected() {
        Intent intent = new Intent(Notify.DICONNECTED.getValue());
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    /**
     * Notify when found friend to add
     *
     * @author Zaider
     */
    public static void notifySearchFriendDone(int userId, String fullname) {
        Intent intent = new Intent(Notify.SEARCH_FRIEND_DONE.getValue());
        intent.putExtra(Constant.USER_ID, userId);
        intent.putExtra(Constant.FULL_NAME, fullname);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    /**
     * Notify make friend
     */
    public static void notifyMakeFriendDone(int r, int userId) {
        Intent intent = new Intent(Notify.MAKE_FRIEND_DONE.getValue());
        intent.putExtra(Constant.RESULT_CODE, r);
        intent.putExtra(Constant.USER_ID, userId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    /**
     * Notify search friend fail
     */
    public static void notifySearchFriendFail(int r) {
        Intent intent = new Intent(Notify.SEARCH_FRIEND_FAIL.getValue());
        intent.putExtra(Constant.RESULT_CODE, r);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    /**
     * Notify make friend fail
     *
     * @param r
     */
    public static void notifyMakeFriendFail(int r, int userId) {
        Intent intent = new Intent(Notify.MAKE_FRIEND_FAIL.getValue());
        intent.putExtra(Constant.RESULT_CODE, r);
        intent.putExtra(Constant.USER_ID, userId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    /**
     * Notify delete friend, cancel friend request
     *
     * @param result
     * @param type
     * @param userId
     */
    public static void notifyUnFriend(int result, int type, int userId) {
        Intent intent = new Intent(Notify.UNFRIEND.getValue());
        intent.putExtra(Constant.RESULT_CODE, result);
        intent.putExtra(Constant.TYPE, type);
        intent.putExtra(Constant.USER_ID, userId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyMakeFriendResponse(int r, int userId, int type) {
        Intent intent = new Intent(Notify.MAKE_FRIEND_RESPONSE.getValue());
        intent.putExtra(Constant.RESULT_CODE, r);
        intent.putExtra(Constant.USER_ID, userId);
        intent.putExtra(Constant.TYPE, type);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    /**
     * Notify block user
     *
     * @param resultCode
     * @param userId
     * @param type
     */
    public static void notifyBlockUser(int resultCode, int userId, int type) {
        Intent intent = new Intent(Notify.BLOCK_USER.getValue());
        intent.putExtra(Constant.RESULT_CODE, resultCode);
        intent.putExtra(Constant.USER_ID, userId);
        intent.putExtra(Constant.TYPE, type);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    /**
     * Notify get block info
     *
     * @param resultCode
     * @param userId
     * @param type
     */
    public static void viewBlockUser(int resultCode, int userId, int type) {
        Intent intent = new Intent(Notify.VIEW_BLOCK_USER.getValue());
        intent.putExtra(Constant.RESULT_CODE, resultCode);
        intent.putExtra(Constant.USER_ID, userId);
        intent.putExtra(Constant.TYPE, type);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    /*
     * Notify unlock user
     */
    public static void notifyUnlockUser(int userId) {
        Intent intent = new Intent(Notify.UN_BLOCK_USER.getValue());
        intent.putExtra(Constant.USER_ID, userId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyUserInfo(AzContact contact, int purpose) {
        Intent intent = new Intent(Notify.GET_USER_INFO.getValue());
        intent.putExtra(Constant.CONTACT, contact);
        intent.putExtra(Constant.PURPOSE, purpose);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyListSticker(List<StickerSet> lstSet) {
        Intent intent = new Intent(Notify.LIST_STICKER.getValue());
        intent.putParcelableArrayListExtra(Constant.LIST_STICKER, (ArrayList<? extends Parcelable>) lstSet);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyLoadFriendRoomOffline(int roomId, boolean isNoMore, List<AzContact> lstContacts) {
        Intent intent = new Intent(Notify.DONE_LOAD_OFFLINE_ROOM_FRIEND.getValue());
        intent.putExtra(Constant.ROOM_ID, roomId);
        intent.putExtra(Constant.IS_NO_MORE, isNoMore);
        intent.putParcelableArrayListExtra(Constant.LIST_CONTACT, (ArrayList<? extends Parcelable>) lstContacts);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyPushSetting(boolean pushNotiPost, boolean pushNotiComment, boolean pushLike,
                                         boolean pushCommentWall, boolean pushAddFriend, boolean pushAcceptFriend, boolean pushRejectFriend,
                                         boolean commentAfterMe) {
        Intent intent = new Intent(Notify.GET_PUSH_SETTING.getValue());
        intent.putExtra(Constant.PUSH_NOTI_POST, pushNotiPost);
        intent.putExtra(Constant.PUSH_NOTI_COMMENT, pushNotiComment);
        intent.putExtra(Constant.PUSH_NOTI_LIKE, pushLike);
        intent.putExtra(Constant.PUSH_NOTI_COMMENT_WALL, pushCommentWall);
        intent.putExtra(Constant.PUSH_NOTI_ADD_FRIEND, pushAddFriend);
        intent.putExtra(Constant.PUSH_NOTI_ACCEPT_FRIEND, pushAcceptFriend);
        intent.putExtra(Constant.PUSH_NOTI_REJECT_FRIEND, pushRejectFriend);
        intent.putExtra(Constant.PUSH_NOTI_COMMENT_AFTER_ME, commentAfterMe);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyChangePrivacy(int r) {
        Intent intent = new Intent(Notify.CHANGE_PRIVACY.getValue());
        intent.putExtra(Constant.RESULT_CODE, r);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyGetScheduleMessage(int r, int page, List<IMMessage> lstMessages) {
        Intent intent = new Intent(Notify.GET_SCHEDULE_MESSAGE.getValue());
        intent.putExtra(Constant.RESULT_CODE, r);
        intent.putExtra(Constant.PAGE, page);
        intent.putParcelableArrayListExtra(Constant.LIST_MESSAGE, (ArrayList<? extends Parcelable>) lstMessages);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyAddScheduleMessage(int r, int msgId) {
        Intent intent = new Intent(Notify.ADD_SCHEDULE_MESSAGE.getValue());
        intent.putExtra(Constant.RESULT_CODE, r);
        intent.putExtra(Constant.MESSAGE_ID, msgId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyDeleteScheduleMessage(int r, int msgId) {
        Intent intent = new Intent(Notify.DELETE_SCHEDULE_MESSAGE.getValue());
        intent.putExtra(Constant.RESULT_CODE, r);
        intent.putExtra(Constant.MESSAGE_ID, msgId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifySuggestFriends(List<AzContact> lstContacts) {
        Intent intent = new Intent(Notify.SUGGEST_FRIEND.getValue());
        intent.putParcelableArrayListExtra(Constant.LIST_CONTACT, (ArrayList<? extends Parcelable>) lstContacts);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyUpdateConversation(int chatId, int chatType) {
        Intent intent = new Intent(Notify.UPDATE_CONVERSATION.getValue());
        intent.putExtra("chatId", chatId);
        intent.putExtra("chatType", chatType);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyCancelMessage(int msgId, int from) {
        Intent intent = new Intent(Notify.CANCEL_MESSAGE.getValue());
        intent.putExtra(Constant.MESSAGE_ID, msgId);
        intent.putExtra(Constant.USER_ID, from);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyLoginOtherDevice() {
        Intent intent = new Intent(Notify.LOGIN_OTHER_DEVICE.getValue());
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyFriendSuggestion(List<AzContact> lstContacts) {
        Intent intent = new Intent(Notify.FRIEND_SUGGESTION.getValue());
        intent.putParcelableArrayListExtra(Constant.LIST_CONTACT, (ArrayList<? extends Parcelable>) lstContacts);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyUnregisterServer() {
        Intent intent = new Intent(Notify.UNREGISTER_SERVER.getValue());
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyNotification(int requestMakeFriend, int friendSuggest) {
        Intent intent = new Intent(Notify.GET_NUMBER_NOTIFICATION.getValue());
        intent.putExtra(Constant.REQUEST_MAKE_FRIEND, requestMakeFriend);
        intent.putExtra(Constant.FRIEND_SUGGEST, friendSuggest);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyReceiverTyping(int userId) {
        Intent intent = new Intent(Notify.TYPING.getValue());
        intent.putExtra(Constant.USER_ID, userId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyReceiverGroupTyping(int groupId, int userId) {
        Intent intent = new Intent(Notify.GROUP_TYPING.getValue());
        intent.putExtra("userId", userId);
        intent.putExtra("groupId", groupId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyDeleteMessageFromMe(int msgId) {
        Intent intent = new Intent(Notify.DELETE_MESSAGE.getValue());
        intent.putExtra("msgId", msgId);
        intent.putExtra("sendDelete", false);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyDeleteMessage(int msgId) {
        Intent intent = new Intent(Notify.DELETE_MESSAGE.getValue());
        intent.putExtra("msgId", msgId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyDownloadComplete(int msgId, int stateDownload) {
        Intent intent = new Intent(Notify.DOWNLOAD_COMPLETE.getValue());
        intent.putExtra("msgId", msgId);
        intent.putExtra("downloaded", stateDownload);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    /**
     * CALL
     */
    public static void notifyIncomeCall(int userId, int callId, String relayServer, int port, String signature) {
        Intent intent = new Intent(Common.context, IncomingCallActivity.class);
        intent.putExtra(Constant.USER_ID, userId);
        intent.putExtra(Constant.CALL_ID, callId);
        intent.putExtra(Constant.RELAY_SERVER, relayServer);
        intent.putExtra(Constant.RELAY_SERVER_PORT, port);
        intent.putExtra(Constant.CALL_SIGNATURE, signature);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Common.context.startActivity(intent);
    }

    public static void notifyIncomeCallFromPush(int userId, String name) {
        Intent intent = new Intent(Common.context, IncomingCallActivity.class);
        intent.putExtra("userId", userId);
        intent.putExtra("name", name);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Common.context.startActivity(intent);
    }

    public static void changeCallStatus(int userId, int status, String signature) {
        Intent intent = new Intent(Notify.CHANGE_CALL_STATUS.getValue());
        intent.putExtra(Constant.USER_ID, userId);
        intent.putExtra(Constant.STATUS, status);
        intent.putExtra(Constant.CALL_SIGNATURE, signature);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void changeCallWebRTCStatus(int callId, int status) {
        Intent intent = new Intent(Notify.CHANGE_CALL_STATUS.getValue());
        intent.putExtra("callId", callId);
        intent.putExtra("status", status);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void changeCallWebRTCStatus(int callId, int status, boolean isTimer) {
        Intent intent = new Intent(Notify.CHANGE_CALL_STATUS.getValue());
        intent.putExtra("callId", callId);
        intent.putExtra("status", status);
        intent.putExtra("isTimer", isTimer);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyRingtone(int userId, int rbt) {
        Intent intent = new Intent(Notify.RINGTONE.getValue());
        intent.putExtra(Constant.USER_ID, userId);
        intent.putExtra(Constant.RBT, rbt);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyHaveCall(IMMessage message) {
        Intent intent = new Intent(Notify.MESSAGE_INCOME.getValue());
        intent.putExtra(Constant.IM_MESSAGE, message);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);

        Intent intent1 = new Intent(Notify.UPDATE_NOTIFY.getValue());
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent1);

        NotifyService.notifyUpdateConversation(message.getFromUserId() == Common.userId ? message.getToUserId() : message.getFromUserId(), message.getChatType());
    }

    public static void notifyMakeCall(IMMessage message) {
        NotifyService.notifyUpdateConversation(message.getFromUserId() == Common.userId ? message.getToUserId() : message.getFromUserId(), message.getChatType());

        Intent intent1 = new Intent(Notify.DONE_MAKE_CALL.getValue());
        intent1.putExtra(Constant.IM_MESSAGE, message);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent1);
    }

    public static void notifyListUserIdByUserName(ArrayList<AzContact> contacts) {
        Intent intent = new Intent(Notify.LIST_USER_ID_BY_USER_NAME.getValue());
        intent.putParcelableArrayListExtra("contacts", contacts);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyGetListFriendPage(ArrayList<AzContact> contacts, int done) {
        Intent intent = new Intent(Notify.GET_LIST_FRIEND_PAGE.getValue());
        intent.putParcelableArrayListExtra("contacts", contacts);
        intent.putExtra("done", done);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifySearchListFriendPage(ArrayList<AzContact> contacts, int done) {
        Intent intent = new Intent(Notify.SEARCH_LIST_FRIEND_PAGE.getValue());
        intent.putParcelableArrayListExtra("contacts", contacts);
        intent.putExtra("done", done);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyCallOutUserSipReply(int callId, int code) {
        Intent intent = new Intent(Notify.CALLOUT_USER_SIP_REPLY.getValue());
        intent.putExtra("callId", callId);
        intent.putExtra("code", code);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyCallOutUserAnswer(int callId) {
        Intent intent = new Intent(Notify.CALLOUT_USER_ANSWER.getValue());
        intent.putExtra("callId", callId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyCallOutEndCall(int callId) {
        Intent intent = new Intent(Notify.CALLOUT_END_CALL.getValue());
        intent.putExtra("callId", callId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyCallOutBalanceFree(int callId) {
        Intent intent = new Intent(Notify.CALL_OUT_BALANCE_FREE.getValue());
        intent.putExtra("callId", callId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyAuthendicate(int r) {
        Intent intent = new Intent(Notify.AUTHENDICATE.getValue());
        intent.putExtra("r", r);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyAppStatus() {
        Intent intent = new Intent(Notify.APP_STATUS.getValue());
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyGetListConversationComplete(int done, ArrayList<Conversation> conversations) {
        Intent intent = new Intent(Notify.GET_LIST_CONVERSATION.getValue());
        intent.putExtra("conversations", conversations);
        intent.putExtra("done", done);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyUpdateOnePageMessage(int conversationId, ArrayList<IMMessage> messages, ArrayList<IMMessage> unReadMessages, long maxCreated, int updateLastPage, int page, int readUnread) {
        Intent intent = new Intent(Notify.UPDATE_ONE_PAGE_MESSAGE.getValue());
        intent.putExtra("conversationId", conversationId);
        intent.putExtra("messages", messages);
        intent.putExtra("unReadMessages", unReadMessages);
        intent.putExtra("maxCreated", maxCreated);
        intent.putExtra("done", updateLastPage);
        intent.putExtra("page", page);
        intent.putExtra("readUnread", readUnread);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyGetUnreadMessageComplete(int chatId, int chatType, int totalUnread) {
        Intent intent = new Intent(Notify.GET_UNREAD_MESSAGE_COMPLETE.getValue());
        intent.putExtra("chatId", chatId);
        intent.putExtra("chatType", chatType);
        intent.putExtra("totalUnread", totalUnread);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyGetFileComplete(ArrayList<IMFile> files) {
        Intent intent = new Intent(Notify.UPDATE_ONE_PAGE_FILE.getValue());
        intent.putExtra("files", files);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyGetFileByPage(ArrayList<IMFile> files, int done) {
        Intent intent = new Intent(Notify.GET_FILE_BY_PAGE.getValue());
        intent.putExtra("files", files);
        intent.putExtra("done", done);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void deleteConversation(int chatId, int chatType) {
        Intent intent = new Intent(Notify.UPDATE_CONVERSATION.getValue());
        intent.putExtra("userId", chatId);
        intent.putExtra("chatType", chatType);
        intent.putExtra("isDelete", true);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyAddNewFile(IMMessage message) {
        Intent intent = new Intent(Notify.ADD_NEW_FILE.getValue());
        intent.putExtra("message", message);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void favoriteConversation(int r, int chatId, int addOrRemove, int type) {
        Intent intent = new Intent(Notify.REFESH_FAVORITE.getValue());
        intent.putExtra("chatId", chatId);
        intent.putExtra("addOrRemove", addOrRemove);
        intent.putExtra("type", type);
        intent.putExtra("r", r);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    //Broadcast
    public static void notifyCreateBroadcastSuccesfully(int broadcastId, int r) {
        Intent intent = new Intent(Notify.CREATE_BROADCAST.getValue());
        intent.putExtra(Constant.BROADCAST_ID, broadcastId);
        intent.putExtra(Constant.RESULT, r);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyBroadcastList() {
        Intent intent = new Intent(Notify.BROADCAST_LIST.getValue());
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyRenameBroadcast(int result, int broadcastId, String name) {
        Intent intent = new Intent(Notify.EDIT_INFO_BROADCAST.getValue());
        intent.putExtra(Constant.RESULT, result);
        intent.putExtra(Constant.BROADCAST_ID, broadcastId);
        intent.putExtra(Constant.NAME, name);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyMessageBroadcastSent(int r, int messageId, int from, int state, IMMessage message) {
        Intent intent = new Intent(Notify.MESSAGE_SENT.getValue());
        intent.putExtra(Constant.RESULT_CODE, r);
        intent.putExtra(Constant.MESSAGE_ID, messageId);
        intent.putExtra(Constant.USER_ID, from);
        intent.putExtra(Constant.STATE, state);
        intent.putExtra("message", message);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyRemoveMemberBroadcast(int broadcastId) {
        Intent intent = new Intent(Notify.REMOVE_MEMBER_BROADCAST.getValue());
        intent.putExtra(Constant.GROUP_ID, broadcastId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyAddChatBroadcast(int result, int broadcastId) {
        Intent intent = new Intent(Notify.ADD_MEMBER_BROADCAST.getValue());
        intent.putExtra(Constant.RESULT, result);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyDeleteBroadcast(int result, int broadcastId) {
        Intent intent = new Intent(Notify.DELETE_BROADCAST.getValue());
        intent.putExtra(Constant.RESULT, result);
        intent.putExtra(Constant.BROADCAST_ID, broadcastId);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyHeadset(boolean plugged) {
        Intent intent = new Intent(Notify.HEADSET.getValue());
        intent.putExtra("plugged", plugged);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyCallOutRegister(int callId, int code, int chargingError) {
        Intent intent = new Intent(Notify.CALLOUT_REGISTER.getValue());
        intent.putExtra("callId", callId);
        intent.putExtra("code", code);
        intent.putExtra("chargingError", chargingError);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyCallInStart(int callId, String from, String to, int callType) {
        Intent intent = new Intent(Notify.CALLIN_START.getValue());
        intent.putExtra("callId", callId);
        intent.putExtra("destination", from);
        intent.putExtra("phone_number", to);
        intent.putExtra("callType", callType);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void sendListCallLog(List<AzCallLog> lstCallLog) {
        Intent intent = new Intent(Notify.LIST_CALL_LOG.getValue());
        intent.putParcelableArrayListExtra("list_call_log", (ArrayList<? extends Parcelable>) lstCallLog);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }

    public static void notifyCallLog(AzCallLog callLog) {
        Intent intent = new Intent(Notify.CALL_LOG.getValue());
        intent.putExtra("call_log", callLog);
        LocalBroadcastManager.getInstance(Common.context).sendBroadcast(intent);
    }
}
