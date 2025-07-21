package com.chatsdk.network.worker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.chatsdk.AzOptions;
import com.chatsdk.AzStackClient;
import com.chatsdk.R;
import com.chatsdk.RegistrationIntentService;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.exception.AzStackException;
import com.chatsdk.listener.AzStackConnectListener;
import com.chatsdk.network.connect.ConnectionManager;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.service.NotifyService;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

//AUTHENTICATION | DATA={"sex":1,"avatarSmall":"","privacyViewOnlineStatus":0,"type":0,"privacyViewAvatar":0,"fullnameAscii":"tantn","modified":1453170601,"sessionToken":"f85a4d1382440ef6176a5fb426c4f742","privacyViewStatusMsg":0,"username":"6","sessionId":3644,"userId":36071,"resultCode":1,"privacyShowPreview":true,"privacyReceiveMessage":0,"fullname":"tantn"}
//Bản tin login trả về, có thêm trường ice_server
//ice_server = [{"url":"stun:nat2.chatsdk.com:3478", "username":"", "password":""}, {"url":"turn:nat2.chatsdk.com:3478?transport=udp", "username":"huydn", "password":"123456"}, {"url":"turn:nat2.chatsdk.com:3478?transport=tcp", "username":"huydn", "password":"123456"}]
public class Authentication extends ProcessorBase {

