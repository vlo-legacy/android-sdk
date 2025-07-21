package com.chatsdk.common;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Point;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Handler;
import android.os.Vibrator;

import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.database.handler.CallLogHandler;
import com.chatsdk.database.handler.MessageHandler;
import com.chatsdk.database.handler.UserHandler;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.NotificationInfo;
import com.chatsdk.listener.AppUserInfoListener;
import com.chatsdk.listener.CallChangeStatusListener;

public class Common {
    // size
    public static Point screenSize;
    public static int maxWidthBubbleChatMessage;
    public static int minWidthBubbleChatMessage;
    public static int maxWidthBubbleChatSticker;
    public static int largerWidthBubbleChatPicture;
    public static int smallWidthBubbleChatPicture;
    public static int topOffsetKeyboardDefault = 554;
    public static int stickerHeight = 80;

    public static SharedPreferences preferences;
    public static boolean addingContacts = false;
    public static Context context;
    public static MessageHandler messageDb;
    public static UserHandler userDb;
    public static CallLogHandler callLogDb;
    public static boolean isChatting = false;
    public static boolean isShowLogo = false;
    public static int userId;
    public static String phoneNumber;
    public static String callUsername = "";
    public static boolean isConnecting = false;
    public static int messageId = (int) (System.currentTimeMillis() / 1000) - 1394583259;
    public static int groupId = (int) (System.currentTimeMillis() / 1000) - 1394583259;
    public static int currentPosition = 0;
    public static MediaPlayer mPlayer;
    public static int numFriendRequest = 0;
    public static int numFriendSuggest = 0;
    public static int numMessageUnread = 0;
    public static String stickerPath;
    public static int privacyReceiveMessage = 0;
    public static int privacyViewProfile = 0;
    public static int privacyComment = 0;
    public static int privacyPostProfile = 0;
    public static int privacyVisitHomePage = 1;
    public static boolean privacyAllowFindWifi = true;
    public static int privacyViewLikeComment = 0;
    public static Map<Integer, List<AzContact>> mRoomFriends = new HashMap<Integer, List<AzContact>>();
    public static boolean isCalling = false;
    public static boolean isWebRTCCalling = false;
    public static int callId;
    public static String relayServer;
    public static String signature;
    public static int relayPort;
    public static boolean isLoginFail = false;
    public static String errorText = "";
    public static boolean isMainScreen = false;
    public static int currentRoomId = -1;
    public static SoundPool sentSoundPool;
    public static SoundPool receivedSoundPool;
    public static int sentId;
    public static int receivedId;
    public static Vibrator vibrator;
    public static boolean isInRoom = false;
    public static boolean isInActivity = false;
    public static boolean isChatted = false;
    public static int newFriend = 0;
    public static String myCountryCode;
    public static boolean modifiedStickerDone = false;
    public static boolean useSsl = true;
    public static int badgeNumber = 0;
    //	public static ImageLoader imageLoader;
    // public static Handler handler;
    public static CallChangeStatusListener callChangeStatusListener;
    public static CallChangeStatusListener incomeCallChangeStatusListener;
    public static AppUserInfoListener appUserInfoListenerForCall;

    public static int chatId = 0;
    public static int chatType = 0;

    // business
    public static SendPacketBusiness mSendPacketBusiness;

    public static int appStatus;//status update/update complete

    public static int numConversation;
    public static NotificationInfo notificationInfo;

    public static Map<String, Integer> mapGetMessages = new HashMap<>();

    public static Handler handler;
}
