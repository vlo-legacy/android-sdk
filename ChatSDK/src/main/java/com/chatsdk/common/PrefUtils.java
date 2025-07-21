package com.chatsdk.common;

import android.content.SharedPreferences.Editor;

public class PrefUtils {

    public static int getInt(String key, int defValue) {
        if (Common.preferences != null) {
            return Common.preferences.getInt(key, defValue);
        } else {
            return defValue;
        }
    }

    public static String getString(String key, String defValue) {
        if (Common.preferences != null) {
            return Common.preferences.getString(key, defValue);
        } else {
            return defValue;
        }
    }

    public static void putInt(String key, int defValue) {
        if (Common.preferences != null) {
            Editor editor = Common.preferences.edit();
            editor.putInt(key, defValue);
            editor.commit();
        }
    }

    public static void putString(String key, String defValue) {
        if (Common.preferences != null) {
            Editor editor = Common.preferences.edit();
            editor.putString(key, defValue);
            editor.commit();
        }
    }

    public static void putBoolean(String key, boolean defValue) {
        if (Common.preferences != null) {
            Editor editor = Common.preferences.edit();
            editor.putBoolean(key, defValue);
            editor.commit();
        }
    }

    public static boolean getBoolean(String key, boolean defValue) {
        if (Common.preferences != null) {
            return Common.preferences.getBoolean(key, defValue);
        } else {
            return defValue;
        }
    }

    public static void putLong(String key, long defValue) {
        if (Common.preferences != null) {
            Editor editor = Common.preferences.edit();
            editor.putLong(key, defValue);
            editor.commit();
        }
    }

    public static long getLong(String key, long defValue) {
        if (Common.preferences != null) {
            return Common.preferences.getLong(key, defValue);
        } else {
            return defValue;
        }
    }
}
