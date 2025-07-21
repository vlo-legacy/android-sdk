package com.chatsdk;

import android.content.Context;

import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.PrefUtils;

/**
 * Created by tantn on 10/9/2015.
 */
public class AzUI {
    private static final int COLOR_TEXT_DEFAUL = 0xff303030;
    private static final int COLOR_HEADER_DEFAUL = 0xff3598DC;
    private static final int COLOR_BUBBLE_SENT_DEFAULT = 0xffe6f3ca;
    private static final int COLOR_BUBBLE_TO_DEFAULT = 0xffeaeaea;

    private int colorHeader;
    private int iconColor;
    private int notificationIcon;
    private int textChatSize;
    private int textChatSendColor;
    private int textChatToColor;
    private int bubbleSentColor;
    private int bubbleToColor;
    private int chatInfoIcon;
    private int chatCallIcon;
    private int[] chatMenuFlags = {AzStackChatMenuFlag.FLAG_SHOW_VIDEO_CALL_PRIVATE_CHAT};

    private static AzUI azUI;

    private AzUI(Context context) {
        initialize(context);
    }

    public static AzUI getInstance(Context context) {
        if (azUI == null) {
            azUI = new AzUI(context);
        }
        return azUI;
    }

    public int getHeaderColor() {
        return colorHeader;
    }

    public void setHeaderColor(int headerColor) {
        PrefUtils.putInt("azui_color_header", headerColor);
        this.colorHeader = headerColor;
    }

    public int getIconColor() {
        return iconColor;
    }

    public void setIconColor(int iconColor) {
        PrefUtils.putInt("azui_icon_color", iconColor);
        this.iconColor = iconColor;
    }

    public int getNotificationIcon() {
        return notificationIcon;
    }

    public void setNotificationIcon(int notificationIcon) {
        PrefUtils.putInt("azui_notification_icon", notificationIcon);
        this.notificationIcon = notificationIcon;
    }

    public int getTextChatSize() {
        return textChatSize;
    }

    public void setTextChatSize(int textChatSize) {
        PrefUtils.putInt("azui_text_chat_size", textChatSize);
        this.textChatSize = textChatSize;
    }

    public int getTextChatSendColor() {
        return textChatSendColor;
    }

    public void setTextChatSendColor(int textChatSendColor) {
        PrefUtils.putInt("azui_text_chat_send_color", textChatSendColor);
        this.textChatSendColor = textChatSendColor;
    }

    public int getTextChatToColor() {
        return textChatToColor;
    }

    public void setTextChatToColor(int textChatToColor) {
        PrefUtils.putInt("azui_text_chat_to_color", textChatToColor);
        this.textChatToColor = textChatToColor;
    }

    public int getBubbleSentColor() {
        return bubbleSentColor;
    }

    public void setBubbleSentColor(int bubbleSentColor) {
        PrefUtils.putInt("azui_bubble_sent_color", textChatToColor);
        this.bubbleSentColor = bubbleSentColor;
    }

    public int getBubbleToColor() {
        return bubbleToColor;
    }

    public void setBubbleToColor(int bubbleToColor) {
        PrefUtils.putInt("azui_bubble_to_color", textChatToColor);
        this.bubbleToColor = bubbleToColor;
    }

    public int getChatInfoIcon() {
        return chatInfoIcon;
    }

    public void setChatInfoIcon(int chatInfoIcon) {
        this.chatInfoIcon = chatInfoIcon;
    }

    public int getChatCallIcon() {
        return chatCallIcon;
    }

    public void setChatCallIcon(int chatCallIcon) {
        this.chatCallIcon = chatCallIcon;
    }

    public void enableChatMenu(int[] flags) {
        this.chatMenuFlags = flags;
    }

    public int[] getChatMenuFlags() {
        return chatMenuFlags;
    }

    private void initialize(Context context) {
        if (Common.preferences == null) {
            Common.preferences = context.getSharedPreferences(Constant.PREF_APP, Context.MODE_PRIVATE);
        }
        colorHeader = PrefUtils.getInt("azui_color_header", COLOR_HEADER_DEFAUL);
        iconColor = PrefUtils.getInt("azui_icon_color", 0xffffffff);
        notificationIcon = PrefUtils.getInt("azui_notification_icon", R.drawable.azstack_notify_icon);
        textChatSize = PrefUtils.getInt("azui_text_chat_size", 16);
        textChatSendColor = PrefUtils.getInt("azui_text_chat_send_color", COLOR_TEXT_DEFAUL);
        textChatToColor = PrefUtils.getInt("azui_text_chat_to_color", COLOR_TEXT_DEFAUL);
        bubbleSentColor = PrefUtils.getInt("azui_bubble_sent_color", COLOR_BUBBLE_SENT_DEFAULT);
        bubbleToColor = PrefUtils.getInt("azui_bubble_to_color", COLOR_BUBBLE_TO_DEFAULT);
        chatInfoIcon = PrefUtils.getInt("azui_chat_info_icon", R.drawable.azstack_ic_menu_info);
        chatCallIcon = PrefUtils.getInt("azui_chat_call_icon", R.drawable.azstack_ic_menu_call_white);
    }
}
