package com.chatsdk.network.worker;

import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.network.worker.broadcast.BroadcastList;
import com.chatsdk.network.worker.broadcast.CreateChatBroadcast;
import com.chatsdk.network.worker.broadcast.DeleteBroadcast;
import com.chatsdk.network.worker.broadcast.EditInfoBroadcast;
import com.chatsdk.network.worker.broadcast.HaveMessageBroadcast;
import com.chatsdk.network.worker.broadcast.ListMessageBroadcast;
import com.chatsdk.network.worker.broadcast.MessageBroadcastSent;
import com.chatsdk.network.worker.call.CallChangeStatus;
import com.chatsdk.network.worker.call.CallChangeStatusFromMe;
import com.chatsdk.network.worker.call.CallHaveRingBackTone;
import com.chatsdk.network.worker.call.CallInvite;
import com.chatsdk.network.worker.call.CallOutBalanceFree;
import com.chatsdk.network.worker.call.CallOutInvite;
import com.chatsdk.network.worker.call.CallOutInviteResponse;
import com.chatsdk.network.worker.call.CallOutUserAnswer;
import com.chatsdk.network.worker.call.CallOutUserEndCall;
import com.chatsdk.network.worker.call.CallOutUserSipReply;
import com.chatsdk.network.worker.call.CallStreamControl;
import com.chatsdk.network.worker.callog.CallogList;
import com.chatsdk.network.worker.callog.ReceiverCallLog;
import com.chatsdk.network.worker.callout_callin.CallInChange;
import com.chatsdk.network.worker.callout_callin.CallInStart;
import com.chatsdk.network.worker.callout_callin.CallInStop;
import com.chatsdk.network.worker.callout_callin.CallOutRegister;
import com.chatsdk.network.worker.callout_callin.CallOutState;
import com.chatsdk.network.worker.callout_callin.CallOutError;
import com.chatsdk.network.worker.group.DeleteGroupMessage;
import com.chatsdk.network.worker.group.GroupInfo;
import com.chatsdk.network.worker.group.GroupList;
import com.chatsdk.network.worker.group.HaveMessageChatGroup;
import com.chatsdk.network.worker.group.HaveMessageChatGroupFromMe;
import com.chatsdk.network.worker.group.InviteChatGroup;
import com.chatsdk.network.worker.group.InviteChatGroupNotification;
import com.chatsdk.network.worker.group.JoinGroupPublic;
import com.chatsdk.network.worker.group.LeaveChatGroup;
import com.chatsdk.network.worker.group.LeaveChatGroupNotification;
import com.chatsdk.network.worker.group.MakeChatGroup;
import com.chatsdk.network.worker.group.MakeChatGroupNotification;
import com.chatsdk.network.worker.group.PublicGroupList;
import com.chatsdk.network.worker.group.ReceiverGroupTyping;
import com.chatsdk.network.worker.group.RenameGroup;
import com.chatsdk.network.worker.group.RenameGroupNotification;
import com.chatsdk.network.worker.group.ReportMessageGroupDelivered;
import com.chatsdk.network.worker.group.ReportMessageGroupSent;
import com.chatsdk.network.worker.message.DeleteMessage;
import com.chatsdk.network.worker.message.DeliveredMessages;
import com.chatsdk.network.worker.message.HaveMessage;
import com.chatsdk.network.worker.message.HaveMessageFromMe;
import com.chatsdk.network.worker.message.HaveMessageFromMeJson;
import com.chatsdk.network.worker.message.HaveOfflineMessage;
import com.chatsdk.network.worker.message.MessageSticker;
import com.chatsdk.network.worker.message.ReceiveFileUrl;
import com.chatsdk.network.worker.message.ReceiveLocation;
import com.chatsdk.network.worker.message.ReceiverTyping;
import com.chatsdk.network.worker.message.ReportMessageDelivered;
import com.chatsdk.network.worker.message.ReportMessageSent;
import com.chatsdk.network.worker.message.SeenMessage;
import com.chatsdk.network.worker.room.HaveMessageRoom;
import com.chatsdk.network.worker.room.JoinRoom;
import com.chatsdk.network.worker.room.JoinRoomResponse;
import com.chatsdk.network.worker.room.LeaveRoom;
import com.chatsdk.network.worker.room.LeaveRoomResponse;
import com.chatsdk.network.worker.room.ListRoom;
import com.chatsdk.network.worker.room.RoomMembers;
import com.chatsdk.network.worker.room.SentMessageRoom;
import com.chatsdk.network.worker.user.BlockUser;
import com.chatsdk.network.worker.user.ListBlockUser;
import com.chatsdk.network.worker.user.UnlockUser;
import com.chatsdk.network.worker.user.UpdateUserInfo;
import com.chatsdk.network.worker.user.UserInfo;
import com.chatsdk.network.worker.user.ViewBlock;
import com.chatsdk.network.worker.webrtc.WebRTCCallChangeStatusFromMe;
import com.chatsdk.network.worker.webrtc.WebRTCCallData;
import com.chatsdk.network.worker.webrtc.WebRTCCallInvite;
import com.chatsdk.network.worker.webrtc.WebRTCCallOut;
import com.chatsdk.network.worker.webrtc.WebRTCCallOutError;
import com.chatsdk.network.worker.webrtc.WebRTCCallOutStatusChange;
import com.chatsdk.network.worker.webrtc.WebRTCCallStatusChange;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Zaider
 * @version 1.0
 * 
 */
