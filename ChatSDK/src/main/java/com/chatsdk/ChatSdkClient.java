package com.chatsdk;

import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Vibrator;
import android.util.Log;

import com.chatsdk.activity.CallFromActivity;
import com.chatsdk.activity.CallOutWRTCActivity;
import com.chatsdk.activity.CallOutSentActivity;
import com.chatsdk.activity.ChatActivity;
import com.chatsdk.activity.ChatGroupActivity;
import com.chatsdk.activity.ChatRoomListActivity;
import com.chatsdk.activity.ConversationActivity;
import com.chatsdk.activity.FreeCallActivity;
import com.chatsdk.activity.GroupListActivity;
import com.chatsdk.activity.PublicGroupListActivity;
import com.chatsdk.activity.RecentActivity;
import com.chatsdk.activity.SelectContactChatGroupActivity;
import com.chatsdk.activity.SelectContactPageActivity;
import com.chatsdk.adapter.ContactAdapter;
import com.chatsdk.business.AsyncTaskProgressManager;
import com.chatsdk.business.FileMessageManager;
import com.chatsdk.business.GroupManager;
import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.business.UploadFileToServer;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.GroupUtils;
import com.chatsdk.common.HandlerGroupData;
import com.chatsdk.common.LocalImageLoader;
import com.chatsdk.common.NetworkCommon;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.common.WaitForUserInfoPacket;
import com.chatsdk.database.handler.CallLogHandler;
import com.chatsdk.database.handler.MessageHandler;
import com.chatsdk.database.handler.UserHandler;
import com.chatsdk.database.model.Attachment;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.database.model.ObjectMessage;
import com.chatsdk.exception.ChatSdkException;
import com.chatsdk.gcm.ServerUtilities;
import com.chatsdk.listener.ChatSdkAppStatusListener;
import com.chatsdk.listener.ChatSdkAuthenticateListener;
import com.chatsdk.listener.ChatSdkBlockListListener;
import com.chatsdk.listener.ChatSdkBlockTypeListener;
import com.chatsdk.listener.ChatSdkBlockUserListener;
import com.chatsdk.listener.ChatSdkCallFromVisitorListenner;
import com.chatsdk.listener.ChatSdkCallListener;
import com.chatsdk.listener.ChatSdkCallVisitorListenner;
import com.chatsdk.listener.ChatSdkChangePasswordListener;
import com.chatsdk.listener.ChatSdkChargingGetBalanceListener;
import com.chatsdk.listener.ChatSdkChargingMobiGoListener;
import com.chatsdk.listener.ChatSdkChatBackListener;
import com.chatsdk.listener.ChatSdkCheckServiceMobiGoListener;
import com.chatsdk.listener.ChatSdkClickBackCallListener;
import com.chatsdk.listener.ChatSdkClickNotifyARPUListener;
import com.chatsdk.listener.ChatSdkConnectListener;
import com.chatsdk.listener.ChatSdkConversationListener;
import com.chatsdk.listener.ChatSdkConversationLiveSupportListener;
import com.chatsdk.listener.ChatSdkCountNotifyListener;
import com.chatsdk.listener.ChatSdkEndSupportListenner;
import com.chatsdk.listener.ChatSdkGroupListener;
import com.chatsdk.listener.ChatSdkKeyboardRecentListener;
import com.chatsdk.listener.ChatSdkMakeChatGroupListener;
import com.chatsdk.listener.ChatSdkMessageListener;
import com.chatsdk.listener.ChatSdkReportSentMessageListener;
import com.chatsdk.listener.ChatSdkSyncConversationListener;
import com.chatsdk.listener.ChatSdkSyncMessageListener;
import com.chatsdk.listener.ChatSdkTopUpListener;
import com.chatsdk.listener.ChatSdkUnServiceMobiGoListener;
import com.chatsdk.listener.ChatSdkUserListener;
import com.chatsdk.listener.ChatSdkUserPageListener;
import com.chatsdk.network.connect.ConnectionManager;
import com.chatsdk.network.connect.MasterIoHandler;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.connect.SlaveIoHandler;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.network.worker.message.HaveMessage;
import com.chatsdk.service.Notification;
import com.chatsdk.service.NotifyService;
import com.chatsdk.universalimageloader.cache.disc.naming.Md5FileNameGenerator;
import com.chatsdk.universalimageloader.core.ImageLoader;
import com.chatsdk.universalimageloader.core.ImageLoaderConfiguration;
import com.chatsdk.util.AccentRemover;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Queue;
import java.util.Random;

import vn.onchat.voip.CallUtil;

public class ChatSdkClient {
    private static String mAppId;
    private static String mPublicKey;
    private static String mUserCredentials;
    private static String mAppToken;
    private static ChatSdkClient chatSdkClient;

    // Listeners
    private ChatSdkConnectListener connectListener;
    private ChatSdkAuthenticateListener authenticateListener;
    private ChatSdkUserListener userListener;
    private ChatSdkUserPageListener userPageListener;
    private ChatSdkGroupListener groupListener;
    private ChatSdkChatBackListener chatBackListener;
    private ChatSdkAppStatusListener appStatusListener;
    private ChatSdkChargingGetBalanceListener chargingGetBalanceListener;
    private ChatSdkConversationLiveSupportListener chatSdkConversationLiveSupportListener;
    private ChatSdkEndSupportListenner chatSdkEndSupportListenner;
    private ChatSdkCallListener chatSdkCallListener;
    private ChatSdkCallVisitorListenner chatSdkCallVisitorListenner;
    private ChatSdkClickBackCallListener ChatSdkClickBackCallListener;
    private ChatSdkClickNotifyARPUListener chatSdkClickNotifyARPUListener;
    private ChatSdkChargingMobiGoListener chatSdkChargingMobiGoListener;
    private ChatSdkUnServiceMobiGoListener stackUnServiceMobiGoListener;
    private ChatSdkCheckServiceMobiGoListener stackCheckServiceMobiGoListener;

    private ChatSdkCallFromVisitorListenner chatSdkCallFromVisitorListenner;

    private boolean isConnected;
    private boolean isAuthenticated;
    private static AzOptions mOptions;
    private static String chatSdkUserId;
    private static String fullName;
    private static String appName = "MyApp";

    public static String getAppId() {
        return mAppId;
    }

    public static String getPublicKey() {
        return mPublicKey;
    }

    public static String getUserCredentials() {
        return mUserCredentials;
    }

    public static String getFullName() {
        return fullName;
    }

    public static void setFullName(String fullName) {
        ChatSdkClient.fullName = fullName;
    }

    public static String getChatSdkUserId() {
        return chatSdkUserId;
    }

    public static void setChatSdkUserId(String chatSdkUserId) {
        ChatSdkClient.chatSdkUserId = chatSdkUserId;
    }

    public void registerChatSdkCallFromVisitorListenner(ChatSdkCallFromVisitorListenner chatSdkCallFromVisitorListenner) {
        this.chatSdkCallFromVisitorListenner = chatSdkCallFromVisitorListenner;
    }

    public ChatSdkCallFromVisitorListenner getChatSdkCallFromVisitorListenner() {
        return this.chatSdkCallFromVisitorListenner;

    }

    public ChatSdkConnectListener getConnectListener() {
        return connectListener;
    }

    public void registerConnectionListenter(ChatSdkConnectListener listener) {
        connectListener = listener;
    }

    public void registerGroupListener(ChatSdkGroupListener listener) {
        groupListener = listener;
    }

    public void registerChatBackListener(ChatSdkChatBackListener chatBackListener) {
        this.chatBackListener = chatBackListener;
    }

    public void registerChargingGetBalanceListener(ChatSdkChargingGetBalanceListener chargingGetBalanceListener) {
        SendPacketBusiness.chargingGetBalance(999);
        this.chargingGetBalanceListener = chargingGetBalanceListener;
    }

    public void registerChatSdkEndsupportListener(ChatSdkEndSupportListenner chatSdkEndSupportListenner) {
        this.chatSdkEndSupportListenner = chatSdkEndSupportListenner;
    }

    public ChatSdkEndSupportListenner getChatSdkEndSupportListenner() {
        return chatSdkEndSupportListenner;
    }

    public void registerCallStatusListener(ChatSdkCallListener chatSdkCallListener) {
        this.chatSdkCallListener = chatSdkCallListener;
    }

    public ChatSdkCallListener getChatSdkCallListener() {
        return chatSdkCallListener;
    }

    public void registerCallVisitorListener(ChatSdkCallVisitorListenner chatSdkCallVisitorListenner) {
        this.chatSdkCallVisitorListenner = chatSdkCallVisitorListenner;
    }

    public ChatSdkCallVisitorListenner getChatSdkCallVisitorListenner() {
        return chatSdkCallVisitorListenner;
    }

    public void registerClickNotifyARPUListener(ChatSdkClickNotifyARPUListener chatSdkClickNotifyARPUListener) {
        this.chatSdkClickNotifyARPUListener = chatSdkClickNotifyARPUListener;
    }

    public ChatSdkClickNotifyARPUListener getChatSdkClickNotifyARPUListener() {
        return chatSdkClickNotifyARPUListener;
    }

    public void registerChargingListener(ChatSdkChargingMobiGoListener chatSdkChargingMobiGoListener) {
        SendPacketBusiness.chargingGetBalance(999);
        this.chatSdkChargingMobiGoListener = chatSdkChargingMobiGoListener;
    }

    public ChatSdkChargingMobiGoListener getChatSdkChargingMobiGoListener() {
        return chatSdkChargingMobiGoListener;
    }

