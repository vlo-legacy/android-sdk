package com.chatsdk.fragment;

/**
 * Created by ChatSDK on 8/25/2016.
 */
public class Abc {
    private static Abc ourInstance = new Abc();

    public static Abc getInstance() {
        return ourInstance;
    }

    private Abc() {
    }
}
