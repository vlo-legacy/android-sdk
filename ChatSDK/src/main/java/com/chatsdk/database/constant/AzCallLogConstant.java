package com.chatsdk.database.constant;

public class AzCallLogConstant {

    public static final String TABLE_NAME = "call_log";
    public static final String CALL_ID = "call_id";
    public static final String USER_ID = "user_id";
    public static final String RECORD_TIME = "record_time";
    public static final String DURATION = "duration";
    public static final String CALL_TYPE = "callType";
    public static final String STATUS = "status";
    public static final String FROM = "number_from";
    public static final String TO = "number_to";

    public static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + "(" + CALL_ID
            + " LONG," + USER_ID + " INTEGER," + DURATION + " INTEGER," + CALL_TYPE + " INTEGER," + STATUS
            + " INTEGER, " + RECORD_TIME + " LONG, " + FROM + " TEXT," + TO + " TEXT);";

    public static final String CREATE_CALL_LOG_INDEX = "CREATE INDEX con_user_index ON " + TABLE_NAME + "(" + CALL_ID + ")";

    public static final String DELETE_TABLE = "DELETE FROM " + TABLE_NAME;
}
