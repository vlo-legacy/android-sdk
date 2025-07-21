package com.chatsdk.activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.media.AudioManager;
import android.media.ThumbnailUtils;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Vibrator;
import android.provider.MediaStore;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentTransaction;
import androidx.core.content.ContextCompat;
import androidx.loader.content.CursorLoader;
import androidx.core.content.FileProvider;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager.widget.ViewPager.OnPageChangeListener;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.view.ActionMode;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.SparseBooleanArray;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AbsListView;
import android.widget.AbsListView.OnScrollListener;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.chatsdk.AzStackChatMenuFlag;
import com.chatsdk.AzStackClient;
import com.chatsdk.AzUI;
import com.chatsdk.R;
import com.chatsdk.adapter.EmoticonsPagerAdapter;
import com.chatsdk.adapter.MessageAdapter;
import com.chatsdk.adapter.MessageAdapter.OnMessageLongClick;
import com.chatsdk.adapter.StickerAdapter.EmotionClickListener;
import com.chatsdk.adapter.StickerIconAdapter;
import com.chatsdk.adapter.StickerIconAdapter.OnStickerChangeListener;
import com.chatsdk.business.AppUserManager;
import com.chatsdk.business.AsyncTaskProgressManager;
import com.chatsdk.business.FileMessageManager;
import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.business.SendPacketUtils;
import com.chatsdk.business.UploadFileThumbToServer;
import com.chatsdk.business.UploadFileToServer;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.AudioUtils;
import com.chatsdk.common.BitmapUtils;
import com.chatsdk.common.CallBack;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.common.Notify;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.Attachment;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.database.model.Sticker;
import com.chatsdk.extralibs.draw.GunDrawImage;
import com.chatsdk.extralibs.gallery.GunGConfig;
import com.chatsdk.extralibs.gallery.GunGPhoto;
import com.chatsdk.fragment.VoiceRecordFragment;
import com.chatsdk.fragment.VoiceRecordFragment.VoiceRecordListener;
import com.chatsdk.listener.ButtonChatListener;
import com.chatsdk.listener.ICusKeyboard.ChangeListMessageSizeListener;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.network.worker.ListConversation;
import com.chatsdk.sephiroth.widget.HListView;
import com.chatsdk.service.Notification;
import com.chatsdk.service.NotifyService;
import com.chatsdk.universalimageloader.core.ImageLoader;
import com.chatsdk.universalimageloader.core.listener.PauseOnScrollListener;
import com.chatsdk.view.CusListView;
import com.chatsdk.view.chat.CusEdittextChat;
import com.chatsdk.view.chat.CusEdittextChat.CusEdittextChatListener;
import com.chatsdk.view.chat.CusKeyboardController;
import com.chatsdk.view.chat.CusKeyboardWidget;
import com.chatsdk.view.chat.CusRelativeLayout;
import com.chatsdk.view.dialog.AzLoadInfoProgressDialog;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

