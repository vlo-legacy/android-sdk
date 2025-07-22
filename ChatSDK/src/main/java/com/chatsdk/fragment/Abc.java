package com.chatsdk.fragment;

/**
 * Created by Zaider
 */
public class Abc {
    private static Abc ourInstance = new Abc();

    public static Abc getInstance() {
        return ourInstance;
    }

    private Abc() {
    }
}