    @Override
    public void process(final Packet packet) {
        try {
            packet.decodeJson();
            final int resultCode = packet.getFieldInt("resultCode");

            if (resultCode == 1) {
                ConnectionManager.loggedInSlaveServer = true;
                AzStackClient.getInstance().setConnected(true);
                AzStackClient.getInstance().setAuthenticated(true);
                PacketSenderThread.getInstance().sendAllPacketInQueue();
                Common.userId = packet.getFieldInt("userId");
                String sessionToken = packet.optFieldString("sessionToken", null);
                int sessionId = packet.optFieldInt("sessionId", 0);
                String azStackUserId = packet.getFieldString("username");
                String fullname = packet.getFieldString("fullname");
                String fullnameAscii = packet.getFieldString("fullnameAscii");
                String avatar = packet.getFieldString("avatarSmall");
                String obIceServer = packet.optFieldString("ice_server", null);
                String callbackUrl = packet.getFieldString("callbackUrl");
                PrefUtils.putString(Constant.PREF_URL_HOT_LINE, callbackUrl);

                if (obIceServer != null) {
                    PrefUtils.putString(Constant.PREF_ICE_SERVER, obIceServer);
                }

                // save userId
                PrefUtils.putInt(Constant.PREF_USER_ID, Common.userId);
                if (sessionToken != null && sessionId > 0) {
                    PrefUtils.putString(Constant.PREF_SESSION_TOKEN, sessionToken);
                    PrefUtils.putInt(Constant.PREF_SESSION_ID, sessionId);
                }

                SharedPreferences preferences = Common.context.getSharedPreferences(Constant.PREF_APP,
                        Context.MODE_PRIVATE);
//                boolean isRegistered = preferences.getBoolean(Constant.PREF_GCM_REGISTERED_APP_SERVER, false);
//                if (!isRegistered) {
                AzOptions options = AzStackClient.getInstance().getOptions();
                if (options != null) {
                    String senderId = options.getGoogleCloudMessagingId();
                    if (senderId != null) {
                        Intent intent = new Intent(Common.context, RegistrationIntentService.class);
                        Common.context.startService(intent);
                    }
                }
//                }

                //luu thong tin contact
                AzContact contact = new AzContact();
                contact.setUserId(Common.userId);
                contact.setAzStackUserId(azStackUserId);
                contact.setName(fullname);
                contact.setNameAscii(fullnameAscii);
                contact.setAvatar(avatar);
                UserManager.getInstance().addContact(contact);
                AzContact contactDb = Common.userDb.getContactByUserId(Common.userId);
                if (contactDb == null) {
                    Common.userDb.insertContact(contact);
                } else {
                    contact.setAvatar(contactDb.getAvatar());
                    Common.userDb.updateContact(contact);
                }
                //request get my info
                if (AzStackClient.getInstance().getUserListener() != null) {
                    List<String> arrs = new ArrayList<>();
                    arrs.add(azStackUserId);
                    UserManager.getInstance().addContactNeedGetInfo(contact);
                    AzStackClient.getInstance().getUserListener().getUserInfo(arrs, Constant.GET_USER_INFO_ACCOUNT);
                }
            }

            final AzStackConnectListener listener = AzStackClient.getInstance().getConnectListener();
            if (resultCode == -12) {//phai connect lai
                ConnectionManager.slaveAzStackServerIp = packet.optFieldString("ip", "az1.chatsdk.com");
                ConnectionManager.slaveAzStackServerPort = packet.optFieldInt("port", 0);
                if (Common.useSsl) {
                    ConnectionManager.slaveAzStackServerPort += 1;//ssl
                }
                ConnectionManager.masterClient.disconnect();
                // Ket noi den slave server
                ConnectionManager.tryConnectToSlaveServer();
            } else if (resultCode == 2) {
                int userId = packet.optFieldInt("userId", 0);
                if (listener != null) {
                    listener.onConnectionConnected(AzStackClient.getInstance());
                }
                //ban broadcast authendicate thanh cong
                NotifyService.notifyAuthendicate(resultCode);

                Common.appStatus = Constant.APP_STATUS_UPDATING;
                if (AzStackClient.getInstance().getAppStatusListener() != null) {
                    AzStackClient.getInstance().getAppStatusListener().onAppStatus(Constant.APP_STATUS_UPDATING, "Updating list chat");
                }
                AzStackClient.getInstance().getConversationsPage(1);//get page 1 cua conversation
                AzStackClient.getInstance().sendPacketOffline();
//                AzStackClient.getInstance().getListCallLog();
            } else if (resultCode == 1) {
                int userId = packet.optFieldInt("userId", 0);
                if (listener != null) {
                    listener.onConnectionConnected(AzStackClient.getInstance());
                }

                //ban broadcast authendicate thanh cong
                NotifyService.notifyAuthendicate(resultCode);

                Common.appStatus = Constant.APP_STATUS_UPDATING;
                if (AzStackClient.getInstance().getAppStatusListener() != null) {
                    AzStackClient.getInstance().getAppStatusListener().onAppStatus(Constant.APP_STATUS_UPDATING, "Updating list chat");
                }
                AzStackClient.getInstance().getConversationsPage(1);//get page 1 cua conversation
                AzStackClient.getInstance().sendPacketOffline();
//                AzStackClient.getInstance().getListCallLog();
            } else {
                String message = "";
                switch (resultCode) {
                    case -1:
                        message = Common.context.getString(R.string.chatsdk_authen_error_userid);
                        break;
                    case -2:
                        message = Common.context.getString(R.string.login_fail_error_info);
                        break;
                    case -3:
                        message = Common.context.getString(R.string.login_fail_error_lock);
                        break;
                    case -4:
                        message = Common.context.getString(R.string.login_fail_error_server_busy);
                        break;
                    case -5:
                        message = Common.context.getString(R.string.login_fail_error_ip);
                        break;
                    case -6:
                        message = Common.context.getString(R.string.login_fail_error_info);
                        break;
                    case -7:
                        message = Common.context.getString(R.string.chatsdk_authen_error_appid);
                        break;
                    case -8:
                        message = Common.context.getString(R.string.chatsdk_authen_error_nonce);
                        break;
                    case -9:
                        message = Common.context.getString(R.string.chatsdk_authen_error_login);
                        break;
                    case -10:
                        message = Common.context.getString(R.string.chatsdk_authen_error_token);
                        break;
                    case -19:
                        message = Common.context.getString(R.string.chatsdk_authen_error_over_limit);
                        break;
                }
                if (listener != null) {
                    listener.onConnectionError(AzStackClient.getInstance(), new AzStackException("r=" + resultCode + "-message=" + message));
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
