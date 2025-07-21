package com.chatsdk.database.handler;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.chatsdk.database.constant.AzCallLogConstant;
import com.chatsdk.database.model.AzCallLog;

import java.util.ArrayList;
import java.util.List;

public class CallLogHandler extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "callLogDb.db";
    private static final int DATABASE_VERSION = 1;

    private static CallLogHandler mCallLogHandler;
    private SQLiteDatabase writeDatabase;
    private SQLiteDatabase readDatabase;

    public static CallLogHandler getInstance(Context context) {
        if (mCallLogHandler == null) {
            synchronized (CallLogHandler.class) {
                mCallLogHandler = new CallLogHandler(context);
            }
        }
        return mCallLogHandler;
    }

    public CallLogHandler(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        writeDatabase = getWritableDatabase();
        readDatabase = getReadableDatabase();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            createAllTable(db);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void createAllTable(SQLiteDatabase db) {
        db.execSQL(AzCallLogConstant.CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onCreate(db);
    }

    public void clearData() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL(AzCallLogConstant.DELETE_TABLE);
    }

    // cac ham xu ly call log
    public void insertCallLog(AzCallLog callLog) {
        ContentValues values = new ContentValues();
        values.put(AzCallLogConstant.CALL_ID, callLog.callId);
        values.put(AzCallLogConstant.USER_ID, callLog.userId);
        values.put(AzCallLogConstant.DURATION, callLog.duration);
        values.put(AzCallLogConstant.CALL_TYPE, callLog.callType);
        values.put(AzCallLogConstant.STATUS, callLog.status);
        values.put(AzCallLogConstant.RECORD_TIME, callLog.recordTime);
        values.put(AzCallLogConstant.FROM, callLog.from);
        values.put(AzCallLogConstant.TO, callLog.to);
        writeDatabase.insert(AzCallLogConstant.TABLE_NAME, null, values);
    }

    public List<AzCallLog> getAllCallLog() {
        List<AzCallLog> azCallLogs = new ArrayList<>();
        String query = "SELECT * FROM " + AzCallLogConstant.TABLE_NAME;
        Cursor cursor = writeDatabase.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    AzCallLog callLog = new AzCallLog();
                    callLog.callId = (cursor.getLong(0));
                    callLog.userId = (cursor.getInt(1));
                    callLog.duration = (cursor.getInt(2));
                    callLog.callType = (cursor.getInt(3));
                    callLog.status = (cursor.getInt(4));
                    callLog.recordTime = (cursor.getLong(5));
                    callLog.from = (cursor.getString(6));
                    callLog.to = (cursor.getString(7));
                    azCallLogs.add(callLog);
                } while (cursor.moveToNext());
            }
            if (!cursor.isClosed()) {
                cursor.close();
            }
        }
        return azCallLogs;
    }

    public AzCallLog getCallLogById(long id) {
        AzCallLog callLog = null;
        String selection = AzCallLogConstant.CALL_ID + " = ? LIMIT 1";
        String[] selectionArgs = {String.valueOf(id)};

        @SuppressLint("Recycle") Cursor cursor = writeDatabase.query(AzCallLogConstant.TABLE_NAME,
                null, selection, selectionArgs, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            callLog = new AzCallLog();
            callLog.callId = (cursor.getLong(0));
            callLog.userId = (cursor.getInt(1));
            callLog.duration = (cursor.getInt(2));
            callLog.callType = (cursor.getInt(3));
            callLog.status = (cursor.getInt(4));
            callLog.recordTime = (cursor.getLong(5));
            callLog.from = (cursor.getString(6));
            callLog.to = (cursor.getString(7));
        }
        return callLog;
    }
}
