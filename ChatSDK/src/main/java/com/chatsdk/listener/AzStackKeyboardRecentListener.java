package com.chatsdk.listener;

public interface AzStackKeyboardRecentListener {

    /**
     * @param show=true: sự kiên keypad show/off
     */
    public void onShow(boolean show);

    /**
     * Khi click button call ở keypad, hàm này sẽ gọi để get tên để hiển thị
     *
     * @param phoneNumber: eg: 09800001111
     * @return name. eg: Obama, Davis...
     */
    public String getContactNameByPhoneNumber(String phoneNumber);

}