    public ChatSdkUnServiceMobiGoListener getStackUnServiceMobiGoListener() {
        return stackUnServiceMobiGoListener;
    }

    public void setStackUnServiceMobiGoListener(ChatSdkUnServiceMobiGoListener stackUnServiceMobiGoListener) {
        this.stackUnServiceMobiGoListener = stackUnServiceMobiGoListener;
    }

    public ChatSdkCheckServiceMobiGoListener getStackCheckServiceMobiGoListener() {
        return stackCheckServiceMobiGoListener;
    }

    public void ChatSdkCheckServiceMobiGoListener(ChatSdkCheckServiceMobiGoListener stackCheckServiceMobiGoListener) {
        SendPacketBusiness.checkServiceMobigo();
        this.stackCheckServiceMobiGoListener = stackCheckServiceMobiGoListener;
    }

    public void buyBalance(String phoneNumber, int money) {
        SendPacketBusiness.buyBalance(phoneNumber, money);
    }

    public ChatSdkConversationLiveSupportListener getConversationLiveSupportListener() {
        return chatSdkConversationLiveSupportListener;
    }

    public ChatSdkChargingGetBalanceListener getChargingGetBalanceListener() {
        return chargingGetBalanceListener;
    }

    public void registerConversationLiveSupportListener(ChatSdkConversationLiveSupportListener chatSdkConversationLiveSupportListener) {
        this.chatSdkConversationLiveSupportListener = chatSdkConversationLiveSupportListener;
    }

    public ChatSdkChatBackListener getChatBackListener() {
        return this.chatBackListener;
    }

    public void registerAppStatusListener(ChatSdkAppStatusListener appStatusListener) {
        this.appStatusListener = appStatusListener;
    }

    public ChatSdkAppStatusListener getAppStatusListener() {
        return this.appStatusListener;
    }

    public ChatSdkUserListener getUserListener() {
        return this.userListener;
    }

    public ChatSdkUserPageListener getUserPageListener() {
        return userPageListener;
    }

    public void setUserListener(ChatSdkUserListener userListener) {
        this.userListener = userListener;
    }

    public ChatSdkGroupListener getGroupListener() {
        return groupListener;
    }

    public boolean isConnected() {
        return isConnected;
    }

    public void setConnected(boolean isConnected) {
        this.isConnected = isConnected;
    }

    public boolean isAuthenticated() {
        return isAuthenticated;
    }

    public void setAuthenticated(boolean isAuthenticated) {
        this.isAuthenticated = isAuthenticated;
    }

    public AzOptions getOptions() {
        return mOptions;
    }

    public void setOptions(AzOptions options) {
        mOptions = options;
    }

    public String getGCMSenderId() {
        if (mOptions != null) {
            if (mOptions.getGoogleCloudMessagingId() != null && mOptions.getGoogleCloudMessagingId().length() > 0)
                return mOptions.getGoogleCloudMessagingId();
        }
        return PrefUtils.getString(Constant.PREF_GCM_SENDER_ID, "");
    }

    public void registerClickBackCallListener(ChatSdkClickBackCallListener ChatSdkClickBackCallListener) {
        this.ChatSdkClickBackCallListener = ChatSdkClickBackCallListener;
    }

    public ChatSdkClickBackCallListener getChatSdkClickBackCallListener() {
        return ChatSdkClickBackCallListener;
    }

    @SuppressWarnings("deprecation")
    private static void initialize(Context context) {
        chatSdkClient = new ChatSdkClient();

        Common.context = context;
        initImageLoader(context);
        Common.messageDb = MessageHandler.getInstance(context);
        Common.userDb = UserHandler.getInstance(context);
        Common.callLogDb = CallLogHandler.getInstance(context); // for azphone
        // Common.handler = new Handler();
        Common.screenSize = Utils.getDisplaySize(context);
        if (AzOptions.CODE_TYPE == 0)
            Common.maxWidthBubbleChatMessage = 6 * Common.screenSize.x / 9;
        else
            Common.maxWidthBubbleChatMessage = 8 * Common.screenSize.x / 10;
        Common.minWidthBubbleChatMessage = 2 * Common.screenSize.x / 10;
        Common.maxWidthBubbleChatSticker = 5 * Common.screenSize.x / 10;
        Common.largerWidthBubbleChatPicture = 7 * Common.screenSize.x / 10;
        Common.smallWidthBubbleChatPicture = 6 * Common.screenSize.x / 10;
        Common.preferences = context.getSharedPreferences(Constant.PREF_APP, Context.MODE_PRIVATE);
        Common.stickerHeight = Common.context.getResources()
                .getDimensionPixelSize(R.dimen.chatsdk_message_sticker_size);
        Common.topOffsetKeyboardDefault = Common.screenSize.y / 2;
        Common.mSendPacketBusiness = new SendPacketBusiness();

        // sound
        Common.receivedSoundPool = new SoundPool(1, AudioManager.STREAM_MUSIC, 0);
        Common.receivedId = Common.receivedSoundPool.load(context, R.raw.chatsdk_msg_received, 1);
        Common.sentSoundPool = new SoundPool(1, AudioManager.STREAM_MUSIC, 0);
        Common.sentId = Common.sentSoundPool.load(context, R.raw.chatsdk_msg_sent, 1);
        Common.vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);

        Common.userId = Common.preferences.getInt(Constant.PREF_USER_ID, 0);

