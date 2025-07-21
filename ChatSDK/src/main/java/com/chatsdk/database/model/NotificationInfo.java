package com.chatsdk.database.model;

import android.content.Intent;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by tantn on 3/11/2016.
 */
public class NotificationInfo {
    public String title;
    public List<String> contents = new ArrayList<>();
    public String sum;
    public String ticker;
    public String time;
    public Intent intent;
    public int totalMessageUnread;
    public int numContact = 0;
    public AzContact oneContact;
}
