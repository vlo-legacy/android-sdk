package com.chatsdk.database.constant;

public class PacketConstant {
    public static final String TABLE_NAME = "packets";
    public static final String ID = "id";
    public static final String SERVICE_TYPE_VALUE = "service_type";
    public static final String DATA = "data";

    public static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + "(" + ID
            + " INTEGER PRIMARY KEY," + SERVICE_TYPE_VALUE + " INTEGER," + DATA + " TEXT);";
    public static final String CREATE_INDEX = "CREATE INDEX packet_index ON " + TABLE_NAME + "("
            + ID + ")";
    public static final String DELETE_TABLE = "DELETE FROM " + TABLE_NAME;
}