        //init sticker
//        Constant.Stickers.stickerDefault = ChatSdkConfig.CODE_TYPE == 0 ? Constant.Stickers.stickerSdk : Constant.Stickers.stickerEmma;
    }

    /**
     * Initialize ChatSDK client
     * <p>
     * param context
     * param appId
     * return
     */
    public static ChatSdkClient newInstance(Context context, String appId, String publicKey) {
        mAppId = appId;
        mPublicKey = publicKey;
        if (chatSdkClient == null) {
            initialize(context);
        }
        PrefUtils.putString(Constant.PREF_APP_ID, mAppId);
        return chatSdkClient;
    }

    public static ChatSdkClient newInstance(Context context, String appId, String publicKey, AzOptions options) {
        mAppId = appId;
        mPublicKey = publicKey;
        if (chatSdkClient == null) {
            initialize(context);
            if (options == null)
                options = new AzOptions();
            mOptions = options;

            // luu pref option luon
            PrefUtils.putString(Constant.PREF_GCM_SENDER_ID, mOptions.getGoogleCloudMessagingId());
        }
        PrefUtils.putString(Constant.PREF_APP_ID, mAppId);
        return chatSdkClient;
    }

    public static ChatSdkClient getInstance() {
        return chatSdkClient;
    }

    //save data to connect
    public void setChatSdkAccount(String chatSdkUserId, String userCredentials, String fullName) {
        //save
        PrefUtils.putString(Constant.PREF_CURRENT_CHATSDK_USER_ID, chatSdkUserId);
        PrefUtils.putString(Constant.PREF_CURRENT_USER_CREDENTIALS, userCredentials);
        PrefUtils.putString(Constant.PREF_CURRENT_FULL_NAME, fullName);

        this.chatSdkUserId = chatSdkUserId;
        this.fullName = fullName;
        this.mUserCredentials = userCredentials;
    }

    public void connectIfDiconnect() throws ChatSdkException {
        chatSdkUserId = PrefUtils.getString(Constant.PREF_CURRENT_CHATSDK_USER_ID, null);
        mUserCredentials = PrefUtils.getString(Constant.PREF_CURRENT_USER_CREDENTIALS, null);
        fullName = PrefUtils.getString(Constant.PREF_CURRENT_FULL_NAME, null);
        if (chatSdkUserId == null || fullName == null) {
            new ChatSdkException("ChatSdkUserId parameter and fullname parameter not null. You must call funtion setChatSdkAccount before connect").printStackTrace();
            return;
        }
        if (!isConnected() || !isAuthenticated()) {
            //must connect
            connect(this.chatSdkUserId, this.mUserCredentials, this.fullName);
        }
    }

    /**
     * Connect to Azstack server
     */
    public void connect(String chatSdkUserId, String userCredentials, String fullName) {
        //save
        PrefUtils.putString(Constant.PREF_CURRENT_CHATSDK_USER_ID, chatSdkUserId);
        PrefUtils.putString(Constant.PREF_CURRENT_USER_CREDENTIALS, userCredentials);
        PrefUtils.putString(Constant.PREF_CURRENT_FULL_NAME, fullName);

        this.chatSdkUserId = chatSdkUserId;
        this.fullName = fullName;
        this.mUserCredentials = userCredentials;
        if (chatSdkUserId == null || fullName == null) {
            new ChatSdkException("ChatSdkUserId parameter and fullname parameter not null").printStackTrace();
            return;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                // Disconnect if connected
                if (isConnected() || isAuthenticated()) {
                    doDisconnect();
                }

                // Initialize server addresses
                if (NetworkCommon.listMasterChatSdkServer.isEmpty()) {
                    NetworkCommon.initAddr();
                }

                try {
                    if (!PacketSenderThread.getInstance().isRunning()) {
                        PacketSenderThread.getInstance().start();
                    }
                } catch (IllegalThreadStateException ex) {
                    ex.printStackTrace();
                }

                // Connect to master server
                Random randomGenerator = new Random();
                ConnectionManager.currentMasterServerIndex = randomGenerator
                        .nextInt(NetworkCommon.listMasterChatSdkServer.size());
                ConnectionManager.tryConnectToMasterServer(
                        NetworkCommon.listMasterChatSdkServer.get(ConnectionManager.currentMasterServerIndex),
                        new MasterIoHandler());
            }
        }).start();
    }

    /**
     * authenticate
     */
    public void authenticate() {
        if (isConnected) {
            Packet packet = new Packet(ServiceType.GET_NONCE);
            packet.setField("chatSdkUserId", getChatSdkUserId());
            ConnectionManager.masterClient.send(packet);
        }
    }

    /**
     * Disconnect and logout Azstack server and clear all data
     */
    public void disconnect() {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                doDisconnect();
            }
        });
        thread.start();
    }

    private void doDisconnect() {
        if (ConnectionManager.masterClient != null) {
            ConnectionManager.masterClient.disconnect();
        }
        if (ConnectionManager.slaveClient != null) {
            SlaveIoHandler slaveIoHandler = (SlaveIoHandler) ConnectionManager.slaveClient.getHandler();
            if (slaveIoHandler != null) {
                slaveIoHandler.setNeedReconnect(false);
            }
            ConnectionManager.slaveClient.disconnect();
            ChatSdkClient.getInstance().getConnectListener()
                    .onConnectionDisconnected(ChatSdkClient.getInstance());
        }
        ChatSdkClient.getInstance().setConnected(false);
        ChatSdkClient.getInstance().setAuthenticated(false);
        ConnectionManager.slaveChatSdkServerPort = 0;
        ConnectionManager.slaveChatSdkServerIp = null;
    }

    public static void registerPush(String registerId, String bundleId) {
        ServerUtilities.register(Common.context, registerId, bundleId);
    }

    public static void logout() {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                ServerUtilities.unregister(
                        Common.context, PrefUtils.getString(Constant.PREF_GCM_TOKEN, ""));
                Utils.logout();
            }
        });
        thread.start();
    }

    public static void logout(final boolean isUnregisterPush) {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                if (isUnregisterPush) {
                    String token = PrefUtils.getString(Constant.PREF_GCM_TOKEN, "");
                    ServerUtilities.unregister(Common.context, token);
                }
                Utils.logout();
            }
        });
        thread.start();
    }

    public void answerAuthenticationChallenge() {
        try {
            InetSocketAddress masterAddr = (InetSocketAddress) ConnectionManager.masterClient.getSocket()
                    .getRemoteSocketAddress();
            if (masterAddr != null && masterAddr.getAddress().getHostAddress().equals(ConnectionManager.slaveChatSdkServerIp)
                    && masterAddr.getPort() == ConnectionManager.slaveChatSdkServerPort) {
                // Neu slave chinh la master: gui goi tin dang nhap
//            System.out.println("SlaveServer trung` MasterServer");
                ConnectionManager.slaveClient = ConnectionManager.masterClient;
                ConnectionManager.slaveClient.setHandler(new SlaveIoHandler());
                ConnectionManager.loginToSlaveServer();
            } else {
//            System.out.println("SlaveServer khong trung MasterServer");
                // Neu slave khac master
                // Ngat ket noi master server
                ConnectionManager.masterClient.disconnect();

                // Ket noi den slave server
                ConnectionManager.tryConnectToSlaveServer();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void initImageLoader(Context context) {
        ImageLoaderConfiguration config1 = new ImageLoaderConfiguration.Builder(context)
                .denyCacheImageMultipleSizesInMemory().diskCacheFileNameGenerator(new Md5FileNameGenerator()).build();
        ImageLoader.getInstance().init(config1);

        ImageLoaderConfiguration config2 = new ImageLoaderConfiguration.Builder(context)
                .denyCacheImageMultipleSizesInMemory().diskCacheFileNameGenerator(new Md5FileNameGenerator()).build();
        LocalImageLoader.getInstance().init(config2);
    }

    /**
     * param chatSdkUserId : định danh của contact
     * param name          : tên hiển thị của contact trong màn hình chat
     * param avatar        :avatar hiển thị của contact trong màn hình chat
     */

    public void startChat(Context context, String chatSdkUserId, String name, String avatar) {
        if (name == null || name.length() == 0) {
            name = Common.context.getString(R.string.chatsdk_noname);
        }

        // If username and userid exists, start chat
        Intent intent = new Intent(context, ChatActivity.class);
//        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra("appUserId", chatSdkUserId);
        intent.putExtra("fullname", name);
        intent.putExtra("avatar", avatar);
        context.startActivity(intent);
    }

    /**
     * param chatSdkUserId : định danh của contact
     * param name          : tên hiển thị của contact trong màn hình chat
     * param avatar        :avatar hiển thị của contact trong màn hình chat
     */
    public void startCall(Context context, String chatSdkUserId, String name, String avatar) {
        if (name == null || name.length() == 0) {
            name = Common.context.getString(R.string.chatsdk_noname);
        }

        if (enableCallWebRTC)
            startCallRTC(context, chatSdkUserId, name, avatar, 1);
        else {
            Intent intent = new Intent(context, FreeCallActivity.class);
            intent.putExtra(Constant.ID, chatSdkUserId);
            intent.putExtra(Constant.NAME, name);
            intent.putExtra(Constant.AVATAR, avatar);
            context.startActivity(intent);
        }
    }

    public void startVideoCall(Context context, String chatSdkUserId, String name, String avatar) {
        if (name == null || name.length() == 0) {
            name = Common.context.getString(R.string.chatsdk_noname);
        }

        if (enableCallWebRTC)
            startCallRTC(context, chatSdkUserId, name, avatar, 2);
    }

    private boolean enableCallWebRTC = true;

    public void enableCallWebRTC(boolean enable) {
        this.enableCallWebRTC = enable;
    }


    public void startCallRTC(Context context, String chatSdkUserId, String name, String avatar, int mediaType) {
        if (!Common.isWebRTCCalling) {
            Common.isWebRTCCalling = true;
            Intent intent = new Intent(context, CallFromActivity.class);
            intent.putExtra("chatSdkUserId", chatSdkUserId);
            intent.putExtra("name", name);
            intent.putExtra("avatar", avatar);
            intent.putExtra("mediaType", mediaType);
            context.startActivity(intent);
        }
    }

    public void startCallRTC(Context context, String chatSdkUserId, String name, String avatar, int mediaType, boolean isLiveSupport, int group_id) {
        if (!Common.isWebRTCCalling) {
            Common.isWebRTCCalling = true;
            Intent intent = new Intent(context, CallFromActivity.class);
            intent.putExtra("chatSdkUserId", chatSdkUserId);
            intent.putExtra("name", name);
            intent.putExtra("avatar", avatar);
            intent.putExtra("mediaType", mediaType);
            intent.putExtra("livesupport", isLiveSupport);
            intent.putExtra("group_id", group_id);
            context.startActivity(intent);
        }
    }

    public void startCallOut(Context context, String chatSdkUserId, String name, String avatar, String phoneNumber) {
        if (name == null || name.length() == 0) {
            name = Common.context.getString(R.string.chatsdk_noname);
        }

        if (chatSdkUserId != null && (chatSdkUserId.length() == 0 || chatSdkUserId.equals("0")))
            chatSdkUserId = null;

//        if (enableCallWebRTC) {
//            Intent intent = new Intent(context, CallOutFromActivity.class);
//            intent.putExtra("chatSdkUserId", chatSdkUserId);
//            intent.putExtra("phoneNumber", "0967915018");
//            intent.putExtra("name", "Name");
//            intent.putExtra("avatar", "Avatar");
//            context.startActivity(intent);
//        } else {
        Intent intent = new Intent(context, CallOutSentActivity.class);
        intent.putExtra(Constant.ID, chatSdkUserId);
        intent.putExtra(Constant.NAME, name);
        intent.putExtra(Constant.AVATAR, avatar);
        intent.putExtra("phoneNumber", phoneNumber);
        context.startActivity(intent);
//        }
    }

    public void startNewCallOut(Context context, String chatSdkUserId, String name, String avatar,
                                String phoneNumber, String numberFrom) {
        if (name == null || name.length() == 0) {
            name = Common.context.getString(R.string.chatsdk_noname);
        }

        if (chatSdkUserId != null && (chatSdkUserId.length() == 0 || chatSdkUserId.equals("0")))
            chatSdkUserId = null;

        Intent intent = new Intent(context, CallOutWRTCActivity.class);
        intent.putExtra(Constant.ID, chatSdkUserId);
        intent.putExtra(Constant.NAME, name);
        intent.putExtra(Constant.AVATAR, avatar);
        intent.putExtra("phoneNumber", phoneNumber);
        intent.putExtra("numberFrom", numberFrom);
        intent.putExtra("callId", (System.currentTimeMillis() / 1000));
        context.startActivity(intent);
    }

    public void registerUserListener(ChatSdkUserListener userListener) {
        this.userListener = userListener;
    }

    public void registerUserPageListener(ChatSdkUserPageListener userPageListener) {
        this.userPageListener = userPageListener;
    }

    /**
     * Hàm này được client gọi trong hàm 'getUserInfo(String chatSdkUserId)'
     * <p>
     * param
     * param purpose
     * return
     * field String 'chatSdkUserId': định danh của contact
     * field String 'name': bắt buộc phải trả về tên của contact(option)
     * field String 'avatar': đường dẫn avatar của contact(option)
     * field int 'status': =1:online, =0:offline(option)
     * field long 'lastVisitDate': Thời gian online cuối cùng của
     * contact(millisecond)(option)
     * field String 'phoneNumber': số điện thoại của contact(option)
     * note: (option) là trường có thể có hoặc không
     */
    public void getUserInfoComplete(JSONArray jsonArray, int purpose) {
        ArrayList<AzContact> contacts = new ArrayList<>();
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject jsonContact = null;
            try {
                jsonContact = jsonArray.getJSONObject(i);
            } catch (JSONException e) {
                e.printStackTrace();
            }
            String chatSdkUserId = null, name = null, avatar = null;
            try {
                chatSdkUserId = jsonContact.getString("chatSdkUserId");
                name = jsonContact.optString("name", Common.context.getString(R.string.chatsdk_no_name));
                avatar = jsonContact.optString("avatar", "");
            } catch (JSONException e) {
                new ChatSdkException(R.string.chatsdk_exception_chatsdkuserid_required).printStackTrace();
                return;
            }
            AzContact contact = UserManager.getInstance().getContactNeedGetInfoByChatSdkUserId(chatSdkUserId);
            if (contact == null)
                contact = UserManager.getInstance().getContactByChatSdkUserId(chatSdkUserId);
            if (contact != null) {
                contact.setChatSdkUserId(chatSdkUserId);
                contact.setName(name);
                contact.setNameAscii(AccentRemover.removeAccent(name));
                contact.setAvatar(avatar);
                UserManager.getInstance().addContact(contact);
                contacts.add(contact);

                // update to db
                AzContact contactDb = Common.userDb.getContactByUserId(contact.getUserId());
                if (contactDb == null) {
                    Common.userDb.insertContact(contact);
                } else {
                    Common.userDb.updateContact(contact);
                }

                if (purpose == Constant.GET_USER_INFO_HAVE_MSG) {
                    // kiem tra xem co packet nao dang cho` dc xu ly voi user nay ko
                    Queue<Packet> queue = WaitForUserInfoPacket.get(contact.getUserId());
                    if (queue != null) {
                        while (!queue.isEmpty()) {
                            Packet p1 = queue.remove();
                            ConnectionManager.slaveClient.getHandler().havePacket(p1, ConnectionManager.slaveClient);
                        }
                        // remove
                        WaitForUserInfoPacket.remove(contact.getUserId());
                    }
                } else if (purpose == Constant.GET_USER_INFO_FOR_SEND_MESSAGE) {
                    WaitForUserInfoPacket.removeAndSendQueueMessage(chatSdkUserId, Constant.CHAT_TYPE_PRIVATE);
                } else if (purpose == Constant.GET_USER_INFO_TO_CHAT) {
                    // notify den man hinh chat
                    NotifyService.notifyUserInfo(contact, purpose);
                } else if (purpose == Constant.GET_USER_INFO_TO_CALL) {
                    if (Common.appUserInfoListenerForCall != null)
                        Common.appUserInfoListenerForCall.onDoneReceiveUserInfo(0, contact.getUserId(), chatSdkUserId);
                } else if (purpose == Constant.GET_USER_INFO_TO_BLOCK) {
                    if (ChatSdkClient.getInstance().chatSdkBlockUserListener != null) {
                        if (contact.getBlockType() == AzContact.TYPE_UNBLOCK) {
                            ChatSdkClient.getInstance().setBlockUser(chatSdkUserId, true,
                                    ChatSdkClient.getInstance().chatSdkBlockUserListener);
                        } else {
                            ChatSdkClient.getInstance().setBlockUser(chatSdkUserId, false,
                                    ChatSdkClient.getInstance().chatSdkBlockUserListener);
                        }
                    }
                } else if (purpose == Constant.GET_USER_INFO_LAST_VISIT_DATE) {
                    NotifyService.notifyPresence(contact.getUserId(), contact.getStatus(), contact.getLastVisitDate());
                }
            }
            if (purpose == Constant.GET_USER_INFO_TO_VIEW_BLOCK) {
                if (ChatSdkClient.getInstance().chatSdkBlockTypeListener != null) {
                    ChatSdkClient.getInstance().getBlockType(chatSdkUserId,
                            ChatSdkClient.getInstance().chatSdkBlockTypeListener);
                }
            }
        }
        if (purpose >= Constant.GET_USER_INFO_FOR_GROUP) {
            Queue<Packet> queue = WaitForUserInfoPacket.getQueueId(purpose);
            if (queue != null) {
                while (!queue.isEmpty()) {
                    Packet p1 = queue.remove();
                    ConnectionManager.slaveClient.getHandler().havePacket(p1, ConnectionManager.slaveClient);
                }
                WaitForUserInfoPacket.removeQueueId(purpose);
            }
        } else if (purpose == Constant.GET_USER_INFO_FOR_HANDLE_GROUP) {
            for (HandlerGroupData handlerGroupData : HandlerGroupData.handlerGroupDatas) {
                try {
                    List<Integer> userIds = new ArrayList<>();
                    boolean isComplete = true;
                    for (String azUserId : handlerGroupData.chatSdkUserIds) {
                        AzContact contact = UserManager.getInstance().getContactByChatSdkUserId(azUserId);
                        if (contact == null || contact.getUserId() == 0) {
                            isComplete = false;
                            break;
                        } else {
                            userIds.add(new Integer(contact.getUserId()));
                        }
                    }
                    if (isComplete && userIds.size() > 2)
                        Common.mSendPacketBusiness.sendMakeChatGroup(handlerGroupData.groupName, userIds);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void getListFriendPageComplete(JSONArray arrayContact, int done) {
        ArrayList<AzContact> contacts = new ArrayList<>();
        for (int i = 0; i < arrayContact.length(); i++) {
            try {
                JSONObject ob = arrayContact.getJSONObject(i);
                AzContact contact = new AzContact();
                contact.setChatSdkUserId(ob.getString("chatSdkUserId"));
                contact.setName(ob.getString("name"));
                contact.setNameAscii(ob.getString("name"));
                contact.setAvatar(ob.optString("avatar"));
                contacts.add(contact);
            } catch (Exception e) {
                e.printStackTrace();
            }

        }
        NotifyService.notifyGetListFriendPage(contacts, done);
    }

    public void searchListFriendPageComplete(JSONArray arrayContact, int done) {
        ArrayList<AzContact> contacts = new ArrayList<>();
        for (int i = 0; i < arrayContact.length(); i++) {
            try {
                JSONObject ob = arrayContact.getJSONObject(i);
                AzContact contact = new AzContact();
                contact.setChatSdkUserId(ob.getString("chatSdkUserId"));
                contact.setName(ob.getString("name"));
                contact.setNameAscii(ob.getString("name"));
                contact.setAvatar(ob.optString("avatar"));
                contacts.add(contact);
            } catch (Exception e) {
                e.printStackTrace();
            }

        }
        NotifyService.notifySearchListFriendPage(contacts, done);
    }

    /**
     * Des Chọn contact để chat 1-1
     * Required: Bạn cần implement ChatSdkContactListener(goi phương thức
     * 'registerConnectionListenter' trong class ChatSdkClient) và
     * truyền vào list contacts
     */
    public void selectContactChat(Context context) {
        // start selectcontact activity
        Intent intent = new Intent(context, SelectContactChatGroupActivity.class);
        intent.putExtra("mode", ContactAdapter.MODE_CHOOSE_SINGLE);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    /**
     * Des Chọn contact để tạo chat group
     * Required: Bạn cần implement ChatSdkContactListener(goi phương thức
     * 'registerConnectionListenter' trong class ChatSdkClient) và
     * truyền vào list contacts
     */
    public void createGroup(Context context) {
        // start selectcontact activity
        Intent intent = new Intent(context, SelectContactChatGroupActivity.class);
        intent.putExtra("mode", ContactAdapter.MODE_CHOOSE_MULTI);
        context.startActivity(intent);
    }

    public void createGroupWithPageUser(Context context) {
        Intent intent = new Intent(context, SelectContactPageActivity.class);
        intent.putExtra("mode", ContactAdapter.MODE_CHOOSE_MULTI);
        context.startActivity(intent);
    }

    public void createChatWithPageUser(Context context) {
        Intent intent = new Intent(context, SelectContactPageActivity.class);
        intent.putExtra("mode", ContactAdapter.MODE_CHOOSE_SINGLE);
        context.startActivity(intent);
    }

    public void createBroadcastWithPageUser(Context context) {
        Intent intent = new Intent(context, SelectContactPageActivity.class);
        intent.putExtra("mode", ContactAdapter.MODE_CHOOSE_BROADCAST);
        intent.putExtra("action", Constant.ChatGroup.ACTION_CREATE_BROADCAST);
        context.startActivity(intent);
    }

    public void createPublicChatWithPageUser(Context context) {
        Intent intent = new Intent(context, SelectContactPageActivity.class);
        intent.putExtra("mode", ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT);
        intent.putExtra("action", Constant.ChatGroup.ACTION_CREATE_PUBLIC_CHAT);
        context.startActivity(intent);
    }

    public void viewListGroup(Context context) {
        Intent intent = new Intent(context, GroupListActivity.class);
        context.startActivity(intent);
    }

    public void viewChatHistory(Context context) {
        Intent intent = new Intent(Common.context, ConversationActivity.class);
        context.startActivity(intent);
    }

    public void viewCallHistory(Context context) {
        Intent intent = new Intent(Common.context, RecentActivity.class);
        context.startActivity(intent);
    }

    public void viewListRoom(Context context) {
        Intent intent = new Intent(Common.context, ChatRoomListActivity.class);
        context.startActivity(intent);
    }

    public void viewListChannel(Context context) {
        Intent intent = new Intent(Common.context, PublicGroupListActivity.class);
        context.startActivity(intent);
    }

    public void onReceiveGcmMessage(Context context, Bundle data) {
        AzGCM.onMessage(context, data);
    }

    public boolean isGcmRegistered() {
        SharedPreferences preferences = Common.context.getSharedPreferences(Constant.PREF_APP, Context.MODE_PRIVATE);
        return preferences.getBoolean(Constant.PREF_GCM_REGISTERED_APP_SERVER, false);
    }

    /**
     * **************** API KHAC ********************
     */
    public ChatSdkBlockUserListener chatSdkBlockUserListener;
    public ChatSdkBlockTypeListener chatSdkBlockTypeListener;
    public ChatSdkBlockListListener chatSdkBlockListListener;
    public ChatSdkKeyboardRecentListener chatSdkKeyboardRecentListener;
    public ChatSdkTopUpListener chatSdkTopUpListener;

    public void registerTopUpListener(ChatSdkTopUpListener chatSdkTopUpListener) {
        this.chatSdkTopUpListener = chatSdkTopUpListener;
    }

    public void setBlockUser(String chatSdkUserId, boolean isBlock, ChatSdkBlockUserListener chatSdkBlockUserListener) {
        this.chatSdkBlockUserListener = chatSdkBlockUserListener;
        // get thong tin cua thang user nay
        AzContact contact = UserManager.getInstance().getContactByChatSdkUserId(chatSdkUserId);
        if (contact == null || contact.getUserId() == 0) {
            // get user info from ChatSDK user id
            Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERNAME);
            packet.setField("purpose", Constant.GET_USER_INFO_TO_BLOCK);
            packet.setField("appId", ChatSdkClient.getAppId());
            JSONArray jsonArray = new JSONArray();
            jsonArray.put(chatSdkUserId);
            packet.setField("usernameList", jsonArray);
            PacketSenderThread.getInstance().send(packet);
            return;
        }

        if (isBlock) {
            Packet packet = new Packet(ServiceType.BLOCK_USER);
            packet.setField("targetUser", contact.getUserId());
            packet.setField("type", AzContact.TYPE_BLOCK_MESSAGE);
            PacketSenderThread.getInstance().send(packet);
        } else {
            Packet packet = new Packet(ServiceType.UNBLOCK_USER);
            packet.setField("targetUser", contact.getUserId());
            packet.setField("type", AzContact.TYPE_UNBLOCK);
            PacketSenderThread.getInstance().send(packet);
        }
    }

    public void getBlockType(String chatSdkUserId, ChatSdkBlockTypeListener chatSdkBlockTypeListener) {
        this.chatSdkBlockTypeListener = chatSdkBlockTypeListener;
        // get thong tin cua thang user nay
        AzContact contact = UserManager.getInstance().getContactByChatSdkUserId(chatSdkUserId);
        if (contact == null || contact.getUserId() == 0) {
            // get user info from ChatSDK user id
            Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERNAME);
            packet.setField("purpose", Constant.GET_USER_INFO_TO_VIEW_BLOCK);
            packet.setField("appId", ChatSdkClient.getAppId());
            JSONArray jsonArray = new JSONArray();
            jsonArray.put(chatSdkUserId);
            packet.setField("usernameList", jsonArray);
            PacketSenderThread.getInstance().send(packet);
            return;
        } else {
            this.chatSdkBlockTypeListener.onBlockTypeReceiver(chatSdkUserId,
                    Common.userDb.getBlockType(contact.getUserId()));
        }

        Packet packet = new Packet(ServiceType.GET_RELATIONSHIP_WITH_USER);
        packet.setField("targetUser", contact.getUserId());
        PacketSenderThread.getInstance().send(packet);
    }

    public void getListBock(ChatSdkBlockListListener chatSdkBlockListListener) {
        this.chatSdkBlockListListener = chatSdkBlockListListener;

        // send request get list block
        Packet packet = new Packet(ServiceType.LIST_LOCKED_USER);
        packet.setField("page", 1);
        PacketSenderThread.getInstance().send(packet);
    }

    public void registerRecentListener(ChatSdkKeyboardRecentListener chatSdkKeyboardRecentListener) {
        this.chatSdkKeyboardRecentListener = chatSdkKeyboardRecentListener;
    }

    public void updateMyInfo(String name) {
        SendPacketBusiness.updateInfo(name);
    }

    public void updateUserInfo(JSONObject jsonContact) {
        try {
            String chatSdkUserId = jsonContact.getString("chatSdkUserId");
            String name = jsonContact.optString("name", Common.context.getString(R.string.chatsdk_no_name));
            String avatar = jsonContact.optString("avatar", "");
            int status = jsonContact.optInt("status", -1);
            long lastVisitDate = jsonContact.optLong("lastVisitDate", -1);
            AzContact azContact = UserManager.getInstance().getContactByChatSdkUserId(chatSdkUserId);
            if (name != null && name.length() > 0)
                azContact.setName(name);
            if (avatar != null && avatar.length() > 0)
                azContact.setAvatar(avatar);
            if (status > 0)
                azContact.setStatus(status);
            if (name != null && name.length() > 0)
                azContact.setName(name);
            if (lastVisitDate > 0)
                azContact.setLastVisitDate(lastVisitDate);
            UserManager.getInstance().addContact(azContact);
            Common.userDb.updateContact(azContact);
            if (azContact != null)
                NotifyService.notifyUpdateInfo(azContact.getUserId(), true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void createGroup(String groupName, List<String> chatSdkUserIds) {
        GroupUtils groupUtils = new GroupUtils();
        groupUtils.createGroup(groupName, chatSdkUserIds);
    }

    public void createGroup(String groupName, List<String> chatSdkUserIds, String tag) {
        GroupUtils groupUtils = new GroupUtils();
        groupUtils.createGroup(groupName, chatSdkUserIds, tag);
    }

    public void onDoneCreateGroup(Context context, int groupId, int result, boolean isLiveSupport) {
        if (result == Constant.ChatGroup.Create.RESULT_NEW_GROUP) {
            if (groupId > 0) {
                Intent intent1 = new Intent(context, ChatGroupActivity.class);
                if (isLiveSupport) {
                    intent1.putExtra("live_support", true);
                }
                intent1.putExtra(Constant.USER_ID, groupId);
                context.startActivity(intent1);
            }
        } else if (result == Constant.ChatGroup.Create.RESULT_EXIST_GROUP) {
            if (groupId > 0) {
                Intent intent1 = new Intent(context, ChatGroupActivity.class);
                if (isLiveSupport) {
                    intent1.putExtra("live_support", true);
                }
                intent1.putExtra(Constant.USER_ID, groupId);
                context.startActivity(intent1);
            }
        } else {
            Utils.reportMessage(context, context.getString(R.string.chatsdk_create_group_error));
        }
    }

    public void addUsersToGroup(int groupId, List<String> chatSdkUserIds) {
        GroupUtils groupUtils = new GroupUtils();
        groupUtils.inviteToGroup(groupId, chatSdkUserIds);
    }

    public void onDoneAddUsersToGroup(Context context, int groupId) {
        Intent intent = new Intent(context, ChatGroupActivity.class);
        intent.putExtra(Constant.USER_ID, groupId);
        context.startActivity(intent);
    }

    public void onCreateOrAddUsersToGroupError(Context context, int r) {
        if (r == Constant.INVITE_GROUP_NO_USERID) {
            Utils.reportMessage(context, context.getString(R.string.chatsdk_invite_no_userid_error));
        } else if (r == Constant.CREATE_GROUP_USERID_NOT_ENOUGH) {
            Utils.reportMessage(context, context.getString(R.string.chatsdk_create_userid_not_enough_error));
        }
    }

    public void showNotification(Context context, Bundle data) {
        Log.e("data", data.toString());
        int userId = 0;
        String sUserId = data.getString("pushFromId");
        int pushMsgId = Integer.parseInt(data.getString("pushMsgId", "0"));
        try {
            userId = Integer.parseInt(sUserId);
            if (userId == Common.userId)
                return;
        } catch (NumberFormatException ex) {
            ex.printStackTrace();
        }
        int groupId = 0;
        String sGroupId = data.getString("group");
        try {
            assert sGroupId != null;
            groupId = Integer.parseInt(sGroupId);
        } catch (NumberFormatException ex) {
            ex.printStackTrace();
        }

        //check xem co show notification khong
        if (groupId > 0) {
            if (pushMsgId > 0 && userId > 0)
                SendPacketBusiness.responseMessageGroup(pushMsgId, groupId, userId);

            if (Utils.getMuteNotification(groupId, Constant.CHAT_TYPE_GROUP) == Constant.NotificationSetting.MUTE)
                return;
        } else {
            //send delivered
            if (pushMsgId > 0 && userId > 0)
                HaveMessage.sendReport(pushMsgId, userId);

            if (Utils.getMuteNotification(userId, Constant.CHAT_TYPE_PRIVATE) == Constant.NotificationSetting.MUTE)
                return;
        }

        int packetType = 0;
        String sPacketType = data.getString("pushPacketType");
        try {
            assert sPacketType != null;
            packetType = Integer.parseInt(sPacketType);
        } catch (NumberFormatException ex) {
            ex.printStackTrace();
        }
        String text = data.getString("pushMessage", "");
        int chatType;
        int isSlient = data.getInt("isSlient", 0);
        if (isSlient == 1) {//end call
            if (CallUtil.currentCall != null && CallUtil.currentCall.getCurrentStatus() <= 200
                    && CallUtil.currentCall.getCurrentStatus() >= 100) {
                if (Common.incomeCallChangeStatusListener != null) {
                    Common.incomeCallChangeStatusListener.onChangeStatus(CallUtil.currentCall.getCallId(), 700, "", 0);
                    CallUtil.stopCall1();
                }
            }
        } else if (packetType == ServiceType.CALL_INVITE.getValue()
                || packetType == ServiceType.WEBRTC_CALL_INVITE.getValue()
                || packetType == 602) {
            //check xem user ton tai chua thi tao user
//            AzContact contact = UserManager.getInstance().getContactUserId(userId);
//            String name = data.getString("pushFrom", "NoName");

            System.out.println("Push call");
            ChatSdkClient.getInstance().connectIfDiconnect();
            //show call len

            //NotifyService.notifyIncomeCallFromPush(userId, name);
        } else {
            int msgType = Constant.TYPE_MESSAGE_INCOME;
            if (packetType == ServiceType.HAVE_MESSAGE_CHAT_GROUP.getValue()) {
                chatType = Constant.CHAT_TYPE_GROUP;
                int type = data.getInt("type");
                if (type == Constant.TYPE_GROUP_MESSAGE) {
                    msgType = Constant.TYPE_MESSAGE_INCOME;
                } else if (type == Constant.TYPE_GROUP_IMAGE) {
                    msgType = Constant.TYPE_PICTURE_URL;
                } else if (type == Constant.TYPE_GROUP_VOICE) {
                    msgType = Constant.TYPE_AUDIO_URL;
                } else if (type == Constant.TYPE_GROUP_STICKER) {
                    msgType = Constant.TYPE_STICKER_INCOME;
                } else if (type == Constant.TYPE_GROUP_LOCATION) {
                    msgType = Constant.TYPE_LOCATION_INCOME;
                } else if (type == Constant.TYPE_GROUP_VIDEO || type == Constant.TYPE_GROUP_FILE) {
                    msgType = Constant.TYPE_FILE_INCOME;
                }
            } else {
                chatType = Constant.CHAT_TYPE_PRIVATE;
                if (packetType == ServiceType.HAVE_MESSAGE.getValue()) {
                    msgType = Constant.TYPE_MESSAGE_INCOME;
                } else if (packetType == ServiceType.MESSAGE_STICKER.getValue()) {
                    msgType = Constant.TYPE_STICKER_INCOME;
                } else if (packetType == ServiceType.MESSAGE_FILE_URL.getValue()) {
                    String sType = data.getString("pushMsgType", "");
                    int type = 0;
                    try {
                        type = Integer.parseInt(sType);
                    } catch (NumberFormatException ex) {
                        ex.printStackTrace();
                    }
                    if (type == 1) {
                        msgType = Constant.TYPE_PICTURE_URL;
                    } else if (type == 2) {
                        msgType = Constant.TYPE_AUDIO_URL;
                    } else if (type == 8 || type == 9) {
                        msgType = Constant.TYPE_FILE_INCOME;
                    }
                } else if (packetType == ServiceType.SEND_LOCATION.getValue()) {
                    msgType = Constant.TYPE_LOCATION_INCOME;
                }
            }

            String name = data.getString("pushFrom");
            String groupName = data.getString("groupName");
            Notification.showPushNotification(context, userId, groupId, chatType, msgType, text, name, groupName);
        }
    }


    //cho gcm emma
    private Intent homeIntent;
    private String notificationTitle;

    public void setHomeIntent(Intent homeIntent) {
        this.homeIntent = homeIntent;
    }

    public void enableSingleNotification(Intent homeIntent, String notificationTitle) {
        this.homeIntent = homeIntent;
        this.notificationTitle = notificationTitle;
    }

    public void setNotificationDisplay(boolean isNotificationDisplay) {
        Utils.log("isClickFromNotification=" + isNotificationDisplay);
        //dang display, click vao thi se kill notification
        if (isNotificationDisplay)
            PrefUtils.putBoolean(Constant.PREF_IS_NOTIFICATION_DISPLAY, false);
    }

    public void clearAllNotification() {
        NotificationManager nm = (NotificationManager) Common.context.getSystemService(Common.context.NOTIFICATION_SERVICE);
        nm.cancel(Notification.notificationIdDef);
        nm.cancel(Notification.notificationIdDefCall);
        nm.cancel(Notification.notificationIdDefCallIn);
    }

    public Intent getHomeIntent() {
        return homeIntent;
    }

    public String getNotificationTitle() {
        return notificationTitle;
    }

    public void setAppName(String appName) {
        if (appName == null || appName.length() == 0)
            return;
        this.appName = appName;
    }

    public String getAppName() {
        return appName;
    }


    /**
     * TODO: api network
     */
    public List<ChatSdkConversation> getListChatSdkConversation(long minConverstionModified) {
        if (minConverstionModified == 0)
            minConverstionModified = 8999999999999999999L;
        return Common.messageDb.getListChatSdkConversation(minConverstionModified);
    }

    public List<ChatSdkMessage> getListChatSdkMessage(int conversationId, long minMessageCreate) {
        if (minMessageCreate == 0)
            minMessageCreate = 8999999999999999999L;
        Conversation conversation = Common.messageDb.getConversationById(conversationId);
        if (conversation != null)
            return Common.messageDb.getChatSdkMessage(conversation.getUserId(), minMessageCreate);
        else
            return new ArrayList<>();
    }

    private ChatSdkMessageListener chatSdkMessageListener;
    private ChatSdkConversationListener chatSdkConversationListener;
    private ChatSdkSyncConversationListener chatSdkSyncConversationListener;
    private ChatSdkSyncMessageListener chatSdkSyncMessageListener;
    private ChatSdkReportSentMessageListener chatSdkReportSentMessageListener;

    public void registerMessageListener(ChatSdkMessageListener chatSdkMessageListener) {
        this.chatSdkMessageListener = chatSdkMessageListener;
    }

    public ChatSdkMessageListener getChatSdkMessageListener() {
        return chatSdkMessageListener;
    }

    //sync all conversations from cloud server
    public void syncConversationListener(ChatSdkSyncConversationListener chatSdkSyncConversationListener) {
        this.chatSdkSyncConversationListener = chatSdkSyncConversationListener;
        SendPacketBusiness.getListConversation();
    }

    public ChatSdkSyncConversationListener getChatSdkSyncConversationListener() {
        return chatSdkSyncConversationListener;
    }

    //sync all messages of the conversation from cloud server
    public void syncMessageListener(int conversationId, ChatSdkSyncMessageListener chatSdkSyncMessageListener) {
        this.chatSdkSyncMessageListener = chatSdkSyncMessageListener;

        //send requese
        Conversation conversation = Common.messageDb.getConversationById(conversationId);
        if (conversation != null) {
            long modifiedMsg = conversation.getModifiedMsg();
            int chatType = conversation.getChatType();
            int chatId = conversation.getUserId();
            SendPacketBusiness.getListMessage(chatId, chatType, modifiedMsg);
        }
    }

    public void registerChatSdkSyncMessageListener(ChatSdkSyncMessageListener chatSdkSyncMessageListener) {
        this.chatSdkSyncMessageListener = chatSdkSyncMessageListener;
    }

    public ChatSdkSyncMessageListener getChatSdkSyncMessageListener() {
        return chatSdkSyncMessageListener;
    }

    public void registerChatSdkReportSentMessageListener(ChatSdkReportSentMessageListener chatSdkReportSentMessageListener) {
        this.chatSdkReportSentMessageListener = chatSdkReportSentMessageListener;
    }

    public ChatSdkReportSentMessageListener getChatSdkReportSentMessageListener() {
        return this.chatSdkReportSentMessageListener;
    }

    public void registerChatSdkConversationListener(ChatSdkConversationListener chatSdkConversationListener) {
        this.chatSdkConversationListener = chatSdkConversationListener;
    }

    public ChatSdkConversationListener getChatSdkConversationListener() {
        return chatSdkConversationListener;
    }

    private void sendMessage(String chatSdkUserId, int groupId, String text, long created, int chatType, int type, int stickerCatId, String stickerName, String pathFile, String lat, String lng, double duration) {
        AzContact contact = UserManager.getInstance().getContactByChatSdkUserId(chatSdkUserId);
        Group group = GroupManager.getInstance().getGroup(groupId);
        int userId = 0;
        String name = "", avatar = "";
        if (chatType == Constant.CHAT_TYPE_PRIVATE) {
            if (contact != null) {
                userId = contact.getUserId();
                name = contact.getName();
                avatar = contact.getAvatar();
            } else {
                //cho doi lay info xong moi send tin nhan
                ObjectMessage objectMessage = new ObjectMessage();
                objectMessage.chatSdkUserId = chatSdkUserId;
                objectMessage.message = new ChatSdkMessage();
                objectMessage.message.setText(text);
                objectMessage.message.setCreated(System.currentTimeMillis());
                objectMessage.message.setType(type);
                objectMessage.message.setFilePath(pathFile);
                objectMessage.message.setAudioDuration(duration);
                objectMessage.message.setLocationLat(lat);
                objectMessage.message.setLocationLng(lng);
                objectMessage.message.setStickerCatId(stickerCatId);
                objectMessage.message.setStickerName(stickerName);
                WaitForUserInfoPacket.addQueueMessage(objectMessage);
                return;
            }
        } else if (chatType == Constant.CHAT_TYPE_GROUP) {
            if (group != null) {
                userId = group.getGroupId();
                name = group.getGroupName();
                avatar = group.getAvatarSmall();
            } else {
                //cho doi lay info xong moi send tin nhan
                ObjectMessage objectMessage = new ObjectMessage();
                objectMessage.chatSdkUserId = "group_" + groupId;
                objectMessage.groupId = groupId;
                objectMessage.message = new ChatSdkMessage();
                objectMessage.message.setText(text);
                objectMessage.message.setCreated(System.currentTimeMillis());
                objectMessage.message.setType(type);
                objectMessage.message.setFilePath(pathFile);
                objectMessage.message.setAudioDuration(duration);
                objectMessage.message.setLocationLat(lat);
                objectMessage.message.setLocationLng(lng);
                objectMessage.message.setStickerCatId(stickerCatId);
                objectMessage.message.setStickerName(stickerName);
                WaitForUserInfoPacket.addQueueMessage(objectMessage);
                return;
            }
        }
        Date date = new Date(created);
        String datetime = DateTimeUtils.getStringTime(date);
        IMMessage imMessage = new IMMessage(Common.userId, userId, text, datetime, type, chatType);
        imMessage.setMsgId(++Common.messageId);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setState(Constant.MESSAGE_SENDING);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setStickerCategory(stickerCatId);
        imMessage.setStickerName(stickerName);
        imMessage.setPath(pathFile);
        imMessage.setLongitude(lng);
        imMessage.setLatitude(lat);
        imMessage.setDuration(duration);
        imMessage.setAddress(text);
        if (pathFile != null && pathFile.length() > 0) {
            File file = new File(pathFile);
            if (file.exists())
                imMessage.setFileSize((int) file.length());
        }


        Conversation conversation = Common.messageDb.getConversationByUserId(userId, chatType);
        boolean isConversationExist = false;
        if (conversation == null) {
            conversation = new Conversation();
            isConversationExist = false;
        } else {
            isConversationExist = true;
        }
        conversation.setUserId(userId);
        conversation.setText(text);
        conversation.setDatetime(datetime);
        conversation.setType(type);
        conversation.setChatType(chatType);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), Common.context));
        conversation.setName(name);
        conversation.setAvatar(avatar);
        conversation.setState(imMessage.getState());
        if (isConversationExist) {
            Common.messageDb.updateConversation(conversation);
        } else {
            int id = Common.messageDb.insertConversation(conversation);
            conversation.setId(id);
        }
        imMessage.setConversationId(conversation.getId());
        Common.messageDb.insertMessage(imMessage);

        //send message to server
        if (type == Constant.TYPE_MESSAGE_SENT || type == Constant.TYPE_MESSAGE_SENT_L || type == Constant.TYPE_MESSAGE_INCOME || type == Constant.TYPE_MESSAGE_INCOME_L) {
            if (chatType == Constant.CHAT_TYPE_PRIVATE)
                Common.mSendPacketBusiness.sendMessageToUser(imMessage);
            else if (chatType == Constant.CHAT_TYPE_GROUP)
                Common.mSendPacketBusiness.sendMessageToGroup(imMessage, group.getGroupName());
        } else if (type == Constant.TYPE_STICKER_SENT || type == Constant.TYPE_STICKER_INCOME) {
            if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                int width, height;
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(Common.stickerPath + "/" + stickerCatId + "/" + stickerName, options);
                width = options.outWidth;
                height = options.outHeight;
                Common.mSendPacketBusiness.sendStickerToUser(imMessage, stickerCatId, stickerName, width, height);
            } else if (chatType == Constant.CHAT_TYPE_GROUP) {
                int width, height;
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(Common.stickerPath + "/" + stickerCatId + "/" + stickerName, options);
                width = options.outWidth;
                height = options.outHeight;
                Common.mSendPacketBusiness.sendStickerToGroup(imMessage, stickerCatId, stickerName, group.getGroupName(), width, height);
            }
        } else if (type == Constant.TYPE_AUDIO_INCOME || type == Constant.TYPE_AUDIO_SENT || type == Constant.TYPE_AUDIO_URL || type == Constant.TYPE_PICTURE_INCOME || type == Constant.TYPE_PICTURE_SENT || type == Constant.TYPE_PICTURE_URL || type == Constant.TYPE_FILE_SENT || type == Constant.TYPE_FILE_INCOME) {
            File file = new File(pathFile);
            int length = (int) file.length();
            Attachment attachment = new Attachment();
            attachment.setFileSize(length);
            attachment.setType(Constant.ATTACHMENT_TYPE_IMAGE);
            attachment.setPath(pathFile);
            String filename = "";
            if (pathFile != null) {
                String[] strArray = pathFile.split("/");
                if (strArray != null && strArray.length > 0)
                    filename = strArray[strArray.length - 1];
            }
            attachment.setName(filename);
            FileMessageManager.getInstance().putFileMessage(imMessage.getMsgId(), imMessage);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
                UploadFileToServer uploadFileToServer = new UploadFileToServer(imMessage.getMsgId(), pathFile, userId,
                        attachment);
                uploadFileToServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
                AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(), uploadFileToServer);
            } else {
                UploadFileToServer uploadFileToServer = new UploadFileToServer(imMessage.getMsgId(), pathFile, userId,
                        attachment);
                uploadFileToServer.execute();
                AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(), uploadFileToServer);
            }
        } else if (type == Constant.TYPE_LOCATION_SENT || type == Constant.TYPE_LOCATION_INCOME) {
            if (chatType == Constant.CHAT_TYPE_PRIVATE)
                Common.mSendPacketBusiness.sendLocationToUser(imMessage);
            else if (chatType == Constant.CHAT_TYPE_GROUP)
                Common.mSendPacketBusiness.sendLocationToGroup(imMessage, group.getGroupName());
        }
        //tao object tra ve
        if (ChatSdkClient.getInstance().getChatSdkMessageListener() != null) {
            ChatSdkMessage message = Utils.gen(imMessage);
            ChatSdkClient.getInstance().getChatSdkMessageListener().onAddMessage(message);
        }
        if (ChatSdkClient.getInstance().getChatSdkConversationListener() != null) {
            ChatSdkConversation chatSdkConversation = Utils.gen(conversation);
            ChatSdkClient.getInstance().getChatSdkConversationListener().onUpdateConversation(chatSdkConversation);
        }
    }

    /**
     * TODO: api send to user
     */
    public void sendTextToUser(String chatSdkUserId, String text) {
        sendTextToUser(chatSdkUserId, text, new Date().getTime());
    }

    public void sendTextToUser(String chatSdkUserId, String text, long created) {
        sendMessage(chatSdkUserId, 0, text, created, Constant.CHAT_TYPE_PRIVATE, Constant.TYPE_MESSAGE_SENT, 0, "", "", "", "", 0);
    }

    public void sendStickerToUser(String chatSdkUserId, int stickerCatId, String stickerName) {
        sendStickerToUser(chatSdkUserId, stickerCatId, stickerName, new Date().getTime());
    }

    public void sendStickerToUser(String chatSdkUserId, int stickerCatId, String stickerName, long created) {
        sendMessage(chatSdkUserId, 0, Common.context.getString(R.string.chatsdk_sticker), created, Constant.CHAT_TYPE_PRIVATE, Constant.TYPE_STICKER_SENT, stickerCatId, stickerName, "", "", "", 0);
    }

    public void sendAudioToUser(String chatSdkUserId, double duration, String audioPath) {
        sendAudioToUser(chatSdkUserId, duration, audioPath, new Date().getTime());
    }

    public void sendAudioToUser(String chatSdkUserId, double duration, String audioPath, long created) {
        sendMessage(chatSdkUserId, 0, Common.context.getString(R.string.chatsdk_audio), created, Constant.CHAT_TYPE_PRIVATE, Constant.TYPE_AUDIO_SENT, 0, "", audioPath, "", "", duration);
    }

    public void sendFileToUser(String chatSdkUserId, String fileName, String filePath) {
        sendFileToUser(chatSdkUserId, fileName, filePath, new Date().getTime());
    }

    public void sendFileToUser(String chatSdkUserId, String fileName, String filePath, long created) {
        if (fileName == null || fileName.length() == 0)
            fileName = Common.context.getString(R.string.chatsdk_file_message);
        sendMessage(chatSdkUserId, 0, fileName, created, Constant.CHAT_TYPE_PRIVATE, Constant.TYPE_FILE_SENT, 0, "", filePath, "", "", 0);
    }

    public void sendLocationToUser(String chatSdkUserId, String address, String lat, String lng) {
        sendLocationToUser(chatSdkUserId, address, lat, lng, new Date().getTime());
    }

    public void sendLocationToUser(String chatSdkUserId, String address, String lat, String lng, long created) {
        if (address == null || address.length() == 0)
            address = Common.context.getString(R.string.chatsdk_location);
        sendMessage(chatSdkUserId, 0, address, created, Constant.CHAT_TYPE_PRIVATE, Constant.TYPE_LOCATION_SENT, 0, "", "", lat, lng, 0);
    }

    public void sendVideoToUser(String chatSdkUserId, String fileName, String filePath) {
        sendVideoToUser(chatSdkUserId, fileName, filePath, new Date().getTime());
    }

    public void sendVideoToUser(String chatSdkUserId, String fileName, String filePath, long created) {
        if (fileName == null || fileName.length() == 0)
            fileName = Common.context.getString(R.string.chatsdk_file_message);
        sendMessage(chatSdkUserId, 0, fileName, created, Constant.CHAT_TYPE_PRIVATE, Constant.TYPE_VIDEO_SEND, 0, "", filePath, "", "", 0);
    }

    /**
     * TODO: api send to group
     */
    public void sendTextToGroup(int groupId, String text) {
        sendTextToGroup(groupId, text, new Date().getTime());
    }

    public void sendTextToGroup(int groupId, String text, long created) {
        sendMessage("", groupId, text, created, Constant.CHAT_TYPE_GROUP, Constant.TYPE_MESSAGE_SENT, 0, "", "", "", "", 0);
    }

    public void sendStickerToGroup(int groupId, int stickerCatId, String stickerName) {
        sendStickerToGroup(groupId, stickerCatId, stickerName, new Date().getTime());
    }

    public void sendStickerToGroup(int groupId, int stickerCatId, String stickerName, long created) {
        sendMessage("", groupId, Common.context.getString(R.string.chatsdk_sticker), created, Constant.CHAT_TYPE_GROUP, Constant.TYPE_STICKER_SENT, stickerCatId, stickerName, "", "", "", 0);
    }

    public void sendAudioToGroup(int groupId, double duration, String audioPath) {
        sendAudioToGroup(groupId, duration, audioPath, new Date().getTime());
    }

    public void sendAudioToGroup(int groupId, double duration, String audioPath, long created) {
        sendMessage("", groupId, Common.context.getString(R.string.chatsdk_audio), created, Constant.CHAT_TYPE_GROUP, Constant.TYPE_AUDIO_SENT, 0, "", audioPath, "", "", duration);
    }

    public void sendFileToGroup(int groupId, String fileName, String filePath) {
        sendFileToGroup(groupId, fileName, filePath, new Date().getTime());
    }

    public void sendFileToGroup(int groupId, String fileName, String filePath, long created) {
        if (fileName == null || fileName.length() == 0)
            fileName = Common.context.getString(R.string.chatsdk_file_message);
        sendMessage("", groupId, fileName, created, Constant.CHAT_TYPE_GROUP, Constant.TYPE_FILE_SENT, 0, "", filePath, "", "", 0);
    }

    public void sendLocationToGroup(int groupId, String address, String lat, String lng) {
        sendLocationToGroup(groupId, address, lat, lng, new Date().getTime());
    }

    public void sendLocationToGroup(int groupId, String address, String lat, String lng, long created) {
        if (address == null || address.length() == 0)
            address = Common.context.getString(R.string.chatsdk_location);
        sendMessage("", groupId, address, created, Constant.CHAT_TYPE_GROUP, Constant.TYPE_LOCATION_SENT, 0, "", "", lat, lng, 0);
    }

    /**
     * TODO: api send to conversation
     */
    public void sendTextToConversation(int conversationId, String text) {
        Conversation conversation = Common.messageDb.getConversationById(conversationId);
        if (conversation == null)
            return;
        if (conversation.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
            AzContact contact = UserManager.getInstance().getContactUserId(conversation.getUserId());
            if (contact != null)
                sendTextToUser(contact.getChatSdkUserId(), text);
        } else {
            sendTextToGroup(conversation.getGroupId(), text);
        }
    }

    public void sendStickerToConversation(int conversationId, int stickerCatId, String stickerName) {
        String text = Common.context.getString(R.string.chatsdk_sticker);
        Conversation conversation = Common.messageDb.getConversationById(conversationId);
        if (conversation == null)
            return;
        if (conversation.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
            AzContact contact = UserManager.getInstance().getContactUserId(conversation.getUserId());
            if (contact != null)
                sendStickerToUser(contact.getChatSdkUserId(), stickerCatId, stickerName);
        } else {
            sendStickerToGroup(conversation.getGroupId(), stickerCatId, stickerName);
        }
    }

    public void sendAudioToConversation(int conversationId, double audioDuration, String audioPath) {
        String text = Common.context.getString(R.string.chatsdk_audio);
        Conversation conversation = Common.messageDb.getConversationById(conversationId);
        if (conversation == null)
            return;
        if (conversation.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
            AzContact contact = UserManager.getInstance().getContactUserId(conversation.getUserId());
            if (contact != null)
                sendAudioToUser(contact.getChatSdkUserId(), audioDuration, audioPath);
        } else {
            sendAudioToGroup(conversation.getGroupId(), audioDuration, audioPath);
        }
    }

    public void sendFileToConversation(int conversationId, String fileName, String filePath) {
        String text = Common.context.getString(R.string.chatsdk_audio);
        Conversation conversation = Common.messageDb.getConversationById(conversationId);
        if (conversation == null)
            return;
        if (conversation.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
            AzContact contact = UserManager.getInstance().getContactUserId(conversation.getUserId());
            if (contact != null)
                sendFileToUser(contact.getChatSdkUserId(), fileName, filePath);
        } else {
            sendFileToGroup(conversation.getGroupId(), fileName, filePath);
        }
    }

    public void sendLocationToConversation(int conversationId, String address, String locationLat, String locationLng) {
        String text = Common.context.getString(R.string.chatsdk_audio);
        Conversation conversation = Common.messageDb.getConversationById(conversationId);
        if (conversation == null)
            return;
        if (conversation.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
            AzContact contact = UserManager.getInstance().getContactUserId(conversation.getUserId());
            if (contact != null)
                sendLocationToUser(contact.getChatSdkUserId(), address, locationLat, locationLng);
        } else {
            sendLocationToGroup(conversation.getGroupId(), address, locationLat, locationLng);
        }
    }

    /**
     * TODO: api group
     */
    private ChatSdkMakeChatGroupListener chatSdkMakeChatGroupListener;

    public ChatSdkMakeChatGroupListener getChatSdkMakeChatGroupListener() {
        return this.chatSdkMakeChatGroupListener;
    }

    public void makeGroup(List<String> chatSdkUserIds, String groupName, ChatSdkMakeChatGroupListener chatSdkMakeChatGroupListener) {
        this.chatSdkMakeChatGroupListener = chatSdkMakeChatGroupListener;
        JSONArray array = new JSONArray();
        for (String chatSdkUserId : chatSdkUserIds) {
            AzContact contact = UserManager.getInstance().getContactByChatSdkUserId(chatSdkUserId);
            if (contact == null || contact.getUserId() == 0) {//need request get userId
                array.put(chatSdkUserId);
            }
        }
        if (array.length() > 0) {//neu chua du het info thi get
            HandlerGroupData handlerGroupData = new HandlerGroupData();
            handlerGroupData.chatSdkUserIds = chatSdkUserIds;
            handlerGroupData.groupName = groupName;
            handlerGroupData.action = ServiceType.MAKE_CHAT_GROUP.getValue();
            HandlerGroupData.handlerGroupDatas.add(handlerGroupData);
            SendPacketBusiness.getListUserIdByChatSdkUserId(array, Constant.GET_USER_INFO_FOR_HANDLE_GROUP);
            return;
        }
    }

    private ChatSdkCountNotifyListener chatSdkCountNotifyListener;

    public void registerCountNotifyListener(ChatSdkCountNotifyListener chatSdkCountNotifyListener) {
        this.chatSdkCountNotifyListener = chatSdkCountNotifyListener;
        if (Common.messageDb != null)
            chatSdkCountNotifyListener.onUpdateCountNotify(Common.messageDb.getCountMessageUnread());
    }

    public ChatSdkCountNotifyListener getCountNotifyListener() {
        return chatSdkCountNotifyListener;
    }

    public void sendApplicationStateChange(int state) {
        SendPacketBusiness.applicationStateChange(state);
    }

    public int getCountNotify() {
        if (Common.messageDb != null)
            return Common.messageDb.getCountMessageUnread();
        return 0;
    }

    private ChatSdkChangePasswordListener chatSdkChangePasswordListener;

    public void changePassword() {
        Packet packet = new Packet(ServiceType.CHANGE_PASSWORD);
        PacketSenderThread.getInstance().send(packet);
    }

    public void registerChangePasswordListener(ChatSdkChangePasswordListener chatSdkChangePasswordListener) {
        this.chatSdkChangePasswordListener = chatSdkChangePasswordListener;
    }

    public ChatSdkChangePasswordListener getChatSdkChangePasswordListener() {
        return this.chatSdkChangePasswordListener;
    }

    private boolean isEnableNotifyGroupEven = false;

    public boolean isEnableNotifyGroupEven() {
        return isEnableNotifyGroupEven;
    }

    public void setEnableNotifyGroupEven(boolean enableNotifyGroupEven) {
        isEnableNotifyGroupEven = enableNotifyGroupEven;
    }

    public void sendPacketOffline() {
        SendPacketBusiness.sendPacketOffline();
    }

    public void getConversations() {
        SendPacketBusiness.getListConversation();
    }

    public void getConversationsPage(int page) {
        SendPacketBusiness.getListConversation(page);
    }

    public void getFiles() {
        SendPacketBusiness.getListFile();
    }

    public boolean isOnNotificationApp() {
        return PrefUtils.getInt(Constant.PREF_MUTE_MESSAGE_NOTIFICATION, 0) == 0;
    }

    public void setOnNotificationApp(boolean isOn) {
        PrefUtils.putInt(Constant.PREF_MUTE_MESSAGE_NOTIFICATION, isOn ? 0 : 1);
    }

    public void setUseSsl(boolean useSsl) {
        Common.useSsl = useSsl;
    }

    public void getFilesByPage(long lastCreated) {
        SendPacketBusiness.getListFile(lastCreated);
    }

    public long getLastFileUpdateTime() {
        return PrefUtils.getLong(Constant.PREF_OLDEST_LOADED_FILE, 0);
    }

    //charging mobigo
    public void chargingMobigo(String phoneNumber) {
        SendPacketBusiness.chargingMobigo(phoneNumber);
    }

    public void unServiceMobigo() {
        SendPacketBusiness.unServiceMobigo();
    }

    public void getListCallLog() {
        SendPacketBusiness.getCallLogList();
    }
}
