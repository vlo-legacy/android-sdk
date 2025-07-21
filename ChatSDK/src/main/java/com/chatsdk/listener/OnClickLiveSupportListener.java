package com.chatsdk.listener;

import com.chatsdk.database.model.SpecialChat;

/**
 * Created by Dang Luu on 3/26/2017.
 */

public interface OnClickLiveSupportListener {
    public void onClickTitle();
    public void onClickLiveSupport(SpecialChat specialChat);
}
