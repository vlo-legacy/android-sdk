package com.chatsdk.listener;

/**
 * Created by Dang Luu on 4/3/2017.
 */

public interface AzStackChargingMobiGoListener {
    public void onGetTimeMobigo(int balance);
    public void onChargingCompleted(int r, int amount, int action);
    public void onUnService(int r);
}
