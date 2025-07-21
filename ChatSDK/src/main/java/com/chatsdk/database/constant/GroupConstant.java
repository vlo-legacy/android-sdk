package com.chatsdk.database.constant;

public class GroupConstant {
    public static final String TABLE_NAME = "groups";
    public static final String ID = "id";
    public static final String GROUP_ID = "group_id";
    public static final String NAME = "name";
    public static final String ADMIN_ID = "admin_id";
    public static final String AVATAR_SMALL = "avatar_small";
    public static final String STR_USER = "str_users";
    public static final String MEMBER_OF_GROUP = "is_member_of_group";// =0: bi
    // leave;=1:member
    public static final String IS_GET_GROUP_INFO = "is_get_group_info";
    public static String PUBLIC_CHAT = "public_chat";
    public static String COUNT_MEMBER = "count_member";
    public static String TAG = "tag";

    public static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + "(" + ID
            + " INTEGER PRIMARY KEY," + GROUP_ID + " INTEGER," + NAME + " TEXT," + ADMIN_ID + " TEXT," + AVATAR_SMALL
            + " TEXT," + STR_USER + " TEXT," + MEMBER_OF_GROUP + " INTEGER," + IS_GET_GROUP_INFO + " INTEGER, "
            + PUBLIC_CHAT + " INTEGER, " + TAG + " TEXT, " + COUNT_MEMBER + " INTEGER);";

    public static final String DELETE_TABLE = "DELETE FROM " + TABLE_NAME;
}
