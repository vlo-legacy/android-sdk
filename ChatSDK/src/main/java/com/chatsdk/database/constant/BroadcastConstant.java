package com.chatsdk.database.constant;

public class BroadcastConstant {
	public static final String TABLE_NAME = "broadcasts";
	public static final String ID = "id";
	public static final String BROADCAST_ID = "broadcast_id";
	public static final String NAME = "name";
	public static final String ADMIN_ID = "admin_id";
	public static final String AVATAR_SMALL = "avatar_small";
	public static final String STR_USER = "str_users";
	public static final String MEMBER_OF_BROADCAST = "is_member_of_broadcast";// =0: bi
																		// leave;=1:member
	public static final String IS_GET_BROADCAST_INFO = "is_get_broadcast_info";

	public static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + "(" + ID
			+ " INTEGER PRIMARY KEY," + BROADCAST_ID + " INTEGER," + NAME + " TEXT," + ADMIN_ID + " TEXT," + AVATAR_SMALL
			+ " TEXT," + STR_USER + " TEXT," + MEMBER_OF_BROADCAST + " INTEGER," + IS_GET_BROADCAST_INFO + " INTEGER);";

	public static final String DELETE_TABLE = "DELETE FROM " + TABLE_NAME;
	public static final String DROP_TABLE = "DROP TABLE " + TABLE_NAME;
}