public class ChatActivity extends CusActionbarActivity implements CallBack, OnMessageLongClick,
        EmotionClickListener,
        OnStickerChangeListener, ButtonChatListener, ChangeListMessageSizeListener,
        VoiceRecordListener, MessageAdapter.OnMessageClick {

    private CusListView lvMessages;
    private MessageAdapter adapter;
    private CusEdittextChat etChat;
    private AzLoadInfoProgressDialog progressDialog;

    private String picturePath;
    private static final int REQUEST_SELECT_PHOTO = 1;
    private static final int REQUEST_CAPTURE_PHOTO = 2;
    private static final int REQUEST_FEATHER = 3;
    public static final int REQUEST_LOCATION = 4;
    public static final int REQUEST_SEND_VOICE = 5;
    public static final int REQUEST_CHOOSE_FILE = 9;
    public static final int REQUEST_REVIEW_PHOTO_SELECT = 10;
    public static final int REQUEST_VIDEO_SELECT = 11;

    public static final int REQUEST_PERMISSION_CAMERA = 1;
    public static final int REQUEST_PERMISSION_GALLERY = 2;
    public static final int REQUEST_PERMISSION_FILE = 3;
    public static final int REQUEST_PERMISSION_VOICE = 4;
    public static final int REQUEST_PERMISSION_DRAW = 5;
    public static final int REQUEST_PERMISSION_LOCATION = 6;
    public static final int REQUEST_PERMISSION_CALL = 7;
    public static final int REQUEST_PERMISSION_VIDEO = 8;
    public static final int REQUEST_PERMISSION_VIDEO_CALL = 9;
    public static final int REQUEST_PERMISSION_DOWNLOAD_ = 10;

    private final Handler handler = new Handler();
    private List<IMMessage> lstMessages = new ArrayList<IMMessage>();
    private List<IMMessage> lstMessagesGet = new ArrayList<IMMessage>();
    private List<IMMessage> lstPhotoGet = new ArrayList<IMMessage>();
    private View btnAttachMore;
    private ImageButton btnSend;
    private int mLastVisibleItem = 0;
    private boolean isScrollingUp = false;

    private BroadcastReceiver haveMessageReceiver;
    private BroadcastReceiver doneCallReceiver;
    private BroadcastReceiver msgDeliveredReceiver;
    private BroadcastReceiver msgSentReceiver;
    private BroadcastReceiver getUserInfoReceiver;
    private BroadcastReceiver downloadStickerDoneReceiver;
    private BroadcastReceiver deleteStickerDoneReceiver;
    private BroadcastReceiver cancelMessageReceiver;
    private BroadcastReceiver updateInfoReceiver;
    private BroadcastReceiver presenceReceiver;
    private BroadcastReceiver checkNetworkReceiver;
    private BroadcastReceiver typingReceiver;
    private BroadcastReceiver deleteMessageReceiver;
    private BroadcastReceiver downloadCompleteReceiver;
    private BroadcastReceiver authendicateReceiver;
    private BroadcastReceiver updateOnePageMessage;
    private BroadcastReceiver favoriteReceiver;

    private final String UPDATE_ALL_MESSAGE = "update_all_message";
    private final String UPDATE_MESSAGE = "update_message";
    private final String GET_MESSAGE = "get_message";
    private final String GET_USER_INFO = "get_user_info";
    private final String LOAD_STICKER = "load_sticker";
    private final String CANCEL_MESSAGE = "cancel_message";
    private final String SAVE_MESSAGE = "save_msg";
    private final String SAVE_FILE = "save_file";
    private final String SAVE_STICKER = "save_sticker";
    private final String SAVE_AUDIO = "save_audio";
    private final String SEEN = "seen";
    private String fullname = "";
    private String avatar = "";
    private HListView lvStickers;
    private List<String> stickerIcons;
    private StickerIconAdapter stickerIconAdapter;
    private Map<Integer, List<Sticker>> stickerMap = new HashMap<Integer, List<Sticker>>();
    private View vLoading, vNoMessages;
    private ViewPager pageSticker;
    private EmoticonsPagerAdapter emotionAdapter;
    private Vibrator vibrator;
    private View vNewMsg;
    private boolean isShowLast = true;
    private AudioManager audioManager;
    private Timer timer;
    private TimerTask timerTask;

    private TextView tvConnect;
    private View vConnect;

    private TextView vTyping;
    private long timeTyping = 0;// time for typing
    private static long periodTyping = 5000;// 10 second
    private ImageButton btnAttachEmoji;

    //    private TextView actionBarTittle, actionBarSubTittle;
    boolean sendTypingAble = true, receiverTypingAble = true;
    private AzContact mContact = null;

    private CusRelativeLayout rootView;
    private CusKeyboardWidget keyboardWidget;
    private CusKeyboardController keyboardController;
    private VoiceRecordFragment voiceRecordFragment;
    private View vDimChatVoice;
    private String appUserId;
    private int userId;
    private ActionMode mActionMode;
    private boolean isVoiceShowing;

    private long lastMsgUnread = 0;

    private MenuItem menuFavorite;
    private ImageView imBackground;

    private MenuItem menuMuteNotification;

    boolean isUpdating = false;
    private int conversationId = 0;//id

    private int pageRead = 1;
    private long lastMsgReadCreated = 0;
    private long topCreatedMsgBeforeScroll = 999999999999999999L;

    @SuppressLint("ClickableViewAccessibility")
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.azstack_activity_chat);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            userId = extras.getInt("userId");
            appUserId = extras.getString("appUserId");
            fullname = extras.getString("fullname");
            avatar = extras.getString("avatar");
            picturePath = extras.getString("file_path");
        } else if (savedInstanceState != null) {
            userId = savedInstanceState.getInt("userId");
            appUserId = savedInstanceState.getString("appUserId");
            fullname = savedInstanceState.getString("fullname");
            avatar = savedInstanceState.getString("avatar");
            picturePath = savedInstanceState.getString("file_path");
        }
        if (getIntent().getBooleanExtra("isNotificationDisplay", false))
            PrefUtils.putBoolean(Constant.PREF_IS_NOTIFICATION_DISPLAY, false);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        initActionbar();
        setComponentView();
        setListenerView();

        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        keyboardController = new CusKeyboardController(ChatActivity.this, rootView,
                keyboardWidget, this, this);

        // Load sticker
        loadSticker();

        // .home broadcasts
        registerBroadCastReceiver();

        getUserInfo();

        //get total unread
        Conversation conversation = Common.messageDb.getConversationByUserId(userId, Constant
                .CHAT_TYPE_PRIVATE);
        if (conversation != null && lastMsgUnread == 0) {
            lastMsgUnread = conversation.getLastMsgUnread();
        }
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        PorterDuffColorFilter filter = new PorterDuffColorFilter(AzUI.getInstance(this)
                .getIconColor(), PorterDuff.Mode.MULTIPLY);

        MenuItem videoCallItem = menu.findItem(R.id.chatsdk_menu_videocall);
        MenuItem callItem = menu.findItem(R.id.chatsdk_menu_call);
        MenuItem menuMoreItem = menu.findItem(R.id.chatsdk_menu_more);
        MenuItem menuBackground = menu.findItem(R.id.chatsdk_menu_background);
        menuMuteNotification = menu.findItem(R.id.chatsdk_mute_notification);
        menuFavorite = menu.findItem(R.id.chatsdk_menu_favorite);
        MenuItem menuViewDetail = menu.findItem(R.id.chatsdk_menu_info);

        videoCallItem.setVisible(Utils.contains(AzUI.getInstance(this).getChatMenuFlags(),
                AzStackChatMenuFlag.FLAG_SHOW_VIDEO_CALL_PRIVATE_CHAT));
        callItem.setVisible(!Utils.contains(AzUI.getInstance(this).getChatMenuFlags(),
                AzStackChatMenuFlag.FLAG_HIDE_CALL_PRIVATE_CHAT));
        menuBackground.setVisible(Utils.contains(AzUI.getInstance(this).getChatMenuFlags(),
                AzStackChatMenuFlag.FLAG_SHOW_CHANGE_BACKGROUND_PRIVATE_CHAT));
        menuFavorite.setVisible(Utils.contains(AzUI.getInstance(this).getChatMenuFlags(),
                AzStackChatMenuFlag.FLAG_SHOW_FAVORITE_PRIVATE_CHAT));
        menuMuteNotification.setVisible(Utils.contains(AzUI.getInstance(this).getChatMenuFlags(),
                AzStackChatMenuFlag.FLAG_SHOW_ON_OFF_NOTIFICATION_PRIVATE_CHAT));
        menuViewDetail.setVisible(Utils.contains(AzUI.getInstance(this).getChatMenuFlags(),
                AzStackChatMenuFlag.FLAG_SHOW_VIEW_INFO_PRIVATE_CHAT));
        menuMoreItem.setVisible(menuFavorite.isVisible() || menuMuteNotification.isVisible() ||
                menuBackground.isVisible() || menuViewDetail.isVisible());

        callItem.setIcon(AzUI.getInstance(this).getChatCallIcon());
        callItem.getIcon().setColorFilter(filter);
        videoCallItem.getIcon().setColorFilter(filter);
        menuMoreItem.getIcon().setColorFilter(filter);

        if (menuMuteNotification.isVisible()) {
            if (Utils.getMuteNotification(userId, Constant.CHAT_TYPE_PRIVATE) == Constant
                    .NotificationSetting.MUTE) {
                menuMuteNotification.setTitle(R.string.chatsdk_unmute_notification);
            } else {
                menuMuteNotification.setTitle(R.string.chatsdk_mute_notification);
            }
        }

        if (menuFavorite.isVisible()) {
            try {
                Conversation conversation = Common.messageDb.getConversationByUserId(userId,
                        Constant.CHAT_TYPE_PRIVATE);
                if (conversation.getFavorite() == 1) {
                    menuFavorite.setTitle(R.string.chatsdk_remove_favorite_chat);
                } else {
                    menuFavorite.setTitle(R.string.chatsdk_add_favorite_chat);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.azstack_menu_activity_chat, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int menuItemId = item.getItemId();
        if (menuItemId == R.id.chatsdk_mute_notification) {
            if (Utils.getMuteNotification(userId, Constant.CHAT_TYPE_PRIVATE) == Constant
                    .NotificationSetting.MUTE) {
                Utils.setMuteNotification(userId, Constant.CHAT_TYPE_PRIVATE, Constant
                        .NotificationSetting.UN_MUTE);
                menuMuteNotification.setTitle(R.string.chatsdk_mute_notification);
            } else {
                Utils.setMuteNotification(userId, Constant.CHAT_TYPE_PRIVATE, Constant
                        .NotificationSetting.MUTE);
                menuMuteNotification.setTitle(R.string.chatsdk_unmute_notification);
            }
        } else if (menuItemId == R.id.chatsdk_menu_background) {
            Intent intent = new Intent(getBaseContext(), BackGroundActivity.class);
            intent.putExtra("userId", userId);
            intent.putExtra("chatType", Constant.CHAT_TYPE_PRIVATE);
            startActivityForResult(intent, 666);
        } else if (menuItemId == android.R.id.home) {
            if (voiceRecordFragment != null) {
                if (voiceRecordFragment.isRecording()) {
                    voiceRecordFragment.clickCancel();
                    return true;
                }
            }

            if (Common.isChatted) {
                NotifyService.notifyUpdateConversation(userId, Constant.CHAT_TYPE_PRIVATE);
            }

            Utils.hideKeyboard2(ChatActivity.this);

            Intent intent2 = new Intent(Notify.UPDATE_NOTIFY.getValue());
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent2);
            Common.isChatted = false;
            unRegisterBroadCastReceiver();

            if (AzStackClient.getInstance().getChatBackListener() != null) {
                AzStackClient.getInstance().getChatBackListener().onChatBackClick(ChatActivity
                        .this);
            }

            finish();
        } else if (menuItemId == R.id.chatsdk_menu_call) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                List<String> lstPermissions = new ArrayList<>();

                if (ContextCompat.checkSelfPermission(this,
                        Manifest.permission.RECORD_AUDIO)
                        != PackageManager.PERMISSION_GRANTED) {
                    lstPermissions.add(Manifest.permission.RECORD_AUDIO);
                }

                if (lstPermissions.size() == 0) {
                    Utils.hideKeyboard(ChatActivity.this);
                    keyboardController.hideCusKeyboardController();
                    AzStackClient.getInstance().startCall(this, appUserId, fullname, avatar);
                } else {
                    String[] permissions = new String[lstPermissions.size()];
                    for (int i = 0; i < lstPermissions.size(); i++) {
                        permissions[i] = lstPermissions.get(i);
                    }
                    ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSION_CALL);
                }
            } else {
                Utils.hideKeyboard(ChatActivity.this);
                keyboardController.hideCusKeyboardController();
                AzStackClient.getInstance().startCall(this, appUserId, fullname, avatar);
            }
        } else if (menuItemId == R.id.chatsdk_menu_videocall) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                List<String> lstPermissions = new ArrayList<>();

                if (ContextCompat.checkSelfPermission(this,
                        Manifest.permission.CAMERA)
                        != PackageManager.PERMISSION_GRANTED) {
                    lstPermissions.add(Manifest.permission.CAMERA);
                }
                if (ContextCompat.checkSelfPermission(this,
                        Manifest.permission.RECORD_AUDIO)
                        != PackageManager.PERMISSION_GRANTED) {
                    lstPermissions.add(Manifest.permission.RECORD_AUDIO);
                }

                if (lstPermissions.size() == 0) {
                    Utils.hideKeyboard(ChatActivity.this);
                    keyboardController.hideCusKeyboardController();
                    AzStackClient.getInstance().startVideoCall(this, appUserId, fullname, avatar);
                } else {
                    String[] permissions = new String[lstPermissions.size()];
                    for (int i = 0; i < lstPermissions.size(); i++) {
                        permissions[i] = lstPermissions.get(i);
                    }
                    ActivityCompat.requestPermissions(this, permissions,
                            REQUEST_PERMISSION_VIDEO_CALL);
                }
            } else {
                Utils.hideKeyboard(ChatActivity.this);
                keyboardController.hideCusKeyboardController();
                AzStackClient.getInstance().startVideoCall(this, appUserId, fullname, avatar);
            }
        } else if (menuItemId == R.id.chatsdk_menu_info) {
            AzStackClient.getInstance().getUserListener().viewUserInfo(appUserId);
        } else if (menuItemId == R.id.chatsdk_menu_favorite) {
            try {
                Conversation conversation = Common.messageDb.getConversationByUserId(userId,
                        Constant.CHAT_TYPE_PRIVATE);
                if (conversation.getFavorite() == 1) {
                    //send remove favorite
                    SendPacketBusiness.favoriteConversation(userId, 2, Constant.CHAT_TYPE_PRIVATE);
                } else {
                    SendPacketBusiness.favoriteConversation(userId, 1, Constant.CHAT_TYPE_PRIVATE);
                }
                showProgressDialog(R.string.chatsdk_loading);
            } catch (Exception e) {
                e.printStackTrace();
                Utils.reportMessage(this, getString(R.string.chatsdk_favorite_fail));
            }
        }

        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String permissions[], int[] grantResults) {
        boolean isGranted = false;
        if (grantResults.length > 0) {
            for (int i = 0; i < grantResults.length; i++) {
                if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    isGranted = false;
                    break;
                } else {
                    isGranted = true;
                }
            }
        }
        switch (requestCode) {
            case REQUEST_PERMISSION_CAMERA:
                if (isGranted) {
                    cameraPicture();
                }
                break;

            case REQUEST_PERMISSION_GALLERY:
                if (isGranted) {
                    Intent intent = new Intent(ChatActivity.this, GunGGalleryActivity.class);
                    intent.putExtra("mode", GunGConfig.MODE_SELECT_MULTI);
                    startActivityForResult(intent, REQUEST_SELECT_PHOTO);
                }
                break;

            case REQUEST_PERMISSION_FILE:
                if (isGranted) {
                    Intent intent = new Intent(ChatActivity.this, FileExplorerActivity.class);
                    intent.setType("*/*");
                    startActivityForResult(intent, REQUEST_CHOOSE_FILE);
                }
                break;
            case REQUEST_PERMISSION_DRAW:
                if (isGranted) {
                    Intent intent = new Intent(ChatActivity.this, GunDrawActivity.class);
                    startActivityForResult(intent, REQUEST_FEATHER);
                }
                break;
            case REQUEST_PERMISSION_VOICE:
                if (isGranted) {
                    if (voiceRecordFragment == null)
                        voiceRecordFragment = new VoiceRecordFragment(userId, this);
                    FragmentTransaction fragmentTransaction = getSupportFragmentManager()
                            .beginTransaction();
                    fragmentTransaction.replace(R.id.v_voice, voiceRecordFragment);
                    fragmentTransaction.commit();
                }
                break;
            case REQUEST_PERMISSION_LOCATION:
                if (isGranted) {
                    Intent intent = new Intent(ChatActivity.this, SendLocationActivity.class);
                    intent.putExtra(Constant.USER_ID, userId);
                    intent.putExtra(Constant.CHAT_TYPE, Constant.CHAT_TYPE_PRIVATE);
                    startActivityForResult(intent, REQUEST_LOCATION);
                }
                break;

            case REQUEST_PERMISSION_CALL:
                if (isGranted) {
                    Utils.hideKeyboard(ChatActivity.this);
                    keyboardController.hideCusKeyboardController();
                    AzStackClient.getInstance().startCall(this, appUserId, fullname, avatar);
                }
                break;
            case REQUEST_PERMISSION_VIDEO_CALL:
                if (isGranted) {
                    Utils.hideKeyboard(ChatActivity.this);
                    keyboardController.hideCusKeyboardController();
                    AzStackClient.getInstance().startVideoCall(this, appUserId, fullname, avatar);
                }
                break;
            case REQUEST_PERMISSION_VIDEO:
                if (isGranted) {
                    Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Video.Media
                            .EXTERNAL_CONTENT_URI);
                    intent.setType("video/*");
                    startActivityForResult(intent, REQUEST_VIDEO_SELECT);
                }
                break;
        }
    }

    private void initActionbar() {
        setName(fullname);
    }

    private void setComponentView() {
        imBackground = (ImageView) findViewById(R.id.im_background);
        etChat = (CusEdittextChat) findViewById(R.id.et_chat);
        btnSend = (ImageButton) findViewById(R.id.btn_send);
        vTyping = (TextView) findViewById(R.id.v_typing);
        if (fullname != null)
            vTyping.setText(fullname + " " + getString(R.string.chatsdk_typing));
        rootView = (CusRelativeLayout) findViewById(R.id.root_view);
        keyboardWidget = (CusKeyboardWidget) findViewById(R.id.drawer);
        btnAttachMore = findViewById(R.id.menu_chat_attach_more);
        btnAttachEmoji = (ImageButton) findViewById(R.id.menu_chat_attach_emoji);
        tvConnect = (TextView) findViewById(R.id.tv_no_connection);
        vConnect = findViewById(R.id.v_connect);
        vNewMsg = findViewById(R.id.v_new_msg);
        pageSticker = (ViewPager) findViewById(R.id.emoticons_pager);
        lvStickers = (HListView) findViewById(R.id.lv_stickers);
        lvMessages = (CusListView) findViewById(R.id.lv_message);
        vNoMessages = findViewById(R.id.tv_no_messages);
        vLoading = findViewById(R.id.v_loading);
        vLoading.setVisibility(View.GONE);
        TextView tvLoading = (TextView) findViewById(R.id.tv_loading);
        tvLoading.setText(R.string.chatsdk_loading);
        vDimChatVoice = findViewById(R.id.v_dim_chat_voice);

        //set background
        String background = Utils.getBackground(userId, Constant.CHAT_TYPE_PRIVATE);
        Utils.displayPhoto(this, background, imBackground);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setListenerView() {
        vNewMsg.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                vNewMsg.setVisibility(View.GONE);
                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        lvMessages.setSelection(lvMessages.getCount());
                    }
                }, 200);
            }
        });

        OnScrollListener scrollListener = new OnScrollListener() {

            @Override
            public void onScrollStateChanged(AbsListView arg0, int scrollState) {
            }

            @Override
            public void onScroll(AbsListView arg0, int firstVisibleItem, int itemVisibleCount,
                                 int totalItem) {
                if (firstVisibleItem + itemVisibleCount >= totalItem) {
                    isShowLast = true;
                    vNewMsg.setVisibility(View.GONE);
                } else {
                    isShowLast = false;
                }

                if (firstVisibleItem >= mLastVisibleItem) {
                    isScrollingUp = false;
                } else {
                    isScrollingUp = true;
                }
                mLastVisibleItem = firstVisibleItem;
                if (firstVisibleItem == 0 && isScrollingUp) {
                    vLoading.setVisibility(View.VISIBLE);
                    handler.postDelayed(new Runnable() {

                        @Override
                        public void run() {
                            // Load older messages
                            String datetime = "";
                            int index = 0;
                            int conId = 0;
                            while (index < lstMessages.size()) {
                                IMMessage message = lstMessages.get(index);
                                if (message.getType() == Constant.TYPE_TIME_HEADER || message
                                        .getType() == Constant.TYPE_READ_UNREAD) {
                                    index++;
                                    continue;
                                }
                                datetime = message.getDatetime();
                                conId = message.getConversationId();
                                break;
                            }

                            //luu truoc de tinh toan selection cua list
                            if (lstMessages.size() > 0) {
                                topCreatedMsgBeforeScroll = lstMessages.get(0).getCreated();
                            } else {
                                topCreatedMsgBeforeScroll = 999999999999999999L;
                            }
                            final List<IMMessage> messages = Common.messageDb
                                    .getMessagesByConversationId(conId, datetime);
                            if (messages.size() > 0) {
                                Collections.reverse(messages);
                                lstMessages.addAll(0, messages);
                                for (int i = lstMessages.size() - 1; i >= 0; i--) {
                                    if (lstMessages.get(i).getType() == Constant.TYPE_TIME_HEADER
                                            || lstMessages.get(i).getType() == Constant
                                            .TYPE_READ_UNREAD) {
                                        lstMessages.remove(i);
                                    }
                                }
                                lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
                                lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_NORMAL);
                                adapter.setMessages(lstMessages);
                                if (lstMessages.size() > 0) {
                                    vNoMessages.setVisibility(View.GONE);
                                } else {
                                    vNoMessages.setVisibility(View.VISIBLE);
                                }

                                //set lai selection cho list
                                int selection = 0;
                                for (IMMessage message : lstMessages) {
                                    if (message.getCreated() < topCreatedMsgBeforeScroll) {
                                        selection++;
                                    } else {
                                        break;
                                    }
                                }
                                lvMessages.setSelection(selection);
                            }
                            vLoading.setVisibility(View.GONE);

                            Conversation conversation = Common.messageDb.getConversationByUserId(userId, Constant
                                    .CHAT_TYPE_PRIVATE);
                            if (conversation != null) {
                                int chatType = conversation.getChatType();
                                int chatId = conversation.getUserId();
                                SendPacketBusiness.getListMessagePage(pageRead++, chatId, chatType, lastMsgReadCreated);
                            }
                        }
                    }, 200);
                }
            }
        };
        lvMessages.setOnScrollListener(new PauseOnScrollListener(ImageLoader.getInstance(),
                false, false, scrollListener));

        etChat.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence arg0, int arg1, int arg2, int arg3) {
                new Thread(new Runnable() {

                    @Override
                    public void run() {
                        long now = System.currentTimeMillis();
                        if (now - timeTyping > periodTyping) {// alow send
                            // typing
                            timeTyping = now;
                            // send package typing
                            if (mContact != null)
                                Utils.sendTyping(userId);
                        }
                    }
                }).start();
            }

            @Override
            public void beforeTextChanged(CharSequence arg0, int arg1, int arg2, int arg3) {
            }

            @Override
            public void afterTextChanged(Editable arg0) {
                String s = etChat.getText().toString().trim();
                if (s.length() == 0) {
                    btnSend.setVisibility(View.GONE);
                    btnAttachMore.setVisibility(View.VISIBLE);
                } else {
                    if (btnSend.getVisibility() != View.VISIBLE) {
                        btnSend.setVisibility(View.VISIBLE);
                        btnAttachMore.setVisibility(View.GONE);
                    }
                }
            }
        });

        etChat.setOnEditTextImeBackListener(new CusEdittextChatListener() {

            @Override
            public void onImeBack() {
                keyboardController.hideCusKeyboardController();
            }
        });
    }

    private void requestSyncMessage() {
        if (!Common.mapGetMessages.containsKey(Constant.CHAT_TYPE_PRIVATE + "_" + userId)) {
            //dong bo xong moi seen
            Conversation conversation = Common.messageDb.getConversationByUserId(userId, Constant
                    .CHAT_TYPE_PRIVATE);
            if (conversation != null) {
                conversationId = conversation.getId();
//                long modifiedMsg = conversation.getModifiedMsg();
                int chatType = conversation.getChatType();
                int chatId = conversation.getUserId();
                SendPacketBusiness.getListMessagePage(pageRead++, chatId, chatType, lastMsgReadCreated);
                Common.mapGetMessages.put(Constant.CHAT_TYPE_PRIVATE + "_" + userId, userId);

                isUpdating = true;
                getSupportActionBar().setSubtitle(R.string.chatsdk_updating);
            }
        } else {//neu khong dong bo thi seen luon
            seenMessage();
            updateAllMessages(false);
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        if (Common.modifiedStickerDone) {
            loadSticker();
            Common.modifiedStickerDone = false;
        }

        if (!isVoiceShowing) {
            // k an keyboard de neu dang ghi am ma co cuoc goi den , ket thuc cuoc goi se hien lai giao dien ghi am
//            Utils.hideKeyboard(ChatActivity.this);
//            keyboardController.hideCusKeyboardController();
        } else {
            isVoiceShowing = false;
        }

        Common.isChatting = true;
        Common.chatId = userId;
        Common.chatType = Constant.CHAT_TYPE_PRIVATE;

        if (userId > 0) {
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            nm.cancel(userId);
        }

        seen();
        updateAllMessages(false);
    }

    @Override
    public void onPause() {
        super.onPause();

        if (voiceRecordFragment != null)
            voiceRecordFragment.pause();

        Common.isChatting = false;
        Common.chatId = 0;
        Common.chatType = 0;
        // huy bo voice
        AudioUtils.stopAllAudio();
        AudioUtils.stopAudioIncome();
        // Release audio source if needed
        if (adapter != null) {
            AudioUtils.releaseAll();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    @Override
    public void onNewIntent(Intent newIntent) {
        super.onNewIntent(newIntent);
        setIntent(newIntent);

        Bundle extras = newIntent.getExtras();
        if (extras != null) {
            userId = extras.getInt(Constant.USER_ID);
            picturePath = extras.getString("file_path", null);
        }

        getUserInfo();
    }

    @Override
    public void onBackPressed() {
        if (voiceRecordFragment != null) {
            if (voiceRecordFragment.isRecording()) {
                voiceRecordFragment.clickCancel();
                return;
            }
        }

        if (keyboardWidget.isOpened()) {
            keyboardWidget.close();
            return;
        }


        if (Common.isChatted) {
            NotifyService.notifyUpdateConversation(userId, Constant.CHAT_TYPE_PRIVATE);
        }

        Utils.hideKeyboard2(ChatActivity.this);

        Intent intent2 = new Intent(Notify.UPDATE_NOTIFY.getValue());
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent2);
        Common.isChatted = false;
        unRegisterBroadCastReceiver();

        if (AzStackClient.getInstance().getChatBackListener() != null) {
            AzStackClient.getInstance().getChatBackListener().onChatBackClick(ChatActivity.this);
        }

        finish();
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        outState.putInt("userId", userId);
        outState.putString("appUserId", appUserId);
        outState.putString("fullname", fullname);
        outState.putString("avatar", avatar);
        outState.putString("file_path", picturePath);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case 666: {//background
                    String background = Utils.getBackground(userId, Constant.CHAT_TYPE_PRIVATE);
                    Utils.displayPhoto(this, background, imBackground);
                }
                break;
                case REQUEST_SELECT_PHOTO: {
                    try {
                        List<GunGPhoto> images = new ArrayList<GunGPhoto>();
                        images = (List<GunGPhoto>) data.getSerializableExtra("listImageSelected");
                        for (GunGPhoto image : images) {
                            String filePath = image.getPath();
                            String fileName = image.getName();

                            Bitmap bitmap = BitmapUtils.rotate(filePath);
                            File file = new File(Utils.getAppSubDirectory(this, Constant.PICTURES),
                                    System.currentTimeMillis() + ".jpg");
                            picturePath = file.getPath();
                            FileOutputStream out = new FileOutputStream(file);
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, out);
                            out.flush();
                            out.close();

                            sendFile(picturePath, fileName, Constant.TYPE_FILE_PICTURE, Constant
                                    .TYPE_PICTURE_SENT, null, null);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        return;
                    }
                }
                break;
                case REQUEST_REVIEW_PHOTO_SELECT: {
                    if (resultCode == RESULT_OK) {
                        String filePath = data.getStringExtra("path");
                        try {
                            Bitmap bitmap = BitmapUtils.rotate(filePath);
                            File file = new File(Utils.getAppSubDirectory(this, Constant.PICTURES),
                                    System.currentTimeMillis() + ".jpg");
                            picturePath = file.getPath();
                            FileOutputStream out = new FileOutputStream(file);
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, out);
                            out.flush();
                            out.close();
                        } catch (Exception e) {
                            Toast.makeText(ChatActivity.this,
                                    ChatActivity.this.getString(R.string
                                            .chatsdk_invalid_file_format), Toast.LENGTH_LONG)
                                    .show();
                            e.printStackTrace();
                            return;
                        }

                        String filename = "";
                        if (picturePath != null) {
                            String[] strArray = picturePath.split("/");
                            if (strArray != null && strArray.length > 0) {
                                filename = strArray[strArray.length - 1];
                            }
                        }

                        sendFile(picturePath, filename, Constant.TYPE_FILE_PICTURE, Constant
                                .TYPE_PICTURE_SENT, null, null);
                    }
                }
                break;
                case REQUEST_CAPTURE_PHOTO: {
                    try {
                        Bitmap bitmap = BitmapUtils.rotate(picturePath);
                        FileOutputStream fo = new FileOutputStream(picturePath);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, fo);
                        fo.flush();
                        fo.close();

                        String filename = "";
                        if (picturePath != null) {
                            String[] strArray = picturePath.split("/");
                            if (strArray != null && strArray.length > 0) {
                                filename = strArray[strArray.length - 1];
                            }
                        }

                        sendFile(picturePath, filename, Constant.TYPE_FILE_PICTURE, Constant
                                .TYPE_PICTURE_SENT, null, null);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                break;
                case REQUEST_CHOOSE_FILE: {
                    if (resultCode == RESULT_OK) {
                        // Get the Uri of the selected file
                        // Get the path
                        try {
                            String filePath = data.getStringExtra("path");

                            String filename = filePath.substring(filePath.lastIndexOf("/") + 1);

                            // Initiate the upload
                            // check file size
//                            File file = new File(filePath);
//                            int length = (int) file.length() / 1024;
//                            float sizeMax = Constant.Param.FILE_SIZE_MAX_WIFI;
//                            String report = Common.context.getString(R.string
// .chatsdk_file_too_large_wifi);
//                            if (Utils.isMobileConnected(ChatActivity.this)) {
//                                sizeMax = Constant.Param.FILE_SIZE_MAX;
//                                report = Common.context.getString(R.string
// .chatsdk_file_too_large);
//                            }
//                            if (length > sizeMax) {
//                                Utils.reportMessage(Common.context, report);
//                                return;
//                            }

                            sendFile(filePath, filename, Constant.TYPE_FILE, Constant
                                    .TYPE_FILE_SENT, null, null);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
                break;
                case REQUEST_LOCATION: {
                    Common.isChatted = true;
                    IMMessage message = data.getParcelableExtra("message");
                    {
                        if (lstMessages != null) {
                            lstMessages.add(message);
                        }
                        clearReadUnread();
                        // Check to add time header
                        if (lstMessages.size() == 1) { // fist message
                            lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
                        }
                        if (lvMessages != null && adapter != null) {
                            lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_ALWAYS_SCROLL);
                            adapter.setMessages(lstMessages);
                            if (lstMessages.size() > 0)
                                vNoMessages.setVisibility(View.GONE);
                            else
                                vNoMessages.setVisibility(View.VISIBLE);
                            handler.postDelayed(new Runnable() {

                                @Override
                                public void run() {
                                    lvMessages.setSelection(lvMessages.getCount());
                                }
                            }, 200);
                        }

                        // Send location
                        Common.mSendPacketBusiness.sendLocationToUser(message);
                    }
                }
                break;
                case REQUEST_FEATHER: {
                    GunDrawImage gunDrawImage = new GunDrawImage();
                    gunDrawImage = (GunDrawImage) data.getSerializableExtra("image");

                    String filepath = gunDrawImage.getPath();
                    String filename = gunDrawImage.getName();

                    sendFile(filepath, filename, Constant.TYPE_FILE_PICTURE, Constant
                            .TYPE_PICTURE_SENT, null, null);
                }
                break;
                case REQUEST_SEND_VOICE:
                    Common.isChatted = true;
                    IMMessage imMessage = data.getParcelableExtra(Constant.MESSAGE);
                    if (imMessage != null) {
                        // Update message status
                        if (imMessage.getState() == Constant.MESSAGE_SENDING) {
                            imMessage = Common.messageDb.getMessageById(String.valueOf(imMessage
                                    .getId()));
                        }
                        if (lstMessages != null) {
                            lstMessages.add(imMessage);
                        }
                        // Check to add time header
                        if (lstMessages.size() == 1) { // fist message
                            lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
                        }
                        if (lvMessages != null && adapter != null) {
                            lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_ALWAYS_SCROLL);
                            adapter.setMessages(lstMessages);
                            if (lstMessages.size() > 0)
                                vNoMessages.setVisibility(View.GONE);
                            else
                                vNoMessages.setVisibility(View.VISIBLE);
                            handler.postDelayed(new Runnable() {

                                @Override
                                public void run() {
                                    lvMessages.setSelection(lvMessages.getCount());
                                }
                            }, 200);
                        }

                        // Save db
                        saveAudio(imMessage);
                    }
                    break;

                case REQUEST_VIDEO_SELECT: {
                    try {
                        Uri selectedImageUri = data.getData();
                        String videoPath = selectedImageUri.getPath();

                        String[] projection = {MediaStore.MediaColumns.DATA, MediaStore.Video
                                .Thumbnails.DATA,
                                MediaStore.Video.VideoColumns.DATA};
                        CursorLoader cursorLoader = new CursorLoader(this, selectedImageUri,
                                projection,
                                null, null, null);
                        Cursor cursor = cursorLoader.loadInBackground();
                        int column_index = cursor.getColumnIndexOrThrow(MediaStore.Video
                                .VideoColumns.DATA);
                        cursor.moveToFirst();
                        String selectedImagePath = cursor.getString(column_index);
                        String fileName = selectedImagePath.substring(selectedImagePath
                                .lastIndexOf("/") + 1);
                        Log.e("path", selectedImagePath + "--" + fileName);

                        // compress video
//                        String demoVideoFolder = Environment.getExternalStorageDirectory()
// .getAbsolutePath() + "/VideoAzgram/";
//                        String demoVideoPath = demoVideoFolder + fileName;
//
//                        String workFolder = getApplicationContext().getFilesDir()
// .getAbsolutePath() + "/";
//
//                        GeneralUtils.copyLicenseFromAssetsToSDIfNeeded(this, workFolder);
//                        GeneralUtils.copyDemoVideoFromAssetsToSDIfNeeded(this, demoVideoFolder);
//
//                        PowerManager powerManager = (PowerManager) getSystemService(Activity
// .POWER_SERVICE);
//                        PowerManager.WakeLock wakeLock = powerManager.newWakeLock(PowerManager
// .PARTIAL_WAKE_LOCK, "VK_LOCK");
//                        wakeLock.acquire();
//
//                        String  commandStr = "ffmpeg -y -i /sdcard/videokit/in.mp4 -strict
// experimental -s " +
//                                "320x240 -r 30 -aspect 3:4 -ab 48000 -ac 2 -ar 22050 -vcodec
// mpeg4 -b 2097152" +
//                                 selectedImagePath;
//
//                        LoadJNI vk = new LoadJNI();
//                        try {
//                            vk.run(GeneralUtils.utilConvertToComplex(commandStr), workFolder,
// getApplicationContext());
//                            GeneralUtils.copyFileToFolder(selectedImagePath, demoVideoFolder);
//
//                        } catch (Throwable e) {
//                            e.printStackTrace();
//                        }
//                        finally {
//                            if (wakeLock.isHeld())
//                                wakeLock.release();
//                            else{
//                                Log.i(Prefs.TAG, "Wake lock is already released, doing nothing");
//                            }
//                        }
//                        GeneralUtils.checkIfFileExistAndNotEmpty(demoVideoPath);

                        // thumbnail
                        Bitmap bitmap = ThumbnailUtils.createVideoThumbnail(selectedImagePath,
                                MediaStore.Video.Thumbnails.MINI_KIND);
                        File file = new File(Utils.getAppSubDirectory(this, Constant.PICTURES),
                                System.currentTimeMillis() + ".png");
                        picturePath = file.getPath();
                        FileOutputStream out = new FileOutputStream(file);
                        bitmap.compress(Bitmap.CompressFormat.PNG, 70, out);
                        Log.e("thumb", picturePath);

                        //Send video
                        sendFile(selectedImagePath, fileName, Constant.TYPE_VIDEO, Constant
                                .TYPE_VIDEO_SEND, null, picturePath);

                    } catch (Exception e) {
                        e.printStackTrace();
                        return;
                    }
                }
                break;

                default:
                    break;
            }
        } else {
            if (requestCode == REQUEST_FEATHER) {
                Utils.deleteFile(this, picturePath);
            }
        }
    }

    private void sendFile(final String filePath, final String fileName, final String type,
                          int messageType, String text, String fileThumb) {
        Common.isChatted = true;
        ++Common.messageId;
        // Update list
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        String message = "";
        if (messageType == Constant.TYPE_PICTURE_SENT) {
            message = getString(R.string.chatsdk_photo_message);
        } else if (messageType == Constant.TYPE_AUDIO_SENT && text != null) {
            message = text;
        }
        IMMessage imMessage = new IMMessage(Common.userId, userId, message, strTime, messageType,
                Constant.CHAT_TYPE_PRIVATE);
        imMessage.setMsgId(Common.messageId);
        imMessage.setState(Constant.MESSAGE_SENDING);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setPath(filePath);
        imMessage.setIsDownloadFile(2);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setSenderId(Common.userId);
        imMessage.setCreated(date.getTime());
        if (messageType == Constant.TYPE_PICTURE_SENT) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(filePath, options);
            imMessage.setLatitude(options.outWidth + "");
            imMessage.setLongitude(options.outHeight + "");
        }
        if (fileThumb != null) {
            imMessage.setThumbnail(fileThumb);
        } else {
            imMessage.setThumbnail("");
        }
        File file = new File(filePath);
        imMessage.setFileSize((int) (file.length() / 1024));
        if (messageType == Constant.TYPE_FILE_SENT || messageType == Constant.TYPE_VIDEO_SEND)
            imMessage.setText(fileName);
        if (lstMessages != null) {
            lstMessages.add(imMessage);
        }
        clearReadUnread();
        // Check to add time header
        if (lstMessages.size() == 1) { // fist message
            lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
        }
        if (lvMessages != null && adapter != null) {
            lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_ALWAYS_SCROLL);
            adapter.setMessages(lstMessages);
            if (lstMessages.size() > 0)
                vNoMessages.setVisibility(View.GONE);
            else
                vNoMessages.setVisibility(View.VISIBLE);
            handler.postDelayed(new Runnable() {

                @Override
                public void run() {
                    lvMessages.setSelection(lvMessages.getCount());
                }
            }, 200);
        }

        // Save file to db
        saveFile(imMessage, filePath, type, fileName, fileThumb);
    }

    // send video
    private void sendVideo(final String filePath, final String fileName, final String type,
                           int messageType, String text, String fileThumb) {
        Common.isChatted = true;
        ++Common.messageId;
        // Update list
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        String message = "";
        if (messageType == Constant.TYPE_PICTURE_SENT) {
            message = getString(R.string.chatsdk_photo_message);
        } else if (messageType == Constant.TYPE_AUDIO_SENT && text != null) {
            message = text;
        }
        IMMessage imMessage = new IMMessage(Common.userId, userId, message, strTime, messageType,
                Constant.CHAT_TYPE_PRIVATE);
        imMessage.setMsgId(Common.messageId);
        imMessage.setState(Constant.MESSAGE_SENDING);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setPath(filePath);
        imMessage.setIsDownloadFile(2);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setSenderId(Common.userId);
        imMessage.setThumbnail(fileThumb);
        File file = new File(filePath);
        imMessage.setFileSize((int) (file.length() / 1024));
        if (messageType == Constant.TYPE_FILE_SENT || messageType == Constant.TYPE_VIDEO_SEND)
            imMessage.setText(fileName);
        if (lstMessages != null) {
            lstMessages.add(imMessage);
        }
        clearReadUnread();
        // Check to add time header
        if (lstMessages.size() == 1) { // fist message
            lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
        }
        if (lvMessages != null && adapter != null) {
            lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_ALWAYS_SCROLL);
            adapter.setMessages(lstMessages);
            if (lstMessages.size() > 0)
                vNoMessages.setVisibility(View.GONE);
            else
                vNoMessages.setVisibility(View.VISIBLE);
            handler.postDelayed(new Runnable() {

                @Override
                public void run() {
                    lvMessages.setSelection(lvMessages.getCount());
                }
            }, 200);
        }

        // Save file to db
