package com.chatsdk.database.handler;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;

import com.chatsdk.AzStackClient;
import com.chatsdk.AzStackConversation;
import com.chatsdk.AzStackMessage;
import com.chatsdk.R;
import com.chatsdk.business.GroupManager;
import com.chatsdk.business.RoomManager;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.database.constant.AttachmentConstant;
import com.chatsdk.database.constant.ConversationConstant;
import com.chatsdk.database.constant.FileConstant;
import com.chatsdk.database.constant.MessageConstant;
import com.chatsdk.database.constant.PacketConstant;
import com.chatsdk.database.model.Attachment;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.AzRecent;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMFile;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.database.model.NotificationInfo;
import com.chatsdk.network.packet.Packet;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MessageHandler extends SQLiteOpenHelper {
    private static final int DATABASE_VERSION = 5;
    private static final String DATABASE_NAME = "azMessageDb.db";

    private static MessageHandler databaseHandler;
    private SQLiteDatabase writeDatabase;
    private SQLiteDatabase readDatabase;

    /**
     * @return singleton class instance
     */
    public static MessageHandler getInstance(Context context) {
        if (databaseHandler == null) {
            synchronized (MessageHandler.class) {
                if (databaseHandler == null) {
                    databaseHandler = new MessageHandler(context);
                }
            }
        }
        return databaseHandler;
    }

    public MessageHandler(Context context) {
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
        db.execSQL(MessageConstant.CREATE_TABLE);
        db.execSQL(AttachmentConstant.CREATE_TABLE);
        db.execSQL(ConversationConstant.CREATE_TABLE);
        db.execSQL(PacketConstant.CREATE_TABLE);
        db.execSQL(FileConstant.CREATE_TABLE);

        db.execSQL(MessageConstant.CREATE_MSG_ID_INDEX);
        db.execSQL(ConversationConstant.CREATE_CONVERSATION_INDEX);
        db.execSQL(AttachmentConstant.CREATE_ATTACH_INDEX);
        db.execSQL(PacketConstant.CREATE_INDEX);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            if (newVersion >= 2 && oldVersion == 1) {
                db.execSQL(ConversationConstant.CREATE_TABLE);//sua doi conversation
            }
            if (newVersion >= 3 && oldVersion < 3) {
                db.execSQL("ALTER TABLE " + MessageConstant.TABLE_NAME + " ADD COLUMN " + MessageConstant.BROADCAST_ID + " INTEGER DEFAULT 0");
            }
            if (newVersion >= 4 && oldVersion < 4) {
                db.execSQL("ALTER TABLE " + ConversationConstant.TABLE_NAME + " ADD COLUMN " + ConversationConstant.LAST_MSG_UNREAD + " INTEGER DEFAULT 0");
            }
            if (newVersion >= 5 && oldVersion < 5) {
                db.execSQL(FileConstant.CREATE_TABLE);//tao table de luu file get tu list file
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void clearData() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL(MessageConstant.DELETE_TABLE);
        db.execSQL(AttachmentConstant.DELETE_TABLE);
        db.execSQL(ConversationConstant.DELETE_TABLE);
        db.execSQL(PacketConstant.DELETE_TABLE);
        db.execSQL(FileConstant.DELETE_TABLE);
    }

    //xu ly packet
    public int insertPacket(Packet packet) {
        ContentValues values = new ContentValues();
        values.put(PacketConstant.SERVICE_TYPE_VALUE, packet.getService());
        values.put(PacketConstant.DATA, packet.getJsonData().toString());
        return (int) writeDatabase.insert(PacketConstant.TABLE_NAME, null, values);
    }

    public List<Packet> getListPacket() {
        List<Packet> packets = new ArrayList<>();
        String query = "SELECT * FROM " + PacketConstant.TABLE_NAME;

        Cursor cursor = writeDatabase.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    try {
                        Packet packet = new Packet();
                        packet.setId(cursor.getInt(0));
                        packet.setService(cursor.getInt(1));
                        packet.setJsonData(new JSONObject(cursor.getString(2)));
                        packets.add(packet);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } while (cursor.moveToNext());

            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return packets;
    }

    public void deletePacket(int id) {
        String query = "DELETE FROM " + PacketConstant.TABLE_NAME + " WHERE " + PacketConstant.ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};
        writeDatabase.execSQL(query, selectionArgs);
    }

    /**
     * TODO: Cac ham xu ly conversation
     */
    // saveconversation
    public int insertConversation(Conversation conversation) {
        ContentValues values = new ContentValues();
        values.put(ConversationConstant.USER_ID, conversation.getUserId());
        values.put(ConversationConstant.ROOM_ID, conversation.getRoomId());
        values.put(ConversationConstant.GROUP_ID, conversation.getGroupId());
        values.put(ConversationConstant.TEXT, conversation.getText());
        values.put(ConversationConstant.DATETIME, conversation.getDatetime());
        values.put(ConversationConstant.TYPE, conversation.getType());
        values.put(ConversationConstant.CHAT_TYPE, conversation.getChatType());
        values.put(ConversationConstant.MSG_TYPE, conversation.getMsgType());
        values.put(ConversationConstant.SHORT_DATE, conversation.getShortDate());
        values.put(ConversationConstant.TOTAL_UNREAD, conversation.getTotalUnread());
        values.put(ConversationConstant.CONVERSATION_NAME, conversation.getName());
        values.put(ConversationConstant.AVATAR, conversation.getAvatar());
        values.put(ConversationConstant.STATE, conversation.getState());
        values.put(ConversationConstant.MODIFIED, conversation.getModified());
        values.put(ConversationConstant.MODIFIED_MSG, conversation.getModifiedMsg());
        values.put(ConversationConstant.FAVORITE, conversation.getFavorite());
        values.put(ConversationConstant.LAST_MSG_ID, conversation.getLastMsgId());
        values.put(ConversationConstant.LAST_MSG_UNREAD, conversation.getLastMsgUnread());
        return (int) writeDatabase.insert(ConversationConstant.TABLE_NAME, null, values);
    }

    public void updateConversation(Conversation conversation) {
        // update conversation
        String selection = "";
        ContentValues values = new ContentValues();
        values.put(ConversationConstant.USER_ID, conversation.getUserId());
        values.put(ConversationConstant.ROOM_ID, conversation.getRoomId());
        values.put(ConversationConstant.GROUP_ID, conversation.getGroupId());
        values.put(ConversationConstant.TEXT, conversation.getText());
        values.put(ConversationConstant.DATETIME, conversation.getDatetime());
        values.put(ConversationConstant.TYPE, conversation.getType());
        values.put(ConversationConstant.CHAT_TYPE, conversation.getChatType());
        values.put(ConversationConstant.MSG_TYPE, conversation.getMsgType());
        values.put(ConversationConstant.SHORT_DATE, conversation.getShortDate());
        values.put(ConversationConstant.TOTAL_UNREAD, conversation.getTotalUnread());
        values.put(ConversationConstant.CONVERSATION_NAME, conversation.getName());
        values.put(ConversationConstant.AVATAR, conversation.getAvatar());
        values.put(ConversationConstant.STATE, conversation.getState());
        values.put(ConversationConstant.MODIFIED, conversation.getModified());
        values.put(ConversationConstant.MODIFIED_MSG, conversation.getModifiedMsg());
        values.put(ConversationConstant.FAVORITE, conversation.getFavorite());
        values.put(ConversationConstant.LAST_MSG_ID, conversation.getLastMsgId());
        values.put(ConversationConstant.LAST_MSG_UNREAD, conversation.getLastMsgUnread());
        selection = ConversationConstant.ID + " = ?";
        String[] selectionArgs = {String.valueOf(conversation.getId())};
        writeDatabase.update(ConversationConstant.TABLE_NAME, values, selection, selectionArgs);
    }

    public void updateConversationWhenReceiverPush(Conversation conversation) {
        // update conversation
        String selection = "";
        ContentValues values = new ContentValues();
        values.put(ConversationConstant.TEXT, conversation.getText());
        values.put(ConversationConstant.MSG_TYPE, conversation.getMsgType());
        values.put(ConversationConstant.TOTAL_UNREAD, conversation.getTotalUnread());
        selection = ConversationConstant.ID + " = ?";
        String[] selectionArgs = {String.valueOf(conversation.getId())};
        writeDatabase.update(ConversationConstant.TABLE_NAME, values, selection, selectionArgs);
    }

    // Update conversation state
    public int updateConversationFavorite(Conversation conversation) {
        ContentValues values = new ContentValues();
        values.put(ConversationConstant.FAVORITE, conversation.getFavorite());

        // updating row
        int result = writeDatabase.update(ConversationConstant.TABLE_NAME, values, ConversationConstant.ID + " = ?",
                new String[]{String.valueOf(conversation.getId())});
        return result;
    }

    // Update conversation state
    public int updateConversationModifiedMsg(Conversation conversation) {
        ContentValues values = new ContentValues();
        values.put(ConversationConstant.MODIFIED_MSG, conversation.getModifiedMsg());

        // updating row
        int result = writeDatabase.update(ConversationConstant.TABLE_NAME, values, ConversationConstant.ID + " = ?",
                new String[]{String.valueOf(conversation.getId())});
        return result;
    }

    // Update conversation state
    public int updateConversationState(Conversation conversation) {
        ContentValues values = new ContentValues();
        values.put(ConversationConstant.STATE, conversation.getState());
        values.put(ConversationConstant.SHORT_DATE, conversation.getShortDate());

        // updating row
        int result = writeDatabase.update(ConversationConstant.TABLE_NAME, values, ConversationConstant.ID + " = ?",
                new String[]{String.valueOf(conversation.getId())});
        return result;
    }

    // Update conversation read
    public void updateConversationRead(int userId, int chatType) {
        String query = "UPDATE " + ConversationConstant.TABLE_NAME + " SET " + ConversationConstant.TOTAL_UNREAD + " = 0, "
                + ConversationConstant.LAST_MSG_UNREAD + " = 0 WHERE " + ConversationConstant.USER_ID + " = ? AND " + ConversationConstant.CHAT_TYPE + " = ?";
        String[] selectionArgs = {String.valueOf(userId), String.valueOf(chatType)};
        writeDatabase.execSQL(query, selectionArgs);
    }

    // Update conversation state
    public int updateConversationCancel(Conversation conversation) {
        ContentValues values = new ContentValues();
        values.put(ConversationConstant.STATE, Constant.MESSAGE_DELETED);
        values.put(ConversationConstant.TEXT, Common.context.getString(R.string.chatsdk_msg_deleted_text));

        // updating row
        int result = writeDatabase.update(ConversationConstant.TABLE_NAME, values, ConversationConstant.ID + " = ?",
                new String[]{String.valueOf(conversation.getId())});
        return result;
    }

    public boolean isConversationExist(int id) {
        String query = "SELECT 1 FROM " + ConversationConstant.TABLE_NAME + " WHERE " + ConversationConstant.ID
                + " = ? ";
        String[] selectionArgs = {String.valueOf(id)};

        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null && cursor.moveToFirst()) {
            return true;
        } else {
            return false;
        }
    }

    public List<Conversation> getListChat() {
        List<Conversation> conversations = new ArrayList<Conversation>();
        String query = "SELECT * FROM " + ConversationConstant.TABLE_NAME + " ORDER BY "
                + ConversationConstant.DATETIME + " DESC";

        Cursor cursor = writeDatabase.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Conversation conversation = new Conversation();
                    conversation.setId(cursor.getInt(0));
                    conversation.setUserId(cursor.getInt(1));
                    conversation.setGroupId(cursor.getInt(2));
                    conversation.setRoomId(cursor.getInt(3));
                    conversation.setText(cursor.getString(4));
                    conversation.setDatetime(cursor.getString(5));
                    conversation.setType(cursor.getInt(6));
                    conversation.setChatType(cursor.getInt(7));
                    conversation.setMsgType(cursor.getInt(8));
                    conversation.setShortDate(cursor.getString(9));
                    conversation.setTotalUnread(cursor.getInt(10));
                    conversation.setName(cursor.getString(11));
                    conversation.setAvatar(cursor.getString(12));
                    conversation.setState(cursor.getInt(13));
                    conversation.setModified(cursor.getLong(14));
                    conversation.setModifiedMsg(cursor.getLong(15));
                    conversation.setFavorite(cursor.getInt(16));
                    conversation.setLastMsgId(cursor.getInt(17));
                    conversation.setLastMsgUnread(cursor.getLong(18));
                    conversations.add(conversation);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        if (RoomManager.getInstance().conversation != null) {
            conversations.add(0, RoomManager.getInstance().conversation);
        }
        return conversations;
    }

    public List<Conversation> getConversations(String minDateTime) {
        if (minDateTime == null || minDateTime.equals(""))
            minDateTime = "99999999999999";
        List<Conversation> conversations = new ArrayList<Conversation>();
        String query = "SELECT * FROM " + ConversationConstant.TABLE_NAME + " WHERE " + ConversationConstant.DATETIME + " < " + minDateTime +
                " AND " + ConversationConstant.CHAT_TYPE + " <> " + Constant.CHAT_TYPE_BROADCAST +
                " ORDER BY " + ConversationConstant.DATETIME + " DESC LIMIT 50";

        Cursor cursor = writeDatabase.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Conversation conversation = new Conversation();
                    conversation.setId(cursor.getInt(0));
                    conversation.setUserId(cursor.getInt(1));
                    conversation.setGroupId(cursor.getInt(2));
                    conversation.setRoomId(cursor.getInt(3));
                    conversation.setText(cursor.getString(4));
                    conversation.setDatetime(cursor.getString(5));
                    conversation.setType(cursor.getInt(6));
                    conversation.setChatType(cursor.getInt(7));
                    conversation.setMsgType(cursor.getInt(8));
                    conversation.setShortDate(cursor.getString(9));
                    conversation.setTotalUnread(cursor.getInt(10));
                    conversation.setName(cursor.getString(11));
                    conversation.setAvatar(cursor.getString(12));
                    conversation.setState(cursor.getInt(13));
                    conversation.setModified(cursor.getLong(14));
                    conversation.setModifiedMsg(cursor.getLong(15));
                    conversation.setFavorite(cursor.getInt(16));
                    conversation.setLastMsgId(cursor.getInt(17));
                    conversation.setLastMsgUnread(cursor.getLong(18));
                    conversations.add(conversation);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        if (RoomManager.getInstance().conversation != null) {
            conversations.add(0, RoomManager.getInstance().conversation);
        }
        return conversations;
    }

    public List<AzStackConversation> getListAzStackConversation(long minConverstionModified) {
        List<AzStackConversation> conversations = new ArrayList<AzStackConversation>();
        String query = "SELECT * FROM " + ConversationConstant.TABLE_NAME + " WHERE " + ConversationConstant.MODIFIED + " < " + minConverstionModified + " ORDER BY "
                + ConversationConstant.DATETIME + " DESC LIMIT 10";
        Cursor cursor = writeDatabase.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    AzStackConversation azStackConversation = new AzStackConversation();
                    azStackConversation.setId(cursor.getInt(0));
                    azStackConversation.setText(cursor.getString(4));
                    azStackConversation.setLastMessageType(cursor.getInt(6));
                    azStackConversation.setTotalUnreadMessage(cursor.getInt(10));
                    azStackConversation.setName(cursor.getString(11));
                    azStackConversation.setLastMessageState(cursor.getInt(13));
                    azStackConversation.setModified(cursor.getLong(14));
                    conversations.add(azStackConversation);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return conversations;
    }

    public AzStackConversation getAzStackConversationById(int conversationId) {
        String query = "SELECT * FROM " + ConversationConstant.TABLE_NAME + " WHERE " + ConversationConstant.ID + " = " + conversationId + " LIMIT 1";
        Cursor cursor = writeDatabase.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    AzStackConversation azStackConversation = new AzStackConversation();
                    azStackConversation.setId(cursor.getInt(0));
                    azStackConversation.setText(cursor.getString(4));
                    azStackConversation.setLastMessageType(cursor.getInt(6));
                    azStackConversation.setTotalUnreadMessage(cursor.getInt(10));
                    azStackConversation.setName(cursor.getString(11));
                    azStackConversation.setLastMessageState(cursor.getInt(13));
                    azStackConversation.setModified(cursor.getLong(14));
                    return azStackConversation;
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return null;
    }

    public List<Conversation> getListFavorite() {
        List<Conversation> conversations = new ArrayList<Conversation>();
        String query = "SELECT * FROM " + ConversationConstant.TABLE_NAME + " WHERE " + ConversationConstant.FAVORITE + " = 1" + " ORDER BY "
                + ConversationConstant.DATETIME + " DESC";
        Cursor cursor = writeDatabase.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Conversation conversation = new Conversation();
                    conversation.setId(cursor.getInt(0));
                    conversation.setUserId(cursor.getInt(1));
                    conversation.setGroupId(cursor.getInt(2));
                    conversation.setRoomId(cursor.getInt(3));
                    conversation.setText(cursor.getString(4));
                    conversation.setDatetime(cursor.getString(5));
                    conversation.setType(cursor.getInt(6));
                    conversation.setChatType(cursor.getInt(7));
                    conversation.setMsgType(cursor.getInt(8));
                    conversation.setShortDate(cursor.getString(9));
                    conversation.setTotalUnread(cursor.getInt(10));
                    conversation.setName(cursor.getString(11));
                    conversation.setAvatar(cursor.getString(12));
                    conversation.setState(cursor.getInt(13));
                    conversation.setModified(cursor.getLong(14));
                    conversation.setModifiedMsg(cursor.getLong(15));
                    conversation.setFavorite(cursor.getInt(16));
                    conversation.setLastMsgId(cursor.getInt(17));
                    conversation.setLastMsgUnread(cursor.getLong(18));
                    conversations.add(conversation);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return conversations;
    }

    public List<Conversation> getListChatForFile() {
        List<Conversation> conversations = new ArrayList<Conversation>();
        String query = "SELECT * FROM " + ConversationConstant.TABLE_NAME + " ORDER BY "
                + ConversationConstant.DATETIME + " DESC";

        Cursor cursor = writeDatabase.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Conversation conversation = new Conversation();
                    conversation.setId(cursor.getInt(0));
                    conversation.setUserId(cursor.getInt(1));
                    conversation.setName(cursor.getString(11));
                    conversations.add(conversation);
                } while (cursor.moveToNext());

            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return conversations;
    }

    public Conversation getConversationByUserId(int userId, int chatType) {
        Conversation conversation = null;
        String selection = ConversationConstant.USER_ID + " = ? AND " + ConversationConstant.CHAT_TYPE + " = ? LIMIT 1";
        String[] selectionArgs = {String.valueOf(userId), String.valueOf(chatType)};

        Cursor cursor = writeDatabase.query(ConversationConstant.TABLE_NAME, null, selection, selectionArgs, null,
                null, null);
        if (cursor != null && cursor.moveToFirst()) {
            conversation = new Conversation();
            conversation.setId(cursor.getInt(0));
            conversation.setUserId(cursor.getInt(1));
            conversation.setGroupId(cursor.getInt(2));
            conversation.setRoomId(cursor.getInt(3));
            conversation.setText(cursor.getString(4));
            conversation.setDatetime(cursor.getString(5));
            conversation.setType(cursor.getInt(6));
            conversation.setChatType(cursor.getInt(7));
            conversation.setMsgType(cursor.getInt(8));
            conversation.setShortDate(cursor.getString(9));
            conversation.setTotalUnread(cursor.getInt(10));
            conversation.setName(cursor.getString(11));
            conversation.setAvatar(cursor.getString(12));
            conversation.setState(cursor.getInt(13));
            conversation.setModified(cursor.getLong(14));
            conversation.setModifiedMsg(cursor.getLong(15));
            conversation.setFavorite(cursor.getInt(16));
            conversation.setLastMsgId(cursor.getInt(17));
            conversation.setLastMsgUnread(cursor.getLong(18));
        }
        return conversation;
    }

    public Conversation getConversationById(int id) {
        Conversation conversation = null;
        String selection = ConversationConstant.ID + " = ? LIMIT 1";
        String[] selectionArgs = {String.valueOf(id)};

        Cursor cursor = writeDatabase.query(ConversationConstant.TABLE_NAME, null, selection, selectionArgs, null,
                null, null);
        if (cursor != null && cursor.moveToFirst()) {
            conversation = new Conversation();
            conversation.setId(cursor.getInt(0));
            conversation.setUserId(cursor.getInt(1));
            conversation.setGroupId(cursor.getInt(2));
            conversation.setRoomId(cursor.getInt(3));
            conversation.setText(cursor.getString(4));
            conversation.setDatetime(cursor.getString(5));
            conversation.setType(cursor.getInt(6));
            conversation.setChatType(cursor.getInt(7));
            conversation.setMsgType(cursor.getInt(8));
            conversation.setShortDate(cursor.getString(9));
            conversation.setTotalUnread(cursor.getInt(10));
            conversation.setName(cursor.getString(11));
            conversation.setAvatar(cursor.getString(12));
            conversation.setState(cursor.getInt(13));
            conversation.setModified(cursor.getLong(14));
            conversation.setModifiedMsg(cursor.getLong(15));
            conversation.setFavorite(cursor.getInt(16));
            conversation.setLastMsgId(cursor.getInt(17));
            conversation.setLastMsgUnread(cursor.getLong(18));
        }
        return conversation;
    }

    public Conversation getConversationByGroupId(int group_id) {
        Conversation conversation = null;
        String selection = ConversationConstant.GROUP_ID + " = ? LIMIT 1";
        String[] selectionArgs = {String.valueOf(group_id)};

        Cursor cursor = writeDatabase.query(ConversationConstant.TABLE_NAME, null, selection, selectionArgs, null,
                null, null);
        if (cursor != null && cursor.moveToFirst()) {
            conversation = new Conversation();
            conversation.setId(cursor.getInt(0));
            conversation.setUserId(cursor.getInt(1));
            conversation.setGroupId(cursor.getInt(2));
            conversation.setRoomId(cursor.getInt(3));
            conversation.setText(cursor.getString(4));
            conversation.setDatetime(cursor.getString(5));
            conversation.setType(cursor.getInt(6));
            conversation.setChatType(cursor.getInt(7));
            conversation.setMsgType(cursor.getInt(8));
            conversation.setShortDate(cursor.getString(9));
            conversation.setTotalUnread(cursor.getInt(10));
            conversation.setName(cursor.getString(11));
            conversation.setAvatar(cursor.getString(12));
            conversation.setState(cursor.getInt(13));
            conversation.setModified(cursor.getLong(14));
            conversation.setModifiedMsg(cursor.getLong(15));
            conversation.setFavorite(cursor.getInt(16));
            conversation.setLastMsgId(cursor.getInt(17));
            conversation.setLastMsgUnread(cursor.getLong(18));
        }
        return conversation;
    }

    public void deleteConversation(int id) {
        String query = "DELETE FROM " + ConversationConstant.TABLE_NAME + " WHERE " + ConversationConstant.ID + " = ?";
        String[] selectionArgs = {String.valueOf(id)};
        writeDatabase.execSQL(query, selectionArgs);
    }

    public void deleteConversationByUserId(int userId) {
        String query = "DELETE FROM " + ConversationConstant.TABLE_NAME + " WHERE " + ConversationConstant.USER_ID
                + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};
        writeDatabase.execSQL(query, selectionArgs);
    }

    /**
     * **********************************************************
     * MESSAGE
     * ***********************************************************
     */

    // Save message
    public int insertMessage(IMMessage imMessage) {
        ContentValues values = new ContentValues();
        values.put(MessageConstant.MESSAGE_ID, imMessage.getMsgId());
        values.put(MessageConstant.CONVERSATION_ID, imMessage.getConversationId());
        values.put(MessageConstant.FROM_USER_ID, imMessage.getFromUserId());
        values.put(MessageConstant.TO_USER_ID, imMessage.getToUserId());
        values.put(MessageConstant.ATTACHMENT, imMessage.getAttachment());
        values.put(MessageConstant.DATETIME, imMessage.getDatetime());
        values.put(MessageConstant.TEXT, imMessage.getText());
        values.put(MessageConstant.STATE, imMessage.getState());
        values.put(MessageConstant.TYPE, imMessage.getType());
        values.put(MessageConstant.IS_READ, imMessage.getIsRead());
        values.put(MessageConstant.PATH, imMessage.getPath());
        values.put(MessageConstant.SHORT_DATE, imMessage.getShortDate());
        values.put(MessageConstant.LATITUDE, imMessage.getLatitude());
        values.put(MessageConstant.LONGITUDE, imMessage.getLongitude());
        values.put(MessageConstant.ADDRESS, imMessage.getAddress());
        values.put(MessageConstant.DURATION, imMessage.getDuration());
        values.put(MessageConstant.STICKER_CATEGORY, imMessage.getStickerCategory());
        values.put(MessageConstant.STICKER_NAME, imMessage.getStickerName());
        values.put(MessageConstant.SCHEDULE_TIME, imMessage.getScheduleTime());
        values.put(MessageConstant.SCHEDULE_TIME_TEXT, imMessage.getStrScheduleTime());
        values.put(MessageConstant.GROUP_SEND_ID, imMessage.getGroupSendId());
        values.put(MessageConstant.GROUP_DILIVERY_USERS, imMessage.getGroupDiliveryId());
        values.put(MessageConstant.SENDER_ID, imMessage.getSenderId());
        values.put(MessageConstant.CHAT_TYPE, imMessage.getChatType());
        values.put(MessageConstant.GROUP_NUM_DILIVERY, imMessage.getGroupNumDilivery());
        values.put(MessageConstant.IS_DOWNLOAD_FILE, imMessage.getIsDownloadFile());
        values.put(MessageConstant.FILE_SIZE, imMessage.getFileSize());
        values.put(MessageConstant.TEXT_ASCII, imMessage.getTextAscii());
        values.put(MessageConstant.FORWARD_FROM_ID, imMessage.getForwardFromId());
        values.put(MessageConstant.FORWARD_FROM_NAME, imMessage.getForwardFromName());
        values.put(MessageConstant.FILE_URL, imMessage.getFileUrl());
        values.put(MessageConstant.PHONE_NUMBER, imMessage.getPhoneNumber());
        values.put(MessageConstant.FULL_NAME, imMessage.getFullname());
        values.put(MessageConstant.CREATED, imMessage.getCreated());
        values.put(MessageConstant.BROADCAST_ID, imMessage.getBroadcastId());
//        values.put(MessageConstant.FILE_THUMB_VIDEO, imMessage.getThumbnailUrl());
//        values.put(MessageConstant.PATH_THUMB_VIDEO, imMessage.getThumbnail());
        return (int) writeDatabase.insert(MessageConstant.TABLE_NAME, null, values);
    }

    // Save message
    public void insertMessages(List<IMMessage> messages) {
        try {
            writeDatabase.beginTransaction();
            String sql = "INSERT INTO " + MessageConstant.TABLE_NAME + " (" +
                    MessageConstant.MESSAGE_ID + "," + MessageConstant.CONVERSATION_ID + "," +
                    MessageConstant.FROM_USER_ID + "," + MessageConstant.TO_USER_ID + "," +
                    MessageConstant.DATETIME + "," + MessageConstant.TEXT + "," +
                    MessageConstant.STATE + "," + MessageConstant.TYPE + "," +
                    MessageConstant.IS_READ + "," + MessageConstant.PATH + "," +
                    MessageConstant.SHORT_DATE + "," + MessageConstant.LATITUDE + "," +
                    MessageConstant.LONGITUDE + "," + MessageConstant.ADDRESS + "," +
                    MessageConstant.DURATION + "," + MessageConstant.STICKER_CATEGORY + "," +
                    MessageConstant.STICKER_NAME + "," + MessageConstant.SENDER_ID + "," +
                    MessageConstant.CHAT_TYPE + "," + MessageConstant.IS_DOWNLOAD_FILE + "," +
                    MessageConstant.FILE_SIZE + "," + MessageConstant.TEXT_ASCII + "," +
                    MessageConstant.FILE_URL + "," + MessageConstant.FULL_NAME + "," +
                    MessageConstant.CREATED + "," + MessageConstant.BROADCAST_ID +
//                    "," +
//                    MessageConstant.FILE_THUMB_VIDEO + "," +
//                    MessageConstant.PATH_THUMB_VIDEO +
                    ") VALUES ( ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            SQLiteStatement insert = writeDatabase.compileStatement(sql);
            for (IMMessage imMessage : messages) {
                insert.bindLong(1, imMessage.getMsgId());
                insert.bindLong(2, imMessage.getConversationId());
                insert.bindLong(3, imMessage.getFromUserId());
                insert.bindLong(4, imMessage.getToUserId());
                insert.bindString(5, imMessage.getDatetime());
                insert.bindString(6, imMessage.getText());
                insert.bindLong(7, imMessage.getState());
                insert.bindLong(8, imMessage.getType());
                insert.bindLong(9, imMessage.getIsRead());
                insert.bindString(10, imMessage.getPath());
                insert.bindString(11, imMessage.getShortDate());
                insert.bindString(12, imMessage.getLatitude());
                insert.bindString(13, imMessage.getLongitude());
                insert.bindString(14, imMessage.getAddress());
                insert.bindDouble(15, imMessage.getDuration());
                insert.bindLong(16, imMessage.getStickerCategory());
                insert.bindString(17, imMessage.getStickerName());
                insert.bindLong(18, imMessage.getSenderId());
                insert.bindLong(19, imMessage.getChatType());
                insert.bindLong(20, imMessage.getIsDownloadFile());
                insert.bindLong(21, imMessage.getFileSize());
                insert.bindString(22, imMessage.getTextAscii());
                insert.bindString(23, imMessage.getFileUrl());
                insert.bindString(24, imMessage.getFullname());
                insert.bindLong(25, imMessage.getCreated());
                insert.bindLong(26, imMessage.getBroadcastId());
//                insert.bindString(26, imMessage.getThumbnailUrl());
//                insert.bindString(27, imMessage.getThumbnail());
                insert.executeInsert();
                insert.clearBindings();
            }
            writeDatabase.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            writeDatabase.endTransaction();
        }
    }

    // Save message
    public int updateMessage(IMMessage imMessage) {
        ContentValues values = new ContentValues();
        values.put(MessageConstant.MESSAGE_ID, imMessage.getMsgId());
        values.put(MessageConstant.CONVERSATION_ID, imMessage.getConversationId());
        values.put(MessageConstant.FROM_USER_ID, imMessage.getFromUserId());
        values.put(MessageConstant.TO_USER_ID, imMessage.getToUserId());
        values.put(MessageConstant.ATTACHMENT, imMessage.getAttachment());
        values.put(MessageConstant.DATETIME, imMessage.getDatetime());
        values.put(MessageConstant.TEXT, imMessage.getText());
        values.put(MessageConstant.STATE, imMessage.getState());
        values.put(MessageConstant.TYPE, imMessage.getType());
        values.put(MessageConstant.IS_READ, imMessage.getIsRead());
        values.put(MessageConstant.PATH, imMessage.getPath());
        values.put(MessageConstant.SHORT_DATE, imMessage.getShortDate());
        values.put(MessageConstant.LATITUDE, imMessage.getLatitude());
        values.put(MessageConstant.LONGITUDE, imMessage.getLongitude());
        values.put(MessageConstant.ADDRESS, imMessage.getAddress());
        values.put(MessageConstant.DURATION, imMessage.getDuration());
        values.put(MessageConstant.STICKER_CATEGORY, imMessage.getStickerCategory());
        values.put(MessageConstant.STICKER_NAME, imMessage.getStickerName());
        values.put(MessageConstant.SCHEDULE_TIME, imMessage.getScheduleTime());
        values.put(MessageConstant.SCHEDULE_TIME_TEXT, imMessage.getStrScheduleTime());
        values.put(MessageConstant.GROUP_SEND_ID, imMessage.getGroupSendId());
        values.put(MessageConstant.GROUP_DILIVERY_USERS, imMessage.getGroupDiliveryId());
        values.put(MessageConstant.SENDER_ID, imMessage.getSenderId());
        values.put(MessageConstant.CHAT_TYPE, imMessage.getChatType());
        values.put(MessageConstant.GROUP_NUM_DILIVERY, imMessage.getGroupNumDilivery());
        values.put(MessageConstant.IS_DOWNLOAD_FILE, imMessage.getIsDownloadFile());
        values.put(MessageConstant.FILE_SIZE, imMessage.getFileSize());
        values.put(MessageConstant.TEXT_ASCII, imMessage.getTextAscii());
        values.put(MessageConstant.FORWARD_FROM_ID, imMessage.getForwardFromId());
        values.put(MessageConstant.FORWARD_FROM_NAME, imMessage.getForwardFromName());
        values.put(MessageConstant.FILE_URL, imMessage.getFileUrl());
        values.put(MessageConstant.PHONE_NUMBER, imMessage.getPhoneNumber());
        values.put(MessageConstant.FULL_NAME, imMessage.getFullname());
        values.put(MessageConstant.CREATED, imMessage.getCreated());
        values.put(MessageConstant.BROADCAST_ID, imMessage.getBroadcastId());
//        values.put(MessageConstant.FILE_THUMB_VIDEO, imMessage.getThumbnailUrl());
//        values.put(MessageConstant.PATH_THUMB_VIDEO, imMessage.getThumbnail());
        int result = writeDatabase.update(MessageConstant.TABLE_NAME, values, MessageConstant.ID + " = ?",
                new String[]{String.valueOf(imMessage.getId())});
        return result;
    }

    public int updateConversationId(IMMessage imMessage) {
        ContentValues values = new ContentValues();
        values.put(MessageConstant.CONVERSATION_ID, imMessage.getConversationId());

        // updating row
        int result = writeDatabase.update(MessageConstant.TABLE_NAME, values, MessageConstant.ID + " = ?",
                new String[]{String.valueOf(imMessage.getId())});
        return result;
    }


    // Get messages by user id
    public IMMessage getSearchMessages(String textMess, int userId) {
        int count = 0;
        IMMessage message = new IMMessage();
        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE (" + MessageConstant.FROM_USER_ID
                + "=? OR " + MessageConstant.TO_USER_ID + "=? ) AND " + MessageConstant.TEXT_ASCII + " LIKE? ORDER BY "
                + MessageConstant.ID + " DESC LIMIT 1";
        String[] selectionArgs = {userId + "", userId + "", "%" + textMess + "%"};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    count++;
                    message = genMessageFromCursor(cursor);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        if (count == 1) {
            return message;
        } else {
            return null;
        }
    }

    /**
     * Get message by id
     *
     * @param id
     * @return
     */
    public IMMessage getMessageById(String id) {
        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE " + MessageConstant.ID + " = ? ";
        String[] selectionArgs = {id};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                IMMessage message = genMessageFromCursor(cursor);
                if (cursor != null && !cursor.isClosed()) {
                    cursor.close();
                }
                return message;
            }
        }
        return new IMMessage();
    }

    public long getLastMsgCreatedByUserId(int userId) {
        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE(" + MessageConstant.FROM_USER_ID
                + " = ? AND " + MessageConstant.TO_USER_ID + " = ?) OR(" + MessageConstant.FROM_USER_ID + " = ? AND "
                + MessageConstant.TO_USER_ID + " = ?)  ORDER BY " + MessageConstant.CREATED + " DESC";

        String[] selectionArgs = {String.valueOf(Common.userId), String.valueOf(userId), String.valueOf(userId),
                String.valueOf(Common.userId)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    IMMessage message = genMessageFromCursor(cursor);
                    return message.getCreated();
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return 0;
    }

    public boolean isMessageExist(String msgId, String userId) {

        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE " + MessageConstant.MESSAGE_ID
                + " = ? AND " + MessageConstant.FROM_USER_ID + " = ?";
        String[] selectionArgs = {msgId, userId};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                return true;
            }

        }

        return false;
    }

    // Get messages by user name
    public List<AzStackMessage> getAzStackMessage(int userId, long minMessageCreate) {
        List<AzStackMessage> messages = new ArrayList<AzStackMessage>();
        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE(" + MessageConstant.FROM_USER_ID
                + " = ? AND " + MessageConstant.TO_USER_ID + " = ?) OR(" + MessageConstant.FROM_USER_ID + " = ? AND "
                + MessageConstant.TO_USER_ID + " = ?) AND " + MessageConstant.CREATED + " < ? ORDER BY " + MessageConstant.CREATED + " DESC LIMIT 50";
        String[] selectionArgs = {String.valueOf(Common.userId), String.valueOf(userId), String.valueOf(userId),
                String.valueOf(Common.userId), String.valueOf(minMessageCreate)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    AzStackMessage azStackMessage = new AzStackMessage();
                    azStackMessage.setId(cursor.getInt(0));
                    azStackMessage.setConversationId(cursor.getInt(2));
                    azStackMessage.setText(cursor.getString(8));
                    azStackMessage.setState(cursor.getInt(9));
                    azStackMessage.setType(cursor.getInt(10));
                    azStackMessage.setRead(cursor.getInt(11));
                    azStackMessage.setCreated(cursor.getLong(36));
                    azStackMessage.setStickerCatId(cursor.getInt(18));
                    azStackMessage.setStickerName(cursor.getString(19));
                    azStackMessage.setFileUrl(cursor.getString(32));
                    azStackMessage.setFilePath(cursor.getString(12));
                    azStackMessage.setFileSize(cursor.getInt(28));
                    azStackMessage.setAudioDuration(cursor.getDouble(17));
                    azStackMessage.setLocationLat(cursor.getString(14));
                    azStackMessage.setLocationLng(cursor.getString(15));
                    messages.add(azStackMessage);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return messages;
    } // Get messages by user id

    // Get messages by user name
    public List<IMMessage> getMessagesByConversationId(int conversationId, String datetime) {
        List<IMMessage> messages = new ArrayList<IMMessage>();

        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE " + MessageConstant.CONVERSATION_ID
                + " = ? AND " + MessageConstant.DATETIME + " < ? ORDER BY " + MessageConstant.CREATED + " DESC LIMIT 100";
        String[] selectionArgs = {String.valueOf(conversationId), String.valueOf(datetime)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    IMMessage message = genMessageFromCursor(cursor);
                    messages.add(message);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return messages;
    } // Get messages by user id

    public List<IMMessage> getMessagesUnreadByUserId(int userId) {
        List<IMMessage> messages = new ArrayList<IMMessage>();
        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE " + MessageConstant.FROM_USER_ID
                + " = ? AND " + MessageConstant.TO_USER_ID + " = ? " + " AND " + MessageConstant.IS_READ + " =?  ORDER BY " + MessageConstant.CREATED
                + " DESC";
        String[] selectionArgs = {String.valueOf(userId),
                String.valueOf(Common.userId), String.valueOf(Constant.MESSAGE_UNREAD)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    IMMessage message = genMessageFromCursor(cursor);
                    messages.add(message);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        Utils.log("+++++++++++++++++++++++++size message unread" + messages.size() + "-" + userId);
        return messages;
    }

    public List<IMMessage> getMessagesReadByUserId(int userId) {
        List<IMMessage> messages = new ArrayList<IMMessage>();
        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE(" + MessageConstant.FROM_USER_ID
                + " = ? AND " + MessageConstant.TO_USER_ID + " = ?) OR(" + MessageConstant.FROM_USER_ID + " = ? AND "
                + MessageConstant.TO_USER_ID + " = ?) AND " + MessageConstant.IS_READ + " =?  ORDER BY " + MessageConstant.CREATED + " DESC LIMIT 50";

        String[] selectionArgs = {String.valueOf(Common.userId), String.valueOf(userId), String.valueOf(userId),
                String.valueOf(Common.userId), String.valueOf(Constant.MESSAGE_READ)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    IMMessage message = genMessageFromCursor(cursor);
                    messages.add(message);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        Utils.log("+++++++++++++++++++++++++size message read" + messages.size() + "-" + userId);
        return messages;
    }

    public List<IMMessage> getMessagesByUserId(int userId, int chatType) {
        List<IMMessage> messages = new ArrayList<IMMessage>();
        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE(" + MessageConstant.FROM_USER_ID
                + " = ? AND " + MessageConstant.TO_USER_ID + " = ?) OR(" + MessageConstant.FROM_USER_ID + " = ? AND "
                + MessageConstant.TO_USER_ID + " = ?) AND " + MessageConstant.CHAT_TYPE + " =? ORDER BY " + MessageConstant.CREATED + " DESC LIMIT 50";
        String[] selectionArgs = {String.valueOf(Common.userId), String.valueOf(userId), String.valueOf(userId),
                String.valueOf(Common.userId), String.valueOf(chatType)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    IMMessage message = genMessageFromCursor(cursor);
                    messages.add(message);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return messages;
    }

    // Get messages by msgId
    public IMMessage getMessageByMsgId(int msgId, int to) {

        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE " + MessageConstant.MESSAGE_ID
                + " = ? AND " + MessageConstant.TO_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(msgId), String.valueOf(to)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                IMMessage message = genMessageFromCursor(cursor);
                if (cursor != null && !cursor.isClosed()) {
                    cursor.close();
                }
                return message;
            }
        }
        return null;
    }

    // Get messages by msgId
    public IMMessage getMessageByMsgId(int msgId) {
        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE " + MessageConstant.MESSAGE_ID + " = ? LIMIT 1";
        String[] selectionArgs = {String.valueOf(msgId)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    IMMessage message = genMessageFromCursor(cursor);
                    if (cursor != null && !cursor.isClosed()) {
                        cursor.close();
                    }
                    return message;
                }
            } finally {
                if (cursor != null && !cursor.isClosed()) {
                    cursor.close();
                }
            }
        }
        return null;
    }

    // Get photo by userId
    public List<IMMessage> getPhotoByUserId(int userId, int chatType) {
        List<IMMessage> photo = new ArrayList<IMMessage>();
        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE(" + MessageConstant.FROM_USER_ID
                + " = ? OR " + MessageConstant.TO_USER_ID + " = ?) AND " + MessageConstant.CHAT_TYPE + " =? AND ("
                + MessageConstant.TYPE + " = ? OR " + MessageConstant.TYPE + " = ? OR " + MessageConstant.TYPE + " =?) ORDER BY " + MessageConstant.CREATED;

        String[] selectionArgs = {String.valueOf(userId), String.valueOf(userId), String.valueOf(chatType),
                String.valueOf(Constant.TYPE_PICTURE_INCOME), String.valueOf(Constant.TYPE_PICTURE_SENT), String.valueOf(Constant.TYPE_PICTURE_URL)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    IMMessage message = genMessageFromCursor(cursor);
                    photo.add(message);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return photo;
    }

    // Get my messages by msgId
    public IMMessage getSendMessageByMsgId(int msgId, int from) {

        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE " + MessageConstant.MESSAGE_ID
                + " = ? AND " + MessageConstant.FROM_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(msgId), String.valueOf(from)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                IMMessage message = genMessageFromCursor(cursor);
                if (cursor != null && !cursor.isClosed()) {
                    cursor.close();
                }
                return message;
            }

        }

        return null;
    }

    // Get messages by msgId from user
    public IMMessage getMessageFromByMsgId(int msgId, int from) {

        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE " + MessageConstant.MESSAGE_ID
                + " = ? AND " + MessageConstant.FROM_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(msgId), String.valueOf(from)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                IMMessage message = genMessageFromCursor(cursor);
                if (cursor != null && !cursor.isClosed()) {
                    cursor.close();
                }
                return message;
            }

        }

        return null;
    }


    public void clearMessagesByUserId(int userId) {

        String query = "DELETE FROM " + MessageConstant.TABLE_NAME + " WHERE(" + MessageConstant.FROM_USER_ID
                + " = ? AND " + MessageConstant.TO_USER_ID + " = ?) OR (" + MessageConstant.FROM_USER_ID + " = ? AND "
                + MessageConstant.TO_USER_ID + " = ?)";
        String[] selectionArgs = {String.valueOf(userId), String.valueOf(Common.userId),
                String.valueOf(Common.userId), String.valueOf(userId)};
        writeDatabase.execSQL(query, selectionArgs);
    }

    // Get total unread message by user name
    public int getTotalUnreadByUserId(int userId) {
        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE " + MessageConstant.FROM_USER_ID
                + " = ? AND " + MessageConstant.TO_USER_ID + " = ? AND " + MessageConstant.IS_READ + " = ?";
        String[] selectionArgs = {String.valueOf(userId), String.valueOf(Common.userId),
                String.valueOf(Constant.MESSAGE_UNREAD)};

        int count = 0;
        try {
            Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
            if (cursor != null && !cursor.isClosed()) {
                count = cursor.getCount();
                cursor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return count;
    }

    public int getCountMessageUnread() {
        int totalUnread = 0;
        String query = "SELECT * FROM " + ConversationConstant.TABLE_NAME + " WHERE " + ConversationConstant.TOTAL_UNREAD + " >0 ";
        try {
            Cursor cursor = readDatabase.rawQuery(query, null);
            if (cursor != null && !cursor.isClosed()) {
                if (cursor.moveToFirst()) {
                    do {
                        totalUnread = totalUnread + cursor.getInt(10);
                    } while (cursor.moveToNext());
                }
                cursor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return totalUnread;
    }

    public NotificationInfo getNotificationInfo(Context context, IMMessage message, boolean isPushNotificaion) {
        NotificationInfo notificationInfo = new NotificationInfo();
        boolean isChatOfMessageExist = false;
        Conversation oneConversation = new Conversation();
        String query2 = "SELECT * FROM " + ConversationConstant.TABLE_NAME + " WHERE " + ConversationConstant.TOTAL_UNREAD + " >0 ";
        int totalConversationUnread = 0;
        List<String> lastMessagesOfConversations = new ArrayList<>();
        List<Integer> lstConversationIds = new ArrayList<>();
        try {
            Cursor cursor = writeDatabase.rawQuery(query2, null);
            if (cursor != null && !cursor.isClosed()) {
                totalConversationUnread = cursor.getCount();
                if (totalConversationUnread == 1) {
                    cursor.moveToFirst();
                    lstConversationIds.add(cursor.getInt(0));
                    oneConversation.setUserId(cursor.getInt(1));
                    oneConversation.setGroupId(cursor.getInt(2));
                    oneConversation.setChatType(cursor.getInt(7));
                    oneConversation.setTotalUnread(cursor.getInt(10));
                    notificationInfo.totalMessageUnread = notificationInfo.totalMessageUnread + oneConversation.getTotalUnread();
                    String text = cursor.getString(4);
                    if (cursor.getInt(7) == Constant.CHAT_TYPE_PRIVATE) {
                        String name = cursor.getString(11);
                        lastMessagesOfConversations.add(name + ": " + text);
                    } else {
                        String[] strs = text.split("\\:");
                        if (strs.length == 2) {
                            String contactName = strs[0];
                            String msg = strs[1];
                            String groupName = cursor.getString(11);
                            int groupId = cursor.getInt(2);
                            Group group = Common.userDb.getGroupByGroupId(groupId);
                            if (group != null && group.getPublicChat() == 1) {
                                lastMessagesOfConversations.add(contactName + " # " + groupName + ": " + msg);
                            } else {
                                lastMessagesOfConversations.add(contactName + " @ " + groupName + ": " + msg);
                            }
                        }
                    }

                    if (message != null)
                        isChatOfMessageExist = oneConversation.getChatType() == message.getChatType() && oneConversation.getUserId() == message.getFromUserId();
                } else {
                    if (cursor.moveToFirst()) {
                        do {
                            lstConversationIds.add(cursor.getInt(0));
                            oneConversation.setUserId(cursor.getInt(1));
                            oneConversation.setGroupId(cursor.getInt(2));
                            oneConversation.setChatType(cursor.getInt(7));
                            oneConversation.setTotalUnread(cursor.getInt(10));
                            if (message != null && !isChatOfMessageExist)
                                isChatOfMessageExist = oneConversation.getChatType() == message.getChatType() && oneConversation.getUserId() == message.getFromUserId();

                            notificationInfo.totalMessageUnread = notificationInfo.totalMessageUnread + cursor.getInt(10);
                            String text = cursor.getString(4);
                            if (cursor.getInt(7) == Constant.CHAT_TYPE_PRIVATE) {
                                String name = cursor.getString(11);
                                lastMessagesOfConversations.add(name + ": " + text);
                            } else {
                                String[] strs = text.split("\\:");
                                if (strs.length == 2) {
                                    String contactName = strs[0];
                                    String msg = strs[1];
                                    String groupName = cursor.getString(11);
                                    int groupId = cursor.getInt(2);
                                    Group group = Common.userDb.getGroupByGroupId(groupId);
                                    if (group != null && group.getPublicChat() == 1) {
                                        lastMessagesOfConversations.add(contactName + " # " + groupName + ": " + msg);
                                    } else {
                                        lastMessagesOfConversations.add(contactName + " @ " + groupName + ": " + msg);
                                    }
//                                    lastMessagesOfConversations.add(contactName + " @ " + groupName + ": " + msg);
                                }

                            }
                        } while (cursor.moveToNext());
                    }
                }
                cursor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (!isChatOfMessageExist && message != null) {
            totalConversationUnread++;
            oneConversation.setUserId(message.getFromUserId());
            oneConversation.setGroupId(message.getFromUserId());
            oneConversation.setChatType(message.getChatType());
        }

        if (totalConversationUnread > 1) {
            notificationInfo.title = AzStackClient.getInstance().getNotificationTitle();
            notificationInfo.intent = AzStackClient.getInstance().getHomeIntent();
        } else if (totalConversationUnread == 1) {
            int userId = oneConversation.getUserId();
            if (oneConversation.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
                AzContact contact = UserManager.getInstance().getContactUserId(userId);
                if (contact != null) {
                    notificationInfo.title = contact.getName();
                }
                notificationInfo.intent = Utils.getChatIntent(Common.context, userId);
            } else if (oneConversation.getChatType() == Constant.CHAT_TYPE_GROUP) {
                Group group = GroupManager.getInstance().getGroup(userId);
                int publicChat = 0;
                if (group != null) {
                    notificationInfo.title = group.getGroupName() + "";
                    publicChat = group.getPublicChat();
                }
                notificationInfo.intent = Utils.getChatGroupIntent(Common.context, userId, publicChat);
            } else {
                notificationInfo.intent = Utils.getChatIntent(Common.context, userId);
            }
        }

        if (totalConversationUnread > 1)
            notificationInfo.sum = context.getString(R.string.chatsdk_sum_new_msg_notification, notificationInfo.totalMessageUnread, totalConversationUnread);
        else if (totalConversationUnread == 1) {
            if (notificationInfo.totalMessageUnread > 1)
                notificationInfo.sum = context.getString(R.string.chatsdk_sum_new_msg_notification_2, notificationInfo.totalMessageUnread);
            else
                notificationInfo.sum = context.getString(R.string.chatsdk_sum_new_msg_notification_3, notificationInfo.totalMessageUnread);
        }

        if (lstConversationIds.size() > 0) {
            String strInConIds = "(";
            if (lstConversationIds.size() > 0) {
                for (int i = 0; i < lstConversationIds.size(); i++) {
                    if (i == lstConversationIds.size() - 1) {
                        strInConIds = strInConIds + lstConversationIds.get(i);
                    } else {
                        strInConIds = strInConIds + lstConversationIds.get(i) + ",";
                    }
                }
            }
            strInConIds += ")";
            String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE " + MessageConstant.IS_READ + " =? "
                    + " AND (" + MessageConstant.TYPE + " <> ? " + " OR " + MessageConstant.TYPE + " <> ? "
                    + " OR " + MessageConstant.TYPE + " <> ? ) AND " + MessageConstant.CONVERSATION_ID
                    + " IN " + strInConIds + " ORDER BY " + MessageConstant.CREATED + " DESC LIMIT 5";
            String[] selectionArgs = {
                    String.valueOf(Constant.MESSAGE_UNREAD),
                    String.valueOf(Constant.TYPE_CALL_OUT),
                    String.valueOf(Constant.TYPE_CALL_SENT),
                    String.valueOf(Constant.TYPE_CALL_TO)};
            try {
                Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
                if (cursor != null) {
                    notificationInfo.contents = new ArrayList<>();
                    if (isPushNotificaion && message != null) {
                        if (message.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
                            AzContact fromContact = UserManager.getInstance().getContactUserId(message.getFromUserId());
                            if (fromContact != null)
                                notificationInfo.contents.add(fromContact.getName() + ": " + message.getText());
                        } else {
                            Group group = GroupManager.getInstance().getGroup(message.getFromUserId());
                            AzContact fromContact = UserManager.getInstance().getContactUserId(message.getSenderId());
                            if (fromContact != null && group != null) {
                                if (group.getPublicChat() == 1) {
                                    notificationInfo.contents.add(fromContact.getName() + " # " + group.getGroupName() + ": " + message.getText());
                                } else {
                                    notificationInfo.contents.add(fromContact.getName() + " @ " + group.getGroupName() + ": " + message.getText());
                                }
                            }
                        }
                    }
                    if (cursor.moveToFirst()) {
                        long firstCreate = cursor.getLong(36);
                        notificationInfo.time = DateTimeUtils.getTime(new Date(firstCreate));
                        do {
                            String text = cursor.getString(8);
                            if (cursor.getInt(25) == Constant.CHAT_TYPE_PRIVATE) {
                                int fromId = cursor.getInt(3);
                                AzContact fromContact = UserManager.getInstance().getContactUserId(fromId);
                                if (fromContact != null)
                                    text = fromContact.getName() + ": " + text;
                            } else {
                                int groupId = cursor.getInt(3);
                                int fromId = cursor.getInt(24);
                                AzContact fromContact = UserManager.getInstance().getContactUserId(fromId);
                                Group group = GroupManager.getInstance().getGroup(groupId);
                                if (fromContact != null && group != null) {
                                    if (group.getPublicChat() == 1) {
                                        text = fromContact.getName() + " # " + group.getGroupName() + ": " + text;
                                    } else {
                                        text = fromContact.getName() + " @ " + group.getGroupName() + ": " + text;
                                    }
                                }
                            }
                            notificationInfo.contents.add(text);
                        } while (cursor.moveToNext());
                    }
                }
                if (cursor != null && !cursor.isClosed()) {
                    cursor.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (notificationInfo.contents.size() == 0) {
            notificationInfo.contents.addAll(lastMessagesOfConversations);
        }
        if (notificationInfo.contents.size() > 0)
            notificationInfo.ticker = notificationInfo.contents.get(0);
        if (notificationInfo.totalMessageUnread > notificationInfo.contents.size())
            notificationInfo.contents.add("...");

        return notificationInfo;
    }

    public NotificationInfo getNotificationInfoCall() {
        NotificationInfo notificationInfo = new NotificationInfo();
        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE " + MessageConstant.IS_READ + " =? "
                + " AND " + MessageConstant.TYPE + " = ? "
                + " ORDER BY " + MessageConstant.CREATED + " DESC LIMIT 3";
        String[] selectionArgs = {
                String.valueOf(Constant.MESSAGE_UNREAD),
                String.valueOf(Constant.TYPE_CALL_TO)};
        try {
            Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
            if (cursor != null) {
                notificationInfo.contents = new ArrayList<>();
                notificationInfo.sum = "";
                notificationInfo.numContact = 0;
                notificationInfo.totalMessageUnread = 0;
                Map<Integer, Integer> mapC = new HashMap<>();
                if (cursor.moveToFirst()) {
                    long firstCreate = cursor.getLong(36);
                    notificationInfo.time = DateTimeUtils.getTime(new Date(firstCreate));
                    do {
                        int fromId = cursor.getInt(3);
                        notificationInfo.totalMessageUnread++;
                        if (mapC.containsKey(Integer.valueOf(fromId)))
                            continue;
                        notificationInfo.numContact++;
                        mapC.put(Integer.valueOf(fromId), fromId);
                        AzContact fromContact = UserManager.getInstance().getContactUserId(fromId);
                        if (fromContact != null) {
                            notificationInfo.sum = notificationInfo.sum + fromContact.getName() + ", ";
                            notificationInfo.oneContact = fromContact;
                        }
                    } while (cursor.moveToNext());
                }
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (notificationInfo.sum != null && notificationInfo.sum.length() > 0 && notificationInfo.sum.charAt(notificationInfo.sum.length() - 2) == ',') {
            notificationInfo.sum = notificationInfo.sum.substring(0, notificationInfo.sum.length() - 2);
        }

        return notificationInfo;
    }

    // Get total unread message by user name
    public void setTotalUnreadByUserId(Conversation conversation, int totalUnread) {
        String selection = "";
        ContentValues values = new ContentValues();
        values.put(ConversationConstant.TOTAL_UNREAD, totalUnread);
        selection = ConversationConstant.ID + " = ?";
        String[] selectionArgs = {String.valueOf(conversation.getId())};
        writeDatabase.update(ConversationConstant.TABLE_NAME, values, selection, selectionArgs);
    }

    // Update message read
    public int updateMessageRead(IMMessage imMessage) {
        ContentValues values = new ContentValues();
        values.put(MessageConstant.IS_READ, Constant.MESSAGE_READ);

        // updating row
        int result = writeDatabase.update(MessageConstant.TABLE_NAME, values, MessageConstant.ID + " = ?",
                new String[]{String.valueOf(imMessage.getId())});
        return result;
    }

    // Update message read
    public int updateMessageReadByMsgId(IMMessage imMessage) {
        ContentValues values = new ContentValues();
        values.put(MessageConstant.IS_READ, Constant.MESSAGE_READ);

        // updating row
        int result = writeDatabase.update(MessageConstant.TABLE_NAME, values, MessageConstant.MESSAGE_ID + " = ? AND " + MessageConstant.CHAT_TYPE + " = ? ",
                new String[]{String.valueOf(imMessage.getMsgId()), String.valueOf(imMessage.getChatType())});
        return result;
    }

    // Update message read
    public int updateMessageFileUrl(IMMessage imMessage) {
        ContentValues values = new ContentValues();
        values.put(MessageConstant.FILE_URL, imMessage.getFileUrl());

        // updating row
        int result = writeDatabase.update(MessageConstant.TABLE_NAME, values, MessageConstant.ID + " = ?",
                new String[]{String.valueOf(imMessage.getId())});
        return result;
    }

    // Update thumb video
    public int updateThumbMessageVideo(IMMessage imMessage) {
        ContentValues values = new ContentValues();
        values.put(MessageConstant.FILE_THUMB_VIDEO, imMessage.getThumbnailUrl());

        // updating row
        int result = writeDatabase.update(MessageConstant.TABLE_NAME, values, MessageConstant.ID + " = ?",
                new String[]{String.valueOf(imMessage.getId())});
        return result;
    }

    // Update message read
    public int updateMessageDownloadState(IMMessage imMessage) {
        ContentValues values = new ContentValues();
        values.put(MessageConstant.IS_DOWNLOAD_FILE, imMessage.getIsDownloadFile());
        values.put(MessageConstant.PATH, imMessage.getPath());

        // updating row
        int result = writeDatabase.update(MessageConstant.TABLE_NAME, values, MessageConstant.ID + " = ?",
                new String[]{String.valueOf(imMessage.getId())});
        return result;
    }

    // Update message state
    public int updateMessageState(IMMessage imMessage) {

        ContentValues values = new ContentValues();
        values.put(MessageConstant.STATE, imMessage.getState());
        values.put(MessageConstant.DATETIME, imMessage.getDatetime());
        values.put(MessageConstant.SHORT_DATE, imMessage.getShortDate());
        values.put(MessageConstant.GROUP_NUM_DILIVERY, imMessage.getGroupNumDilivery());
        values.put(MessageConstant.GROUP_DILIVERY_USERS, imMessage.getGroupDiliveryId());
        values.put(MessageConstant.CREATED, imMessage.getCreated());

        // updating row
        int result = writeDatabase.update(MessageConstant.TABLE_NAME, values, MessageConstant.ID + " = ?",
                new String[]{String.valueOf(imMessage.getId())});
        return result;
    }

    // Update message cancel
    public int updateMessageCancel(int msgId) {

        ContentValues values = new ContentValues();
        values.put(MessageConstant.STATE, Constant.MESSAGE_DELETED);
        values.put(MessageConstant.TEXT, Common.context.getString(R.string.chatsdk_msg_deleted_text));

        // updating row
        int result = writeDatabase.update(MessageConstant.TABLE_NAME, values, MessageConstant.MESSAGE_ID + " = ?",
                new String[]{String.valueOf(msgId)});
        return result;
    }

    // Update message state
    public int updateCall(IMMessage imMessage) {

        ContentValues values = new ContentValues();
        values.put(MessageConstant.TEXT, imMessage.getText());
        values.put(MessageConstant.STATE, imMessage.getState());
        values.put(MessageConstant.IS_READ, imMessage.getIsRead());

        // updating row
        return writeDatabase.update(MessageConstant.TABLE_NAME, values, MessageConstant.ID + " = ?",
                new String[]{String.valueOf(imMessage.getId())});
    }

    // Update message read
    public void updateAllMessagesRead(int userId) {
        String query = "UPDATE " + MessageConstant.TABLE_NAME + " SET " + MessageConstant.IS_READ + " = 1 WHERE  (("
                + MessageConstant.FROM_USER_ID + " = ? AND " + MessageConstant.TO_USER_ID + " = ?) OR("
                + MessageConstant.FROM_USER_ID + " = ? AND " + MessageConstant.TO_USER_ID + " = ?))";
        String[] selectionArgs = {String.valueOf(Common.userId), String.valueOf(userId), String.valueOf(userId),
                String.valueOf(Common.userId)};

        // updating row
        writeDatabase.execSQL(query, selectionArgs);
    }

    // Update message cancel
    public int updateMessageCancel(IMMessage imMessage) {

        ContentValues values = new ContentValues();
        values.put(MessageConstant.TEXT, imMessage.getText());
        values.put(MessageConstant.STATE, Constant.MESSAGE_DELETED);
        values.put(MessageConstant.TYPE, imMessage.getType());

        // updating row
        int result = writeDatabase.update(MessageConstant.TABLE_NAME, values, MessageConstant.ID + " = ?",
                new String[]{String.valueOf(imMessage.getId())});
        return result;
    }

    // Get attachment
    public Attachment getAttachmentById(long id) {

        String query = "SELECT * FROM " + AttachmentConstant.TABLE_NAME + " WHERE " + AttachmentConstant.ID + " = ? ";
        String[] selectionArgs = {String.valueOf(id)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                Attachment attachment = new Attachment();
                attachment.setId(cursor.getInt(0));
                attachment.setRange(cursor.getInt(1));
                attachment.setFileSize(cursor.getInt(2));
                attachment.setMessageId(cursor.getInt(3));
                attachment.setDuration(cursor.getInt(4));
                attachment.setType(cursor.getInt(5));
                attachment.setPath(cursor.getString(6));
                if (cursor != null && !cursor.isClosed()) {
                    cursor.close();
                }
                return attachment;
            }

        }

        return new Attachment();
    }

    // Save attachment
    public int saveAttachment(Attachment attachment) {

        ContentValues values = new ContentValues();
        values.put(AttachmentConstant.RANGE, attachment.getRange());
        values.put(AttachmentConstant.FILE_SIZE, attachment.getFileSize());
        values.put(AttachmentConstant.MESSAGE_ID, attachment.getMessageId());
        values.put(AttachmentConstant.DURATION, attachment.getDuration());
        values.put(AttachmentConstant.TYPE, attachment.getType());
        values.put(AttachmentConstant.NAME, attachment.getPath());
//        values.put(AttachmentConstant.THUMB_VIDEO, attachment.getThumbVideo());
        return (int) writeDatabase.insert(AttachmentConstant.TABLE_NAME, null, values);
    }

    // Delete attachment
    public void deleteAttachment(int attachId) {

        String selection = AttachmentConstant.ID + " = ?";
        String[] selectionArgs = {String.valueOf(attachId)};
        writeDatabase.delete(AttachmentConstant.TABLE_NAME, selection, selectionArgs);
    }

    // Get attachment
    public Attachment getAttachmentByMessageId(int messageId) {

        String query = "SELECT * FROM " + AttachmentConstant.TABLE_NAME + " WHERE " + AttachmentConstant.MESSAGE_ID
                + " = ? ";
        String[] selectionArgs = {String.valueOf(messageId)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                Attachment attachment = new Attachment();
                attachment.setId(cursor.getInt(0));
                attachment.setRange(cursor.getInt(1));
                attachment.setFileSize(cursor.getInt(2));
                attachment.setMessageId(cursor.getInt(3));
                attachment.setDuration(cursor.getInt(4));
                attachment.setType(cursor.getInt(5));
                attachment.setPath(cursor.getString(6));
                if (cursor != null && !cursor.isClosed()) {
                    cursor.close();
                }
                return attachment;
            }

        }

        return new Attachment();
    }

    /**
     * Update attachment path
     *
     * @param attachment
     * @return
     */
    public int updateAttachmentPath(Attachment attachment) {

        ContentValues values = new ContentValues();
        values.put(AttachmentConstant.NAME, attachment.getPath());

        // updating row
        int result = writeDatabase.update(AttachmentConstant.TABLE_NAME, values, AttachmentConstant.ID + " = ?",
                new String[]{String.valueOf(attachment.getId())});
        return result;
    }

    /*
     * Update message id to attachment
     */
    public int updateMessageId(Attachment attachment) {

        ContentValues values = new ContentValues();
        values.put(AttachmentConstant.MESSAGE_ID, attachment.getMessageId());

        // updating row
        int result = writeDatabase.update(AttachmentConstant.TABLE_NAME, values, AttachmentConstant.ID + " = ?",
                new String[]{String.valueOf(attachment.getId())});
        return result;
    }

    // Delete contact
    public void deleteMessageById(int messageId) {
        String selection = MessageConstant.ID + " = ?";
        String[] selectionArgs = {String.valueOf(messageId)};
        writeDatabase.delete(MessageConstant.TABLE_NAME, selection, selectionArgs);
    }

    public void deleteMessagesConversation(int chatId, long lastTimeCreated) {
        String selection = " ((" + MessageConstant.FROM_USER_ID
                + " = ? AND " + MessageConstant.TO_USER_ID + " = ?) OR(" + MessageConstant.FROM_USER_ID + " = ? AND "
                + MessageConstant.TO_USER_ID + " = ?)) AND " + MessageConstant.CREATED + " <= ? ";
        String[] selectionArgs = {String.valueOf(Common.userId), String.valueOf(chatId), String.valueOf(chatId),
                String.valueOf(Common.userId), String.valueOf(lastTimeCreated)};
        writeDatabase.delete(MessageConstant.TABLE_NAME, selection, selectionArgs);
    }

    public void deleteMessageByMsgId(int userId, int messageId) {

        String selection = "( " + MessageConstant.TO_USER_ID + " = ? OR " + MessageConstant.FROM_USER_ID
                + " = ? ) AND " + MessageConstant.MESSAGE_ID + " = ?";
        String[] selectionArgs = {String.valueOf(userId), String.valueOf(userId), String.valueOf(messageId)};
        writeDatabase.delete(MessageConstant.TABLE_NAME, selection, selectionArgs);
    }

    public int getTotalUnread() {
        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE " + MessageConstant.IS_READ + " = ?";
        String[] selectionArgs = {String.valueOf(Constant.MESSAGE_UNREAD)};

        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        int count = 0;
        if (cursor != null && !cursor.isClosed()) {
            count = cursor.getCount();
            cursor.close();
        }
        return count;
    }

    public void updateMessageNotShow(int userId) {
        String query = "UPDATE " + MessageConstant.TABLE_NAME + " SET " + MessageConstant.STATE + " = ? WHERE "
                + MessageConstant.FROM_USER_ID + " = ?  AND " + MessageConstant.STATE + " = ? ";
        String[] selectionArgs = {String.valueOf(Constant.MESSAGE_DELIVERED), String.valueOf(userId),
                String.valueOf(Constant.MESSAGE_NOT_SHOW)};
        writeDatabase.execSQL(query, selectionArgs);
    }

    public List<IMMessage> getAllMessages() {
        List<IMMessage> messages = new ArrayList<IMMessage>();
        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME;
        Cursor cursor = writeDatabase.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    IMMessage message = genMessageFromCursor(cursor);
                    messages.add(message);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return messages;
    }

    public List<Attachment> getAllAttachment() {
        List<Attachment> attachments = new ArrayList<Attachment>();
        String query = "SELECT * FROM " + AttachmentConstant.TABLE_NAME;
        Cursor cursor = writeDatabase.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Attachment attachment = new Attachment();
                    attachment.setId(cursor.getInt(0));
                    attachment.setRange(cursor.getInt(1));
                    attachment.setFileSize(cursor.getInt(2));
                    attachment.setMessageId(cursor.getInt(3));
                    attachment.setDuration(cursor.getInt(4));
                    attachment.setType(cursor.getInt(5));
                    attachment.setPath(cursor.getString(6));
                    attachments.add(attachment);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return attachments;
    }

    // getRecents
    public List<AzRecent> getRecents() {
        List<IMMessage> messages = new ArrayList<IMMessage>();

        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE " + MessageConstant.TYPE + " = ? OR "
                + MessageConstant.TYPE + " = ? OR " + MessageConstant.TYPE + " = ? OR "
                + MessageConstant.TYPE + " = ? " + " ORDER BY " + MessageConstant.CREATED + " DESC LIMIT 100";
        String[] selectionArgs = {String.valueOf(Constant.TYPE_CALL_SENT), String.valueOf(Constant.TYPE_CALL_TO),
                String.valueOf(Constant.TYPE_CALL_OUT), String.valueOf(Constant.TYPE_CALL_IN)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    IMMessage message = genMessageFromCursor(cursor);
                    messages.add(message);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }

        Map<String, AzRecent> mapRecents = new HashMap<String, AzRecent>();

        for (IMMessage imMessage : messages) {
            AzRecent azRecent = new AzRecent();
            azRecent.setRecentFromMessage(imMessage, 1);
            String key = "userId:" + azRecent.getUserId();
            if (azRecent.getType() == Constant.TYPE_CALL_OUT
                    || azRecent.getType() == Constant.TYPE_CALL_IN) {
                key = "pn:" + azRecent.getPhoneNumber();
            }
            AzRecent azRecent2 = mapRecents.get(key);
            if (azRecent2 == null) {
                mapRecents.put(key, azRecent);
            } else {
                int numCall = azRecent2.getNumCall();
                azRecent.setNumCall(++numCall);
                azRecent.setShortDate(azRecent2.getShortDate());
                mapRecents.put(key, azRecent);
            }
        }
        ArrayList<AzRecent> recents = new ArrayList<AzRecent>(mapRecents.values());
        Collections.sort(recents, new Comparator<AzRecent>() {

            @Override
            public int compare(AzRecent lhs, AzRecent rhs) {
                String date1 = lhs.getShortDate();
                String date2 = rhs.getShortDate();
                return date1.compareTo(date2);
            }
        });
        Collections.reverse(recents);
        return recents;
    }

    // getRecents
    public List<IMMessage> getMessageCallByUserId(int userId) {
        List<IMMessage> messages = new ArrayList<IMMessage>();

        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE (" + MessageConstant.TO_USER_ID
                + " =? OR " + MessageConstant.FROM_USER_ID + " = ?) AND " + MessageConstant.TYPE + " = ? OR "
                + MessageConstant.TYPE + " = ?" + " ORDER BY " + MessageConstant.ID + " DESC LIMIT 100";
        String[] selectionArgs = {String.valueOf(userId), String.valueOf(userId),
                String.valueOf(Constant.TYPE_CALL_SENT), String.valueOf(Constant.TYPE_CALL_TO)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    IMMessage message = genMessageFromCursor(cursor);
                    messages.add(message);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return messages;
    }

    // getRecents
    public List<IMMessage> getMessageCallOutByPhoneNumber(String phoneNumber) {
        List<IMMessage> messages = new ArrayList<IMMessage>();

        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE " + MessageConstant.PHONE_NUMBER
                + " =? AND (" + MessageConstant.TYPE + " = ? OR " + MessageConstant.TYPE + " = ? )"
                + " ORDER BY " + MessageConstant.ID + " DESC LIMIT 100";
        String[] selectionArgs = {String.valueOf(phoneNumber), String.valueOf(Constant.TYPE_CALL_OUT),
                String.valueOf(Constant.TYPE_CALL_IN)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    IMMessage message = genMessageFromCursor(cursor);
                    messages.add(message);
                } while (cursor.moveToNext());
            }
            if (!cursor.isClosed()) {
                cursor.close();
            }
        }
        return messages;
    }

    private IMMessage genMessageFromCursor(Cursor cursor) {
        IMMessage message = new IMMessage();
        message.setId(cursor.getInt(0));
        message.setMsgId(cursor.getInt(1));
        message.setConversationId(cursor.getInt(2));
        message.setFromUserId(cursor.getInt(3));
        message.setToUserId(cursor.getInt(4));
        message.setAttachment(cursor.getInt(5));
        message.setDatetime(cursor.getString(6));
        message.setStateDate(cursor.getString(7));
        message.setText(cursor.getString(8));
        message.setState(cursor.getInt(9));
        message.setType(cursor.getInt(10));
        message.setIsRead(cursor.getInt(11));
        message.setPath(cursor.getString(12));
        message.setShortDate(cursor.getString(13));
        message.setLatitude(cursor.getString(14));
        message.setLongitude(cursor.getString(15));
        message.setAddress(cursor.getString(16));
        message.setDuration(cursor.getInt(17));
        message.setStickerCategory(cursor.getInt(18));
        message.setStickerName(cursor.getString(19));
        message.setScheduleTime(cursor.getLong(20));
        message.setStrScheduleTime(cursor.getString(21));
        message.setGroupSendId(cursor.getString(22));
        message.setGroupDiliveryId(cursor.getString(23));
        message.setSenderId(cursor.getInt(24));
        message.setChatType(cursor.getInt(25));
        message.setGroupNumDilivery(cursor.getInt(26));
        message.setIsDownloadFile(cursor.getInt(27));
        message.setFileSize(cursor.getInt(28));
        message.setTextAscii(cursor.getString(29));
        message.setForwardFromId(cursor.getInt(30));
        message.setForwardFromName(cursor.getString(31));
        message.setFileUrl(cursor.getString(32));
        message.setPhoneNumber(cursor.getString(34));
        message.setFullname(cursor.getString(35));
        message.setCreated(cursor.getLong(36));
        message.setBroadcastId(cursor.getInt(37));
//        message.setThumbnailUrl(cursor.getString(37));Ch
//        message.setThumbnail(cursor.getString(38));
        if (message.getText().length() > 24) {
            if (message.getType() == Constant.TYPE_MESSAGE_SENT)
                message.setType(Constant.TYPE_MESSAGE_SENT_L);
            else if (message.getType() == Constant.TYPE_MESSAGE_INCOME)
                message.setType(Constant.TYPE_MESSAGE_INCOME_L);
        }
        return message;
    }

    public List<Conversation> getListBroadcast() {
        List<Conversation> conversations = new ArrayList<Conversation>();
        String query = "SELECT * FROM " + ConversationConstant.TABLE_NAME + " WHERE " + ConversationConstant.CHAT_TYPE + " = " + Constant.CHAT_TYPE_BROADCAST + " ORDER BY "
                + ConversationConstant.DATETIME + " DESC";
//        String[] selectionArgs = {String.valueOf(Constant.CHAT_TYPE_BROADCAST)};
        Cursor cursor = writeDatabase.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Conversation conversation = new Conversation();
                    conversation.setId(cursor.getInt(0));
                    conversation.setUserId(cursor.getInt(1));
                    conversation.setGroupId(cursor.getInt(2));
                    conversation.setRoomId(cursor.getInt(3));
                    conversation.setText(cursor.getString(4));
                    conversation.setDatetime(cursor.getString(5));
                    conversation.setType(cursor.getInt(6));
                    conversation.setChatType(cursor.getInt(7));
                    conversation.setMsgType(cursor.getInt(8));
                    conversation.setShortDate(cursor.getString(9));
                    conversation.setTotalUnread(cursor.getInt(10));
                    conversation.setName(cursor.getString(11));
                    conversation.setAvatar(cursor.getString(12));
                    conversation.setState(cursor.getInt(13));
                    conversation.setModified(cursor.getLong(14));
                    conversation.setModifiedMsg(cursor.getLong(15));
                    conversation.setFavorite(cursor.getInt(16));
                    conversation.setLastMsgId(cursor.getInt(17));
                    conversation.setLastMsgUnread(cursor.getLong(18));
                    conversations.add(conversation);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return conversations;
    }

    /**
     * FILE
     */
    // Save message
    public int updateFile(IMFile file) {
        ContentValues values = new ContentValues();
        values.put(FileConstant.MESSAGE_ID, file.getMsgId());
        values.put(FileConstant.CONVERSATION_ID, file.getConversationId());
        values.put(FileConstant.FROM_USER_ID, file.getFromUserId());
        values.put(FileConstant.TO_USER_ID, file.getToUserId());
        values.put(FileConstant.ATTACHMENT, file.getAttachment());
        values.put(FileConstant.DATETIME, file.getDatetime());
        values.put(FileConstant.TEXT, file.getText());
        values.put(FileConstant.STATE, file.getState());
        values.put(FileConstant.TYPE, file.getType());
        values.put(FileConstant.IS_READ, file.getIsRead());
        values.put(FileConstant.PATH, file.getPath());
        values.put(FileConstant.SHORT_DATE, file.getShortDate());
        values.put(FileConstant.LATITUDE, file.getLatitude());
        values.put(FileConstant.LONGITUDE, file.getLongitude());
        values.put(FileConstant.ADDRESS, file.getAddress());
        values.put(FileConstant.DURATION, file.getDuration());
        values.put(FileConstant.STICKER_CATEGORY, file.getStickerCategory());
        values.put(FileConstant.STICKER_NAME, file.getStickerName());
        values.put(FileConstant.SCHEDULE_TIME, file.getScheduleTime());
        values.put(FileConstant.SCHEDULE_TIME_TEXT, file.getStrScheduleTime());
        values.put(FileConstant.GROUP_SEND_ID, file.getGroupSendId());
        values.put(FileConstant.GROUP_DILIVERY_USERS, file.getGroupDiliveryId());
        values.put(FileConstant.SENDER_ID, file.getSenderId());
        values.put(FileConstant.CHAT_TYPE, file.getChatType());
        values.put(FileConstant.GROUP_NUM_DILIVERY, file.getGroupNumDilivery());
        values.put(FileConstant.IS_DOWNLOAD_FILE, file.getIsDownloadFile());
        values.put(FileConstant.FILE_SIZE, file.getFileSize());
        values.put(FileConstant.TEXT_ASCII, file.getTextAscii());
        values.put(FileConstant.FORWARD_FROM_ID, file.getForwardFromId());
        values.put(FileConstant.FORWARD_FROM_NAME, file.getForwardFromName());
        values.put(FileConstant.FILE_URL, file.getFileUrl());
        values.put(FileConstant.PHONE_NUMBER, file.getPhoneNumber());
        values.put(FileConstant.FULL_NAME, file.getFullname());
        values.put(FileConstant.CREATED, file.getCreated());
        values.put(FileConstant.BROADCAST_ID, file.getBroadcastId());
        int result = writeDatabase.update(FileConstant.TABLE_NAME, values, FileConstant.ID + " = ?",
                new String[]{String.valueOf(file.getId())});
        return result;
    }

    // Save message
    public void insertFiles(List<IMFile> files) {
        try {
            writeDatabase.beginTransaction();
            String sql = "INSERT INTO " + FileConstant.TABLE_NAME + " (" +
                    FileConstant.MESSAGE_ID + "," + FileConstant.CONVERSATION_ID + "," +
                    FileConstant.FROM_USER_ID + "," + FileConstant.TO_USER_ID + "," +
                    FileConstant.DATETIME + "," + FileConstant.TEXT + "," +
                    FileConstant.STATE + "," + FileConstant.TYPE + "," +
                    FileConstant.IS_READ + "," + FileConstant.PATH + "," +
                    FileConstant.SHORT_DATE + "," + FileConstant.LATITUDE + "," +
                    FileConstant.LONGITUDE + "," + FileConstant.ADDRESS + "," +
                    FileConstant.DURATION + "," + FileConstant.STICKER_CATEGORY + "," +
                    FileConstant.STICKER_NAME + "," + FileConstant.SENDER_ID + "," +
                    FileConstant.CHAT_TYPE + "," + FileConstant.IS_DOWNLOAD_FILE + "," +
                    FileConstant.FILE_SIZE + "," + FileConstant.TEXT_ASCII + "," +
                    FileConstant.FILE_URL + "," + FileConstant.FULL_NAME + "," +
                    FileConstant.CREATED + "," + FileConstant.BROADCAST_ID +
//                    "," +
//                    FileConstant.FILE_THUMB_VIDEO + "," +
//                    FileConstant.PATH_THUMB_VIDEO +
                    ") VALUES ( ?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
            SQLiteStatement insert = writeDatabase.compileStatement(sql);
            for (IMFile imFile : files) {
                insert.bindLong(1, imFile.getMsgId());
                insert.bindLong(2, imFile.getConversationId());
                insert.bindLong(3, imFile.getFromUserId());
                insert.bindLong(4, imFile.getToUserId());
                insert.bindString(5, imFile.getDatetime());
                insert.bindString(6, imFile.getText());
                insert.bindLong(7, imFile.getState());
                insert.bindLong(8, imFile.getType());
                insert.bindLong(9, imFile.getIsRead());
                insert.bindString(10, imFile.getPath());
                insert.bindString(11, imFile.getShortDate());
                insert.bindString(12, imFile.getLatitude());
                insert.bindString(13, imFile.getLongitude());
                insert.bindString(14, imFile.getAddress());
                insert.bindDouble(15, imFile.getDuration());
                insert.bindLong(16, imFile.getStickerCategory());
                insert.bindString(17, imFile.getStickerName());
                insert.bindLong(18, imFile.getSenderId());
                insert.bindLong(19, imFile.getChatType());
                insert.bindLong(20, imFile.getIsDownloadFile());
                insert.bindLong(21, imFile.getFileSize());
                insert.bindString(22, imFile.getTextAscii());
                insert.bindString(23, imFile.getFileUrl());
                insert.bindString(24, imFile.getFullname());
                insert.bindLong(25, imFile.getCreated());
                insert.bindLong(26, imFile.getBroadcastId());
                insert.executeInsert();
                insert.clearBindings();
            }
            writeDatabase.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            writeDatabase.endTransaction();
        }
    }

    // Get messages by msgId
    public IMFile getMessageByFileId(int fileId) {
        String query = "SELECT * FROM " + FileConstant.TABLE_NAME + " WHERE " + FileConstant.MESSAGE_ID + " = ? LIMIT 1";
        String[] selectionArgs = {String.valueOf(fileId)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    IMFile file = genFileFromCursor(cursor);
                    if (cursor != null && !cursor.isClosed()) {
                        cursor.close();
                    }
                    return file;
                }
            } finally {
                if (cursor != null && !cursor.isClosed()) {
                    cursor.close();
                }
            }
        }
        return null;
    }

    private IMFile genFileFromCursor(Cursor cursor) {
        IMFile imFile = new IMFile();
        imFile.setId(cursor.getInt(0));
        imFile.setMsgId(cursor.getInt(1));
        imFile.setConversationId(cursor.getInt(2));
        imFile.setFromUserId(cursor.getInt(3));
        imFile.setToUserId(cursor.getInt(4));
        imFile.setAttachment(cursor.getInt(5));
        imFile.setDatetime(cursor.getString(6));
        imFile.setStateDate(cursor.getString(7));
        imFile.setText(cursor.getString(8));
        imFile.setState(cursor.getInt(9));
        imFile.setType(cursor.getInt(10));
        imFile.setIsRead(cursor.getInt(11));
        imFile.setPath(cursor.getString(12));
        imFile.setShortDate(cursor.getString(13));
        imFile.setLatitude(cursor.getString(14));
        imFile.setLongitude(cursor.getString(15));
        imFile.setAddress(cursor.getString(16));
        imFile.setDuration(cursor.getInt(17));
        imFile.setStickerCategory(cursor.getInt(18));
        imFile.setStickerName(cursor.getString(19));
        imFile.setScheduleTime(cursor.getLong(20));
        imFile.setStrScheduleTime(cursor.getString(21));
        imFile.setGroupSendId(cursor.getString(22));
        imFile.setGroupDiliveryId(cursor.getString(23));
        imFile.setSenderId(cursor.getInt(24));
        imFile.setChatType(cursor.getInt(25));
        imFile.setGroupNumDilivery(cursor.getInt(26));
        imFile.setIsDownloadFile(cursor.getInt(27));
        imFile.setFileSize(cursor.getInt(28));
        imFile.setTextAscii(cursor.getString(29));
        imFile.setForwardFromId(cursor.getInt(30));
        imFile.setForwardFromName(cursor.getString(31));
        imFile.setFileUrl(cursor.getString(32));
        imFile.setPhoneNumber(cursor.getString(34));
        imFile.setFullname(cursor.getString(35));
        imFile.setCreated(cursor.getLong(36));
        imFile.setBroadcastId(cursor.getInt(37));
//        message.setThumbnailUrl(cursor.getString(37));Ch
//        message.setThumbnail(cursor.getString(38));
        if (imFile.getText().length() > 24) {
            if (imFile.getType() == Constant.TYPE_MESSAGE_SENT)
                imFile.setType(Constant.TYPE_MESSAGE_SENT_L);
            else if (imFile.getType() == Constant.TYPE_MESSAGE_INCOME)
                imFile.setType(Constant.TYPE_MESSAGE_INCOME_L);
        }
        return imFile;
    }

    public List<IMFile> getAllFile() {
        Map<Integer, IMFile> mapFiles = new HashMap<>();
        String query = "SELECT * FROM " + FileConstant.TABLE_NAME + " WHERE " +
                FileConstant.TYPE + " =? OR " + FileConstant.TYPE + " =? OR " +
                FileConstant.TYPE + " =? OR " + FileConstant.TYPE + " =? OR " +
                FileConstant.TYPE + " =? OR " + FileConstant.TYPE + " =? OR " +
                FileConstant.TYPE + " =? OR " + FileConstant.TYPE + " =? OR " +
                FileConstant.TYPE + " =? OR " + FileConstant.TYPE + " =?";
        String[] selectionArgs = {
                String.valueOf(Constant.TYPE_FILE_INCOME), String.valueOf(Constant.TYPE_FILE_SENT),
                String.valueOf(Constant.TYPE_PICTURE_INCOME), String.valueOf(Constant.TYPE_PICTURE_URL),
                String.valueOf(Constant.TYPE_PICTURE_SENT), String.valueOf(Constant.TYPE_AUDIO_INCOME),
                String.valueOf(Constant.TYPE_AUDIO_URL), String.valueOf(Constant.TYPE_AUDIO_SENT)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    IMFile imFile = genFileFromCursor(cursor);
                    if (imFile.getType() == Constant.TYPE_PICTURE_SENT || imFile.getType() == Constant.TYPE_PICTURE_INCOME || imFile.getType() == Constant.TYPE_PICTURE_URL) {
                        imFile.setFileType(IMMessage.FILE_TYPE_IMAGE);
                    } else if (imFile.getType() == Constant.TYPE_AUDIO_SENT || imFile.getType() == Constant.TYPE_AUDIO_INCOME || imFile.getType() == Constant.TYPE_AUDIO_URL) {
                        imFile.setFileType(IMMessage.FILE_TYPE_AUDIO);
                    } else if (imFile.getType() == Constant.TYPE_FILE_INCOME || imFile.getType() == Constant.TYPE_FILE_SENT) {
//                            || message.getType() == Constant.TYPE_VIDEO_SEND || message.getType() == Constant.TYPE_VIDEO_INCOME) {
                        imFile.setFileType(IMMessage.FILE_TYPE_FILE);
                        //check duoi
                        String[] strs = imFile.getText().split("\\.");
                        if (strs.length > 1) {
                            String strType = strs[strs.length - 1];
                            if (strType.equals("jpg") || strType.equals("jpeg") || strType.equals("png")) {
                                imFile.setFileType(IMMessage.FILE_TYPE_IMAGE);
                            }
                        }
                    }
                    mapFiles.put(imFile.getMsgId(), imFile);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }

        List<IMMessage> messageFiles = getAllMessageFile();

        //merge 2 thang voi nhau
        for (IMMessage message : messageFiles) {
            if (!mapFiles.containsKey(message.getMsgId())) {
                IMFile imFile = new IMFile();
                imFile.setId(message.getId());
                imFile.setMsgId(message.getMsgId());
                imFile.setConversationId(message.getConversationId());
                imFile.setFromUserId(message.getFromUserId());
                imFile.setToUserId(message.getToUserId());
                imFile.setAttachment(message.getAttachment());
                imFile.setDatetime(message.getDatetime());
                imFile.setStateDate(message.getStateDate());
                imFile.setText(message.getText());
                imFile.setState(message.getState());
                imFile.setType(message.getType());
                imFile.setIsRead(message.getIsRead());
                imFile.setPath(message.getPath());
                imFile.setShortDate(message.getShortDate());
                imFile.setLatitude(message.getLatitude());
                imFile.setLongitude(message.getLongitude());
                imFile.setAddress(message.getAddress());
                imFile.setDuration(message.getDuration());
                imFile.setStickerCategory(message.getStickerCategory());
                imFile.setStickerName(message.getStickerName());
                imFile.setScheduleTime(message.getScheduleTime());
                imFile.setStrScheduleTime(message.getStrScheduleTime());
                imFile.setGroupSendId(message.getGroupSendId());
                imFile.setGroupDiliveryId(message.getGroupDiliveryId());
                imFile.setSenderId(message.getSenderId());
                imFile.setChatType(message.getChatType());
                imFile.setGroupNumDilivery(message.getGroupNumDilivery());
                imFile.setIsDownloadFile(message.getIsDownloadFile());
                imFile.setFileSize(message.getFileSize());
                imFile.setTextAscii(message.getTextAscii());
                imFile.setForwardFromId(message.getForwardFromId());
                imFile.setForwardFromName(message.getForwardFromName());
                imFile.setFileUrl(message.getFileUrl());
                imFile.setPhoneNumber(message.getPhoneNumber());
                imFile.setFullname(message.getFullname());
                imFile.setCreated(message.getCreated());
                imFile.setBroadcastId(message.getBroadcastId());
                mapFiles.put(imFile.getMsgId(), imFile);
            }
        }

        List<IMFile> listReturn = new ArrayList<>(mapFiles.values());

        //sort
        listReturn = Utils.sortFile(listReturn);

        return listReturn;
    }

    public List<IMMessage> getAllMessageFile() {
        List<IMMessage> messages = new ArrayList<>();
        String query = "SELECT * FROM " + MessageConstant.TABLE_NAME + " WHERE " +
                MessageConstant.TYPE + " =? OR " + MessageConstant.TYPE + " =? OR " +
                MessageConstant.TYPE + " =? OR " + MessageConstant.TYPE + " =? OR " +
                MessageConstant.TYPE + " =? OR " + MessageConstant.TYPE + " =? OR " +
                MessageConstant.TYPE + " =? OR " + MessageConstant.TYPE + " =? OR " +
                MessageConstant.TYPE + " =? OR " + MessageConstant.TYPE + " =? ORDER BY " + MessageConstant.CREATED
                + " DESC";
        String[] selectionArgs = {
                String.valueOf(Constant.TYPE_FILE_INCOME), String.valueOf(Constant.TYPE_FILE_SENT),
                String.valueOf(Constant.TYPE_PICTURE_INCOME), String.valueOf(Constant.TYPE_PICTURE_URL),
                String.valueOf(Constant.TYPE_PICTURE_SENT), String.valueOf(Constant.TYPE_AUDIO_INCOME),
                String.valueOf(Constant.TYPE_AUDIO_URL), String.valueOf(Constant.TYPE_AUDIO_SENT)};
        Cursor cursor = writeDatabase.rawQuery(query, selectionArgs);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    IMMessage message = genMessageFromCursor(cursor);
                    if (message.getType() == Constant.TYPE_PICTURE_SENT || message.getType() == Constant.TYPE_PICTURE_INCOME || message.getType() == Constant.TYPE_PICTURE_URL) {
                        message.setFileType(IMMessage.FILE_TYPE_IMAGE);
                    } else if (message.getType() == Constant.TYPE_AUDIO_SENT || message.getType() == Constant.TYPE_AUDIO_INCOME || message.getType() == Constant.TYPE_AUDIO_URL) {
                        message.setFileType(IMMessage.FILE_TYPE_AUDIO);
                    } else if (message.getType() == Constant.TYPE_FILE_INCOME || message.getType() == Constant.TYPE_FILE_SENT) {
//                            || message.getType() == Constant.TYPE_VIDEO_SEND || message.getType() == Constant.TYPE_VIDEO_INCOME) {
                        message.setFileType(IMMessage.FILE_TYPE_FILE);
                        //check duoi
                        String[] strs = message.getText().split("\\.");
                        if (strs.length > 1) {
                            String strType = strs[strs.length - 1];
                            if (strType.equals("jpg") || strType.equals("jpeg") || strType.equals("png")) {
                                message.setFileType(IMMessage.FILE_TYPE_IMAGE);
                            }
                        }
                    }
                    messages.add(message);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return messages;
    }

    public int updateFileDownloadState(IMFile imMessage) {
        ContentValues values = new ContentValues();
        values.put(FileConstant.IS_DOWNLOAD_FILE, imMessage.getIsDownloadFile());
        values.put(FileConstant.PATH, imMessage.getPath());

        // updating row
        int result = writeDatabase.update(FileConstant.TABLE_NAME, values, FileConstant.ID + " = ?",
                new String[]{String.valueOf(imMessage.getId())});
        return result;
    }

    public long getNewestFileTimeFromDb() {
        long minTime = 0;
        String query = "SELECt MAX(" + FileConstant.CREATED + ") FROM " + FileConstant.TABLE_NAME;
        Cursor cursor = writeDatabase.rawQuery(query, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                minTime = cursor.getLong(0);
            }

            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        return minTime;
    }
}
