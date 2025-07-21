package com.chatsdk.database.constant;

public class ContactConstant {
	public static final String TABLE_NAME = "contacts";
	public static final String ID = "id";
	public static final String USER_ID = "user_id";
	public static final String APP_USER_ID = "app_user_id";
	public static final String NAME = "name";
	public static final String NAME_ASCII = "name_ascii";
	public static final String AVATAR = "avatar";
	public static final String BLOCK_TYPE = "block_type";

	public static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + "(" + ID
			+ " INTEGER PRIMARY KEY," + USER_ID + " INTEGER, " + APP_USER_ID + " TEXT," + NAME + " TEXT," + NAME_ASCII
			+ " TEXT," + AVATAR + " TEXT, " + BLOCK_TYPE + " INTEGER);";
	public static final String CREATE_CONTACT_INDEX = "CREATE INDEX contact_index ON " + TABLE_NAME + "(" + USER_ID
			+ ")";
	public static final String DELETE_TABLE = "DELETE FROM " + TABLE_NAME;
}
