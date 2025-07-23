package com.chatsdk.listener;

/**
 * Created by Zaider
 */

public interface ChatSdkChargingMobiGoListener {
    public void onGetTimeMobigo(int balance);
    public void onChargingCompleted(int r, int amount, int action);
    public void onUnService(int r);
}
