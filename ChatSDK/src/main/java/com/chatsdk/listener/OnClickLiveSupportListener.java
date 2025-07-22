package com.chatsdk.listener;

import com.chatsdk.database.model.SpecialChat;

/**
 * Created by Zaider
 */

public interface OnClickLiveSupportListener {
    public void onClickTitle();
    public void onClickLiveSupport(SpecialChat specialChat);
}
