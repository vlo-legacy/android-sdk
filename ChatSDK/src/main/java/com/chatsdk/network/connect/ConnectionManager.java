package com.chatsdk.network.connect;

import android.content.Context;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.util.RsaEncypt;
import com.facebook.device.yearclass.YearClass;

import org.json.JSONObject;

import java.net.InetSocketAddress;

/**
 * @author Zaider
 */
public class ConnectionManager {
    public static int CONNECTION_TYPE_MASTER = 1;
    public static int CONNECTION_TYPE_SLAVE = 2;
    public static TcpClient slaveClient;
    public static TcpClient masterClient;
    /**
     * IP cua SlaveServer lay dc tu MasterServer
     */
    public static String slaveChatSdkServerIp;
    /**
     * Port cua SlaveServer lay dc tu MasterServer
     */
    public static int slaveChatSdkServerPort = 0;
    /**
     * Da dang nhap thanh cong vao Slave Server hay chua
     */
    public static boolean loggedInSlaveServer = false;

    public static int currentMasterServerIndex = 0;

    /**
     * Thuc hien ket noi den ChatSDK Master server de lay Slave server. Khi lay
     * dc Slave server add thi ket noi den slave server va gui goi tin login
     *
     * @param addr
     * @param masterIoHandler
     */
    public static void tryConnectToMasterServer(InetSocketAddress addr, MasterIoHandler masterIoHandler) {
        masterClient = new TcpClient(masterIoHandler, addr, Common.useSsl, Constant.sslAcceptedHostname);
        masterClient.setConnectionType(CONNECTION_TYPE_MASTER);
        try {
            masterClient.start();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void tryConnectToSlaveServer() {
        if (slaveChatSdkServerPort > 0) {
            SlaveIoHandler slaveIoHandler;
            if (slaveClient != null) {
                slaveIoHandler = (SlaveIoHandler) slaveClient.getHandler();
            } else {
                slaveIoHandler = new SlaveIoHandler();
            }

            slaveClient = new TcpClient(slaveIoHandler, slaveChatSdkServerIp, slaveChatSdkServerPort, Common.useSsl, Constant.sslAcceptedHostname);
            slaveClient.setConnectionType(CONNECTION_TYPE_SLAVE);
            try {
                slaveClient.start();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    @SuppressWarnings("deprecation")
    public static void loginToSlaveServer() {
        JSONObject tokenJson = new JSONObject();
        try {
            tokenJson.put("chatSdkUserID", ChatSdkClient.getChatSdkUserId());
            tokenJson.put("userCredentials", ChatSdkClient.getUserCredentials());
            tokenJson.put("sdkVersion", Constant.SDK_VERSION);
        } catch (Exception e) {
            e.printStackTrace();
        }
        String tokenStringPlaintext = tokenJson.toString();
        String token;
        try {
            token = RsaEncypt.encryptBase64(ChatSdkClient.getPublicKey(), tokenStringPlaintext);
        } catch (Exception ex) {
            ex.printStackTrace();
            System.out.println("Public key incorrect! Please check public key!");
            return;
        }

        Packet packet = new Packet(ServiceType.AUTHENTICATION_2_STEP);
        packet.setField("fullname", ChatSdkClient.getFullName());
        packet.setField("token", token);
        packet.setField("appId", ChatSdkClient.getAppId());
        packet.setField("platform", 1);
        packet.setField("platformVersion", android.os.Build.VERSION.RELEASE);
        String sessionToken = PrefUtils.getString(Constant.PREF_SESSION_TOKEN, null);
        int sessionId = PrefUtils.getInt(Constant.PREF_SESSION_ID, 0);
        if (sessionToken != null && sessionId > 0) {
            packet.setField("sessionToken", sessionToken);
            packet.setField("sessionId", sessionId);
        }
        packet.setField("sdkVersion", Constant.SDK_VERSION);
        packet.setField("deviceName", android.os.Build.MODEL);
        WindowManager wm = (WindowManager) Common.context.getSystemService(Context.WINDOW_SERVICE);
        Display display = wm.getDefaultDisplay();
        int width = display.getWidth();
        int height = display.getHeight();
        String strScreenSize = width + "*" + height;
        packet.setField("screenSize", strScreenSize);
        String codecs = "";
        int density = Common.context.getResources().getDisplayMetrics().densityDpi;
        int year = YearClass.get(Common.context);
        if (density < DisplayMetrics.DENSITY_XHIGH || year < 2013) {
            codecs = "pcmu";
        } else {
            codecs = "opus;ilbc;pcmu";
        }
        packet.setField("audioCodecs", codecs);

        try {
            SlaveIoHandler slaveIoHandler = (SlaveIoHandler) slaveClient.getHandler();
            slaveIoHandler.setNeedReconnect(true);
            slaveClient.send(packet);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

}
