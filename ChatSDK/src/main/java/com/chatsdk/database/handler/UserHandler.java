package com.chatsdk.database.handler;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.chatsdk.database.constant.BlockConstant;
import com.chatsdk.database.constant.BroadcastConstant;
import com.chatsdk.database.constant.ContactConstant;
import com.chatsdk.database.constant.GroupConstant;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Group;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class UserHandler extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "azUserDb.db";
    private static final int DATABASE_VERSION = 3;

    private static UserHandler mUserHandler;
    private SQLiteDatabase writeDatabase;

    public static UserHandler getInstance(Context context) {
        if (mUserHandler == null) {
            synchronized (UserHandler.class) {
                mUserHandler = new UserHandler(context);
            }
        }
        return mUserHandler;
    }

    public UserHandler(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);

        writeDatabase = getWritableDatabase();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createAllTable(db);
    }

    public void createAllTable(SQLiteDatabase db) {
        try {
            db.execSQL(BlockConstant.CREATE_TABLE);
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            db.execSQL(GroupConstant.CREATE_TABLE);
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            db.execSQL(ContactConstant.CREATE_TABLE);
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            db.execSQL(BroadcastConstant.CREATE_TABLE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            if (newVersion == 2 && oldVersion == 1) {
                db.execSQL(BroadcastConstant.CREATE_TABLE);
                db.execSQL("ALTER TABLE " + GroupConstant.TABLE_NAME + " ADD COLUMN " + GroupConstant.PUBLIC_CHAT + " INTEGER DEFAULT 0");
                db.execSQL("ALTER TABLE " + GroupConstant.TABLE_NAME + " ADD COLUMN " + GroupConstant.COUNT_MEMBER + " INTEGER DEFAULT 0");
            }
            if (newVersion == 3) {
                db.execSQL("ALTER TABLE " + GroupConstant.TABLE_NAME + " ADD COLUMN " + GroupConstant.TAG + " TEXT");
            }
//            else if (newVersion == 3) {
//                if (oldVersion == 1) {
//                    db.execSQL(ConversationConstant.CREATE_TABLE);//sua doi conversation
//                }
//                db.execSQL("ALTER TABLE " + GroupConstant.TABLE_NAME + " ADD COLUMN " + GroupConstant.PUBLIC_CHAT + " INTEGER DEFAULT 0");
//            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void clearData() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL(BlockConstant.DELETE_TABLE);
        db.execSQL(GroupConstant.DELETE_TABLE);
        db.execSQL(ContactConstant.DELETE_TABLE);
        db.execSQL(BroadcastConstant.DELETE_TABLE);
    }

    public void insertOrUpdateBlock(AzContact contact) {
        try {
            if (getBlockByUserId(contact.getUserId()) != null) {
                updateBlock(contact);
            } else {
                insertBlock(contact);
            }
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
    }

    public void insertBlock(AzContact contact) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(BlockConstant.USER_ID, contact.getUserId());
            String name = contact.getName();

            values.put(BlockConstant.NAME, name);
            if (contact.getAvatar() != null && !contact.getAvatar().equals(""))
                values.put(BlockConstant.AVATAR_SMALL, contact.getAvatar());
            values.put(BlockConstant.BLOCK_TYPE, contact.getBlockType());
            db.insert(BlockConstant.TABLE_NAME, null, values);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void removeBlock(AzContact contact) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            int userId = contact.getUserId();
            String selection = BlockConstant.USER_ID + "=?";
            String[] selectionArgs = {String.valueOf(userId)};
            ContentValues values = new ContentValues();
            values.put(BlockConstant.USER_ID, contact.getUserId());
            String name = contact.getName();

            values.put(BlockConstant.NAME, name);
            if (contact.getAvatar() != null && !contact.getAvatar().equals(""))
                values.put(BlockConstant.AVATAR_SMALL, contact.getAvatar());
            values.put(BlockConstant.BLOCK_TYPE, AzContact.TYPE_UNBLOCK);
            db.update(BlockConstant.TABLE_NAME, values, selection, selectionArgs);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateBlock(AzContact contact) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            int userId = contact.getUserId();
            String selection = BlockConstant.USER_ID + "=?";
            String[] selectionArgs = {String.valueOf(userId)};
            ContentValues values = new ContentValues();
            values.put(BlockConstant.USER_ID, contact.getUserId());
            String name = contact.getName();

            values.put(BlockConstant.NAME, name);
            if (contact.getAvatar() != null && !contact.getAvatar().equals(""))
                values.put(BlockConstant.AVATAR_SMALL, contact.getAvatar());
            values.put(BlockConstant.BLOCK_TYPE, contact.getBlockType());
            db.update(BlockConstant.TABLE_NAME, values, selection, selectionArgs);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public AzContact getBlockByUserId(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = BlockConstant.USER_ID + "=?";
        String[] selectionArgs = {String.valueOf(userId)};
        Cursor cursor = db.query(BlockConstant.TABLE_NAME, null, selection, selectionArgs, null, null, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                String name = cursor.getString(cursor.getColumnIndexOrThrow(BlockConstant.NAME));
                String avatar = cursor.getString(cursor.getColumnIndexOrThrow(BlockConstant.AVATAR_SMALL));
                int blockType = cursor.getInt(cursor.getColumnIndexOrThrow(BlockConstant.BLOCK_TYPE));
                if (!cursor.isClosed())
                    cursor.close();
                AzContact contact = new AzContact();
                contact.setUserId(userId);
                contact.setName(name);
                contact.setAvatar(avatar);
                contact.setBlockType(blockType);
                return contact;
            }
        }
        return null;
    }

    public int getBlockType(int userId) {
        AzContact contact = getBlockByUserId(userId);
        if (contact != null) {
            return contact.getBlockType();
        } else {
            return AzContact.TYPE_AVAILABLE;
        }
    }

    /**
     * @return
     */
    public Group getGroupByGroupId(int groupId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = GroupConstant.GROUP_ID + " = ?";
        String[] selectionArgs = {String.valueOf(groupId)};

        Cursor cursor = db.query(GroupConstant.TABLE_NAME, null, selection, selectionArgs, null, null, null);
        try {
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    Group group = new Group();
                    group.setGroupId(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.GROUP_ID)));
                    group.setGroupName(cursor.getString(cursor.getColumnIndexOrThrow(GroupConstant.NAME)));
                    group.setAdminId(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.ADMIN_ID)));
                    group.setAvatarSmall(cursor.getString(cursor.getColumnIndexOrThrow(GroupConstant.AVATAR_SMALL)));
                    group.setStringUsers(cursor.getString(cursor.getColumnIndexOrThrow(GroupConstant.STR_USER)));
                    group.setMemberOfGroup(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.MEMBER_OF_GROUP)));
                    group.setIsGetGroupInfo(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.IS_GET_GROUP_INFO)));
                    group.setPublicChat(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.PUBLIC_CHAT)));
                    group.setCount(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.COUNT_MEMBER)));
                    group.setTag(cursor.getString(cursor.getColumnIndexOrThrow(GroupConstant.TAG)));
                    if (!cursor.isClosed()) {
                        cursor.close();
                    }
                    return group;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        if (!cursor.isClosed()) {
            cursor.close();
        }
        return null;
    }

    // Delete Group
    public void deleteGroupByGroupId(int groupId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = GroupConstant.GROUP_ID + " = ?";
        String[] selectionArgs = {String.valueOf(groupId)};
        db.delete(GroupConstant.TABLE_NAME, selection, selectionArgs);
    }

    // Leave Group
    public void leaveGroup(Group group) {
        SQLiteDatabase db = this.getWritableDatabase();
        int groupId = group.getGroupId();
        String selection = GroupConstant.GROUP_ID + " = ?";
        String[] selectionArgs = {String.valueOf(groupId)};
        ContentValues values = new ContentValues();
        values.put(GroupConstant.NAME, group.getGroupName());
        values.put(GroupConstant.ADMIN_ID, group.getAdminId());
        values.put(GroupConstant.AVATAR_SMALL, group.getAvatarSmall());
        values.put(GroupConstant.STR_USER, group.getStringUsers());
        values.put(GroupConstant.MEMBER_OF_GROUP, Group.IS_LEAVE);
        values.put(GroupConstant.IS_GET_GROUP_INFO, group.getIsGetGroupInfo());
        values.put(GroupConstant.PUBLIC_CHAT, group.getPublicChat());
        values.put(GroupConstant.COUNT_MEMBER, group.getCount());
        values.put(GroupConstant.TAG, group.getTag());
        db.update(GroupConstant.TABLE_NAME, values, selection, selectionArgs);
    }

    public void insertGroup(Group group) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(GroupConstant.GROUP_ID, group.getGroupId());
        values.put(GroupConstant.NAME, group.getGroupName());
        values.put(GroupConstant.ADMIN_ID, group.getAdminId());
        values.put(GroupConstant.AVATAR_SMALL, group.getAvatarSmall());
        values.put(GroupConstant.AVATAR_SMALL, group.getAvatarSmall());
        values.put(GroupConstant.STR_USER, group.getStringUsers());
        values.put(GroupConstant.MEMBER_OF_GROUP, group.getMemberOfGroup());
        values.put(GroupConstant.IS_GET_GROUP_INFO, group.getIsGetGroupInfo());
        values.put(GroupConstant.PUBLIC_CHAT, group.getPublicChat());
        values.put(GroupConstant.COUNT_MEMBER, group.getCount());
        values.put(GroupConstant.TAG, group.getTag());
        db.insert(GroupConstant.TABLE_NAME, null, values);
    }

    public void updateGroup(Group group) {
        SQLiteDatabase db = this.getWritableDatabase();
        int groupId = group.getGroupId();
        String selection = GroupConstant.GROUP_ID + " = ?";
        String[] selectionArgs = {String.valueOf(groupId)};
        ContentValues values = new ContentValues();
        values.put(GroupConstant.NAME, group.getGroupName());
        values.put(GroupConstant.ADMIN_ID, group.getAdminId());
        values.put(GroupConstant.AVATAR_SMALL, group.getAvatarSmall());
        values.put(GroupConstant.STR_USER, group.getStringUsers());
        values.put(GroupConstant.MEMBER_OF_GROUP, group.getMemberOfGroup());
        values.put(GroupConstant.IS_GET_GROUP_INFO, group.getIsGetGroupInfo());
        values.put(GroupConstant.PUBLIC_CHAT, group.getPublicChat());
        values.put(GroupConstant.COUNT_MEMBER, group.getCount());
        values.put(GroupConstant.TAG, group.getTag());
        db.update(GroupConstant.TABLE_NAME, values, selection, selectionArgs);
    }// Get all contacts

    public List<Group> getAllGroupPrivateContainMe() {
        List<Group> groups = new ArrayList<Group>();
        String selection = GroupConstant.MEMBER_OF_GROUP + " = ? AND " + GroupConstant.PUBLIC_CHAT + " =0 ";
        String[] selectionArgs = {String.valueOf(Group.IS_MEMBER)};
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(GroupConstant.TABLE_NAME, null, selection, selectionArgs, null, null, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Group group = new Group();
                    group.setGroupId(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.GROUP_ID)));
                    group.setGroupName(cursor.getString(cursor.getColumnIndexOrThrow(GroupConstant.NAME)));
                    group.setAdminId(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.ADMIN_ID)));
                    group.setAvatarSmall(cursor.getString(cursor.getColumnIndexOrThrow(GroupConstant.AVATAR_SMALL)));
                    group.setStringUsers(cursor.getString(cursor.getColumnIndexOrThrow(GroupConstant.STR_USER)));
                    group.setMemberOfGroup(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.MEMBER_OF_GROUP)));
                    group.setIsGetGroupInfo(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.IS_GET_GROUP_INFO)));
                    group.setPublicChat(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.PUBLIC_CHAT)));
                    group.setCount(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.COUNT_MEMBER)));
                    group.setTag(cursor.getString(cursor.getColumnIndexOrThrow(GroupConstant.TAG)));
                    groups.add(group);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        Collections.sort(groups, new Comparator<Group>() {

            @Override
            public int compare(Group lhs, Group rhs) {
                String name1 = lhs.getGroupName();
                if (name1 != null && name1.trim().length() > 0) {
                    name1 = name1.trim();
                }
                if (name1 == null) {
                    name1 = "";
                }
                name1 = name1.toLowerCase();

                String name2 = rhs.getGroupName();
                if (name2 != null && name2.trim().length() > 0) {
                    name2 = name2.trim();
                }
                if (name2 == null) {
                    name2 = "";
                }
                name2 = name2.toLowerCase();
                return name1.compareTo(name2);
            }
        });
        return groups;
    }

    public List<Group> getAllGroupPublic() {
        List<Group> groups = new ArrayList<Group>();
        String selection = GroupConstant.PUBLIC_CHAT + " =1 ";
        String[] selectionArgs = {};
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(GroupConstant.TABLE_NAME, null, selection, selectionArgs, null, null, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Group group = new Group();
                    group.setGroupId(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.GROUP_ID)));
                    group.setGroupName(cursor.getString(cursor.getColumnIndexOrThrow(GroupConstant.NAME)));
                    group.setAdminId(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.ADMIN_ID)));
                    group.setAvatarSmall(cursor.getString(cursor.getColumnIndexOrThrow(GroupConstant.AVATAR_SMALL)));
                    group.setStringUsers(cursor.getString(cursor.getColumnIndexOrThrow(GroupConstant.STR_USER)));
                    group.setMemberOfGroup(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.MEMBER_OF_GROUP)));
                    group.setIsGetGroupInfo(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.IS_GET_GROUP_INFO)));
                    group.setPublicChat(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.PUBLIC_CHAT)));
                    group.setCount(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.COUNT_MEMBER)));
                    group.setTag(cursor.getString(cursor.getColumnIndexOrThrow(GroupConstant.TAG)));
                    groups.add(group);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        Collections.sort(groups, new Comparator<Group>() {

            @Override
            public int compare(Group lhs, Group rhs) {
                String name1 = lhs.getGroupName();
                if (name1 != null && name1.trim().length() > 0) {
                    name1 = name1.trim();
                }
                if (name1 == null) {
                    name1 = "";
                }
                name1 = name1.toLowerCase();

                String name2 = rhs.getGroupName();
                if (name2 != null && name2.trim().length() > 0) {
                    name2 = name2.trim();
                }
                if (name2 == null) {
                    name2 = "";
                }
                name2 = name2.toLowerCase();
                return name1.compareTo(name2);
            }
        });
        return groups;
    }

    public List<Group> getAllGroupPublicContainMe() {
        List<Group> groups = new ArrayList<Group>();
        String selection = GroupConstant.PUBLIC_CHAT + " =1 AND " + GroupConstant.MEMBER_OF_GROUP + " = ?";
        String[] selectionArgs = {String.valueOf(Group.IS_MEMBER)};
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(GroupConstant.TABLE_NAME, null, selection, selectionArgs, null, null, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Group group = new Group();
                    group.setGroupId(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.GROUP_ID)));
                    group.setGroupName(cursor.getString(cursor.getColumnIndexOrThrow(GroupConstant.NAME)));
                    group.setAdminId(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.ADMIN_ID)));
                    group.setAvatarSmall(cursor.getString(cursor.getColumnIndexOrThrow(GroupConstant.AVATAR_SMALL)));
                    group.setStringUsers(cursor.getString(cursor.getColumnIndexOrThrow(GroupConstant.STR_USER)));
                    group.setMemberOfGroup(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.MEMBER_OF_GROUP)));
                    group.setIsGetGroupInfo(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.IS_GET_GROUP_INFO)));
                    group.setPublicChat(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.PUBLIC_CHAT)));
                    group.setCount(cursor.getInt(cursor.getColumnIndexOrThrow(GroupConstant.COUNT_MEMBER)));
                    group.setTag(cursor.getString(cursor.getColumnIndexOrThrow(GroupConstant.TAG)));

                    groups.add(group);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        Collections.sort(groups, new Comparator<Group>() {

            @Override
            public int compare(Group lhs, Group rhs) {
                String name1 = lhs.getGroupName();
                if (name1 != null && name1.trim().length() > 0) {
                    name1 = name1.trim();
                }
                if (name1 == null) {
                    name1 = "";
                }
                name1 = name1.toLowerCase();

                String name2 = rhs.getGroupName();
                if (name2 != null && name2.trim().length() > 0) {
                    name2 = name2.trim();
                }
                if (name2 == null) {
                    name2 = "";
                }
                name2 = name2.toLowerCase();
                return name1.compareTo(name2);
            }
        });
        return groups;
    }

    // getAllUserByGroupId
    public List<AzContact> getAllUserByGroupId(int groupId) {
        Group group = getGroupByGroupId(groupId);
        List<AzContact> users = new ArrayList<AzContact>();
        users = group.getUsers();
        Collections.sort(users, new Comparator<AzContact>() {

            @Override
            public int compare(AzContact lhs, AzContact rhs) {
                String name1 = lhs.getName();
                if (name1 != null && name1.trim().length() > 0) {
                    name1 = name1.trim();
                }
                if (name1 == null) {
                    name1 = "";
                }
                name1 = name1.toLowerCase();

                String name2 = rhs.getName();
                if (name2 != null && name2.trim().length() > 0) {
                    name2 = name2.trim();
                }
                if (name2 == null) {
                    name2 = "";
                }
                name2 = name2.toLowerCase();
                return name1.compareTo(name2);
            }
        });
        return users;
    }

    // Add contact
    public void insertContact(AzContact contact) {
        ContentValues values = new ContentValues();
        values.put(ContactConstant.USER_ID, contact.getUserId());
        values.put(ContactConstant.APP_USER_ID, contact.getAzStackUserId());
        values.put(ContactConstant.NAME, contact.getName());
        values.put(ContactConstant.NAME_ASCII, contact.getName());
        values.put(ContactConstant.AVATAR, contact.getAvatar());
        values.put(ContactConstant.BLOCK_TYPE, contact.getBlockType());
        writeDatabase.insert(ContactConstant.TABLE_NAME, null, values);
    }

    public AzContact getContactByAzStackUserId(String appUserId) {
        if (appUserId == null)
            return null;
        String selection = ContactConstant.APP_USER_ID + " = ?";
        String[] selectionArgs = {appUserId};
        Cursor cursor = writeDatabase.query(ContactConstant.TABLE_NAME, null, selection, selectionArgs, null, null,
                null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                AzContact contact = new AzContact();
                contact.setId(cursor.getInt(0));
                contact.setUserId(cursor.getInt(1));
                contact.setAzStackUserId(cursor.getString(2));
                contact.setName(cursor.getString(3));
                contact.setNameAscii(cursor.getString(4));
                contact.setAvatar(cursor.getString(5));
                contact.setBlockType(cursor.getInt(6));

                if (!cursor.isClosed()) {
                    cursor.close();
                }
                return contact;
            }
        }
        return null;
    }

    // Get contact by user id
    public AzContact getContactByUserId(int userId) {
        AzContact contact = null;
        String selection = ContactConstant.USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};
        Cursor cursor = writeDatabase.query(ContactConstant.TABLE_NAME, null, selection, selectionArgs, null, null,
                null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                contact = new AzContact();
                contact.setId(cursor.getInt(0));
                contact.setUserId(cursor.getInt(1));
                contact.setAzStackUserId(cursor.getString(2));
                contact.setName(cursor.getString(3));
                contact.setNameAscii(cursor.getString(4));
                contact.setAvatar(cursor.getString(5));
                contact.setBlockType(cursor.getInt(6));
            }
            if (!cursor.isClosed()) {
                cursor.close();
            }
        }
        return contact;
    }

    // Update contact
    public void updateContact(AzContact contact) {
        int userId = contact.getUserId();
        String selection = ContactConstant.USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};
        ContentValues values = new ContentValues();
        values.put(ContactConstant.USER_ID, contact.getUserId());
        values.put(ContactConstant.APP_USER_ID, contact.getAzStackUserId());
        values.put(ContactConstant.NAME, contact.getName());
        values.put(ContactConstant.NAME_ASCII, contact.getName());
        values.put(ContactConstant.AVATAR, contact.getAvatar());
        values.put(ContactConstant.BLOCK_TYPE, contact.getBlockType());
        writeDatabase.update(ContactConstant.TABLE_NAME, values, selection, selectionArgs);
    }

    // Broadcast
    public Group getBroadcastByBroadcastId(int broadcastId) {
        Group group = null;
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = BroadcastConstant.BROADCAST_ID + " = ?";
        String[] selectionArgs = {String.valueOf(broadcastId)};

        Cursor cursor = db.query(BroadcastConstant.TABLE_NAME, null, selection, selectionArgs, null, null, null);
        try {
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    group = new Group();
                    group.setGroupId(cursor.getInt(cursor.getColumnIndexOrThrow(BroadcastConstant.BROADCAST_ID)));
                    group.setGroupName(cursor.getString(cursor.getColumnIndexOrThrow(BroadcastConstant.NAME)));
                    group.setAdminId(cursor.getInt(cursor.getColumnIndexOrThrow(BroadcastConstant.ADMIN_ID)));
                    group.setAvatarSmall(cursor.getString(cursor.getColumnIndexOrThrow(BroadcastConstant.AVATAR_SMALL)));
                    group.setStringUsers(cursor.getString(cursor.getColumnIndexOrThrow(BroadcastConstant.STR_USER)));
                    group.setMemberOfGroup(cursor.getInt(cursor.getColumnIndexOrThrow(BroadcastConstant.MEMBER_OF_BROADCAST)));
                    group.setIsGetGroupInfo(cursor.getInt(cursor.getColumnIndexOrThrow(BroadcastConstant.IS_GET_BROADCAST_INFO)));
                }
                if (!cursor.isClosed()) {
                    cursor.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        if (!cursor.isClosed()) {
            cursor.close();
        }
        return group;
    }

    public List<Group> getAllBroadcastContainMe() {
        List<Group> groups = new ArrayList<Group>();
        String selection = BroadcastConstant.MEMBER_OF_BROADCAST + " = ?";
        String[] selectionArgs = {String.valueOf(Group.IS_MEMBER)};
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(BroadcastConstant.TABLE_NAME, null, selection, selectionArgs, null, null, null);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Group group = new Group();
                    group.setGroupId(cursor.getInt(cursor.getColumnIndexOrThrow(BroadcastConstant.BROADCAST_ID)));
                    group.setGroupName(cursor.getString(cursor.getColumnIndexOrThrow(BroadcastConstant.NAME)));
                    group.setAdminId(cursor.getInt(cursor.getColumnIndexOrThrow(BroadcastConstant.ADMIN_ID)));
                    group.setAvatarSmall(cursor.getString(cursor.getColumnIndexOrThrow(BroadcastConstant.AVATAR_SMALL)));
                    group.setStringUsers(cursor.getString(cursor.getColumnIndexOrThrow(BroadcastConstant.STR_USER)));
                    group.setMemberOfGroup(cursor.getInt(cursor.getColumnIndexOrThrow(BroadcastConstant.MEMBER_OF_BROADCAST)));
                    group.setIsGetGroupInfo(cursor.getInt(cursor.getColumnIndexOrThrow(BroadcastConstant.IS_GET_BROADCAST_INFO)));
                    groups.add(group);
                } while (cursor.moveToNext());
            }
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        Collections.sort(groups, new Comparator<Group>() {

            @Override
            public int compare(Group lhs, Group rhs) {
                String name1 = lhs.getGroupName();
                if (name1 != null && name1.trim().length() > 0) {
                    name1 = name1.trim();
                }
                if (name1 == null) {
                    name1 = "";
                }
                name1 = name1.toLowerCase();

                String name2 = rhs.getGroupName();
                if (name2 != null && name2.trim().length() > 0) {
                    name2 = name2.trim();
                }
                if (name2 == null) {
                    name2 = "";
                }
                name2 = name2.toLowerCase();
                return name1.compareTo(name2);
            }
        });
        return groups;
    }

    public void insertBroadcast(Group group) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(BroadcastConstant.BROADCAST_ID, group.getGroupId());
        values.put(BroadcastConstant.NAME, group.getGroupName());
        values.put(BroadcastConstant.ADMIN_ID, group.getAdminId());
        values.put(BroadcastConstant.AVATAR_SMALL, group.getAvatarSmall());
        values.put(BroadcastConstant.AVATAR_SMALL, group.getAvatarSmall());
        values.put(BroadcastConstant.STR_USER, group.getStringUsers());
        values.put(BroadcastConstant.IS_GET_BROADCAST_INFO, group.getIsGetGroupInfo());
        values.put(BroadcastConstant.MEMBER_OF_BROADCAST, group.getMemberOfGroup());
        db.insert(BroadcastConstant.TABLE_NAME, null, values);
    }

    public void updateBroadcast(Group group) {
        SQLiteDatabase db = this.getWritableDatabase();
        int groupId = group.getGroupId();
        String selection = BroadcastConstant.BROADCAST_ID + " = ?";
        String[] selectionArgs = {String.valueOf(groupId)};
        ContentValues values = new ContentValues();
        values.put(BroadcastConstant.NAME, group.getGroupName());
        values.put(BroadcastConstant.ADMIN_ID, group.getAdminId());
        values.put(BroadcastConstant.AVATAR_SMALL, group.getAvatarSmall());
        values.put(BroadcastConstant.STR_USER, group.getStringUsers());
        values.put(BroadcastConstant.MEMBER_OF_BROADCAST, group.getMemberOfGroup());
        values.put(BroadcastConstant.IS_GET_BROADCAST_INFO, group.getIsGetGroupInfo());
        db.update(BroadcastConstant.TABLE_NAME, values, selection, selectionArgs);
    }

    public List<AzContact> getAllUserByBroadcastId(int groupId) {
        Group group = getBroadcastByBroadcastId(groupId);
        List<AzContact> users = new ArrayList<AzContact>();
        users = group.getUsers();
        Collections.sort(users, new Comparator<AzContact>() {

            @Override
            public int compare(AzContact lhs, AzContact rhs) {
                String name1 = lhs.getName();
                if (name1 != null && name1.trim().length() > 0) {
                    name1 = name1.trim();
                }
                if (name1 == null) {
                    name1 = "";
                }
                name1 = name1.toLowerCase();

                String name2 = rhs.getName();
                if (name2 != null && name2.trim().length() > 0) {
                    name2 = name2.trim();
                }
                if (name2 == null) {
                    name2 = "";
                }
                name2 = name2.toLowerCase();
                return name1.compareTo(name2);
            }
        });
        return users;
    }

    public void deleteBroadcastByBroadcastId(int broadcastId) {
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = BroadcastConstant.BROADCAST_ID + " = ?";
        String[] selectionArgs = {String.valueOf(broadcastId)};
        db.delete(BroadcastConstant.TABLE_NAME, selection, selectionArgs);
    }
}
