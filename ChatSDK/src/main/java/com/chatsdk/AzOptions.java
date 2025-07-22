package com.chatsdk;

import com.chatsdk.common.Constant;
import com.chatsdk.common.NetworkCommon;

public class AzOptions {
    public static int TYPE_CHATSDK_SERVER_PRODUCTION = 0;
    public static int TYPE_CHATSDK_SERVER_TEST = 1;
    public static int TYPE_CHATSDK_SERVER_TEST_CALL_OUT = 2;
    //=0: type sdk, =1: type emma
    public static int CODE_TYPE = 0;
    private static String BASE_URL_PRODUCTION = "http://az1.chatsdk.com/"; //chatsdk
    private static String BASE_URL_TEST = "https://test.chatsdk.com/az1.bomchat.com/public_html/";

    private String gcmSenderId;

    private int sdkId = 0; // 0: sdk 1: azgram

    public String getGoogleCloudMessagingId() {
        return gcmSenderId;
    }

    public void setGoogleCloudMessagingId(String senderId) {
        this.gcmSenderId = senderId;
    }

    public int getSdkId() {
        return sdkId;
    }

    public void setSdkId(int sdkId) {
        this.sdkId = sdkId;
    }

    public void setChatSdkServerType(final int type) {
        // chuyen ip server
        NetworkCommon.setChatSdkServerType(type);

        // chuyen base url
        if (type == TYPE_CHATSDK_SERVER_PRODUCTION) {
            Constant.BASE_URL = BASE_URL_PRODUCTION;
        } else if (type == TYPE_CHATSDK_SERVER_TEST) {
            Constant.BASE_URL = BASE_URL_TEST;
        } else if (type == 999) {// imchat
            Constant.BASE_URL = "http://imchat1.chatsdk.com/sdk/public_html/";
        }else if(type==29){//tingting
            Constant.BASE_URL = "http://mobigo.mobifone.vn/mobigo.chatsdk.com/sdk/public_html/";

        }
        Constant.initUrl();
    }
}
