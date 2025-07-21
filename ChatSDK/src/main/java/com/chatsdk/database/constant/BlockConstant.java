package com.chatsdk.database.constant;

public class BlockConstant {
	public static final String TABLE_NAME = "blocks";
	public static final String ID = "id";
	public static final String USER_ID = "user_id";
	public static final String NAME = "name";
	public static final String AVATAR_SMALL = "avatar_small";
	public static final String BLOCK_TYPE = "is_block";

	public static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + "(" + ID
			+ " INTEGER PRIMARY KEY," + USER_ID + " INTEGER," + NAME + " TEXT," + AVATAR_SMALL + " TEXT," + BLOCK_TYPE
			+ " INTEGER);";

	public static final String DELETE_TABLE = "DELETE FROM " + TABLE_NAME;
}
