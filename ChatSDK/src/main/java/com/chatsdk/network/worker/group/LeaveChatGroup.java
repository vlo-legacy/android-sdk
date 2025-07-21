package com.chatsdk.network.worker.group;

import com.chatsdk.R;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.worker.ProcessorBase;
import com.chatsdk.service.NotifyService;

import java.text.SimpleDateFormat;
import java.util.Date;

public class LeaveChatGroup extends ProcessorBase {

    // - Response: LEAVE_CHAT_GROUP | DATA={"r":0,"leaveUserId":1020,"group":8}
    // + r=1: nhóm không tồn tại
    // + r=2: không có quyền (chỉ admin mới đc mời người khác ra khỏi nhóm)
    // + r=3: thành công, nhóm đã đc xoá do không còn thành viên nào
    // + r=4: người đc mời ra ko có trong nhóm
    // + r=5: thiếu trường newAdmin, trong trường hợp admin rời nhóm
    // + r=6: newAdmin ko có trong nhóm
    // + r=0: rời/mời ra thành công

    @Override
    public void process(Packet packet) {
        packet.decodeJson();


//        try {
//            int r = packet.getFieldInt("r");
//            int leaveUserId = packet.getFieldInt("leaveUserId");
//            int getGroupIdOfSupport = packet.getFieldInt(Constant.ChatGroup.Data.GROUP_ID);
//            if (!MakeChatGroupNotification.checkAndGetGroupInfo(getGroupIdOfSupport, packet))
//                return;
//            Group group = Common.userDb.getGroupByGroupId(getGroupIdOfSupport);
//
//            switch (r) {
//                case Constant.ChatGroup.Leave.RESULT_OK: {
//                    if (leaveUserId == Common.userId) {// minh roi nhom
//                        List<AzContact> users = group.getUsers();
//                        AzContact userDelete = null;
//                        for (AzContact user : users) {
//                            if (leaveUserId == user.getUserId()) {
//                                userDelete = user;
//                                break;
//                            }
//                        }
//                        if (userDelete != null) {
//                            users.remove(userDelete);
//                            group.generationStringUser(users);// tao lai chuoi user
//                            // moi
//                            // xoa group
//                            Common.userDb.endSupported(group);
//                            // xoa conversation
////						Common.messageDb.clearMessagesByUserId(getGroupIdOfSupport);
////						Common.messageDb.deleteConversationByUserId(getGroupIdOfSupport);
//                            GroupNotifyService.notifyLeaveGroupAndFinish(getGroupIdOfSupport);
//                        } else {
//                            // xoa group
//                            Common.userDb.endSupported(group);
//                            // xoa conversation
////						Common.messageDb.clearMessagesByUserId(getGroupIdOfSupport);
////						Common.messageDb.deleteConversationByUserId(getGroupIdOfSupport);
//                            GroupNotifyService.notifyLeaveGroupAndFinish(getGroupIdOfSupport);
//                        }
//                    } else {// moi ra thanh cong
//                        // show notify moi ra khoi nhom thanh cong
//                        // delete member bi moi ra
//                        List<AzContact> users = group.getUsers();
//                        AzContact userDelete = null;
//                        for (AzContact user : users) {
//                            if (leaveUserId == user.getUserId()) {
//                                userDelete = user;
//                                break;
//                            }
//                        }
//                        if (userDelete != null) {
//                            users.remove(userDelete);
//                            group.generationStringUser(users);// tao lai chuoi user
//                            // moi
//                            // update to db
//                            Common.userDb.updateGroup(group);
//
//                            makeMsgLeaveGroupSuccessfully(group, userDelete);
//                            GroupNotifyService.notifyLeaveGroup(getGroupIdOfSupport);
//                        }
//                    }
//                }
//                break;
//                case Constant.ChatGroup.Leave.RESULT_NOT_EXIST_GROUP: {
//
//                }
//                break;
//                case Constant.ChatGroup.Leave.RESULT_NOT_PERMISSION: {
//
//                }
//                break;
//                case Constant.ChatGroup.Leave.RESULT_OK_AND_DELETE_GROUP: {
//
//                }
//                break;
//                case Constant.ChatGroup.Leave.RESULT_NOT_USER_IN_GROUP: {
//
//                }
//                break;
//                case Constant.ChatGroup.Leave.RESULT_CANCEL: {
//
//                }
//                break;
//                case Constant.ChatGroup.Leave.RESULT_NOT_ADMIN_IN_GROUP: {
//
//                }
//                break;
//                default:
//                    break;
//            }
//        } catch (JSONException e) {
//            e.printStackTrace();
//        }
    }

    // thanh vien xyz bi moi ra khoi nhom
    private void makeMsgLeaveGroupSuccessfully(Group group, AzContact userDelete) {
        // tao msg
        String text = "";
        if (userDelete != null) {// moi ngkhac ra khoi group
            text = Common.context.getString(R.string.chatsdk_you) + " " + Common.context.getString(R.string.chatsdk_kick_member) + " "
                    + userDelete.getName();
        } else {// tu ra khoi nhom
            text = Common.context.getString(R.string.chatsdk_you_leave_from_group);
        }

        // tao tin nhan notify va insert vao database
        int fromId = group.getGroupId();
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        IMMessage imMessage = new IMMessage(fromId, Common.userId, text, strTime, Constant.TYPE_NOTIFICATION,
                Constant.CHAT_TYPE_GROUP);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        int id = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(id);

        // tao va update conversation moi
        Conversation conversation = Common.messageDb.getConversationByUserId(fromId, Constant.CHAT_TYPE_GROUP);
        boolean isExist;
        boolean isUpdate = true;
        int conId = 0;
        int totalUnread = imMessage.getIsRead() == Constant.MESSAGE_READ ? 0 : 1;
        if (conversation != null) {
            conId = conversation.getId();
            String conTime = conversation.getDatetime();
            if (strTime.compareTo(conTime) < 0) {
                isUpdate = false;
            }
            isExist = true;
            totalUnread = totalUnread + conversation.getTotalUnread();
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
            conversation.setChatType(Constant.CHAT_TYPE_GROUP);
            conversation.setTotalUnread(totalUnread);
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
        if (group.getAdminId() != Common.userId)
            NotifyService.notifyHaveMessage(imMessage);
    }
}