//        saveFile(imMessage, filePath, type, fileName, fileThumb);
    }

    private void saveMessageToDb(final IMMessage imMessage) {
        Conversation conversation = Common.messageDb.getConversationByUserId(imMessage
                        .getToUserId(),
                Constant.CHAT_TYPE_PRIVATE);
        boolean isExist = false;
        int conId = 0;
        if (conversation != null) {
            conId = conversation.getId();
            isExist = true;
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        conversation.setUserId(imMessage.getToUserId());
        conversation.setText(imMessage.getText());
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(Constant.TYPE_MESSAGE_SENT);
        conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), this));
        conversation.setName(fullname);
        conversation.setAvatar(avatar);
        conversation.setState(imMessage.getState());
        if (isExist) {
            Common.messageDb.updateConversation(conversation);
        } else {
            conId = Common.messageDb.insertConversation(conversation);
        }

        imMessage.setConversationId(conId);
        int id = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(id);

        Common.mSendPacketBusiness.sendMessageToUser(imMessage);
    }

    /**
     * Register broadcast receivers
     */
    private void registerBroadCastReceiver() {
        try {
            IntentFilter filter1 = new IntentFilter(Notify.MESSAGE_INCOME.getValue());
            haveMessageReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    Common.isChatted = true;
                    IMMessage message = intent.getParcelableExtra(Constant.IM_MESSAGE);
                    if (userId == message.getFromUserId()) {
                        if (Common.isChatting) {
                            SendPacketBusiness.seenMessage(userId, message.getMsgId(), Constant
                                    .CHAT_TYPE_PRIVATE, message.getFromUserId());
                        }

                        hideTyping();
//                        if (Common.preferences.getBoolean(Constant.PREF_NEW_MSG_SOUND, true)
//                                && audioManager.getRingerMode() == AudioManager
//                                .RINGER_MODE_NORMAL) {
//                            Common.receivedSoundPool.play(Common.receivedId, 0.5f, 0.5f, 0, 0, 1);
//                        }
                        if (Common.preferences.getBoolean(Constant.PREF_NEW_MSG_VIBRATE, true)
                                && audioManager.getRingerMode() != AudioManager
                                .RINGER_MODE_SILENT && Common.isChatting) {
                            vibrator.vibrate(100);
                        }

                        updateListMessage(message);
                    } else if (message.getSenderId() == Common.userId && message.getToUserId() ==
                            userId) {//tin nhan cua minh
                        clearReadUnread();
                        updateListMessage(message);
                    } else if (message.getSenderId() != Common.userId && message.getType() !=
                            Constant.TYPE_CALL_TO && message.getType() != Constant.TYPE_CALL_SENT) {
                        Notification.showNotification(ChatActivity.this, message);
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(haveMessageReceiver, filter1);

            IntentFilter filter2 = new IntentFilter();
            filter2.addAction(Notify.MESSAGE_SENT.getValue());
            msgSentReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context context, Intent intent) {
                    int r = intent.getIntExtra(Constant.RESULT_CODE, 1);
                    int messageId = intent.getIntExtra(Constant.MESSAGE_ID, -1);
                    int userId = intent.getIntExtra(Constant.USER_ID, -1);
                    int state = intent.getIntExtra(Constant.STATE, Constant.MESSAGE_DELIVERED);
                    if (lstMessages != null && lstMessages.size() > 0) {
                        for (int i = 0; i < lstMessages.size(); i++) {
                            IMMessage imMessage = lstMessages.get(i);
                            if (imMessage != null && imMessage.getMsgId() == messageId &&
                                    imMessage.getToUserId() == userId) {
                                imMessage.setState(state);
                                IMMessage message = intent.getParcelableExtra("message");
                                if (message != null) {
                                    imMessage.setCreated(message.getCreated());
                                    imMessage.setShortDate(message.getShortDate());
                                    imMessage.setDatetime(message.getDatetime());
                                }
                                break;
                            }
                        }
                    }
                    if (lvMessages != null && adapter != null) {
                        lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_NORMAL);
                        adapter.setMessages(lstMessages);
                    }
                    if (state == Constant.MESSAGE_SENT && Common.preferences.getBoolean(Constant
                            .PREF_SENT_MSG_SOUND, true)
                            && audioManager.getRingerMode() == AudioManager.RINGER_MODE_NORMAL) {
                        Common.sentSoundPool.play(Common.sentId, 1, 1, 0, 0, 1);
                    }
                    if (r == -1) {
                        Utils.reportMessage(context, getString(R.string.chatsdk_user_not_exists));
                    } else if (r == -2) {
                        Utils.reportMessage(context, getString(R.string
                                .chatsdk_friend_message_only, fullname));
                    } else if (r == -3) {
                        Utils.reportMessage(context, getString(R.string.chatsdk_msg_blocked,
                                fullname));
                    } else if (r == -4) {
                        Utils.reportMessage(context, getString(R.string.chatsdk_msg_send_error));
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(msgSentReceiver, filter2);

            IntentFilter filter3 = new IntentFilter(Notify.MESSAGE_DELIVER.getValue());
            msgDeliveredReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context context, Intent intent) {
                    int messageId = intent.getIntExtra(Constant.MESSAGE_ID, -1);
                    int userId = intent.getIntExtra(Constant.USER_ID, -1);
                    if (lstMessages != null && lstMessages.size() > 0) {
                        for (int i = 0; i < lstMessages.size(); i++) {
                            IMMessage imMessage = lstMessages.get(i);
                            if (imMessage != null && imMessage.getMsgId() == messageId &&
                                    imMessage.getToUserId() == userId) {
                                imMessage.setState(Constant.MESSAGE_DELIVERED);
                                break;
                            }
                        }
                    }
                    if (lvMessages != null && adapter != null) {
                        lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_NORMAL);
                        adapter.setMessages(lstMessages);
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(msgDeliveredReceiver, filter3);

            IntentFilter filter4 = new IntentFilter(Notify.DONE_MAKE_CALL.getValue());
            doneCallReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context context, Intent intent) {
                    IMMessage message = intent.getParcelableExtra(Constant.IM_MESSAGE);
                    updateDoneCall(message);
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(doneCallReceiver, filter4);

            IntentFilter filter5 = new IntentFilter(Notify.GET_USER_INFO.getValue());
            getUserInfoReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    AzContact contact = data.getParcelableExtra(Constant.CONTACT);
                    int purpose = data.getIntExtra(Constant.PURPOSE, -1);
                    if (contact != null && (contact.getUserId() == userId
                            || (appUserId != null && contact.getAzStackUserId() != null &&
                            appUserId.equals(contact.getAzStackUserId())))
                            && purpose == Constant.GET_USER_INFO_TO_CHAT) {
                        try {
                            if (progressDialog != null) {
                                progressDialog.dismiss();
                            }
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                        mContact = contact;
                        fillData(contact);
                        vLoading.setVisibility(View.VISIBLE);
                        getMessage(false);

                        //request sync message
                        requestSyncMessage();
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(getUserInfoReceiver, filter5);

            IntentFilter filter6 = new IntentFilter(Notify.DONE_LOAD_STICKER.getValue());
            downloadStickerDoneReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    loadSticker();
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(downloadStickerDoneReceiver,
                    filter6);

            IntentFilter filter7 = new IntentFilter(Notify.DONE_DELETE_STICKER.getValue());
            deleteStickerDoneReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    // int id = data.getIntExtra(Constant.ID, 0);
                    // deleteSticker(id);
                    loadSticker();
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(deleteStickerDoneReceiver,
                    filter7);

            IntentFilter filter8 = new IntentFilter(Notify.CANCEL_MESSAGE.getValue());
            cancelMessageReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    int msgId = data.getIntExtra(Constant.MESSAGE_ID, 0);
                    int from = data.getIntExtra(Constant.USER_ID, 0);
                    if (lstMessages != null) {
                        for (int i = 0; i < lstMessages.size(); i++) {
                            IMMessage message = lstMessages.get(i);
                            if (message.getMsgId() == msgId && message.getFromUserId() == from) {
                                message.setType(Constant.TYPE_MESSAGE_INCOME);
                                message.setState(Constant.MESSAGE_DELETED);
                                message.setText(getString(R.string.chatsdk_msg_deleted_text));
                                if (lvMessages != null && adapter != null) {
                                    lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_NORMAL);
                                    adapter.setMessages(lstMessages);
                                }
                                break;
                            }
                        }
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(cancelMessageReceiver,
                    filter8);

            IntentFilter filter9 = new IntentFilter(Notify.UPDATE_INFO.getValue());
            updateInfoReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    int id = data.getIntExtra(Constant.USER_ID, 0);
                    if (id == userId) {
                        AzContact contact = UserManager.getInstance().getContactUserId(id);
                        if (contact != null) {
                            mContact = contact;
                            fillData(contact);

                            // actionBar.setTitle(name);
                            setName(fullname);
                            vTyping.setText(fullname + " " + getString(R.string.chatsdk_typing));
                        }
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(updateInfoReceiver, filter9);

            IntentFilter filter10 = new IntentFilter(Notify.PRESENCE.getValue());
            presenceReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    int userId2 = data.getIntExtra("userId", 0);
                    int status = data.getIntExtra("status", Constant.STATUS_OFFLINE);
                    long lastVisitDate = data.getLongExtra("lastVisitDate", 0);
                    Utils.log("presenceReceiver: userId=" + userId2 + ", status=" + status + ", " +
                            "lastVisitDate=" + lastVisitDate);
                    if (userId2 == userId) {
                        if (status != Constant.STATUS_OFFLINE) {
                            setStatus(getString(R.string.chatsdk_online));
                        } else if (lastVisitDate > 0) {
                            String strStatus = Utils.getTimeString(lastVisitDate, ChatActivity
                                    .this);
                            setStatus(getString(R.string.chatsdk_last_online) + " " + strStatus);
                        } else {
                            setStatus("");
                        }
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(presenceReceiver, filter10);

            IntentFilter filter11 = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
            checkNetworkReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (!Utils.checkNetwork(context)) {
                        if (tvConnect != null && vConnect != null) {
                            tvConnect.setText(R.string.chatsdk_waiting_for_network);
                            vConnect.setVisibility(View.VISIBLE);
                        }
                    } else if (!AzStackClient.getInstance().isAuthenticated()) {
                        if (tvConnect != null && vConnect != null) {
                            tvConnect.setText(R.string.chatsdk_connecting);
                            vConnect.setVisibility(View.VISIBLE);
                        }
                    } else if (vConnect != null) {
                        vConnect.setVisibility(View.GONE);
                    }
                }
            };
            registerReceiver(checkNetworkReceiver, filter11);

            IntentFilter filter12 = new IntentFilter(Notify.TYPING.getValue());
            typingReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    int userId2 = data.getIntExtra(Constant.USER_ID, 0);
                    if (userId2 == userId) {
                        showTyping();
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(typingReceiver, filter12);

            IntentFilter filter13 = new IntentFilter(Notify.DOWNLOAD_COMPLETE.getValue());
            downloadCompleteReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    try {
                        int msgId = data.getIntExtra("msgId", -1);
                        int downloaded = data.getIntExtra("downloaded", 0);
                        for (IMMessage message : lstMessages) {
                            if (message.getMsgId() == msgId) {
                                message.setIsDownloadFile(downloaded);
                                adapter.setMessages(lstMessages);
                                break;
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(downloadCompleteReceiver,
                    filter13);

            IntentFilter filter14 = new IntentFilter(Notify.DELETE_MESSAGE.getValue());
            deleteMessageReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    try {
                        int msgId = data.getIntExtra("msgId", -1);
                        boolean sendDelete = data.getBooleanExtra("sendDelete", true);
                        for (IMMessage message : lstMessages) {
                            if (message.getMsgId() == msgId) {
                                deleteMessage(lstMessages.indexOf(message), sendDelete);
                                return;
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(deleteMessageReceiver,
                    filter14);

            IntentFilter filter15 = new IntentFilter(Notify.AUTHENDICATE.getValue());
            authendicateReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    if (Utils.checkNetwork(getBaseContext()) && AzStackClient.getInstance()
                            .isAuthenticated()) {
                        tvConnect.setText(R.string.chatsdk_connected);
                        vConnect.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                vConnect.setVisibility(View.GONE);
                            }
                        }, 1000);
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(authendicateReceiver,
                    filter15);

            IntentFilter filter = new IntentFilter(Notify.REFESH_FAVORITE.getValue());
            favoriteReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context context, Intent intent) {
                    dismissProgressDialog();
                    if (intent.getIntExtra("r", -1) == 0) {
                        int chatId = intent.getIntExtra("chatId", 0);
                        int type = intent.getIntExtra("type", 0);
                        if (chatId == userId && type == Constant.CHAT_TYPE_PRIVATE) {
                            if (intent.getIntExtra("addOrRemove", 0) == 1) {
                                Utils.reportMessage(Common.context, Common.context.getString(R
                                        .string.chatsdk_add_favorite_successfull));
                                menuFavorite.setTitle(R.string.chatsdk_remove_favorite_chat);
                            } else {
                                Utils.reportMessage(Common.context, Common.context.getString(R
                                        .string.chatsdk_remove_favorite_successfull));
                                menuFavorite.setTitle(R.string.chatsdk_add_favorite_chat);
                            }
                        }
                    } else {
                        Utils.reportMessage(Common.context, Common.context.getString(R.string
                                .chatsdk_favorite_fail));
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(favoriteReceiver, filter);

            updateOnePageMessage = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    final ArrayList<IMMessage> newMessages = intent.getParcelableArrayListExtra
                            ("messages");
                    int page = intent.getIntExtra("page", 0);
                    int conversationId = intent.getIntExtra("conversationId", 0);
                    int readUnread = intent.getIntExtra("readUnread", 0);

                    if (page == 1 && newMessages != null && newMessages.size() > 0) {
                        lastMsgReadCreated = newMessages.get(0).getCreated();
                    }

                    if (ChatActivity.this.conversationId == conversationId && conversationId > 0) {
                        Utils.log("+++++++++++++++++++updateOnePageMessage=");
//                        if (done == 1) {
                        Utils.log("+++++++++++++++++++onSyncMessagesComplete=");
                        seenMessage();
                        updateAllMessages(false);
                        isUpdating = false;
                        setStatus("");
                        if (userId > 0) {
                            AzContact contact = UserManager.getInstance().getContactUserId
                                    (userId);
                            if (contact == null) {
                                setStatus("");
                                return;
                            }
                            if (contact.getStatus() != Constant.STATUS_OFFLINE) {
                                setStatus(getString(R.string.chatsdk_online));
                            } else if (contact.getLastVisitDate() > 0) {
                                String strStatus = Utils.getTimeString(contact
                                        .getLastVisitDate(), ChatActivity.this);
                                setStatus(getString(R.string.chatsdk_last_online) + " " +
                                        strStatus);
                            } else {
                                setStatus("");
                            }
                        } else {
                            setStatus("");
                        }
//                        }

                        Conversation conversation = Common.messageDb.getConversationByUserId
                                (userId, Constant.CHAT_TYPE_PRIVATE);
                        if (conversation != null) {
                            lastMsgUnread = conversation.getLastMsgUnread();
                            Utils.log("+++++++++++++++++++lastMsgUnread=" + lastMsgUnread);
                        }

                        //check xem neu co tin update khong
                        for (IMMessage message1 : newMessages) {
                            boolean isAdd = true;
                            for (IMMessage message2 : lstMessages) {
                                if (message1.getMsgId() == message2.getMsgId()) {
                                    //update
                                    message2.setState(message1.getState());
                                    message2.setCreated(message1.getCreated());
                                    message2.setShortDate(message1.getShortDate());
                                    message2.setDatetime(message1.getDatetime());
                                    isAdd = false;
                                }
                            }
                            if (isAdd) {
                                lstMessages.add(message1);
                            }
                        }

                        //remove header and time
                        for (int i = lstMessages.size() - 1; i >= 0; i--) {
                            if (lstMessages.get(i).getType() == Constant.TYPE_TIME_HEADER
                                    || lstMessages.get(i).getType() == Constant
                                    .TYPE_READ_UNREAD) {
                                lstMessages.remove(i);
                            }
                        }
                        lstMessages = Utils.sortMessage(lstMessages);
                        lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);

                        if (adapter == null) {
                            Utils.setLastMessageFromUsers(lstMessages);
                            adapter = new MessageAdapter(ChatActivity.this, lstMessages);
                            lvMessages.setAdapter(adapter);
                            lvMessages.setSelection(lvMessages.getCount());
                        } else {
                            lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_NORMAL);
                            adapter.setMessages(lstMessages);

                            //set lai selection cho list
                            handler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    int selection = 0;
                                    if (lstMessages.size() > 0) {
                                        IMMessage lastMessage = lstMessages.get(lstMessages.size() - 1);
                                        if (lastMessage.getFromUserId() != Common.userId && lastMessage.getIsRead() == Constant.MESSAGE_UNREAD) {
                                            for (IMMessage message : lstMessages) {
                                                if (message.getType() == Constant.TYPE_READ_UNREAD) {
                                                    selection = lstMessages.indexOf(message);
                                                    break;
                                                }
                                            }
                                        } else {
                                            for (IMMessage message : lstMessages) {
                                                if (message.getCreated() < topCreatedMsgBeforeScroll) {
                                                    selection++;
                                                } else {
                                                    break;
                                                }
                                            }
                                        }
                                        if (selection == 0) {
                                            selection = lstMessages.size();
                                        }
                                        if (newMessages.size() > 0) {
                                            lvMessages.setSelection(selection);
                                        }
                                    }
                                }
                            }, 200);
                        }
                        if (lstMessages.size() > 0) {
                            vNoMessages.setVisibility(View.GONE);
                        } else {
                            vNoMessages.setVisibility(View.VISIBLE);
                        }
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(updateOnePageMessage, new
                    IntentFilter(Notify.UPDATE_ONE_PAGE_MESSAGE.getValue()));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Unregister broadcast receivers
     */
    private void unRegisterBroadCastReceiver() {
        try {
            LocalBroadcastManager.getInstance(this).unregisterReceiver(haveMessageReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(msgSentReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(msgDeliveredReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(doneCallReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(getUserInfoReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(downloadStickerDoneReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(deleteStickerDoneReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(cancelMessageReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(updateInfoReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(presenceReceiver);
            unregisterReceiver(checkNetworkReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(typingReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(downloadCompleteReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(deleteMessageReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(authendicateReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(updateOnePageMessage);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(favoriteReceiver);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void updateListMessage(ArrayList<IMMessage> newMessages) {
        if (newMessages.size() == 0)
            return;
        List<IMMessage> messagesUnreads = new ArrayList<>();

        int selection = lvMessages.getFirstVisiblePosition();
        int selectionFromBottom = lstMessages.size() - selection;

        Map<Integer, IMMessage> mapMessages = new HashMap<>();
        for (IMMessage message : lstMessages) {
            if (message.getType() != Constant.TYPE_TIME_HEADER && message.getType() != Constant
                    .TYPE_READ_UNREAD) {
                mapMessages.put(message.getMsgId(), message);
                if (message.getIsRead() == Constant.MESSAGE_UNREAD)
                    messagesUnreads.add(message);
            }
        }
        for (IMMessage message : newMessages) {
            mapMessages.put(message.getMsgId(), message);
            if (message.getIsRead() == Constant.MESSAGE_UNREAD)
                messagesUnreads.add(message);
        }
        lstMessages = new ArrayList<>(mapMessages.values());

        // Check to add time header
        if (lstMessages.size() == 1) { // fist message
            lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
        } else if (lstMessages.size() > 0) { // check if 2 last message have
            // different date
            lstMessages = Utils.sortMessage(lstMessages);
            lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
        }

        lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_NORMAL);
        if (adapter == null) {
            Utils.setLastMessageFromUsers(lstMessages);
            adapter = new MessageAdapter(ChatActivity.this, lstMessages);
            lvMessages.setAdapter(adapter);
        } else {
            adapter.setMessages(lstMessages);
        }
        //neu co unread thi show o unread
        if (messagesUnreads.size() > 0) {
            for (IMMessage message : lstMessages) {
                if (message.getType() == Constant.TYPE_READ_UNREAD) {
                    final int index = lstMessages.indexOf(message);
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            lvMessages.setSelection(index);
                        }
                    }, 200);
                    break;
                }
            }
        } else {
            lvMessages.setSelection(lstMessages.size() - selectionFromBottom);
        }

        if (lstMessages.size() > 0)
            vNoMessages.setVisibility(View.GONE);
        else vNoMessages.setVisibility(View.VISIBLE);

        if (messagesUnreads.size() > 0 && lstMessages.size() > 0) {
            SendPacketBusiness.seenMessages(messagesUnreads, userId, lstMessages.get(lstMessages
                    .size() - 1).getCreated(), Constant.CHAT_TYPE_PRIVATE);
        }
    }

    private void updateListMessage(IMMessage message) {
        if (message.getFromUserId() == Common.userId)
            clearReadUnread();
        int length = lstMessages.size();
        boolean isExist = false;
        if (length > 0) {
            for (int i = length - 1; i >= 0; i--) {
                IMMessage imMessage = lstMessages.get(i);
                if (imMessage.getId() == message.getId()) {
                    isExist = true;
                    break;
                }
            }
        }
        if (!isExist) {
            if (Common.isChatting) {
                message.setIsRead(Constant.MESSAGE_READ);
                // Update message read
                updateMessage(message);
            }
            if (lstMessages.size() == 0) {
                lstMessages.add(message);
            } else {
                if (message.getId() > lstMessages.get(lstMessages.size() - 1).getId()) {
                    lstMessages.add(message);
                } else {
                    int j = lstMessages.size() - 1;
                    while (lstMessages.get(j).getId() > message.getId()) {
                        j--;
                    }
                    lstMessages.add(j + 1, message);
                }
            }
            // Check to add time header
            if (lstMessages.size() == 1) { // fist message
                lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
            }
            if (lstMessages.size() > 0) { // check if 2 last message have
                // different date
                IMMessage message0 = lstMessages.get(lstMessages.size() - 1);
                IMMessage message1 = lstMessages.get(lstMessages.size() - 2);
                String datetime0 = message0.getDatetime();
                String datetime1 = message1.getDatetime();
                if (!(DateTimeUtils.isSameDay(datetime0, datetime1))) {
                    lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
                }
                vNoMessages.setVisibility(View.GONE);
            } else {
                vNoMessages.setVisibility(View.VISIBLE);
            }

            if (isShowLast) {
                if (lvMessages != null && adapter != null) {
                    lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_ALWAYS_SCROLL);
                    adapter.setMessages(lstMessages);
                    if (lstMessages.size() > 0)
                        vNoMessages.setVisibility(View.GONE);
                    else
                        vNoMessages.setVisibility(View.VISIBLE);
                    handler.postDelayed(new Runnable() {

                        @Override
                        public void run() {
                            lvMessages.setSelection(lvMessages.getCount());
                        }
                    }, 200);
                }
            } else {
                vNewMsg.setVisibility(View.VISIBLE);
            }
        }
    }

    private void updateDoneCall(IMMessage message) {
        int length = lstMessages.size();
        boolean isExist = false;
        if (length > 0) {
            for (int i = length - 1; i >= 0; i--) {
                IMMessage imMessage = lstMessages.get(i);
                if (imMessage.getId() == message.getId()) {
                    isExist = true;
                    break;
                }
            }
        }
        if (!isExist) {
            if (lstMessages.size() == 0) {
                lstMessages.add(message);
            } else {
                if (message.getId() > lstMessages.get(lstMessages.size() - 1).getId()) {
                    lstMessages.add(message);
                } else {
                    int j = lstMessages.size() - 1;
                    while (lstMessages.get(j).getId() > message.getId()) {
                        j--;
                    }
                    lstMessages.add(j + 1, message);
                }
            }
            // Check to add time header
            if (lstMessages.size() == 1) { // fist message
                lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
            }
            if (lstMessages.size() > 0) { // check if 2 last message have
                // different date
                IMMessage message0 = lstMessages.get(lstMessages.size() - 1);
                IMMessage message1 = lstMessages.get(lstMessages.size() - 2);
                String datetime0 = message0.getDatetime();
                String datetime1 = message1.getDatetime();
                if (!(DateTimeUtils.isSameDay(datetime0, datetime1))) {
                    lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
                }
            }
            if (lvMessages != null && adapter != null) {
                adapter.setMessages(lstMessages);
                if (lstMessages.size() > 0)
                    vNoMessages.setVisibility(View.GONE);
                else
                    vNoMessages.setVisibility(View.VISIBLE);
                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        lvMessages.setSelection(lvMessages.getCount());
                    }
                }, 200);
            }
        }
    }

    private void deleteMessage(int position) {
        deleteMessage(position, true);
    }

    private void deleteMessage(int position, boolean sendDelete) {
        IMMessage message = lstMessages.get(position);
        if (sendDelete)
            SendPacketBusiness.deleteMessage(userId, message.getMsgId(), Constant
                    .CHAT_TYPE_PRIVATE, message.getFromUserId());
        int type = message.getType();
        int userId = 0;
        if (type == Constant.TYPE_MESSAGE_SENT || type == Constant.TYPE_MESSAGE_SENT_L
                || type == Constant.TYPE_PICTURE_SENT || type == Constant.TYPE_LOCATION_SENT
                || type == Constant.TYPE_STICKER_SENT || type == Constant.TYPE_AUDIO_SENT
                || type == Constant.TYPE_CALL_SENT || type == Constant.TYPE_VIDEO_SEND) {
            userId = message.getToUserId();
        } else {
            userId = message.getFromUserId();
        }

        int messageId = message.getId();
        if (message.getType() != Constant.TYPE_TIME_HEADER) {
            Common.messageDb.deleteMessageById(messageId);
            lstMessages.remove(position);
            if (position >= 1 && position < lstMessages.size() - 1) {
                if (lstMessages.get(position - 1).getType() == Constant.TYPE_TIME_HEADER
                        && lstMessages.get(position).getType() == Constant.TYPE_TIME_HEADER) {
                    lstMessages.remove(position - 1);
                }
            }
            int attachId = message.getAttachment();
            if (attachId > 0) {
                Common.messageDb.deleteAttachment(attachId);
            }
        }

        if (lstMessages.size() > 0) {
            // Remove header message
            int k = lstMessages.size() - 1;
            while (k >= 0) {
                IMMessage message2 = lstMessages.get(k);
                if (message2.getType() == Constant.TYPE_TIME_HEADER) {
                    lstMessages.remove(k);
                    k--;
                } else {
                    break;
                }

            }

            // Update conversation
            if (lstMessages.size() > 0) {
                IMMessage message3 = lstMessages.get(lstMessages.size() - 1);
                String text = "";
                switch (message3.getType()) {
                    case Constant.TYPE_MESSAGE_INCOME:
                    case Constant.TYPE_MESSAGE_SENT:
                    case Constant.TYPE_MESSAGE_SENT_L:
                    case Constant.TYPE_MESSAGE_INCOME_L:
                        text = message3.getText();
                        break;
                    case Constant.TYPE_PICTURE_URL:
                    case Constant.TYPE_PICTURE_INCOME:
                    case Constant.TYPE_PICTURE_SENT:
                        text = getString(R.string.chatsdk_photo_message);
                        break;
                    case Constant.TYPE_AUDIO_URL:
                    case Constant.TYPE_AUDIO_INCOME:
                    case Constant.TYPE_AUDIO_SENT:
                        text = getString(R.string.chatsdk_voice_msg);
                        break;
                    case Constant.TYPE_LOCATION_INCOME:
                    case Constant.TYPE_LOCATION_SENT:
                        text = message3.getText();
                        break;
                    case Constant.TYPE_STICKER_INCOME:
                    case Constant.TYPE_STICKER_SENT:
                        text = getString(R.string.chatsdk_emotion);
                        break;
                    case Constant.TYPE_FILE_SENT:
                    case Constant.TYPE_FILE_INCOME:
                        text = message3.getText();
                        break;
                    case Constant.TYPE_CALL_SENT:
                    case Constant.TYPE_CALL_TO:
                        if (message3.getState() == Constant.MESSAGE_CALL_MISSED) {
                            text = getString(R.string.chatsdk_miss_call);
                        } else {
                            text = getString(R.string.chatsdk_call_message);
                        }
                        break;
//                    case Constant.TYPE_VIDEO_SEND:
//                    case Constant.TYPE_VIDEO_INCOME:
//                        text = message3.getText();
//                        break;
                    default:
                        break;
                }
                int msgType;
                if (message3.getFromUserId() == Common.userId) {
                    msgType = Constant.CON_MSG_SEND;
                } else {
                    msgType = Constant.CON_MSG_RECEIVE;
                }

                Conversation conversation = Common.messageDb.getConversationByUserId(userId,
                        Constant.CHAT_TYPE_PRIVATE);
                if (conversation != null) {
                    conversation.setText(text);
                    conversation.setState(message3.getState());
                    conversation.setDatetime(message3.getDatetime());
                    conversation.setType(message3.getType());
                    conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
                    conversation.setLastMsgId(message3.getId());
                    conversation.setMsgType(msgType);
                    conversation.setShortDate(Utils.getConversationTime(message3.getDatetime(),
                            this));
                    conversation.setName(fullname);
                    conversation.setAvatar(avatar);
                    Common.messageDb.updateConversation(conversation);
                }
            } else {
                // Delete conversation
                Common.messageDb.deleteConversationByUserId(userId);
            }
            lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_NORMAL);
            adapter.setMessages(lstMessages);
            if (lstMessages.size() > 0)
                vNoMessages.setVisibility(View.GONE);
            else
                vNoMessages.setVisibility(View.VISIBLE);
        }

        NotifyService.deleteConversation(userId, Constant.CHAT_TYPE_PRIVATE);
    }

    /**
     * Update all messag read
     */
    private void updateAllMessages(boolean isUpdateNotify) {
        Object[] params = new Object[2];
        params[0] = UPDATE_ALL_MESSAGE;
        params[1] = isUpdateNotify;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    private void doUpdateAllMessages(boolean isUpdateNotify) {
        Common.messageDb.updateAllMessagesRead(userId);

        // Clear notification
        if (isUpdateNotify) {
            if (AzStackClient.getInstance().getHomeIntent() != null) {
                if (PrefUtils.getBoolean(Constant.PREF_IS_NOTIFICATION_DISPLAY, false)) {
                    Notification.showSingleNotification(this, null, true, false);
                }
                Notification.showSingleCallNotification(this);
            } else {
                NotificationManager nm = (NotificationManager) getSystemService
                        (NOTIFICATION_SERVICE);
                nm.cancel(userId);
            }
        } else {
            Common.messageDb.updateConversationRead(userId, Constant.CHAT_TYPE_PRIVATE);
        }
    }

    private void doneUpdateAllMessages() {
        Intent intent1 = new Intent(Notify.UPDATE_CON_READ.getValue());
        intent1.putExtra(Constant.USER_ID, userId);
        intent1.putExtra("chatType", Constant.CHAT_TYPE_PRIVATE);
        LocalBroadcastManager.getInstance(ChatActivity.this).sendBroadcast(intent1);

        Intent intent2 = new Intent(Notify.UPDATE_NOTIFY.getValue());
        LocalBroadcastManager.getInstance(ChatActivity.this).sendBroadcast(intent2);

        if (AzStackClient.getInstance().getCountNotifyListener() != null) {
            //get list message
            AzStackClient.getInstance().getCountNotifyListener().onUpdateCountNotify(Common
                    .messageDb.getCountMessageUnread());
        }
    }

    /**
     * Update one message read
     */
    private void updateMessage(IMMessage message) {
        Object[] params = new Object[2];
        params[0] = UPDATE_MESSAGE;
        params[1] = message;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    private void doUpdateMessage(IMMessage message) {
        Common.messageDb.updateMessageRead(message);
        Common.messageDb.updateConversationRead(message.getFromUserId(), Constant
                .CHAT_TYPE_PRIVATE);
    }

    private void seenMessage() {
        List<IMMessage> messagesUnread = Common.messageDb.getMessagesUnreadByUserId(userId);
        Utils.log("+++++++++++++++++++seenMessage: messagesUnreadSize" + messagesUnread.size());
        if (messagesUnread.size() > 0) {
            SendPacketBusiness.seenMessages(messagesUnread, userId, messagesUnread.get(0)
                    .getCreated(), Constant.CHAT_TYPE_PRIVATE);
        }
    }

    private void getMessage(boolean scrollToBottom) {
        Object[] params = new Object[2];
        params[0] = GET_MESSAGE;
        params[1] = scrollToBottom;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }


    private void doGetMessage() {
        // Get sticker path to display sticker
        if (Common.stickerPath == null) {
            File stickerDir = Utils.getAppSubDirectory(this, Constant.STICKER);
            Common.stickerPath = stickerDir.getAbsolutePath();
        }
        // Get message from db
        lstMessagesGet = Common.messageDb.getMessagesByUserId(userId, Constant.CHAT_TYPE_PRIVATE);

        Collections.reverse(lstMessagesGet);
        lstMessagesGet = Utils.addSectionHeader(lstMessagesGet, lastMsgUnread);
    }

    private void doneGetMessage(boolean scrollToBottom) {
        if (lstMessagesGet != null && lstMessagesGet.size() > 0)
            lstMessages = new ArrayList<>(lstMessagesGet);
        if (adapter == null) {
            Utils.setLastMessageFromUsers(lstMessages);
            adapter = new MessageAdapter(ChatActivity.this, lstMessages);
            lvMessages.setAdapter(adapter);
            lvMessages.setSelection(lvMessages.getCount());
        } else {
            adapter.setMessages(lstMessages);
        }
        lvMessages.setVisibility(View.VISIBLE);
        vLoading.setVisibility(View.GONE);

        // check xem co draft khong
        if (lstMessages.size() > 0) {
            //show readmsg
            if (lastMsgUnread > 0) {
                for (IMMessage message : lstMessages) {
                    if (message.getType() == Constant.TYPE_READ_UNREAD) {
                        final int index = lstMessages.indexOf(message);
                        handler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                lvMessages.setSelection(index);
                            }
                        }, 200);
                        break;
                    }
                }
            } else if (scrollToBottom) {
                lvMessages.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        lvMessages.setSelection(lvMessages.getCount());
                    }
                }, 200);
            }
            vNoMessages.setVisibility(View.GONE);
        } else {
            vNoMessages.setVisibility(View.VISIBLE);
        }
    }

    private void fillData(final AzContact contact) {
        if (contact == null || contact.getName().length() == 0)
            contact.setName(fullname);
        userId = contact.getUserId();
        appUserId = contact.getAzStackUserId();
        fullname = contact.getName();

        avatar = contact.getAvatar();

        if (fullname != null) {
            setName(fullname);
            vTyping.setText(fullname + " " + getString(R.string.chatsdk_typing));
        }

        timer = new Timer();
        timerTask = new TimerTask() {

            @Override
            public void run() {
                handler.post(new Runnable() {

                    @Override
                    public void run() {
                        AzContact contact = UserManager.getInstance().getContactUserId(userId);
                        if (contact == null) {
                            return;
                        }
                        if (contact.getStatus() != Constant.STATUS_OFFLINE) {
                            setStatus(getString(R.string.chatsdk_online));
                        } else {
                            long lastVisitDate = contact.getLastVisitDate();
                            if (lastVisitDate > 0) {
                                String strStatus = Utils.getTimeString(lastVisitDate,
                                        ChatActivity.this);
                                setStatus(getString(R.string.chatsdk_last_online) + " " +
                                        strStatus);
                            }
                        }
                    }
                });
            }
        };
        timer.schedule(timerTask, 0, 60 * 1000L);
    }

    private void getUserInfo() {
        Object[] params = new Object[1];
        params[0] = GET_USER_INFO;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    private void doGetUserInfo() {
        mContact = UserManager.getInstance().getContactUserId(userId);
        if (mContact == null && appUserId != null && appUserId.length() > 0) {
            mContact = UserManager.getInstance().getContactByAzStackUserId(appUserId);
        }
    }

    private void doneGetUserInfo() {
        if (mContact != null) {
            //request get lastvisitdate
            SendPacketBusiness.getListUserInfoByUserId(mContact.getUserId(), Constant
                    .GET_USER_INFO_LAST_VISIT_DATE);

            vLoading.setVisibility(View.VISIBLE);
            fillData(mContact);
            getMessage(false);

            //request add message
            requestSyncMessage();

            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            nm.cancel(mContact.getUserId());
        } else {
            try {
                progressDialog = new AzLoadInfoProgressDialog(this);
                progressDialog.setOnKeyListener(new Dialog.OnKeyListener() {

                    @Override
                    public boolean onKey(DialogInterface arg0, int keyCode,
                                         KeyEvent event) {
                        if (keyCode == KeyEvent.KEYCODE_BACK) {
                            ChatActivity.this.finish();
                        }
                        return true;
                    }
                });
                progressDialog.setCancelable(true);
                progressDialog.show();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            mContact = new AzContact();
            if (appUserId != null) {
                mContact.setAzStackUserId(appUserId);
                AppUserManager.getInstance().add(mContact);
            } else if (userId > 0) {
                mContact.setUserId(userId);
                UserManager.getInstance().addContact(mContact);
            }

            mContact.setName(fullname);
            mContact.setAvatar(avatar);
            if (appUserId != null && appUserId.length() > 0) {
                SendPacketBusiness.getListUserIdByAzStackUserId(appUserId, Constant
                        .GET_USER_INFO_TO_CHAT);
            } else if (userId > 0) {
                SendPacketBusiness.getListUserInfoByUserId(userId, Constant
                        .GET_USER_INFO_TO_CHAT);
            }
        }
    }

    private void cancelMessage(int msgId, int userId) {
        Object[] params = new Object[3];
        params[0] = CANCEL_MESSAGE;
        params[1] = msgId;
        params[2] = userId;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    private void doCancelMessage(int msgId, int userId) {
        IMMessage imMessage = Common.messageDb.getMessageByMsgId(msgId, userId);
        Common.messageDb.updateMessageCancel(msgId);
        String msgTime = imMessage.getDatetime();
        Conversation conversation = Common.messageDb.getConversationByUserId(userId, Constant
                .CHAT_TYPE_PRIVATE);
        String conTime = conversation.getDatetime();
        if (msgTime.compareTo(conTime) >= 0) {
            Common.messageDb.updateConversationCancel(conversation);
        }
        int type = imMessage.getType();
        if (type == Constant.TYPE_PICTURE_SENT || type == Constant.TYPE_AUDIO_SENT) {
            Utils.deleteFile(imMessage.getPath());
        }

        NotifyService.notifyUpdateConversation(userId, Constant.CHAT_TYPE_PRIVATE);
    }

    public static IMMessage createMessageText(int msgId, String message, int userId, String
            fullname) {
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);
        final IMMessage imMessage = new IMMessage(Common.userId, userId, message, strTime,
                Constant.TYPE_MESSAGE_SENT,
                Constant.CHAT_TYPE_PRIVATE);
        imMessage.setFullname(fullname);
        imMessage.setMsgId(msgId);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setState(Constant.MESSAGE_SENDING);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setSenderId(Common.userId);
        imMessage.setCreated(date.getTime());
        return imMessage;
    }

    private void loadSticker() {
        Object[] params = new Object[1];
        params[0] = LOAD_STICKER;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    private void doLoadSticker() {
        stickerMap = new HashMap<Integer, List<Sticker>>();
        // Load default sticker
        stickerIcons = new ArrayList<String>();
//        if (AzStackConfig.CODE_TYPE == 0)
        stickerIcons.add("drawable://" + R.drawable.azstack_st_07);
//        else if (AzStackConfig.CODE_TYPE == 1)
//            stickerIcons.add("drawable://" + R.drawable.emma_st_03);

        int position = 0;
        List<Sticker> stickers = new ArrayList<Sticker>();
        for (int i = 1; i <= Constant.Stickers.stickerDefault.length; i++) {
            Sticker sticker = new Sticker();
            sticker.setCatId(1);
            if (i < 10) {
                sticker.setName("00" + i + ".png");
            } else {
                sticker.setName("0" + i + ".png");
            }
            sticker.setIconName(sticker.getName());
            sticker.setPath("drawable://" + Constant.Stickers.stickerDefault[i - 1] + "");
            stickers.add(sticker);
        }
        stickerMap.put(position, stickers);

        // Load downloaded sticker
        File file = Utils.getAppSubDirectory(this, Constant.STICKER);
        File[] directories = file.listFiles();
        if (directories != null && directories.length > 0) {
            for (File dir : directories) {
                if (dir.isDirectory() && dir.getName() != null && !dir.getName().equals("01")) {
                    stickerIcons.add("file://" + dir.getAbsolutePath() + "/" + "icon.png");
                    String[] files = dir.list();
                    if (files != null && files.length > 0) {
                        position++;
                        List<Sticker> lstStickers = new ArrayList<Sticker>();
                        for (int i = 0; i < files.length; i++) {
                            String filename = files[i];
                            if (!filename.equals("icon.png") && filename.endsWith(".png")) {
                                Sticker sticker = new Sticker();
                                sticker.setCatId(Integer.parseInt(dir.getName()));
                                sticker.setName(filename);
                                sticker.setIconName(filename);
                                sticker.setPath("file://" + dir.getAbsolutePath() + "/" + sticker
                                        .getIconName());
                                lstStickers.add(sticker);
                                Collections.sort(lstStickers);
                            }
                        }
                        stickerMap.put(position, lstStickers);
                    }
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    private void doneLoadSticker() {
        emotionAdapter = new EmoticonsPagerAdapter(this, stickerMap, this);
        pageSticker.setAdapter(emotionAdapter);
        pageSticker.setOnPageChangeListener(new OnPageChangeListener() {

            @Override
            public void onPageSelected(int position) {
                onEmotionPageChanged(position);
            }

            @Override
            public void onPageScrolled(int arg0, float arg1, int arg2) {

            }

            @Override
            public void onPageScrollStateChanged(int arg0) {

            }
        });
        stickerIconAdapter = new StickerIconAdapter(this, stickerIcons, this);
        lvStickers.setAdapter(stickerIconAdapter);
    }

    private void sendSticker(Sticker sticker) {
        Common.isChatted = true;
        // Save message to db
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        IMMessage imMessage = new IMMessage(Common.userId, userId, getString(R.string
                .chatsdk_emotion), strTime,
                Constant.TYPE_STICKER_SENT, Constant.CHAT_TYPE_PRIVATE);
        imMessage.setMsgId(++Common.messageId);
        imMessage.setState(Constant.MESSAGE_SENDING);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setStickerCategory(sticker.getCatId());
        imMessage.setStickerName(sticker.getName());
        imMessage.setSenderId(Common.userId);
        imMessage.setCreated(date.getTime());
        String path = "";
        if (sticker.getCatId() == 1) {
            path = sticker.getPath();
        } else {
            path = "file://" + Common.stickerPath + "/" + sticker.getCatId() + "/" + sticker
                    .getName();
        }
        imMessage.setPath(path);
        lstMessages.add(imMessage);
        clearReadUnread();
        if (lstMessages.size() == 1) { // fist message
            lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
        }
        lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_ALWAYS_SCROLL);
        adapter.setMessages(lstMessages);
        if (lstMessages.size() > 0)
            vNoMessages.setVisibility(View.GONE);
        else
            vNoMessages.setVisibility(View.VISIBLE);
        handler.postDelayed(new Runnable() {

            @Override
            public void run() {
                lvMessages.setSelection(lvMessages.getCount());
            }
        }, 200);

        // Save sticker
        saveSticker(imMessage, sticker.getCatId(), sticker.getName());
    }

    private void sendMessageText(String message) {
        ++Common.messageId;
        IMMessage imMessage = createMessageText(Common.messageId, message, userId, "");
        clearReadUnread();
        lstMessages.add(imMessage);
        // Check to add time header
        if (lstMessages.size() == 1) { // fist message
            lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
        }
        if (lstMessages.size() > 0) { // check if 2 last message
            // have
            // different date
            IMMessage message0 = lstMessages.get(lstMessages.size() - 1);
            IMMessage message1 = lstMessages.get(lstMessages.size() - 2);
            String datetime0 = message0.getDatetime();
            String datetime1 = message1.getDatetime();
            if (!(DateTimeUtils.isSameDay(datetime0, datetime1))) {
                lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
            }
        }
        lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_ALWAYS_SCROLL);
        adapter.setMessages(lstMessages);
        if (lstMessages.size() > 0)
            vNoMessages.setVisibility(View.GONE);
        else
            vNoMessages.setVisibility(View.VISIBLE);
        lvMessages.setSelection(lvMessages.getCount());

        // Save message to db
        saveMessage(imMessage);
    }

    private void saveMessage(IMMessage imMessage) {
        Object[] params = new Object[2];
        params[0] = SAVE_MESSAGE;
        params[1] = imMessage;
        DataHandler handler = new DataHandler(this, this);
        handler.execute(params);
    }

    private void doSaveMessage(IMMessage imMessage) {
        saveMessageToDb(imMessage);
    }

    private void saveFile(IMMessage imMessage, String filepath, String type, String name, String
            fileThumb) {

        Object[] params = new Object[6];
        params[0] = SAVE_FILE;
        params[1] = imMessage;
        params[2] = filepath;
        params[3] = type;
        params[4] = name;
        params[5] = fileThumb;
        DataHandler handler = new DataHandler(this, this);
        handler.execute(params);
    }

    private void doSaveFile(final IMMessage imMessage, String filepath, String type, final String
            name, String fileThumb) {
        int conId = 0;
        Conversation conversation = Common.messageDb.getConversationByUserId(userId, Constant
                .CHAT_TYPE_PRIVATE);
        boolean isExist = false;
        if (conversation != null) {
            isExist = true;
            conId = conversation.getId();
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        conversation.setUserId(imMessage.getToUserId());
        conversation.setText(imMessage.getText());
        conversation.setDatetime(imMessage.getDatetime());
        if (type.contains(Constant.TYPE_FILE_PICTURE))
            conversation.setType(Constant.TYPE_PICTURE_SENT);
        else if (type.contains(Constant.TYPE_FILE))
            conversation.setType(Constant.TYPE_FILE_SENT);
//        else if (type.contains(Constant.TYPE_VIDEO))
//            conversation.setType(Constant.TYPE_VIDEO_SEND);
        conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), this));
        conversation.setName(fullname);
        conversation.setAvatar(avatar);
        conversation.setState(Constant.MESSAGE_SENDING);
        if (isExist) {
            Common.messageDb.updateConversation(conversation);
        } else {
            conId = Common.messageDb.insertConversation(conversation);
        }

        File file = new File(filepath);
        final int length = (int) (file.length() / 1024.0);
        // Save attachment
        final Attachment attachment = new Attachment();
        attachment.setFileSize(length);
        attachment.setType(Constant.ATTACHMENT_TYPE_IMAGE);
        attachment.setPath(filepath);
        attachment.setName(name);
        String filename = "";
        if (filepath != null) {
            String[] strArray = filepath.split("/");
            if (strArray != null && strArray.length > 0) {
                filename = strArray[strArray.length - 1];
            }
        }
        attachment.setName(filename);
        int attachmentId = Common.messageDb.saveAttachment(attachment);

        imMessage.setAttachment(attachmentId);
        imMessage.setConversationId(conId);
        int id = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(id);

        attachment.setMessageId(id);
        Common.messageDb.updateMessageId(attachment);

        imMessage.setPath(filepath);
        imMessage.setThumbnail(fileThumb);

        FileMessageManager.getInstance().putFileMessage(imMessage.getMsgId(), imMessage);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
            if (fileThumb != null && fileThumb.length() > 0) {
                UploadFileThumbToServer uploadFileThumbToServer = new UploadFileThumbToServer
                        (imMessage.getMsgId(), filepath,
                                userId, attachment, fileThumb);
                uploadFileThumbToServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
                AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(),
                        uploadFileThumbToServer);
            }

            UploadFileToServer uploadFileToServer = new UploadFileToServer(imMessage.getMsgId(),
                    filepath, userId,
                    attachment);
            uploadFileToServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(),
                    uploadFileToServer);
        } else {
            if (fileThumb != null && fileThumb.length() > 0) {
                UploadFileThumbToServer uploadFileThumbToServer = new UploadFileThumbToServer
                        (imMessage.getMsgId(), filepath,
                                userId, attachment, fileThumb);
                uploadFileThumbToServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
                AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(),
                        uploadFileThumbToServer);
            }

            UploadFileToServer uploadFileToServer = new UploadFileToServer(imMessage.getMsgId(),
                    filepath, userId,
                    attachment);
            uploadFileToServer.execute();
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(),
                    uploadFileToServer);
        }
    }

    private void saveSticker(IMMessage imMessage, int cateId, String name) {
        Object[] params = new Object[4];
        params[0] = SAVE_STICKER;
        params[1] = imMessage;
        params[2] = cateId;
        params[3] = name;
        DataHandler handler = new DataHandler(this, this);
        handler.execute(params);
    }

    private void doSaveSticker(IMMessage imMessage, int catId, String name) {
        int conId = 0;
        Conversation conversation = Common.messageDb.getConversationByUserId(userId, Constant
                .CHAT_TYPE_PRIVATE);
        boolean isExist = false;
        if (conversation != null) {
            isExist = true;
            conId = conversation.getId();
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        conversation.setUserId(imMessage.getToUserId());
        conversation.setText(imMessage.getText());
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(Constant.TYPE_STICKER_SENT);
        conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), this));
        conversation.setName(fullname);
        conversation.setAvatar(avatar);
        conversation.setState(Constant.MESSAGE_SENDING);
        if (isExist) {
            Common.messageDb.updateConversation(conversation);
        } else {
            conId = Common.messageDb.insertConversation(conversation);
        }

        imMessage.setConversationId(conId);
        int id = Common.messageDb.insertMessage(imMessage);
        imMessage.setId(id);

        int width, height;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(Common.stickerPath + "/" + catId + "/" + name, options);
        width = options.outWidth;
        height = options.outHeight;
        Common.mSendPacketBusiness.sendStickerToUser(imMessage, catId, name, width, height);
    }

    private void saveAudio(IMMessage imMessage) {
        Object[] params = new Object[2];
        params[0] = SAVE_AUDIO;
        params[1] = imMessage;
        DataHandler handler = new DataHandler(this, this);
        handler.execute(params);
    }

    private void doSaveAudio(IMMessage imMessage) {
        int conId = 0;
        Conversation conversation = Common.messageDb.getConversationByUserId(userId, Constant
                .CHAT_TYPE_PRIVATE);
        boolean isExist = false;
        if (conversation != null) {
            isExist = true;
            conId = conversation.getId();
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        conversation.setUserId(imMessage.getToUserId());
        conversation.setText(getString(R.string.chatsdk_voice_msg));
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(Constant.TYPE_AUDIO_SENT);
        conversation.setChatType(Constant.CHAT_TYPE_PRIVATE);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), this));
        conversation.setName(fullname);
        conversation.setAvatar(avatar);
        conversation.setState(imMessage.getState());
        if (isExist) {
            Common.messageDb.updateConversation(conversation);
        } else {
            conId = Common.messageDb.insertConversation(conversation);
        }
        imMessage.setConversationId(conId);
        Common.messageDb.updateConversationId(imMessage);
    }

    @Override
    public void start() {

    }

    @Override
    public void doWork(Object... params) {
        String strAction = (String) params[0];
        if (strAction.equals(UPDATE_ALL_MESSAGE)) {
            doUpdateAllMessages((boolean) params[1]);
        } else if (strAction.equals(UPDATE_MESSAGE)) {
            IMMessage message = (IMMessage) params[1];
            doUpdateMessage(message);
        } else if (strAction.equals(GET_MESSAGE)) {
            doGetMessage();
        } else if (strAction.equals(GET_USER_INFO)) {
            doGetUserInfo();
        } else if (strAction.equals(LOAD_STICKER)) {
            doLoadSticker();
        } else if (strAction.equals(CANCEL_MESSAGE)) {
            int msgId = (Integer) params[1];
            int userId = (Integer) params[2];
            doCancelMessage(msgId, userId);
        } else if (strAction.equals(SAVE_MESSAGE)) {
            IMMessage imMessage = (IMMessage) params[1];
            doSaveMessage(imMessage);
        } else if (strAction.equals(SAVE_FILE)) {
            IMMessage imMessage = (IMMessage) params[1];
            String filepath = (String) params[2];
            String type = (String) params[3];
            String name = (String) params[4];
            String fileThumb = (String) params[5];
            doSaveFile(imMessage, filepath, type, name, fileThumb);
        } else if (strAction.equals(SAVE_STICKER)) {
            IMMessage imMessage = (IMMessage) params[1];
            int cateId = (Integer) params[2];
            String name = (String) params[3];
            doSaveSticker(imMessage, cateId, name);
        } else if (strAction.equals(SAVE_AUDIO)) {
            IMMessage imMessage = (IMMessage) params[1];
            doSaveAudio(imMessage);
        } else if (strAction.equals(SEEN)) {
            doSeen();
        }
    }

    @Override
    public void end(Object[] params) {
        String strAction = (String) params[0];
        if (strAction.equals(UPDATE_ALL_MESSAGE)) {
            doneUpdateAllMessages();
        } else if (strAction.equals(UPDATE_MESSAGE)) {
        } else if (strAction.equals(GET_MESSAGE)) {
            doneGetMessage((boolean) params[1]);
        } else if (strAction.equals(GET_USER_INFO)) {
            doneGetUserInfo();
        } else if (strAction.equals(LOAD_STICKER)) {
            doneLoadSticker();
        } else if (strAction.equals(CANCEL_MESSAGE)) {
            dismissProgressDialog();
        }
    }

    @Override
    public void onMessageLongClick(final int position, int type, String title, int state) {
        if (state == Constant.MESSAGE_SCHEDULE) {
            return;
        }
        onListItemCheck(position);
    }

    @Override
    public void onMessageClick(int position, int type, String title, int state) {
        if (mActionMode != null) {
            onListItemCheck(position);
        }
    }

    @Override
    public void onEmotionSelect(Sticker sticker) {
        sendSticker(sticker);
    }

    private void onEmotionPageChanged(int position) {
        stickerIconAdapter.setSelected(position);
        stickerIconAdapter.notifyDataSetChanged();
    }

    @Override
    public void onStickerChange(int position) {
        pageSticker.setCurrentItem(position);
    }

    private void showTyping() {
        vTyping.setVisibility(View.VISIBLE);
        vTyping.postDelayed(new Runnable() {
            @Override
            public void run() {
                hideTyping();
            }
        }, (long) (periodTyping * 0.8));
    }

    private void hideTyping() {
        vTyping.setVisibility(View.INVISIBLE);
    }

    private void setStatus(String status) {
        if (status != null && !isUpdating) {
            getSupportActionBar().setSubtitle(status);
        }
    }

    private void setName(String name) {
        getSupportActionBar().setTitle(name);
    }

    @SuppressWarnings("deprecation")
    public void copyMessage(int position) {
        try {
            IMMessage message = lstMessages.get(position);
            if (message != null) {
                int sdk = Build.VERSION.SDK_INT;
                if (sdk < Build.VERSION_CODES.HONEYCOMB) {
                    android.text.ClipboardManager clipboard = (android.text.ClipboardManager)
                            getSystemService(Context.CLIPBOARD_SERVICE);
                    clipboard.setText(message.getText());
                } else {
                    android.content.ClipboardManager clipboard = (android.content
                            .ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    android.content.ClipData clip = android.content.ClipData.newPlainText
                            ("AZStack", message.getText());
                    clipboard.setPrimaryClip(clip);
                }
                Utils.reportMessage(this, getString(R.string.chatsdk_copy));
                adapter.removeSelection();
                if (mActionMode != null) {
                    mActionMode.finish();
                    mActionMode = null;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void cancelMessage(final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(ChatActivity.this);
        builder.setMessage(getString(R.string.chatsdk_cancel_msg_confirm));
        builder.setNegativeButton(getString(R.string.chatsdk_cancel), null);
        builder.setPositiveButton(R.string.chatsdk_ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                showProgressDialog(R.string.chatsdk_loading);
                IMMessage message = lstMessages.get(position);
                int msgId = message.getMsgId();
                Packet packet = new Packet(ServiceType.DELETE_MESSAGE);
                packet.setField("to", userId);
                packet.setField("id", msgId);
                packet.setField("chatId", userId);
                packet.setField("type", ListConversation.getChatTypeConvert(Constant
                        .CHAT_TYPE_PRIVATE));
                PacketSenderThread.getInstance().send(packet);

                // Update list,db
                message.setType(Constant.TYPE_MESSAGE_SENT);
                message.setState(Constant.MESSAGE_DELETED);
                message.setText(getString(R.string.chatsdk_msg_deleted_text));
                lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_NORMAL);
                cancelMessage(msgId, userId);

                adapter.removeSelection();
                if (mActionMode != null) {
                    mActionMode.finish();
                    mActionMode = null;
                }
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    @Override
    public void onResendMessage(IMMessage imMessage, int position) {
        // resend
        sendMessageText(imMessage.getText());

        // delete old message
        deleteMessage(position);

        try {
            lvMessages.setSelection(lvMessages.getCount() - 1);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onResendImage(IMMessage imMessage, int position) {
        sendFile(imMessage.getPath(), imMessage.getPath(), Constant.TYPE_FILE_PICTURE, Constant
                .TYPE_PICTURE_SENT, null, null);

        // delete old message
        deleteMessage(position);

        try {
            lvMessages.setSelection(lvMessages.getCount() - 1);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onResendFile(IMMessage imMessage, int position) {
        String filename = "";
        if (imMessage.getPath() != null) {
            String[] strArray = imMessage.getPath().split("/");
            if (strArray != null && strArray.length > 0) {
                filename = strArray[strArray.length - 1];
            }
        }
        sendFile(imMessage.getPath(), filename, Constant.TYPE_FILE, Constant.TYPE_FILE_SENT,
                null, null);

        // delete old message
        deleteMessage(position);

        try {
            lvMessages.setSelection(lvMessages.getCount() - 1);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onResendAudio(IMMessage imMessage, int position) {
        sendAudio(imMessage.getPath(), (int) (1000 * (imMessage.getDuration() - 1)));

        // delete old message
        deleteMessage(position);

        try {
            lvMessages.setSelection(lvMessages.getCount() - 1);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onResendSticker(IMMessage imMessage, int position) {
        Sticker sticker = new Sticker();
        sticker.setCatId(imMessage.getStickerCategory());
        sticker.setName(imMessage.getStickerName());
        sendSticker(sticker);

        // delete old message
        deleteMessage(position);

        try {
            lvMessages.setSelection(lvMessages.getCount() - 1);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onResendLocation(IMMessage imMessage, int position) {
        IMMessage imMessage2 = SendPacketUtils.createMessageLocation(imMessage.getToUserId(),
                Double.parseDouble(imMessage.getLatitude()), Double.parseDouble(imMessage
                        .getLongitude()),
                imMessage.getAddress(), Constant.CHAT_TYPE_PRIVATE);

        Common.isChatted = true;
        if (lstMessages != null) {
            lstMessages.add(imMessage2);
        }
        clearReadUnread();
        // Check to add time header
        if (lstMessages.size() == 1) { // fist message
            lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
        }
        if (lvMessages != null && adapter != null) {
            lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_ALWAYS_SCROLL);
            adapter.setMessages(lstMessages);
            if (lstMessages.size() > 0)
                vNoMessages.setVisibility(View.GONE);
            else
                vNoMessages.setVisibility(View.VISIBLE);
            handler.postDelayed(new Runnable() {

                @Override
                public void run() {
                    lvMessages.setSelection(lvMessages.getCount());
                }
            }, 200);
        }

        // Send location
        Common.mSendPacketBusiness.sendLocationToUser(imMessage2);

        // delete old message
        deleteMessage(position);
    }

    @Override
    public void onResendVideo(IMMessage imMessage, int position) {
        String filename = "";
        if (imMessage.getPath() != null) {
            String[] strArray = imMessage.getPath().split("/");
            if (strArray != null && strArray.length > 0) {
                filename = strArray[strArray.length - 1];
            }
        }
        sendFile(imMessage.getPath(), filename, Constant.TYPE_VIDEO, Constant.TYPE_VIDEO_SEND,
                null, imMessage.getThumbnail());

        // delete old message
        deleteMessage(position);

        try {
            lvMessages.setSelection(lvMessages.getCount() - 1);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onGotoContactInfo(int userId) {
        try {
            AzContact azContact = UserManager.getInstance().getContactUserId(userId);
            AzStackClient.getInstance().getUserListener().viewUserInfo(azContact.getAzStackUserId
                    ());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Send audio when done recording
    private void sendAudio(String filePath, int duration) {
        // Save to db
        File file = new File(filePath);
        int length = (int) file.length();
        Attachment attachment = new Attachment();
        attachment.setFileSize(length);
        attachment.setType(Constant.ATTACHMENT_TYPE_IMAGE);
        attachment.setPath(filePath);
        String filename = "";
        if (filePath != null) {
            String[] strArray = filePath.split("/");
            if (strArray != null && strArray.length > 0) {
                filename = strArray[strArray.length - 1];
            }
        }
        attachment.setName(filename);
        int attachmentId = Common.messageDb.saveAttachment(attachment);

        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        IMMessage mMessage = new IMMessage(Common.userId, userId, Utils.getCallTime(duration),
                strTime,
                Constant.TYPE_AUDIO_SENT, Constant.CHAT_TYPE_PRIVATE);
        mMessage.setMsgId(++Common.messageId);
        mMessage.setState(Constant.MESSAGE_SENDING);
        mMessage.setIsRead(Constant.MESSAGE_READ);
        mMessage.setAttachment(attachmentId);
        mMessage.setPath(filePath);
        mMessage.setIsDownloadFile(2);
        mMessage.setShortDate(DateTimeUtils.getTime(date));
        mMessage.setDuration((float) (duration / 1000));
        int id = Common.messageDb.insertMessage(mMessage);
        mMessage.setId(id);
        attachment.setMessageId(id);
        Common.messageDb.updateMessageId(attachment);

        FileMessageManager.getInstance().putFileMessage(mMessage.getMsgId(), mMessage);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
            UploadFileToServer uploadFileToServer = new UploadFileToServer(mMessage.getMsgId(),
                    filePath, userId,
                    attachment);
            uploadFileToServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(mMessage.getMsgId(),
                    uploadFileToServer);
        } else {
            UploadFileToServer uploadFileToServer = new UploadFileToServer(mMessage.getMsgId(),
                    filePath, userId,
                    attachment);
            uploadFileToServer.execute();
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(mMessage.getMsgId(),
                    uploadFileToServer);
        }

        updateListMessageAfterSendAudio(mMessage);
    }

    public void updateListMessageAfterSendAudio(IMMessage imMessage) {
        Common.isChatted = true;
        if (imMessage != null) {
            // Update message status
            if (imMessage.getState() == Constant.MESSAGE_SENDING) {
                imMessage = Common.messageDb.getMessageById(String.valueOf(imMessage.getId()));
            }
            if (lstMessages != null) {
                lstMessages.add(imMessage);
            }
            clearReadUnread();
            // Check to add time header
            if (lstMessages.size() == 1) { // fist message
                lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
            }
            if (lvMessages != null && adapter != null) {
                lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_ALWAYS_SCROLL);
                adapter.setMessages(lstMessages);
                if (lstMessages.size() > 0)
                    vNoMessages.setVisibility(View.GONE);
                else
                    vNoMessages.setVisibility(View.VISIBLE);
                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        lvMessages.setSelection(lvMessages.getCount());
                    }
                }, 200);
            }

            // Save db
            saveAudio(imMessage);
        }
    }

    @Override
    public void onButtonSendClick() {
        String message = etChat.getText().toString();
        if (message.length() > 0) {
            message = message.trim();
            if (message.length() > 0) {
                Common.isChatted = true;
                // Update message list
                etChat.setText("");
                sendMessageText(message);
                timeTyping = 0;// cho phep send typing tiep
            } else {
                etChat.setText("");
                btnSend.setImageResource(R.drawable.azstack_ic_voice_chat);
            }
        } else {
            btnAttachEmoji.setImageResource(R.drawable.azstack_emoji_disable);
        }
    }

    @Override
    public void onButtonVoiceClick() {
    }

    @Override
    public void onButtonAttachClick() {
    }

    @Override
    public void onButtonEmojiClick() {
    }

    @Override
    public void onAttachLocationClick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            List<String> lstPermissions = new ArrayList<>();
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                lstPermissions.add(Manifest.permission.ACCESS_FINE_LOCATION);
            }

            if (lstPermissions.size() == 0) {
                Intent intent3 = new Intent(ChatActivity.this, SendLocationActivity.class);
                intent3.putExtra(Constant.USER_ID, userId);
                intent3.putExtra(Constant.CHAT_TYPE, Constant.CHAT_TYPE_PRIVATE);
                startActivityForResult(intent3, REQUEST_LOCATION);
            } else {
                String[] permissions = new String[lstPermissions.size()];
                for (int i = 0; i < lstPermissions.size(); i++) {
                    permissions[i] = lstPermissions.get(i);
                }
                ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSION_LOCATION);
            }

        } else {
            Intent intent3 = new Intent(ChatActivity.this, SendLocationActivity.class);
            intent3.putExtra(Constant.USER_ID, userId);
            intent3.putExtra(Constant.CHAT_TYPE, Constant.CHAT_TYPE_PRIVATE);
            startActivityForResult(intent3, REQUEST_LOCATION);
        }
    }

    @Override
    public void onAttachVoiceClick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            List<String> lstPermissions = new ArrayList<>();

            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                lstPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }

            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.RECORD_AUDIO)
                    != PackageManager.PERMISSION_GRANTED) {
                lstPermissions.add(Manifest.permission.RECORD_AUDIO);
            }

            if (lstPermissions.size() == 0) {
                if (voiceRecordFragment == null)
                    voiceRecordFragment = new VoiceRecordFragment(userId, this);
                FragmentTransaction fragmentTransaction = getSupportFragmentManager()
                        .beginTransaction();
                fragmentTransaction.replace(R.id.v_voice, voiceRecordFragment);
                fragmentTransaction.commit();
            } else {
                String[] permissions = new String[lstPermissions.size()];
                for (int i = 0; i < lstPermissions.size(); i++) {
                    permissions[i] = lstPermissions.get(i);
                }
                isVoiceShowing = true;
                ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSION_VOICE);
            }

        } else {
            if (voiceRecordFragment == null)
                voiceRecordFragment = new VoiceRecordFragment(userId, this);
            FragmentTransaction fragmentTransaction = getSupportFragmentManager()
                    .beginTransaction();
            fragmentTransaction.replace(R.id.v_voice, voiceRecordFragment);
            fragmentTransaction.commit();
        }
    }

    @Override
    public void onAttachFileClick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            List<String> lstPermissions = new ArrayList<>();
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                lstPermissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            }

            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                lstPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }

            if (lstPermissions.size() == 0) {
                Intent intent3 = new Intent(ChatActivity.this, FileExplorerActivity.class);
                intent3.setType("*/*");
                startActivityForResult(intent3, REQUEST_CHOOSE_FILE);
            } else {
                String[] permissions = new String[lstPermissions.size()];
                for (int i = 0; i < lstPermissions.size(); i++) {
                    permissions[i] = lstPermissions.get(i);
                }
                ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSION_FILE);
            }
        } else {
            Intent intent3 = new Intent(ChatActivity.this, FileExplorerActivity.class);
            intent3.setType("*/*");
            startActivityForResult(intent3, REQUEST_CHOOSE_FILE);
        }
    }

    @Override
    public void onAttachDrawClick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission
                        .WRITE_EXTERNAL_STORAGE}, REQUEST_PERMISSION_DRAW);
            } else {
                Intent intent = new Intent(ChatActivity.this, GunDrawActivity.class);
                startActivityForResult(intent, REQUEST_FEATHER);
            }
        } else {
            Intent intent = new Intent(ChatActivity.this, GunDrawActivity.class);
            startActivityForResult(intent, REQUEST_FEATHER);
        }
    }

    @Override
    public void onAttachPhotoClick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            List<String> lstPermissions = new ArrayList<>();
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                lstPermissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            }

            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                lstPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }

            if (lstPermissions.size() == 0) {
                Intent intent = new Intent(ChatActivity.this, GunGGalleryActivity.class);
                intent.putExtra("mode", GunGConfig.MODE_SELECT_MULTI);
                startActivityForResult(intent, REQUEST_SELECT_PHOTO);
            } else {
                String[] permissions = new String[lstPermissions.size()];
                for (int i = 0; i < lstPermissions.size(); i++) {
                    permissions[i] = lstPermissions.get(i);
                }
                ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSION_GALLERY);
            }
        } else {
            Intent intent = new Intent(ChatActivity.this, GunGGalleryActivity.class);
            intent.putExtra("mode", GunGConfig.MODE_SELECT_MULTI);
            startActivityForResult(intent, REQUEST_SELECT_PHOTO);
        }
    }

    @Override
    public void onAttachCameraClick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            List<String> lstPermissions = new ArrayList<>();

            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                lstPermissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            }

            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                lstPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }

            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.CAMERA)
                    != PackageManager.PERMISSION_GRANTED) {
                lstPermissions.add(Manifest.permission.CAMERA);
            }

            if (lstPermissions.size() == 0) {
                cameraPicture();
            } else {
                String[] permissions = new String[lstPermissions.size()];
                for (int i = 0; i < lstPermissions.size(); i++) {
                    permissions[i] = lstPermissions.get(i);
                }
                ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSION_CAMERA);
            }
        } else {
            cameraPicture();
        }
    }

    @Override
    public void onButtonDownloadStickerClick() {
        startActivity(new Intent(this, StickerListActivity.class));
    }

    @Override
    public void onAttachVideoClick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            List<String> lstPermissions = new ArrayList<>();
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                lstPermissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            }

            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                lstPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }

            if (lstPermissions.size() == 0) {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Video.Media
                        .EXTERNAL_CONTENT_URI);
                intent.setType("video/*");
                startActivityForResult(intent, REQUEST_VIDEO_SELECT);
            } else {
                String[] permissions = new String[lstPermissions.size()];
                for (int i = 0; i < lstPermissions.size(); i++) {
                    permissions[i] = lstPermissions.get(i);
                }
                ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSION_VIDEO);
            }
        } else {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Video.Media
                    .EXTERNAL_CONTENT_URI);
            intent.setType("video/*");
            startActivityForResult(intent, REQUEST_VIDEO_SELECT);
        }
    }

    @Override
    public void onAttachTaskClick() {
        Intent intent = new Intent(ChatActivity.this, TaskNewActivity.class);
        startActivity(intent);
    }

    @Override
    public void onChangeListMessageSize(int sizeListMessage) {
        ViewGroup.LayoutParams params = (ViewGroup.LayoutParams) lvMessages.getLayoutParams();
        params.height = sizeListMessage;
        lvMessages.setLayoutParams(params);
    }

    @Override
    public void onButtonDoneClick(IMMessage imMessage) {
        Common.isChatted = true;
        if (imMessage != null) {
            // Update message status
            if (imMessage.getState() == Constant.MESSAGE_SENDING) {
                imMessage = Common.messageDb.getMessageById(String.valueOf(imMessage.getId()));
            }
            if (lstMessages != null) {
                lstMessages.add(imMessage);
            }
            // Check to add time header
            if (lstMessages.size() == 1) { // fist message
                lstMessages = Utils.addSectionHeader(lstMessages, lastMsgUnread);
            }
            if (lvMessages != null && adapter != null) {
                lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_ALWAYS_SCROLL);
                adapter.setMessages(lstMessages);
                if (lstMessages.size() > 0)
                    vNoMessages.setVisibility(View.GONE);
                else
                    vNoMessages.setVisibility(View.VISIBLE);
                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        lvMessages.setSelection(lvMessages.getCount());
                    }
                }, 200);
            }

            // Save db
            saveAudio(imMessage);
        }

        vDimChatVoice.setVisibility(View.GONE);
    }

    @Override
    public void onButtonCancelClick() {
    }

    @Override
    public void startRecording() {
        vDimChatVoice.setVisibility(View.VISIBLE);
        vDimChatVoice.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
            }
        });
        int mTopOffset = Common.preferences.getInt(Constant.PREF_CHAT_TOP_OFFSET, Common
                .topOffsetKeyboardDefault);
        RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) vDimChatVoice
                .getLayoutParams();
        params.height = mTopOffset;
        vDimChatVoice.setLayoutParams(params);
    }

    @Override
    public void stopRecording() {
        vDimChatVoice.setVisibility(View.GONE);
    }

    /**
     * On message long click
     *
     * @param position
     */
    private void onListItemCheck(int position) {
        lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_NORMAL);
        adapter.toggleSelection(position);
        boolean hasCheckedItems = adapter.getSelectedCount() > 0;

        if (hasCheckedItems && mActionMode == null) {
            // there are some selected items, start the actionMode
            mActionMode = startSupportActionMode(new ActionModeCallback());
        } else if (!hasCheckedItems && mActionMode != null) {
            // there no selected items, finish the actionMode
            mActionMode.finish();
        }

        if (mActionMode != null) {
            mActionMode.setTitle(String.valueOf(adapter.getSelectedCount()));
            mActionMode.invalidate();
        }
    }

    private class ActionModeCallback implements ActionMode.Callback {

        @Override
        public boolean onCreateActionMode(ActionMode mode, Menu menu) {
            // inflate contextual menu
            mode.getMenuInflater().inflate(R.menu.azstack_menu_context_chat, menu);
            return true;
        }

        @Override
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            MenuItem restoreItem = menu.findItem(R.id.chatsdk_menu_cancel);
            MenuItem copyItem = menu.findItem(R.id.chatsdk_menu_copy);
            MenuItem forwardItem = menu.findItem(R.id.chatsdk_menu_forward);
            SparseBooleanArray selected = adapter.getSelectedIds();
            if (selected.size() > 1) {
                restoreItem.setVisible(false);
                copyItem.setVisible(false);
                forwardItem.setVisible(false);
            } else {
                restoreItem.setVisible(true);
                int position = selected.keyAt(0);
                IMMessage imMessage = lstMessages.get(position);
                int type = imMessage.getType();
                int state = imMessage.getState();

                if (type == Constant.TYPE_MESSAGE_SENT || type == Constant.TYPE_MESSAGE_SENT_L
                        || type == Constant.TYPE_PICTURE_SENT || type == Constant.TYPE_LOCATION_SENT
                        || type == Constant.TYPE_AUDIO_SENT || type == Constant.TYPE_STICKER_SENT
                        || type == Constant.TYPE_FILE_SENT || type == Constant.TYPE_VIDEO_SEND) {
                    if (type == Constant.TYPE_MESSAGE_SENT || type == Constant
                            .TYPE_MESSAGE_SENT_L) {
                        copyItem.setVisible(true);
                    } else {
                        copyItem.setVisible(false);
                    }
                    restoreItem.setVisible(true);
                    if (state == Constant.MESSAGE_BLOCK) {
                        restoreItem.setVisible(false);
                    } else if (state == Constant.MESSAGE_DELETED) {
                        copyItem.setVisible(false);
                        restoreItem.setVisible(false);
                    } else if (state == Constant.MESSAGE_SEND_ERROR) {
                        restoreItem.setVisible(false);
                    }
                } else {
                    restoreItem.setVisible(false);
                    if (type != Constant.TYPE_MESSAGE_INCOME && type != Constant
                            .TYPE_MESSAGE_INCOME_L) {
                        copyItem.setVisible(false);
                    } else if (state == Constant.MESSAGE_DELETED) {
                        copyItem.setVisible(false);
                    } else if (state == Constant.MESSAGE_SEND_ERROR) {
                        restoreItem.setVisible(false);
                    }
                }
                if (type == Constant.TYPE_MESSAGE_INCOME || type == Constant.TYPE_MESSAGE_INCOME_L
                        || type == Constant.TYPE_MESSAGE_SENT || type == Constant.TYPE_MESSAGE_SENT_L) {
                    forwardItem.setVisible(false);
                } else {
                    forwardItem.setVisible(true);
                }
            }
            return true;
        }

        @SuppressWarnings("deprecation")
        @Override
        public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
            final SparseBooleanArray selected = adapter.getSelectedIds();
            int position = selected.keyAt(0);
            int menuItemId = item.getItemId();
            if (menuItemId == R.id.chatsdk_menu_delete) {
                AlertDialog.Builder builder = new AlertDialog.Builder(ChatActivity.this);
                final int length = selected.size();
                if (length > 1) {
                    builder.setMessage(R.string.chatsdk_delete_messages);
                } else {
                    builder.setMessage(R.string.chatsdk_delete_message);
                }
                builder.setNegativeButton(R.string.chatsdk_cancel, null);
                builder.setPositiveButton(R.string.chatsdk_ok, new DialogInterface
                        .OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        for (int i = length - 1; i >= 0; i--) {
                            int pos = selected.keyAt(i);
                            deleteMessage(pos);
                        }

                        adapter.removeSelection();
                        if (mActionMode != null) {
                            mActionMode.finish();
                            mActionMode = null;
                        }
                    }
                });
                AlertDialog dialog = builder.create();
                dialog.show();
            } else if (menuItemId == R.id.chatsdk_menu_copy) {
                copyMessage(position);
            } else if (menuItemId == R.id.chatsdk_menu_cancel) {
                cancelMessage(position);
            } else if (menuItemId == R.id.chatsdk_menu_forward) {
                forwardMessage(position);
            }

            return true;
        }

        @Override
        public void onDestroyActionMode(ActionMode mode) {
            // remove selection
            adapter.removeSelection();
            mActionMode = null;
        }

    }

    private void forwardMessage(int position) {
        IMMessage message = lstMessages.get(position);
        Intent intent = new Intent(getBaseContext(), ForwardActivity.class);
        intent.putExtra("msgForwardId", message.getMsgId());
        startActivity(intent);

        adapter.removeSelection();
        if (mActionMode != null) {
            mActionMode.finish();
            mActionMode = null;
        }
    }

    private void clearReadUnread() {
        if (lastMsgUnread > 0) {
            lastMsgUnread = 0;
            for (IMMessage message : lstMessages) {
                if (message.getType() == Constant.TYPE_READ_UNREAD) {
                    lstMessages.remove(message);
                    break;
                }
            }
        }
    }

    private void seen() {
        Object[] params = new Object[1];
        params[0] = SEEN;
        DataHandler handler = new DataHandler(this, this);
        handler.execute(params);
    }

    private void doSeen() {
        seenMessage();
    }

    public void cameraPicture() {
        Uri outputFileUri;
        File image = null;
        Intent intent1 = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent1.resolveActivity(getPackageManager()) != null) {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss",
                    Locale.getDefault()).format(new Date());
            String imageFileName = "IMG_" + timeStamp + "_";
            File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
            try {
                image = File.createTempFile(imageFileName, ".jpg", storageDir);
                picturePath = image.getAbsolutePath();
            } catch (IOException e) {
                e.printStackTrace();
            }

            outputFileUri = FileProvider.getUriForFile(getApplicationContext(),
                    getApplication().getPackageName() + ".provider", image);
            intent1.putExtra(MediaStore.EXTRA_OUTPUT, outputFileUri);
            startActivityForResult(intent1, REQUEST_CAPTURE_PHOTO);
        }
    }
}
