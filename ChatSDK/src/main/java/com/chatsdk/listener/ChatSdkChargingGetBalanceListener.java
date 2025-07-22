package com.chatsdk.listener;

/**
 * Created by Zaider
 */
public interface ChatSdkChargingGetBalanceListener {
    public void onCharginGetBalanceComplete(int balance);

    public void onCharginTopupComplete(int r);
}