public abstract class ProcessorBase {

    public static final Map<Short, ProcessorBase> mapProcessors = new HashMap<Short, ProcessorBase>();

    static {
        mapProcessors.put(ServiceType.PING.getValue(), new Ping());
        mapProcessors.put(ServiceType.AUTHENTICATION.getValue(), new Authentication());
        mapProcessors.put(ServiceType.CALL_STATUS_CHANGE.getValue(), new CallChangeStatus());
        mapProcessors.put(ServiceType.CALL_INVITE.getValue(), new CallInvite());
        mapProcessors.put(ServiceType.CALL_RINGBACK_TONE.getValue(), new CallHaveRingBackTone());
        mapProcessors.put(ServiceType.MESSAGE.getValue(), new ReportMessageSent());
        mapProcessors.put(ServiceType.HAVE_MESSAGE.getValue(), new HaveMessage());
//        mapProcessors.put(ServiceType.ERROR_LOGGED_OTHER_CHANNEL.getValue(), new LoggedOtherDevice());
        mapProcessors.put(ServiceType.MESSAGE_REPORT.getValue(), new ReportMessageDelivered());
        mapProcessors.put(ServiceType.REGISTER_PUSH_NOTIFICATION_RESPONSE.getValue(), new RegisterGCM());
        mapProcessors.put(ServiceType.REGISTER_ACCOUNT.getValue(), new RegisterAccount());
        mapProcessors.put(ServiceType.HAVE_OFFLINE_MESSAGE.getValue(), new HaveOfflineMessage());
        mapProcessors.put(ServiceType.UPDATE_USER_INFO.getValue(), new UpdateUserInfo());
//        mapProcessors.put(ServiceType.UNREGISTER_PUSH_NOTIFICATION_RESPONSE.getValue(), new UnRegisterPush());
        mapProcessors.put(ServiceType.SEND_LOCATION.getValue(), new ReceiveLocation());
        mapProcessors.put(ServiceType.BLOCK_USER.getValue(), new BlockUser());
        mapProcessors.put(ServiceType.UNBLOCK_USER.getValue(), new UnlockUser());
        mapProcessors.put(ServiceType.GET_RELATIONSHIP_WITH_USER.getValue(), new ViewBlock());
        mapProcessors.put(ServiceType.MESSAGE_STICKER.getValue(), new MessageSticker());
        mapProcessors.put(ServiceType.LIST_STICKER_PACKET.getValue(), new ListSticker());
        mapProcessors.put(ServiceType.PUSH_NOTIFICATION_CURRENT_SETTING.getValue(), new GetPushSetting());
        mapProcessors.put(ServiceType.CHANGE_PRIVACY.getValue(), new ChangePrivacy());
        mapProcessors.put(ServiceType.DELETE_MESSAGE.getValue(), new DeleteMessage());
        mapProcessors.put(ServiceType.CHANGE_SERVER_TO.getValue(), new ChangeSalveServer());
        mapProcessors.put(ServiceType.MESSAGE_FILE_URL.getValue(), new ReceiveFileUrl());
        mapProcessors.put(ServiceType.TYPING.getValue(), new ReceiverTyping());
        mapProcessors.put(ServiceType.LIST_USERINFO_BY_USERNAME.getValue(), new ListUserIdByUsername());
        mapProcessors.put(ServiceType.LIST_USERINFO_BY_USERID.getValue(), new ListUserNameByUserId());

        // phan chatgroup
        mapProcessors.put(ServiceType.MAKE_CHAT_GROUP.getValue(), new MakeChatGroup());
        mapProcessors.put(ServiceType.MAKE_CHAT_GROUP_NOTIFICATION.getValue(), new MakeChatGroupNotification());
        mapProcessors.put(ServiceType.HAVE_MESSAGE_CHAT_GROUP.getValue(), new HaveMessageChatGroup());
        mapProcessors.put(ServiceType.MESSAGE_CHAT_GROUP.getValue(), new ReportMessageGroupSent());
        mapProcessors.put(ServiceType.MESSAGE_CHAT_GROUP_REPORT.getValue(), new ReportMessageGroupDelivered());
        mapProcessors.put(ServiceType.INVITE_CHAT_GROUP.getValue(), new InviteChatGroup());
        mapProcessors.put(ServiceType.INVITE_CHAT_GROUP_NOTIFICATION.getValue(), new InviteChatGroupNotification());
        mapProcessors.put(ServiceType.CHAT_GROUP_INFO.getValue(), new GroupInfo());
        mapProcessors.put(ServiceType.GROUP_INFO_2.getValue(), new GroupInfo());
        mapProcessors.put(ServiceType.GET_LIST_CHAT_GROUP.getValue(), new GroupList());
        mapProcessors.put(ServiceType.LEAVE_CHAT_GROUP.getValue(), new LeaveChatGroup());
        mapProcessors.put(ServiceType.LEAVE_CHAT_GROUP_NOTIFICATION.getValue(), new LeaveChatGroupNotification());
        mapProcessors.put(ServiceType.CHAT_GROUP_RENAME.getValue(), new RenameGroup());
        mapProcessors.put(ServiceType.CHAT_GROUP_RENAME_NOTIFICATION.getValue(), new RenameGroupNotification());
        mapProcessors.put(ServiceType.CHAT_GROUP_CANCEL_MESSAGE.getValue(), new DeleteGroupMessage());
        mapProcessors.put(ServiceType.CHAT_GROUP_TYPING.getValue(), new ReceiverGroupTyping());
        mapProcessors.put(ServiceType.USER_INFO.getValue(), new UserInfo());
        mapProcessors.put(ServiceType.LIST_LOCKED_USER.getValue(), new ListBlockUser());

        mapProcessors.put(ServiceType.CALLOUT_INVITE.getValue(), new CallOutInvite());
        mapProcessors.put(ServiceType.CALLOUT_INVITE_RESPONSE.getValue(), new CallOutInviteResponse());
        mapProcessors.put(ServiceType.CALLOUT_USER_ANSWER.getValue(), new CallOutUserAnswer());
        mapProcessors.put(ServiceType.CALLOUT_USER_SIP_REPLY.getValue(), new CallOutUserSipReply());
        mapProcessors.put(ServiceType.CALLOUT_USER_END_CALL.getValue(), new CallOutUserEndCall());
        mapProcessors.put(ServiceType.CALLOUT_BALANCE_FREE.getValue(), new CallOutBalanceFree());
        mapProcessors.put(ServiceType.CALL_STATUS_CHANGE_FROM_ME.getValue(), new CallChangeStatusFromMe());
        mapProcessors.put(ServiceType.CALL_STREAM_CONTROL.getValue(), new CallStreamControl());

        //clound
        mapProcessors.put(ServiceType.LIST_MODIFIED_CONVERSATIONS.getValue(), new ListConversation());
        mapProcessors.put(ServiceType.LIST_MODIFIED_FILES.getValue(), new ListFile());
        mapProcessors.put(ServiceType.LIST_MODIFIED_MESSAGES.getValue(), new ListMessage());
        mapProcessors.put(ServiceType.LIST_UNREAD_MESSAGES.getValue(), new ListMessageUnread());
        mapProcessors.put(ServiceType.MESSAGE_FROM_ME.getValue(), new HaveMessageFromMe());
        mapProcessors.put(ServiceType.MESSAGE_FROM_ME_JSON.getValue(), new HaveMessageFromMeJson());
        mapProcessors.put(ServiceType.MESSAGE_GROUP_FROM_ME.getValue(), new HaveMessageChatGroupFromMe());
        mapProcessors.put(ServiceType.DELIVERED_MESSAGES.getValue(), new DeliveredMessages());
        mapProcessors.put(ServiceType.SEEN_MESSAGES.getValue(), new SeenMessages());

        mapProcessors.put(ServiceType.DELETE_CLOUD_MESSAGE.getValue(), new DeleteCloudMessage());
        mapProcessors.put(ServiceType.DELETE_CLOUD_CONVERSATION.getValue(), new DeleteCloudConversation());
        mapProcessors.put(ServiceType.SEEN_MESSAGE.getValue(), new SeenMessage());
        mapProcessors.put(ServiceType.EDIT_FAVORITE_CONVERSATION.getValue(), new FavoriteConversation());
        mapProcessors.put(ServiceType.CHARGING_GET_BALANCE.getValue(), new ChargingGetBalance());
        mapProcessors.put(ServiceType.CHARGING_TOPUP.getValue(), new ChargingTopup());
        mapProcessors.put(ServiceType.CHANGE_PASSWORD.getValue(), new ChangePassword());

        mapProcessors.put(ServiceType.WEBRTC_CALL_INVITE.getValue(), new WebRTCCallInvite());
        mapProcessors.put(ServiceType.WEBRTC_CALL_STATUS_CHANGE.getValue(), new WebRTCCallStatusChange());
        mapProcessors.put(ServiceType.WEBRTC_CALL_DATA.getValue(), new WebRTCCallData());
        mapProcessors.put(ServiceType.CALLOUT_WEBRTC_INFO.getValue(), new WebRTCCallOut());
        mapProcessors.put(ServiceType.CALLOUT_WEBRTC_STATUS_CHANGE.getValue(), new WebRTCCallOutStatusChange());
        mapProcessors.put(ServiceType.CALLOUT_WEBRTC_ERROR.getValue(), new WebRTCCallOutError());
        mapProcessors.put(ServiceType.WEBRTC_CALL_STATUS_CHANGE_FROM_ME.getValue(), new WebRTCCallChangeStatusFromMe());

        // Room chat
        mapProcessors.put(ServiceType.LIST_ROOM.getValue(), new ListRoom());
        mapProcessors.put(ServiceType.JOIN_ROOM_RESPONSE.getValue(), new JoinRoomResponse());
        mapProcessors.put(ServiceType.ROOM_MEMBERS.getValue(), new RoomMembers());
        mapProcessors.put(ServiceType.JOIN_ROOM.getValue(), new JoinRoom());
        mapProcessors.put(ServiceType.LEAVE_ROOM_RESPONSE.getValue(), new LeaveRoomResponse());
        mapProcessors.put(ServiceType.LEAVE_ROOM.getValue(), new LeaveRoom());
        mapProcessors.put(ServiceType.MESSAGE_ROOM.getValue(), new SentMessageRoom());
        mapProcessors.put(ServiceType.HAVE_MESSAGE_ROOM.getValue(), new HaveMessageRoom());

        //Broadcast
        mapProcessors.put(ServiceType.CHAT_BROADCAST_CREATE_LIST.getValue(), new CreateChatBroadcast());
        mapProcessors.put(ServiceType.CHAT_BROADCAST_GET_LIST.getValue(), new BroadcastList());
        mapProcessors.put(ServiceType.CHAT_BROADCAST_EDIT_LIST.getValue(), new EditInfoBroadcast());
        mapProcessors.put(ServiceType.MESSAGE_BROADCAST.getValue(), new MessageBroadcastSent());
        mapProcessors.put(ServiceType.HAVE_MESSAGE_BROADCAST.getValue(), new HaveMessageBroadcast());
        mapProcessors.put(ServiceType.CHAT_BROADCAST_DELETE_LIST.getValue(), new DeleteBroadcast());
        mapProcessors.put(ServiceType.CHAT_BROADCAST_GET_MESSAGES.getValue(), new ListMessageBroadcast());

        mapProcessors.put(ServiceType.CHAT_GROUP_GET_LIST_PUBLIC.getValue(), new PublicGroupList());
        mapProcessors.put(ServiceType.CHAT_GROUP_JOIN_PUBLIC.getValue(), new JoinGroupPublic());
        mapProcessors.put(ServiceType.LIST_MODIFIED_MESSAGES_FILES.getValue(), new ListFilesByPage());

        //live support
        mapProcessors.put(ServiceType.LIST_MODIFIED_SUPPORT_CONVERSATIONS.getValue(), new ListLiveSupport());

        //charging mobigo
        mapProcessors.put(ServiceType.REGISTER_SERVICE_MOBIGO.getValue(), new ChargingMobigo());
        mapProcessors.put(ServiceType.UNREGISTER_SERVICE_MOBIGO.getValue(), new UnServiceMobigo());
        mapProcessors.put(ServiceType.CHECK_SERVICE_MOBIGO.getValue(), new CheckServiceMobigo());

        //callout new
        mapProcessors.put(ServiceType.CALLOUT_REGISTER_STATE.getValue(), new CallOutRegister());
        mapProcessors.put(ServiceType.CALLOUT_CHANGE_STATUS.getValue(), new CallOutState());
        mapProcessors.put(ServiceType.CALLOUT_FREESWITCH_ERROR.getValue(), new CallOutError());

        //callin new
        mapProcessors.put(ServiceType.CALLIN_START_CALL.getValue(), new CallInStart());
        mapProcessors.put(ServiceType.CALLIN_STATE_CHANGE.getValue(), new CallInChange());
//        mapProcessors.put(ServiceType.CALLIN_STOP_CALL.getValue(), new CallInStop());
        mapProcessors.put(ServiceType.CALLIN_STATE_CHANGE_NOTIFY.getValue(), new CallInStop());

        //CALL LOG
        mapProcessors.put(ServiceType.CALL_LOG_LIST.getValue(), new CallogList());
        mapProcessors.put(ServiceType.RECEIVER_CALL_LOG.getValue(), new ReceiverCallLog());
    }

    public static ProcessorBase getProcessor(short service) {
        return mapProcessors.get(service);
    }

    abstract public void process(Packet packet);
}
