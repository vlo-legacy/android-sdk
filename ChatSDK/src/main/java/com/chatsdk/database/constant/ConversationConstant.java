package com.chatsdk.database.constant;

public class ConversationConstant {
    public static final String TABLE_NAME = "conversations_v2";
    public static final String ID = "id";
    public static final String USER_ID = "user_id";
    public static final String GROUP_ID = "group_id";
    public static final String ROOM_ID = "room_id";
    public static final String TEXT = "content";
    public static final String DATETIME = "date_time";
    public static final String TYPE = "type";
    public static final String CHAT_TYPE = "chat_type";
    public static final String MSG_TYPE = "msg_type";
    public static final String SHORT_DATE = "short_date";
    public static final String TOTAL_UNREAD = "total_unread";
    public static final String CONVERSATION_NAME = "conversation_name";
    public static final String AVATAR = "avatar";
    public static final String STATE = "state";
    public static final String MODIFIED = "first_msg_unread_id";//day la truong modified
    public static final String MODIFIED_MSG = "first_msg_unread_created";//modified_msg
    public static final String FAVORITE = "modified";//favorite
    public static final String LAST_MSG_ID = "last_msg_id";
    public static final String LAST_MSG_UNREAD = "last_msg_unread";//created

    public static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + "(" + ID
            + " INTEGER PRIMARY KEY," + USER_ID + " INTEGER," + GROUP_ID + " INTEGER," + ROOM_ID + " INTEGER," + TEXT
            + " TEXT, " + DATETIME + " TEXT, " + TYPE + " INTEGER," + CHAT_TYPE + " INTEGER," + MSG_TYPE + " INTEGER,"
            + SHORT_DATE + " TEXT," + TOTAL_UNREAD + " INTEGER," + CONVERSATION_NAME + " TEXT," + AVATAR + " TEXT,"
            + STATE + " INTEGER," + MODIFIED + " INTEGER, " + MODIFIED_MSG + " INTEGER, " + FAVORITE + " INTEGER, " + LAST_MSG_ID + " INTEGER, "
            + LAST_MSG_UNREAD + " INTEGER);";

    public static final String CREATE_CONVERSATION_INDEX = "CREATE INDEX con_user_index ON " + TABLE_NAME + "("
            + USER_ID + ")";

    public static final String DELETE_TABLE = "DELETE FROM " + TABLE_NAME;
}
