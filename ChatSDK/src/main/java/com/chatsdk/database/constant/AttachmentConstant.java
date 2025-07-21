package com.chatsdk.database.constant;

public class AttachmentConstant {
	public static final String TABLE_NAME = "attachment";
	public static final String ID = "id";
	public static final String RANGE = "range";
	public static final String FILE_SIZE = "file_size";
	public static final String MESSAGE_ID = "msg_id";
	public static final String DURATION = "duration";
	public static final String TYPE = "type";
	public static final String NAME = "name";
//	public static final String THUMB_VIDEO = "thumb_video";

	public static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + "(" + ID
			+ " INTEGER PRIMARY KEY," + RANGE + " INTEGER," + FILE_SIZE + " INTEGER," + MESSAGE_ID + " INTEGER,"
			+ DURATION + " INTEGER, " + TYPE + " INTEGER, " + NAME + " TEXT);";

	public static final String CREATE_ATTACH_INDEX = "CREATE INDEX att_msg_index ON " + TABLE_NAME + "(" + MESSAGE_ID
			+ ")";

	public static final String DELETE_TABLE = "DELETE FROM " + TABLE_NAME;
}
