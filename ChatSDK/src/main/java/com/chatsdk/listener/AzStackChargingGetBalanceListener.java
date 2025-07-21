package com.chatsdk.listener;

/**
 * Created by tantn on 2/26/2016.
 */
public interface AzStackChargingGetBalanceListener {
    public void onCharginGetBalanceComplete(int balance);

    public void onCharginTopupComplete(int r);
}
