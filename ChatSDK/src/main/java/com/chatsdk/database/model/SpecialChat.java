package com.chatsdk.database.model;

/**
 * Created by tantn on 5/12/2016.
 */
public class SpecialChat {
    public String title;
    public int type;
    public int typeTitle;
    public Conversation conversation;
    public Group group;
    public int countRequest;

    public static final int SPECIAL_TYPE_BROADCAST = 0;
    public static final int SPECIAL_TYPE_PUBLIC_CHAT = 1;
    public static final int SPECIAL_TYPE_FAVORITE_CHAT = 2;
    public static final int SPECIAL_TYPE_LIVE_SUPPORT = 4;
    public static final int SPECIAL_TYPE_TITLE = 3;
}
