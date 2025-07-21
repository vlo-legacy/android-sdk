package com.chatsdk.common;

public enum Notify {
    LOGIN_SUCESS("chatsdk.notify.login.success"), LOGIN_FAIL("chatsdk.notify.login.fail"), LOAD_FRIEND(
            "chatsdk.notify.load.friend"), LOAD_AREA("chatsdk.notify.load.area"), LOAD_ROOM("chatsdk.notify.load.room"), LOAD_ROOM_CONTACT(
            "chatsdk.notify.load.room.friend"), JOIN_ROOM_RESPONE("chatsdk.notify.room.join.respone"), JOIN_ROOM(
            "chatsdk.notify.room.join"), LEAVE_ROOM("chatsdk.notify.room.leave"), FRIEND_LEAVE_ROOM(
            "chatsdk.notify.room.friend.leave"), PRESENCE("chatsdk.notify.presence"), MESSAGE_INCOME(
            "chatsdk.notify.message.income"), MESSAGE_SENT("chatsdk.notify.message.sent"), MESSAGE_DELIVER(
            "chatsdk.notify.message.deliver"), MESSAGE_SEEN(
            "chatsdk.notify.message.deliver"), MESSAGE_ROOM_INCOME("chatsdk.notify.message.room.income"), MESSAGE_ROOM_SENT(
            "chatsdk.notify.message.room.sent"), MESSAGE_ROOM_DELIVER("chatsdk.notify.message.room.deliver"), UPDATE_CONTACT(
            "chatsdk.contact.update"), UPDATE_CONVERSATION("chatsdk.conversation.update"), UPDATE_NOTIFY(
            "chatsdk.notify.update"), UN_REGISTER_GCM("chatsdk.gcm.unregister"), LOG_OUT("chatsdk.notify.logout"), OTHER_LOGIN(
            "chatsdk.notify.login.other"), LOAD_FEED_DONE("chatsdk.notify.feed.load"), TAB_CHANGE(
            "chatsdk.notify.tab.change"), CONNECT_SERVER_FAIL("chatsdk.notify.connect.server.fail"), DONE_LOAD_COMMENT(
            "chatsdk.notify.load.comment.done"), COMMENT_SUCCESS("chatsdk.notify.comment.success"), DELETE_COMMENT_SUCCESS(
            "chatsdk.notify.comment.delete.success"), GET_CAPTCHA("chatsdk.notify.signup.get.captcha"), IGNORE_CAPTCHA(
            "chatsdk.notify.signup.ignore.captcha"), REGISTER("chatsdk.notify.signup"), LIKE_SUCCESS(
            "chatsdk.notify.like.success"), DONE_LOAD_LIKE("chatsdk.notify.load.like.done"), UPDATE_USER_INFO(
            "chatsdk.notify.update.userinfo"), CHANGE_AVATAR("chatsdk.notify.avatar.change"), CHANGE_PASSWORD(
            "chatsdk.notify.password.change"), RELOAD_FEED("chatsdk.notify.feed.reload"), CHANGE_CALL_STATUS(
            "chatsdk.notify.call.change.status"), DONE_GET_NEARBY_USERS("chatsdk.notify.nearby.done.get"), CONNECTED(
            "chatsdk.notify.connect.success"), DICONNECTED(
            "chatsdk.notify.diconnect"), WRITE_POST("chatsdk.notify.post.write"), DONE_POST_MEDIA(
            "chatsdk.notify.post.media.done"), RINGTONE("chatsdk.notify.ringtone"), DONE_MAKE_CALL("chatsdk.call.done"), SEARCH_FRIEND_DONE(
            "chatsdk.search.friend.done"), MAKE_FRIEND_DONE("chatsdk.make.friend.done"), SEARCH_FRIEND_FAIL(
            "chatsdk.search.friend.fail"), MAKE_FRIEND_FAIL("chatsdk.make.friend.fail"), LOAD_FRIEND_REQUEST(
            "chatsdk.friend.request.load"), UNFRIEND("chatsdk.friend.unfriend"), MAKE_FRIEND_RESPONSE(
            "chatsdk.friend.make.response"), BLOCK_USER("chatsdk.user.block"), UN_BLOCK_USER("chatsdk.user.unblock"), VIEW_BLOCK_USER(
            "chatsdk.user.viewblock"), LIST_BLOCK_USER("chatsdk.user.listblock"), GET_NOTIFICATION(
            "chatsdk.notification.get"), GET_USER_INFO("chatsdk.user.info.get"), GET_NUMBER_NOTIFICATION(
            "chatsdk.user.notification.number.get"), CLEAR_LOCATION("chatsdk.user.location.clear"), DELETE_POST(
            "chatsdk.post.delete"), REPORT_POST("chatsdk.post.report"), WIFI_FRIEND("chatsdk.wifi.friend"), WIFI_FRIEND_LEAVE(
            "chatsdk.wifi.friend.leave"), WIFI_FRIEND_JOIN("chatsdk.wifi.friend.join"), DELETE_COMMENT(
            "chatsdk.comment.delete"), POST_COMMENT("chatsdk.comment.post"), LIST_STICKER("chatsdk.sticker.list"), DONE_LOAD_STICKER(
            "chatsdk.sticker.load.done"), DONE_LOAD_CATEGORIES("chatsdk.categories.load.done"), DONE_LOAD_OFFLINE_ROOM(
            "chatsdk.room.offline.load.done"), DONE_LOAD_OFFLINE_ROOM_FRIEND("chatsdk.room.friend.offline.load.done"), LEAVE_OFFLINE_ALL(
            "chatsdk.room.offline.leave.all"), LOAD_VIEW_FRIEND("chatsdk.friend.view.load"), DONE_LOAD_MUSIC(
            "chatsdk.music.load.done"), DONE_ADD_RINGTONE("chatsdk.ringtone.add.done"), LOAD_NEW_FEEDS(
            "chatsdk.notify.feed.new.load"), ACTION_FINISH("chatsdk.action.finish"), DONE_LOAD_MY_RINGTONE(
            "chatsdk.ringtone.load.done"), LOAD_FEED_DETAIL_DONE("chatsdk.notify.feed.detail.load"), DONE_DELETE_STICKER(
            "chatsdk.sticker.delete.done"), DONE_ADD_BG_MUSIC("chatsdk.music.bg.add.done"), DONE_REMOVE_RINGTONE(
            "chatsdk.ringtone.remove.done"), GET_PUSH_SETTING("chatsdk.setting.push"), CHANGE_PRIVACY(
            "chatsdk.privacy.change"), GET_SIGNATURE("chatsdk.signature.get"), GET_SCHEDULE_MESSAGE(
            "chatsdk.schedule.message.get"), ADD_SCHEDULE_MESSAGE("chatsdk.schedule.message.add"), DELETE_SCHEDULE_MESSAGE(
            "chatsdk.schedule.message.delete"), SUGGEST_FRIEND("chatsdk.friend.suggest"), CANCEL_MESSAGE(
            "chatsdk.message.cancel"), GET_PRIVATE_SIGNATURE("chatsdk.signature.private.get"), SET_PRIVATE_SIGNATURE(
            "chatsdk.signature.private.set"), LOGIN_OTHER_DEVICE("chatsdk.login.otherdevice"), FRIEND_SUGGESTION(
            "chatsdk.friend.suggestion"), UNREGISTER_SERVER("chatsdk.unregister.server"), UPDATE_CON_READ(
            "chatsdk.conversation.read"), UPDATE_INFO("chatsdk.info.update"), CHANGE_CONVERSATION(
            "chatsdk.conversation.change"), DELETE_CONVERSATION("chatsdk.conversation.delete"), UPDATE_PHONE_NUMBER(
            "chatsdk.phone.update"), NEW_FRIEND("chatsdk.friend.new"), CHECK_PASSWORD("chatsdk.password.check"), CREATE_PASSWORD(
            "chatsdk.password.create"), UPDATE_NEW_FRIEND("chatsdk.friend.new.update"), CLEAR_FB("chatsdk.fb.clear"), LOGINED_FB(
            "chatsdk.fb.logined"), TYPING("chatsdk.new.typing"), GROUP_TYPING("chatsdk.new.grouptyping"), MAKE_NEW_GROUP(
            "chatsdk.make.newgroup"), MAKE_EXIST_GROUP("chatsdk.make.existgroup"), MAKE_CHAT_GROUP_NOTIFICATION(
            "chatsdk.make.groupnotify"), HAVE_MESSAGE_CHAT_GROUP("chatsdk.have.message.chatgroup"), MESSAGE_GROUP_DELIVER(
            "chatsdk.notify.messagegroup.deliver"), INVITE_CHAT_GROUP("chatsdk.invite.chatgroup"), INVITE_CHAT_GROUP_NOTIFY(
            "chatsdk.invite.chatgroupnotify"), GROUP_INFO("chatsdk.groupinfo"), LEAVE_CHAT_GROUP(
            "chatsdk.leave.chatgroup"), GROUP_LIST("chatsdk.grouplist"), CHAT_GROUP_RENAME("chatsdk.rename.group"), CHAT_GROUP_RENAME_NOTIFICATION(
            "chatsdk.rename.group.notification"), RECEIVER_UP_DOWN_LOAD_FILE(
            "chatsdk.notifyReceverUpDownLoadFileFromServer"), DELETE_MESSAGE("chatsdk.delete.message"), DOWNLOAD_COMPLETE(
            "chatsdk.download.complete"), LIST_USER_ID_BY_USER_NAME("chatsdk.userid.by.username"), SHOW_KEYBOARD(
            "chatsdk.show.keyboard"), CALLOUT_USER_SIP_REPLY("chatsdk.callout.usersip.reply"), CALLOUT_USER_ANSWER(
            "chatsdk.callout.user.answer"), CALLOUT_END_CALL("chatsdk.callout.endcall"), CALL_OUT_BALANCE_FREE("chatsdk.callout.balance.free"),
    AUTHENDICATE("chatsdk.authendicate"), GET_LIST_CONVERSATION("chatsdk.get.conversation"), APP_STATUS("chatsdk.app.status"), GET_READ_MESSAGE_COMPLETE("chatsdk.get.getreadmessage"),
    GET_UNREAD_MESSAGE_COMPLETE("chatsdk.get.getunreadmessage"), ADD_NEW_FILE("chatsdk.add.new.file"), REFESH_FAVORITE("chatsdk.refesh.favorite"),
    GET_LIST_FRIEND_PAGE("chatsdk.get.list.page"), SEARCH_LIST_FRIEND_PAGE("chatsdk.search.list.page"), UPDATE_ONE_PAGE_MESSAGE("chatsdk.update.page.message"), UPDATE_ONE_PAGE_FILE("chatsdk.update.page.file"), LEAVE_ROOM_RESPONSE("chatsdk.leave.room.response"), JOIN_ROOM_INFO("chatsdk.join.room.info"), HAVE_MESSAGE_ROOM("chatsdk.have.message.room"),
    UPDATE_MEMBER_ROOM("chatsdk.update.member.room"), CREATE_BROADCAST("chatsdk.create.broadcast"), BROADCAST_LIST("chatsdk.broadcast.list"), EDIT_INFO_BROADCAST("chatsdk.edit.info.broadcast"),
    REMOVE_MEMBER_BROADCAST("chatsdk.remove.member.broadcast"), ADD_MEMBER_BROADCAST("chatsdk.add.member.broadcast"), DELETE_BROADCAST("chatsdk.delete.broadcast"), JOIN_GROUP("chatsdk.join.group"), HEADSET("chatsdk.headset"), GET_FILE_BY_PAGE("chatsdk.file.get.page"),
    CALLOUT_REGISTER("chatsdk.callout.register"), CALLOUT_STATE("chatsdk.callout.state"),
    CALLIN_START("chatsdk.callin.start"), CALLIN_STATUS("chatsdk.callin.status"),
    LIST_CALL_LOG("chatsdk.list.call.log"), CALL_LOG("chatsdk.call.log");

    private String value;

    private Notify(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

}
