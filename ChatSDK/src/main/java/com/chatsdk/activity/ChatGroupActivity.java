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

import com.chatsdk.AzOptions;
import com.chatsdk.AzStackChatMenuFlag;
import com.chatsdk.AzStackClient;
import com.chatsdk.AzUI;
import com.chatsdk.R;
import com.chatsdk.adapter.ContactAdapter;
import com.chatsdk.adapter.EmoticonsPagerAdapter;
import com.chatsdk.adapter.MessageAdapter;
import com.chatsdk.adapter.MessageAdapter.OnMessageLongClick;
import com.chatsdk.adapter.StickerAdapter.EmotionClickListener;
import com.chatsdk.adapter.StickerIconAdapter;
import com.chatsdk.adapter.StickerIconAdapter.OnStickerChangeListener;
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
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.database.model.Sticker;
import com.chatsdk.extralibs.draw.GunDrawImage;
import com.chatsdk.extralibs.gallery.GunGPhoto;
import com.chatsdk.fragment.VoiceRecordFragment.VoiceRecordListener;
import com.chatsdk.fragment.VoiceRecordGroupFragment;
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
import com.chatsdk.view.dialog.AzDialog;
import com.chatsdk.view.dialog.AzDialog.BtnDialogListener;
import com.chatsdk.view.dialog.AzLoadInfoProgressDialog;
import com.chatsdk.view.dialog.AzOkDialog;

import org.json.JSONArray;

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

/**
 * @author Zaider
 */

public class ChatGroupActivity extends CusActionbarActivity implements CallBack, OnMessageLongClick,
        EmotionClickListener, OnStickerChangeListener, ButtonChatListener,
        ChangeListMessageSizeListener, VoiceRecordListener, MessageAdapter.OnMessageClick {
    private CusListView lvMessages;
    private MessageAdapter adapter;
    private CusEdittextChat etChat;
    private String picturePath;
    private static final int REQUEST_SELECT_PHOTO = 1;
    private static final int REQUEST_CAPTURE_PHOTO = 2;
    private static final int ACTION_REQUEST_FEATHER = 3;
    public static final int ACTION_REQUEST_LOCATION = 4;
    public static final int ACTION_SEND_VOICE = 5;
    public static final int REQUEST_INVITE_FRIEND = 7;
    public static final int REQUEST_CHOOSE_FILE = 9;
    public static final int REQUEST_REVIEW_PHOTO_SELECT = 10;
    public static final int REQUEST_VIDEO_SELECT = 11;

    public static final int REQUEST_PERMISSION_CAMERA = 1;
    public static final int REQUEST_PERMISSION_GALLERY = 2;
    public static final int REQUEST_PERMISSION_FILE = 3;
    public static final int REQUEST_PERMISSION_VOICE = 4;
    public static final int REQUEST_PERMISSION_DRAW = 5;
    public static final int REQUEST_PERMISSION_LOCATION = 6;
    public static final int REQUEST_PERMISSION_VIDEO = 7;

    private final Handler handler = new Handler();
    private List<IMMessage> lstMessages = new ArrayList<IMMessage>();
    private List<IMMessage> lstMessagesGet = new ArrayList<IMMessage>();
    private View btnAttachMore;
    private ImageButton btnSend;
    private int groupId;
    private int mLastVisibleItem = 0;
    private boolean isScrollingUp = false;
    private BroadcastReceiver haveMessageReceiver;
    private BroadcastReceiver doneCallReceiver;
    private BroadcastReceiver msgDeliveredReceiver;
    private BroadcastReceiver msgSentReceiver;
    private BroadcastReceiver downloadStickerDoneReceiver;
    private BroadcastReceiver deleteStickerDoneReceiver;
    private BroadcastReceiver cancelMessageReceiver;
    private BroadcastReceiver renameGroupReceiver;
    private BroadcastReceiver presenceReceiver;
    private BroadcastReceiver checkNetworkReceiver;
    private BroadcastReceiver typingReceiver;
    private BroadcastReceiver deleteMemberFromGroupReceiver;
    private BroadcastReceiver deleteMessageReceiver;
    private BroadcastReceiver inviteChatGroupNotify;
    private BroadcastReceiver downloadCompleteReceiver;
    private BroadcastReceiver updateInfoReceiver;
    private BroadcastReceiver authendicateReceiver;
    private BroadcastReceiver favoriteReceiver;
    private BroadcastReceiver updateOnePageMessage;
    private BroadcastReceiver getGroupReceiver;
    private BroadcastReceiver joinGroupReceiver;

    private final String UPDATE_ALL_MESSAGE = "update_all_message";
    private final String UPDATE_MESSAGE = "update_message";
    private final String GET_MESSAGE = "get_message";
    private final String GET_GROUP_INFO = "get_group_info";
    private final String LOAD_STICKER = "load_sticker";
    private final String CANCEL_MESSAGE = "cancel_message";
    private final String SAVE_MESSAGE = "save_msg";
    private final String SAVE_FILE = "save_file";
    private final String SAVE_STICKER = "save_sticker";
    private final String SAVE_AUDIO = "save_audio";
    private final String GET_GROUP_USER = "get_group_user";
    private final String SEEN = "seen";
    private final String SYNC_CONVERSATION = "sync_conversation";
    private String groupname = "";
    private int sex;
    private String avatar = "";
    private HListView lvStickers;
    private List<String> stickerIcons;
    private StickerIconAdapter stickerIconAdapter;
    private Map<Integer, List<Sticker>> stickerMap = new HashMap<Integer, List<Sticker>>();
    private View vLoading, vNoMessages;
    private ViewPager pagerSticker;
    private EmoticonsPagerAdapter emotionAdapter;
    private Vibrator vibrator;
    private View vNewMsg;
    private boolean isShowLast = true;
    private AudioManager audioManager;

    private TextView tvConnect;
    private View vConnect;

    private boolean isGroupLiveSupport = false;

    private long timeTyping = 0;// time for typing
    private static long periodTyping = 5000;// 10 second
    private ImageButton btnAttachEmoji;

    private Group mGroup = null;

    private Map<Integer, AzContact> mapUsers = new HashMap<Integer, AzContact>();
    private List<AzContact> typings = new ArrayList<AzContact>();// listUser
    // typing
    private int newAdminId = -1;
    private AzContact myContact = null;

    private CusRelativeLayout rootView;
    private CusKeyboardWidget keyboardWidget;
    private CusKeyboardController keyboardController;
    private VoiceRecordGroupFragment voiceRecordFragment;
    private View vDimChatVoice;

    // cho phan typing
    private TextView vTyping;
    private ActionMode mActionMode;
    private boolean isVoiceShowing;

    private long lastMsgUnread = 0;

    private MenuItem menuFavorite;
    private ImageView imBackground;

    private MenuItem menuMuteNotification;
    private boolean isUpdating = false;
    private int conversationId = 0;//id
    private int mode;
    private int azOptionType = 0;
    private AzLoadInfoProgressDialog progressDialog;

    private int pageRead = 1;
    private long lastMsgReadCreated = 0;
    private long topCreatedMsgBeforeScroll = 999999999999999999L;

    @SuppressLint("ClickableViewAccessibility")
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.i("ChatGroupActivity", "ChatGroupActivity:onCreate");
        setContentView(R.layout.azstack_activity_chat);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            groupId = extras.getInt("userId");
            groupname = extras.getString("fullname");
            sex = extras.getInt("sex");
            avatar = extras.getString("avatar");
            picturePath = extras.getString("file_path");
            mode = extras.getInt(Constant.MODE);
        } else if (savedInstanceState != null) {
            groupId = savedInstanceState.getInt("userId");
            groupname = savedInstanceState.getString("fullname");
            sex = savedInstanceState.getInt("sex");
            avatar = savedInstanceState.getString("avatar");
            picturePath = savedInstanceState.getString("file_path");
            mode = savedInstanceState.getInt(Constant.MODE);
        }

        if (getIntent().getBooleanExtra("isNotificationDisplay", false))
            PrefUtils.putBoolean(Constant.PREF_IS_NOTIFICATION_DISPLAY, false);

        myContact = UserManager.getInstance().getContactUserId(Common.userId);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        setComponentView();
        setListenerView();

        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        keyboardController = new CusKeyboardController(ChatGroupActivity.this, rootView,
                keyboardWidget, this, this);

        // Load sticker
        loadSticker();

        // Register broadcasts
        registerBroadCastReceiver();


        //get total unreadl
        Conversation conversation = Common.messageDb.getConversationByUserId(groupId, Constant
                .CHAT_TYPE_GROUP);
        if (conversation != null && lastMsgUnread == 0) {
            lastMsgUnread = conversation.getLastMsgUnread();
        }

        // Get message from db
        azOptionType = AzOptions.CODE_TYPE;

//        AzOptions.CODE_TYPE = 0;// 0 cho timor, 1 cho emma
        getMessage(false);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        AzOptions.CODE_TYPE = azOptionType;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.azstack_menu_activity_chatgroup, menu);


        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        PorterDuffColorFilter filter = new PorterDuffColorFilter(AzUI.getInstance(this)
                .getIconColor(), PorterDuff.Mode.MULTIPLY);

        MenuItem menuMoreItem = menu.findItem(R.id.chatsdk_menu_more);
        MenuItem menuBackground = menu.findItem(R.id.chatsdk_menu_background);
        menuMuteNotification = menu.findItem(R.id.chatsdk_mute_notification);
        menuFavorite = menu.findItem(R.id.chatsdk_menu_favorite);
        MenuItem menuViewDetail = menu.findItem(R.id.chatsdk_menu_info);

        menuBackground.setVisible(Utils.contains(AzUI.getInstance(this).getChatMenuFlags(),
                AzStackChatMenuFlag.FLAG_SHOW_CHANGE_BACKGROUND_GROUP_CHAT));
        menuFavorite.setVisible(Utils.contains(AzUI.getInstance(this).getChatMenuFlags(),
                AzStackChatMenuFlag.FLAG_SHOW_FAVORITE_GROUP_CHAT));
        menuMuteNotification.setVisible(Utils.contains(AzUI.getInstance(this).getChatMenuFlags(),
                AzStackChatMenuFlag.FLAG_SHOW_ON_OFF_NOTIFICATION_GROUP_CHAT));
        menuViewDetail.setVisible(true);
        menuMoreItem.setVisible(menuFavorite.isVisible() || menuMuteNotification.isVisible() ||
                menuBackground.isVisible() || menuViewDetail.isVisible());

        menuMoreItem.getIcon().setColorFilter(filter);

        if (menuMuteNotification.isVisible()) {
            if (Utils.getMuteNotification(groupId, Constant.CHAT_TYPE_GROUP) == Constant
                    .NotificationSetting.MUTE) {
                menuMuteNotification.setTitle(R.string.chatsdk_unmute_notification);
            } else {
                menuMuteNotification.setTitle(R.string.chatsdk_mute_notification);
            }
        }
        if (mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT) {
            menuFavorite.setVisible(false);
        }

        if (menuFavorite.isVisible()) {
            try {
                Conversation conversation = Common.messageDb.getConversationByUserId(groupId,
                        Constant.CHAT_TYPE_GROUP);
                if (conversation.getFavorite() == 1) {
                    menuFavorite.setTitle(R.string.chatsdk_remove_favorite_chat);
                } else {
                    menuFavorite.setTitle(R.string.chatsdk_add_favorite_chat);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        try {
            if (isGroupLiveSupport || getIntent().hasExtra("live_support")) {
                MenuItem menuEndSupport = menu.findItem(R.id.chatsdk_menu_end_support);
                menuEndSupport.setVisible(true);

                MenuItem menuCall = menu.findItem(R.id.chatsdk_menu_call_visitor);
                menuCall.getIcon().setColorFilter(filter);
                menuCall.setVisible(true);
            }
        } catch (Exception e) {

        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int menuItemId = item.getItemId();
        if (menuItemId == R.id.chatsdk_mute_notification) {
            if (Utils.getMuteNotification(groupId, Constant.CHAT_TYPE_GROUP) == Constant
                    .NotificationSetting.MUTE) {
                Utils.setMuteNotification(groupId, Constant.CHAT_TYPE_GROUP, Constant
                        .NotificationSetting.UN_MUTE);
                menuMuteNotification.setTitle(R.string.chatsdk_mute_notification);
            } else {
                Utils.setMuteNotification(groupId, Constant.CHAT_TYPE_GROUP, Constant
                        .NotificationSetting.MUTE);
                menuMuteNotification.setTitle(R.string.chatsdk_unmute_notification);
            }
        } else if (menuItemId == R.id.chatsdk_menu_background) {
            Intent intent = new Intent(getBaseContext(), BackGroundActivity.class);
            intent.putExtra("userId", groupId);
            intent.putExtra("chatType", Constant.CHAT_TYPE_GROUP);
            startActivityForResult(intent, 666);
        } else if (menuItemId == android.R.id.home) {
            if (voiceRecordFragment != null) {
                if (voiceRecordFragment.isRecording()) {
                    voiceRecordFragment.clickCancel();
                    return true;
                }
            }

            if (Common.isChatted) {
                NotifyService.notifyUpdateConversation(groupId, Constant.CHAT_TYPE_GROUP);
            }

            Utils.hideKeyboard2(ChatGroupActivity.this);

            Intent intent2 = new Intent(Notify.UPDATE_NOTIFY.getValue());
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent2);
            Common.isChatted = false;
            unRegisterBroadCastReceiver();

            if (AzStackClient.getInstance().getChatBackListener() != null) {
                AzStackClient.getInstance().getChatBackListener().onChatBackClick
                        (ChatGroupActivity.this);
            }

            finish();
        } else if (menuItemId == R.id.chatsdk_menu_info) {
            Intent intent = new Intent(this, GroupInfoActivity.class);
            intent.putExtra(Constant.USER_ID, groupId);
            if (mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT) {
                intent.putExtra(Constant.MODE, ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT);
            }
            startActivity(intent);
        } else if (menuItemId == R.id.chatsdk_menu_favorite) {
            try {
                Conversation conversation = Common.messageDb.getConversationByUserId(groupId,
                        Constant.CHAT_TYPE_GROUP);
                if (conversation.getFavorite() == 1) {
                    //send remove favorite
                    SendPacketBusiness.favoriteConversation(groupId, 2, Constant.CHAT_TYPE_GROUP);
                } else {
                    SendPacketBusiness.favoriteConversation(groupId, 1, Constant.CHAT_TYPE_GROUP);
                }
                showProgressDialog(R.string.chatsdk_loading);
            } catch (Exception e) {
                e.printStackTrace();
                Utils.reportMessage(this, getString(R.string.chatsdk_favorite_fail));
            }
        } else if (menuItemId == R.id.chatsdk_menu_end_support) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle(R.string.confirm_end_support_title);
            builder.setMessage(R.string.confirm_end_support);
            builder.setNeutralButton(getString(R.string.chatsdk_cancel), null);
            builder.setPositiveButton(getString(R.string.support_success), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    if (AzStackClient.getInstance().getAzStackEndSupportListenner() != null) {
                        AzStackClient.getInstance().getAzStackEndSupportListenner().endSupported(groupId, 1);
                    }
                    finish();
                }
            });
            builder.setNegativeButton(getString(R.string.support_fail), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    if (AzStackClient.getInstance().getAzStackEndSupportListenner() != null) {
                        AzStackClient.getInstance().getAzStackEndSupportListenner().endSupported(groupId, 2);
                    }
                    finish();
                }
            });
            builder.show();
        } else if (menuItemId == R.id.chatsdk_menu_call_visitor) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setMessage(R.string.confirm_call_visitor);
            builder.setPositiveButton(getString(R.string.chatsdk_ok), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    if (AzStackClient.getInstance().getAzStackCallVisitorListenner() != null) {
                        AzStackClient.getInstance().getAzStackCallVisitorListenner().callVisitor(groupId);
                    }
                    finish();
                }
            });
            builder.setNegativeButton(getString(R.string.chatsdk_cancel), null);
            builder.show();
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
                    Intent intent = new Intent(getBaseContext(), GunGGalleryActivity.class);
                    startActivityForResult(intent, REQUEST_SELECT_PHOTO);
                }
                break;

            case REQUEST_PERMISSION_FILE:
                if (isGranted) {
                    Intent intent3 = new Intent(getBaseContext(), FileExplorerActivity.class);
                    intent3.setType("*/*");
                    startActivityForResult(intent3, REQUEST_CHOOSE_FILE);
                }
                break;

            case REQUEST_PERMISSION_DRAW:
                if (isGranted) {
                    Intent intent = new Intent(getBaseContext(), GunDrawActivity.class);
                    startActivityForResult(intent, ACTION_REQUEST_FEATHER);
                }
                break;
            case REQUEST_PERMISSION_VOICE:
                if (isGranted) {
                    if (voiceRecordFragment == null)
                        voiceRecordFragment = new VoiceRecordGroupFragment(groupId, this);
                    FragmentTransaction fragmentTransaction = getSupportFragmentManager()
                            .beginTransaction();
                    fragmentTransaction.replace(R.id.v_voice, voiceRecordFragment);
                    fragmentTransaction.commit();
                }
                break;
            case REQUEST_PERMISSION_LOCATION:
                if (isGranted) {
                    Intent intent3 = new Intent(ChatGroupActivity.this, SendLocationActivity.class);
                    intent3.putExtra(Constant.USER_ID, groupId);
                    intent3.putExtra("chatType", Constant.CHAT_TYPE_GROUP);
                    startActivityForResult(intent3, ACTION_REQUEST_LOCATION);
                }
                break;
//            case REQUEST_PERMISSION_VIDEO:
//                if (isGranted) {
//                    Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Video.Media
// .EXTERNAL_CONTENT_URI);
//                    intent.setType("video/*");
//                    startActivityForResult(intent, REQUEST_VIDEO_SELECT);
//                }
//                break;
        }
    }

    private void setComponentView() {
        imBackground = (ImageView) findViewById(R.id.im_background);
        btnAttachEmoji = (ImageButton) findViewById(R.id.menu_chat_attach_emoji);
        btnAttachMore = findViewById(R.id.menu_chat_attach_more);
        etChat = (CusEdittextChat) findViewById(R.id.et_chat);
        btnSend = (ImageButton) findViewById(R.id.btn_send);
        rootView = (CusRelativeLayout) findViewById(R.id.root_view);
        tvConnect = (TextView) findViewById(R.id.tv_no_connection);
        vConnect = findViewById(R.id.v_connect);
        vNewMsg = findViewById(R.id.v_new_msg);
        pagerSticker = (ViewPager) findViewById(R.id.emoticons_pager);
        lvStickers = (HListView) findViewById(R.id.lv_stickers);
        lvMessages = (CusListView) findViewById(R.id.lv_message);
        vNoMessages = findViewById(R.id.tv_no_messages);
        vLoading = findViewById(R.id.v_loading);
        TextView tvLoading = (TextView) findViewById(R.id.tv_loading);
        tvLoading.setText(R.string.chatsdk_loading);
        vTyping = (TextView) findViewById(R.id.v_typing);
        vDimChatVoice = findViewById(R.id.v_dim_chat_voice);
        keyboardWidget = (CusKeyboardWidget) findViewById(R.id.drawer);
        vNewMsg.setOnClickListener(this);

        //set background
        String background = Utils.getBackground(groupId, Constant.CHAT_TYPE_GROUP);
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
                                if (message.getType() == Constant.TYPE_TIME_HEADER) {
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
                                    if (lstMessages.get(i).getType() == Constant.TYPE_TIME_HEADER) {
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

                            //request sync message
                            Conversation conversation = Common.messageDb.getConversationByUserId(groupId, Constant
                                    .CHAT_TYPE_GROUP);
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
                            if (mGroup != null)
                                SendPacketBusiness.sendChatGroupTyping(groupId);
                        }
                    }
                }).start();
            }

            @Override
            public void beforeTextChanged(CharSequence arg0, int arg1, int arg2, int arg3) {

            }

            @Override
            public void afterTextChanged(Editable arg0) {
                String s = etChat.getText().toString();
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

    @Override
    public void onResume() {
        super.onResume();

        //request add message
        if (!Common.mapGetMessages.containsKey(Constant.CHAT_TYPE_GROUP + "_" + groupId)) {
            syncConversation();
        } else {//neu k dong bo thi seen luon
            seen();
            updateAllMessages(true);
        }

        if (Common.modifiedStickerDone) {
            loadSticker();
            Common.modifiedStickerDone = false;
        }

        if (!isVoiceShowing) {
//      k an keyboard de neu dang ghi am ma co cuoc goi den , ket thuc cuoc goi se hien lai giao dien ghi am
//            Utils.hideKeyboard(ChatGroupActivity.this);
//            keyboardController.hideCusKeyboardController();
        } else {
            isVoiceShowing = false;
        }

        getGroupInfo();
        getGroupUser();

        Common.isChatting = true;
        Common.chatId = groupId;
        Common.chatType = Constant.CHAT_TYPE_GROUP;

        NotificationManager nm = (NotificationManager) getSystemService
                (NOTIFICATION_SERVICE);
        nm.cancel(groupId);
    }

    @Override
    public void onPause() {
        super.onPause();

        if (voiceRecordFragment != null)
            voiceRecordFragment.pause();
        Common.isChatting = false;
        Common.chatId = 0;
        Common.chatType = 0;
        AudioUtils.stopAllAudio();
        AudioUtils.stopAudioIncome();
        // Release audio source if needed
        if (adapter != null) {
            AudioUtils.releaseAll();
        }
        updateAllMessages(false);
    }

    @Override
    public void onNewIntent(Intent newIntent) {
        super.onNewIntent(newIntent);
        setIntent(newIntent);

        Bundle extras = newIntent.getExtras();
        if (extras != null) {
            picturePath = extras.getString("file_path", null);
            groupId = extras.getInt(Constant.USER_ID);
        }

        getGroupInfo();

        // Get message from db
        getMessage(false);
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
            NotifyService.notifyUpdateConversation(groupId, Constant.CHAT_TYPE_GROUP);
        }

        Utils.hideKeyboard2(ChatGroupActivity.this);

        Intent intent2 = new Intent(Notify.UPDATE_NOTIFY.getValue());
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent2);
        Common.isChatted = false;
        unRegisterBroadCastReceiver();

        if (AzStackClient.getInstance().getChatBackListener() != null) {
            AzStackClient.getInstance().getChatBackListener().onChatBackClick(ChatGroupActivity
                    .this);
        }

        finish();
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        outState.putInt("userId", groupId);
        outState.putString("fullname", groupname);
        outState.putInt("sex", sex);
        outState.putString("avatar", avatar);
        outState.putString("file_path", picturePath);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case 666: {//background
                    String background = Utils.getBackground(groupId, Constant.CHAT_TYPE_GROUP);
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

                            Log.i("TAG", "File: " + picturePath + "-" + fileName);
                            sendFile(picturePath, fileName, Constant.TYPE_GROUP_IMAGE, Constant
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
                            Toast.makeText(ChatGroupActivity.this,
                                    ChatGroupActivity.this.getString(R.string
                                            .chatsdk_invalid_file_format),
                                    Toast.LENGTH_LONG).show();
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

                        Log.i("TAG", "File: " + picturePath + "-" + filename);
                        sendFile(picturePath, filename, Constant.TYPE_GROUP_IMAGE, Constant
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

                        Log.i("TAG", "File: " + picturePath + "-" + filename);
                        sendFile(picturePath, filename, Constant.TYPE_GROUP_IMAGE, Constant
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

                            // check file size
//                            File file = new File(filePath);
//                            int length = (int) file.length() / 1024;
//                            float sizeMax = Constant.Param.FILE_SIZE_MAX_WIFI;
//                            String report = Common.context.getString(R.string
// .chatsdk_file_too_large_wifi);
//                            if (Utils.isMobileConnected(getBaseContext())) {
//                                sizeMax = Constant.Param.FILE_SIZE_MAX;
//                                report = Common.context.getString(R.string
// .chatsdk_file_too_large);
//                            }
//                            if (length > sizeMax) {
//                                Utils.reportMessage(Common.context, report);
//                                return;
//                            }

                            sendFile(filePath, filename, Constant.TYPE_GROUP_FILE, Constant
                                    .TYPE_FILE_SENT, null, null);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
                break;
                case ACTION_REQUEST_LOCATION: {
                    Common.isChatted = true;
                    IMMessage imMessage = data.getParcelableExtra("message");
                    {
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

                        // Send location
                        Common.mSendPacketBusiness.sendLocationToGroup(imMessage, mGroup
                                .getGroupName());
                    }
                }
                break;
                case ACTION_REQUEST_FEATHER: {
                    GunDrawImage gunDrawImage = new GunDrawImage();
                    gunDrawImage = (GunDrawImage) data.getSerializableExtra("image");

                    String filepath = gunDrawImage.getPath();
                    String filename = gunDrawImage.getName();

                    sendFile(filepath, filename, Constant.TYPE_GROUP_IMAGE, Constant
                            .TYPE_PICTURE_SENT, null, null);
                }
                break;
                case ACTION_SEND_VOICE: {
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

                        // thumbnail
                        Bitmap bitmap = ThumbnailUtils.createVideoThumbnail(selectedImagePath,
                                MediaStore.Video.Thumbnails.MINI_KIND);
                        File file = new File(Utils.getAppSubDirectory(this, Constant.PICTURES),
                                System.currentTimeMillis() + ".png");
                        picturePath = file.getPath();
                        FileOutputStream out = new FileOutputStream(file);
                        bitmap.compress(Bitmap.CompressFormat.PNG, 70, out);

                        sendFile(selectedImagePath, fileName, Constant.TYPE_GROUP_VIDEO, Constant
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
            if (requestCode == ACTION_REQUEST_FEATHER) {
                Utils.deleteFile(this, picturePath);
            }
        }
    }

    private void doLeaveGroup(int newAdminId) {
        showProgressDialog(R.string.chatsdk_loading);
        // send request
        // check is admin
        if (mGroup.getAdminId() == Common.userId) {
            Common.mSendPacketBusiness.sendRequestLeaveGroupForAdmin(groupId, newAdminId);
        } else {
            Common.mSendPacketBusiness.sendRequestLeaveGroupForMember(groupId);
        }
    }

    private void sendFile(final String filePath, final String fileName, final int type, int
            messageType, String text, String fileThumb) {
        if (!mGroup.isContainMe()) {
            Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_not_member_of_group));
            return;
        }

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
        IMMessage imMessage = new IMMessage(Common.userId, groupId, message, strTime, messageType,
                Constant.CHAT_TYPE_GROUP);
        imMessage.setMsgId(Common.messageId);
        imMessage.setState(Constant.MESSAGE_UP_DOWNLOAD);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setPath(filePath);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setSenderId(Common.userId);
        imMessage.setIsDownloadFile(2);
        imMessage.setCreated(date.getTime());
        if (messageType == Constant.TYPE_PICTURE_SENT) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(filePath, options);
            imMessage.setLatitude(options.outWidth + "");
            imMessage.setLongitude(options.outHeight + "");
        }
        if (fileThumb != null && fileThumb.length() > 0) {
            imMessage.setThumbnail(fileThumb);
        } else {
            imMessage.setThumbnail("");
        }
        File file = new File(filePath);
        imMessage.setFileSize((int) (file.length() / 1024.0));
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
        saveFile(imMessage, filePath, type, fileName, messageType, fileThumb);
    }

    private void saveMessageToDb(final IMMessage imMessage) {
        Conversation conversation = Common.messageDb.getConversationByUserId(imMessage
                        .getToUserId(),
                Constant.CHAT_TYPE_GROUP);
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
        conversation.setText(myContact.getName() + ": " + imMessage.getText());
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(Constant.TYPE_MESSAGE_SENT);
        conversation.setChatType(Constant.CHAT_TYPE_GROUP);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), this));
        conversation.setName(groupname);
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

        Common.mSendPacketBusiness.sendMessageToGroup(imMessage, mGroup.getGroupName());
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
                    if (message.getSenderId() != Common.userId && groupId == message
                            .getFromUserId() && message.getChatType() == Constant.CHAT_TYPE_GROUP) {
                        if (Common.isChatting) {
                            SendPacketBusiness.seenMessage(groupId, message.getMsgId(), Constant
                                    .CHAT_TYPE_GROUP, message.getSenderId());
                        }

//                        Log.i("TAG", "notifyHaveMessage: " + message.getText());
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
                        hideTyping(message.getSenderId());
                        updateListMessage(message);
                    } else if (message.getSenderId() == Common.userId && message.getToUserId() == groupId) {//tin nhan cua minh
                        clearReadUnread();
                        updateListMessage(message);
                    } else if (message.getSenderId() != Common.userId && message.getType() !=
                            Constant.TYPE_CALL_TO && message.getType() != Constant.TYPE_CALL_SENT) {
                        Notification.showNotification(ChatGroupActivity.this, message);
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
                                .chatsdk_friend_message_only, groupname));
                    } else if (r == -3) {
                        Utils.reportMessage(context, getString(R.string.chatsdk_msg_blocked,
                                groupname));
                    } else if (r == -4) {
                        // Utils.reportMessage(context,
                        // getString(R.string.msg_send_error));
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(msgSentReceiver, filter2);

            IntentFilter filter3 = new IntentFilter(Notify.MESSAGE_GROUP_DELIVER.getValue());
            msgDeliveredReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context context, Intent intent) {
                    int messageId = intent.getIntExtra(Constant.MESSAGE_ID, -1);
                    int userId = intent.getIntExtra(Constant.USER_ID, -1);
                    int numDilivery = intent.getIntExtra(Constant.GROUP_NUM_DILIVERY, 0);
                    if (lstMessages != null && lstMessages.size() > 0) {
                        for (int i = 0; i < lstMessages.size(); i++) {
                            IMMessage imMessage = lstMessages.get(i);
                            if (imMessage != null && imMessage.getMsgId() == messageId &&
                                    imMessage.getToUserId() == userId) {
                                imMessage.setState(Constant.MESSAGE_DELIVERED);
                                imMessage.setGroupNumDilivery(numDilivery);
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

            IntentFilter filter9 = new IntentFilter(Notify.CHAT_GROUP_RENAME.getValue());
            renameGroupReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    int id = data.getIntExtra(Constant.GROUP_ID, -1);
                    if (id == groupId) {
                        getGroupInfo();
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(renameGroupReceiver, filter9);

            IntentFilter filter10 = new IntentFilter(Notify.PRESENCE.getValue());
            presenceReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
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

            IntentFilter filter12 = new IntentFilter(Notify.GROUP_TYPING.getValue());
            typingReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    int group = data.getIntExtra("groupId", -1);
                    int from = data.getIntExtra("userId", -1);
                    if (groupId == group) {
                        // check ton tai trong group
                        if (mapUsers.containsKey(from)) {
                            // add user vao typings
                            AzContact user = mapUsers.get(from);
                            if (typings.contains(user))
                                return;
                            user.setStartTyping(System.currentTimeMillis());
                            typings.add(user);
                            // show typing
                            showTyping();
                        }
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(typingReceiver, filter12);

            IntentFilter filter13 = new IntentFilter(Notify.LEAVE_CHAT_GROUP.getValue());
            deleteMemberFromGroupReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    getMessage(false);
                    getGroupInfo();
                    getGroupUser();
                    updateAllMessages(false);
                    dismissProgressDialog();
                    int finish = data.getIntExtra("finish_chat", -1);
                    if (finish == 1) {
                        onBackPressed();
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver
                    (deleteMemberFromGroupReceiver, filter13);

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

            IntentFilter filter15 = new IntentFilter(Notify.INVITE_CHAT_GROUP_NOTIFY.getValue());
            inviteChatGroupNotify = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    getGroupInfo();
                    getGroupUser();

                    getMessage(false);
                    updateAllMessages(false);
                    dismissProgressDialog();

                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(inviteChatGroupNotify,
                    filter15);

            IntentFilter filter16 = new IntentFilter(Notify.DOWNLOAD_COMPLETE.getValue());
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
                    filter16);

            IntentFilter filter17 = new IntentFilter(Notify.UPDATE_INFO.getValue());
            updateInfoReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context context, Intent intent) {
                    if (adapter != null)
                        adapter.setMessages(lstMessages);
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(updateInfoReceiver, filter17);

            IntentFilter filter18 = new IntentFilter(Notify.AUTHENDICATE.getValue());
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
                    filter18);

            IntentFilter filter = new IntentFilter(Notify.REFESH_FAVORITE.getValue());
            favoriteReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context context, Intent intent) {
                    dismissProgressDialog();
                    if (intent.getIntExtra("r", -1) == 0) {
                        int chatId = intent.getIntExtra("chatId", 0);
                        int type = intent.getIntExtra("type", 0);
                        if (chatId == groupId && type == Constant.CHAT_TYPE_GROUP) {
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
                        Utils.reportMessage(Common.context, getString(R.string
                                .chatsdk_favorite_fail));
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(favoriteReceiver, filter);

            updateOnePageMessage = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    ArrayList<IMMessage> newMessages = intent.getParcelableArrayListExtra
                            ("messages");
                    int page = intent.getIntExtra("page", 0);
                    int conversationId = intent.getIntExtra("conversationId", 0);

                    if (page == 1 && newMessages != null && newMessages.size() > 0) {
                        lastMsgReadCreated = newMessages.get(0).getCreated();
                    }

                    if (ChatGroupActivity.this.conversationId == conversationId && conversationId
                            > 0 && lstMessages != null) {
                        Utils.log("+++++++++++++++++++updateOnePageMessage=");
//                        if (done == 1) {
//                        Utils.log("+++++++++++++++++++onSyncMessagesComplete=");
                        seenMessage();
                        updateAllMessages(true);
                        isUpdating = false;
                        fillUsers();
//                        }

                        Conversation conversation = Common.messageDb.getConversationByUserId
                                (groupId, Constant.CHAT_TYPE_GROUP);
                        if (conversation != null) {
                            lastMsgUnread = conversation.getLastMsgUnread();
                        }

                        //send seen
                        ArrayList<IMMessage> unReadMessages = intent.getParcelableArrayListExtra
                                ("unReadMessages");
                        if (unReadMessages.size() > 0) {
                            long maxCreated = intent.getLongExtra("maxCreated", 0);
                            SendPacketBusiness.seenMessages(unReadMessages, groupId, maxCreated,
                                    Constant.CHAT_TYPE_GROUP);
                        }

                        //check xem neu co tin update khong
                        for (IMMessage message1 : newMessages) {
                            //check selection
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
                            adapter = new MessageAdapter(ChatGroupActivity.this, lstMessages);
                            lvMessages.setAdapter(adapter);
                            lvMessages.setSelection(lvMessages.getCount());
                        } else {
                            lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_NORMAL);
                            adapter.setMessages(lstMessages);

                            //set lai selection cho list
                            //rieng truong hop msgunread thi se tim den thang unread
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
                                        lvMessages.setSelection(selection);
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
            LocalBroadcastManager.getInstance(this).

                    registerReceiver(updateOnePageMessage, new
                            IntentFilter(Notify.UPDATE_ONE_PAGE_MESSAGE.getValue()

                    ));

            getGroupReceiver = new

                    BroadcastReceiver() {
                        @Override
                        public void onReceive(Context context, Intent intent) {
                            try {
                                if (progressDialog != null) {
                                    progressDialog.dismiss();
                                }
                            } catch (Exception ex) {
                                ex.printStackTrace();
                            }
                            getGroupInfo();
                            getGroupUser();
                        }
                    }

            ;
            LocalBroadcastManager.getInstance(this).

                    registerReceiver(getGroupReceiver, new
                            IntentFilter(Notify.GROUP_INFO.getValue()

                    ));

            joinGroupReceiver = new

                    BroadcastReceiver() {
                        @Override
                        public void onReceive(Context context, Intent intent) {
                            dismissProgressDialog();
                            int groupId = intent.getIntExtra("groupId", 0);
                            int r = intent.getIntExtra("r", 0);
                            if (groupId == ChatGroupActivity.this.groupId) {
                                if (r == 0) {
                                    getMessage(true);
                                    getGroupInfo();
                                    getGroupUser();
                                } else {
                                    Utils.reportMessage(getBaseContext(), getString(R.string
                                            .chatsdk_join_group_fail));
                                }
                            }
                        }
                    }

            ;
            LocalBroadcastManager.getInstance(this).

                    registerReceiver(joinGroupReceiver, new
                            IntentFilter(Notify.JOIN_GROUP.getValue()

                    ));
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
            LocalBroadcastManager.getInstance(this).unregisterReceiver(downloadStickerDoneReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(deleteStickerDoneReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(cancelMessageReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(renameGroupReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(presenceReceiver);
            unregisterReceiver(checkNetworkReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(typingReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver
                    (deleteMemberFromGroupReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(deleteMessageReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(inviteChatGroupNotify);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(downloadCompleteReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(updateInfoReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(authendicateReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(favoriteReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(updateOnePageMessage);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(getGroupReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(joinGroupReceiver);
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
                mapMessages.put(Integer.valueOf(message.getMsgId()), message);
                if (message.getIsRead() == Constant.MESSAGE_UNREAD)
                    messagesUnreads.add(message);
            }
        }
        for (IMMessage message : newMessages) {
            mapMessages.put(Integer.valueOf(message.getMsgId()), message);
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
            adapter = new MessageAdapter(ChatGroupActivity.this, lstMessages);
            lvMessages.setAdapter(adapter);
        } else {
            adapter.setMessages(lstMessages);
        }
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
        } else {
//            lvMessages.setSelection(lstMessages.size() - selectionFromBottom);
        }

        if (lstMessages.size() > 0)
            vNoMessages.setVisibility(View.GONE);
        else vNoMessages.setVisibility(View.VISIBLE);

        if (messagesUnreads.size() > 0 && lstMessages.size() > 0) {
            SendPacketBusiness.seenMessages(messagesUnreads, groupId, lstMessages.get(lstMessages
                    .size() - 1).getCreated(), Constant.CHAT_TYPE_GROUP);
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
                    handler.postDelayed(new Runnable() {

                        @Override
                        public void run() {
                            lvMessages.setSelection(lvMessages.getCount());
                        }
                    }, 200);
                }
            } else {
                adapter.setMessages(lstMessages);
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
                handler.postDelayed(new Runnable() {

                    @Override
                    public void run() {
                        lvMessages.setSelection(lvMessages.getCount());
                    }
                }, 200);
            }
        }
    }

    /**
     * Delete message at position
     *
     * @param position
     */
    public void onDeleteMessage(final int position) {
        deleteMessage(position);
    }

    /**
     * Delete message at position
     *
     * @param msgId
     * @author Zaider
     */
    private void deleteMessageByMsgId(int msgId) {
        for (IMMessage imMessage : lstMessages) {
            if (imMessage.getMsgId() == msgId) {
                deleteMessage(lstMessages.indexOf(imMessage));
                return;
            }
        }
    }

    private void deleteMessage(int position) {
        deleteMessage(position, true);
    }

    private void deleteMessage(int position, boolean sendDelete) {
        IMMessage message = lstMessages.get(position);
        if (sendDelete)
            SendPacketBusiness.deleteMessage(groupId, message.getMsgId(), Constant
                    .CHAT_TYPE_GROUP, message.getSenderId());
        int type = message.getType();
        int userId = 0;
        if (type == Constant.TYPE_MESSAGE_SENT || type == Constant.TYPE_MESSAGE_SENT_L
                || type == Constant.TYPE_PICTURE_SENT || type == Constant.TYPE_LOCATION_SENT
                || type == Constant.TYPE_STICKER_SENT || type == Constant.TYPE_AUDIO_SENT
                || type == Constant.TYPE_FILE_SENT || type == Constant.TYPE_VIDEO_SEND) {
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
                    case Constant.TYPE_MESSAGE_INCOME_L:
                    case Constant.TYPE_MESSAGE_SENT_L:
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
//                    case Constant.TYPE_VIDEO_SEND:
//                    case Constant.TYPE_VIDEO_INCOME:
                    case Constant.TYPE_FILE_SENT:
                    case Constant.TYPE_FILE_INCOME:
                        text = message3.getText();
                        break;
                    default:
                        break;
                }
                int msgType;
                if (message3.getFromUserId() == Common.userId) {
                    msgType = Constant.CON_MSG_SEND;
                    text = myContact.getName() + ": " + text;
                } else {
                    int senderId = message3.getSenderId();
                    AzContact user = mapUsers.get(senderId);
                    if (user != null && user.getName() != null)
                        text = user.getName() + ": " + text;
                    msgType = Constant.CON_MSG_RECEIVE;
                }

                Conversation conversation = Common.messageDb.getConversationByUserId(userId,
                        Constant.CHAT_TYPE_GROUP);
                if (conversation != null) {
                    conversation.setText(text);
                    conversation.setState(message3.getState());
                    conversation.setDatetime(message3.getDatetime());
                    conversation.setType(message3.getType());
                    conversation.setChatType(Constant.CHAT_TYPE_GROUP);
                    conversation.setLastMsgId(message3.getId());
                    conversation.setMsgType(msgType);
                    conversation.setShortDate(Utils.getConversationTime(message3.getDatetime(),
                            this));
                    conversation.setName(groupname);
                    conversation.setAvatar(avatar);
                    Common.messageDb.updateConversation(conversation);
                }
            } else {
                // Delete conversation
                Common.messageDb.deleteConversationByUserId(userId);
            }
            lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_NORMAL);
            adapter.setMessages(lstMessages);
        }

        NotifyService.deleteConversation(groupId, Constant.CHAT_TYPE_GROUP);
    }

    /**
     * Update all message read
     */
    private void updateAllMessages(boolean isUpdateNotify) {
        Object[] params = new Object[2];
        params[0] = UPDATE_ALL_MESSAGE;
        params[1] = isUpdateNotify;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    private void doUpdateAllMessages(boolean isUpdateNotify) {
        Common.messageDb.updateAllMessagesRead(groupId);
        Common.messageDb.updateConversationRead(groupId, Constant.CHAT_TYPE_GROUP);

        // Clear notification
        if (isUpdateNotify) {
            if (AzStackClient.getInstance().getHomeIntent() != null) {
                if (PrefUtils.getBoolean(Constant.PREF_IS_NOTIFICATION_DISPLAY, false))
                    Notification.showSingleNotification(this, null, true, false);
            } else {
                NotificationManager nm = (NotificationManager) getSystemService
                        (NOTIFICATION_SERVICE);
                nm.cancel(groupId);
            }
        }
    }

    private void doneUpdateAllMessages() {
        Intent intent1 = new Intent(Notify.UPDATE_CON_READ.getValue());
        intent1.putExtra(Constant.USER_ID, groupId);
        intent1.putExtra("chatType", Constant.CHAT_TYPE_GROUP);
        LocalBroadcastManager.getInstance(ChatGroupActivity.this).sendBroadcast(intent1);

        Intent intent2 = new Intent(Notify.UPDATE_NOTIFY.getValue());
        LocalBroadcastManager.getInstance(ChatGroupActivity.this).sendBroadcast(intent2);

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
        Common.messageDb.updateConversationRead(message.getFromUserId(), Constant.CHAT_TYPE_GROUP);
    }

    private void seenMessage() {
        List<IMMessage> messagesUnread = Common.messageDb.getMessagesUnreadByUserId(groupId);
        Utils.log("+++++++++++++++++++seenMessage: messagesUnreadSize=" + messagesUnread.size());
        if (messagesUnread.size() > 0) {
            SendPacketBusiness.seenMessages(messagesUnread, groupId, messagesUnread.get(0)
                    .getCreated(), Constant.CHAT_TYPE_GROUP);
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
        Log.i("TAG", "doGetMessage");
        // Get sticker path to display sticker
        if (Common.stickerPath == null) {
            File stickerDir = Utils.getAppSubDirectory(this, Constant.STICKER);
            Common.stickerPath = stickerDir.getAbsolutePath();
        }
        // Get message from db
        lstMessagesGet = Common.messageDb.getMessagesByUserId(groupId, Constant.CHAT_TYPE_GROUP);
        Collections.reverse(lstMessagesGet);
        lstMessagesGet = Utils.addSectionHeader(lstMessagesGet, lastMsgUnread);
    }

    private void doneGetMessage(boolean scrollToBottom) {
        if (lstMessagesGet != null && lstMessagesGet.size() > 0)
            lstMessages = new ArrayList<>(lstMessagesGet);

        if (adapter == null) {
            adapter = new MessageAdapter(ChatGroupActivity.this, lstMessages);
            lvMessages.setAdapter(adapter);
            lvMessages.setSelection(lvMessages.getCount());
        } else {
            adapter.setMessages(lstMessages);
        }
        lvMessages.setVisibility(View.VISIBLE);
        vLoading.setVisibility(View.GONE);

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

    private void fillUsers() {
        if (mGroup == null) {
            return;
        }
        if (mGroup.getCount() > 1) {
            setStatus(mGroup.getCount() + " " + getString(R.string.chatsdk_members));
        } else if (mGroup.getCount() == 0) {
            setStatus(mGroup.getCount() + " " + getString(R.string.chatsdk_member));
        } else {
            setStatus("");
        }
    }

    private void fillData() {
        if (mGroup == null)
            return;

        groupId = mGroup.getGroupId();
        if (mGroup.getGroupName() != null) {
            groupname = mGroup.getGroupName();
            setName(groupname);
        }
        if (mGroup.getAvatarSmall() != null)
            avatar = mGroup.getAvatarSmall();

        if (mGroup.isContainMe()) {
            findViewById(R.id.v_leave_group_help).setVisibility(View.GONE);
            findViewById(R.id.v_chatbar).setVisibility(View.VISIBLE);
        } else {
            findViewById(R.id.v_leave_group_help).setVisibility(View.VISIBLE);
            findViewById(R.id.v_chatbar).setVisibility(View.GONE);
            if (mGroup != null && mGroup.getPublicChat() == 1) {
                findViewById(R.id.btn_join_group).setVisibility(View.VISIBLE);
                findViewById(R.id.btn_join_group).setOnClickListener(new OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        showProgressDialog(R.string.chatsdk_loading);
                        SendPacketBusiness.joinPublicGroup(groupId);
                    }
                });
            }
        }

        try {
            String tag = "azcare-live-support-group";
            if (mGroup.getTag().equals(tag)) {
                isGroupLiveSupport = true;
                invalidateOptionsMenu();
            }
        } catch (Exception e) {

        }
    }

    private void getGroupInfo() {
        Object[] params = new Object[1];
        params[0] = GET_GROUP_INFO;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    private void doGetGroupInfo() {
        mGroup = Common.userDb.getGroupByGroupId(groupId);
    }

    private void doneGetGroupInfo() {
        if (mGroup != null) {
            if (newAdminId != -1) {
                mGroup.setAdminId(newAdminId);
                Common.userDb.updateGroup(mGroup);
            }
            fillData();

        } else {
            try {
                progressDialog = new AzLoadInfoProgressDialog(this);
                progressDialog.setOnKeyListener(new Dialog.OnKeyListener() {

                    @Override
                    public boolean onKey(DialogInterface arg0, int keyCode,
                                         KeyEvent event) {
                        if (keyCode == KeyEvent.KEYCODE_BACK) {
                            finish();
                        }
                        return true;
                    }
                });
                progressDialog.setCancelable(true);
                progressDialog.show();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            //request get group info
            SendPacketBusiness.getGroupInfoFromServer(groupId);
        }
    }

    private void getGroupUser() {
        Object[] params = new Object[1];
        params[0] = GET_GROUP_USER;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    private void doGetGroupUser() {
    }

    private void doneGetGroupUser() {
        fillUsers();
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
                .CHAT_TYPE_GROUP);
        String conTime = conversation.getDatetime();
        if (msgTime.compareTo(conTime) >= 0) {
            Common.messageDb.updateConversationCancel(conversation);
        }
        int type = imMessage.getType();
        if (type == Constant.TYPE_PICTURE_SENT || type == Constant.TYPE_AUDIO_SENT) {
            Utils.deleteFile(imMessage.getPath());
        }

        NotifyService.notifyUpdateConversation(groupId, Constant.CHAT_TYPE_GROUP);
    }

    public static IMMessage createMessageText(int msgId, String message, int userId, String
            fullname) {
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);
        final IMMessage imMessage = new IMMessage(Common.userId, userId, message, strTime,
                Constant.TYPE_MESSAGE_SENT,
                Constant.CHAT_TYPE_GROUP);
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
                    int catId = 0;
                    try {
                        catId = Integer.parseInt(dir.getName());
                    } catch (Exception e) {
                        continue;
                    }
                    if (files != null && files.length > 0) {
                        position++;
                        List<Sticker> lstStickers = new ArrayList<Sticker>();
                        for (int i = 0; i < files.length; i++) {
                            String filename = files[i];
                            if (!filename.equals("icon.png") && filename.endsWith(".png")) {
                                Sticker sticker = new Sticker();
                                sticker.setCatId(catId);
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

    private void doneLoadSticker() {
        emotionAdapter = new EmoticonsPagerAdapter(this, stickerMap, this);
        pagerSticker.setAdapter(emotionAdapter);
        pagerSticker.setOnPageChangeListener(new OnPageChangeListener() {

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
        if (!mGroup.isContainMe()) {
            Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_not_member_of_group));
            return;
        }

        Common.isChatted = true;
        // Save message to db
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        IMMessage imMessage = new IMMessage(Common.userId, groupId, getString(R.string
                .chatsdk_emotion), strTime,
                Constant.TYPE_STICKER_SENT, Constant.CHAT_TYPE_GROUP);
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
            path = "assets://01/" + imMessage.getStickerName();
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
        IMMessage imMessage = createMessageText(Common.messageId, message, groupId, "");
        imMessage.setFromUserId(Common.userId);
        lstMessages.add(imMessage);
        clearReadUnread();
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
        lvMessages.setSelection(lvMessages.getCount());
        etChat.setText("");
        if (lstMessages.size() > 0)
            vNoMessages.setVisibility(View.GONE);
        else
            vNoMessages.setVisibility(View.VISIBLE);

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

    private void saveFile(IMMessage imMessage, String filepath, int type, String name, int
            messageType, String fileThumb) {
        Object[] params = new Object[7];
        params[0] = SAVE_FILE;
        params[1] = imMessage;
        params[2] = filepath;
        params[3] = type;
        params[4] = name;
        params[5] = messageType;
        params[6] = fileThumb;
        DataHandler handler = new DataHandler(this, this);
        handler.execute(params);
    }

    private void doSaveFile(final IMMessage imMessage, String filepath, int type, String name,
                            int messageType, String fileThumb) {
        int conId = 0;
        Conversation conversation = Common.messageDb.getConversationByUserId(groupId, Constant
                .CHAT_TYPE_GROUP);
        boolean isExist = false;
        if (conversation != null) {
            isExist = true;
            conId = conversation.getId();
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        conversation.setUserId(imMessage.getToUserId());
        conversation.setText(myContact.getName() + ": " + getString(R.string.chatsdk_file_message));
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(messageType);
        conversation.setChatType(Constant.CHAT_TYPE_GROUP);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), this));
        conversation.setName(groupname);
        conversation.setAvatar(avatar);
        conversation.setState(Constant.MESSAGE_SENDING);
        if (isExist) {
            Common.messageDb.updateConversation(conversation);
        } else {
            conId = Common.messageDb.insertConversation(conversation);
        }

        File file = new File(filepath);
        int length = (int) (file.length() / 1024.0);
        // Save attachment
        final Attachment attachment = new Attachment();
        attachment.setFileSize(length);
        attachment.setType(Constant.ATTACHMENT_TYPE_IMAGE);
        attachment.setPath(filepath);
//        if(fileThumb.length() > 0 && fileThumb != null){
//            attachment.setThumbVideo(fileThumb);
//        }else{
//            attachment.setThumbVideo("");
//        }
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
                                imMessage.getToUserId(), attachment, fileThumb);
                uploadFileThumbToServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
                AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(),
                        uploadFileThumbToServer);
            }

            UploadFileToServer uploadFileToServer = new UploadFileToServer(imMessage.getMsgId(),
                    filepath,
                    imMessage.getToUserId(), attachment);
            uploadFileToServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(),
                    uploadFileToServer);
        } else {
            if (fileThumb != null && fileThumb.length() > 0) {
                UploadFileThumbToServer uploadFileThumbToServer = new UploadFileThumbToServer
                        (imMessage.getMsgId(), filepath,
                                imMessage.getToUserId(), attachment, fileThumb);
                uploadFileThumbToServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
                AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(),
                        uploadFileThumbToServer);
            }

            UploadFileToServer uploadFileToServer = new UploadFileToServer(imMessage.getMsgId(),
                    filepath,
                    imMessage.getToUserId(), attachment);
            uploadFileToServer.execute();
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(),
                    uploadFileToServer);
        }
    }

    private void doneSaveFile() {
        try {
            if (adapter != null) {
                adapter.setMessages(lstMessages);
            }
        } catch (Exception e) {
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
        Conversation conversation = Common.messageDb.getConversationByUserId(groupId, Constant
                .CHAT_TYPE_GROUP);
        boolean isExist = false;
        if (conversation != null) {
            isExist = true;
            conId = conversation.getId();
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        conversation.setUserId(imMessage.getToUserId());
        conversation.setText(myContact.getName() + ": " + imMessage.getText());
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(Constant.TYPE_STICKER_SENT);
        conversation.setChatType(Constant.CHAT_TYPE_GROUP);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), this));
        conversation.setName(groupname);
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
        Common.mSendPacketBusiness.sendStickerToGroup(imMessage, catId, name, mGroup.getGroupName
                (), width, height);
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
        Conversation conversation = Common.messageDb.getConversationByUserId(groupId, Constant
                .CHAT_TYPE_GROUP);
        boolean isExist = false;
        if (conversation != null) {
            isExist = true;
            conId = conversation.getId();
        } else {
            isExist = false;
            conversation = new Conversation();
        }
        conversation.setUserId(imMessage.getToUserId());
        conversation.setText(myContact.getName() + ": " + getString(R.string.chatsdk_voice_msg));
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(Constant.TYPE_AUDIO_SENT);
        conversation.setChatType(Constant.CHAT_TYPE_GROUP);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), this));
        conversation.setName(groupname);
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
        } else if (strAction.equals(GET_GROUP_INFO)) {
            doGetGroupInfo();
        } else if (strAction.equals(GET_GROUP_USER)) {
            doGetGroupUser();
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
            int type = (Integer) params[3];
            String name = (String) params[4];
            int messageType = (Integer) params[5];
            String fileThumb = (String) params[6];
            doSaveFile(imMessage, filepath, type, name, messageType, fileThumb);
        } else if (strAction.equals(SAVE_STICKER)) {
            IMMessage imMessage = (IMMessage) params[1];
            int cateId = (Integer) params[2];
            String name = (String) params[3];
            doSaveSticker(imMessage, cateId, name);
        } else if (strAction.equals(SAVE_AUDIO)) {
            IMMessage imMessage = (IMMessage) params[1];
            doSaveAudio(imMessage);
        } else if (strAction.equals(SYNC_CONVERSATION)) {
            doSyncConversation();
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
        } else if (strAction.equals(GET_GROUP_INFO)) {
            doneGetGroupInfo();
        } else if (strAction.equals(GET_GROUP_USER)) {
            doneGetGroupUser();
        } else if (strAction.equals(LOAD_STICKER)) {
            doneLoadSticker();
        } else if (strAction.equals(CANCEL_MESSAGE)) {
            dismissProgressDialog();
        } else if (strAction.equals(SAVE_FILE)) {
            doneSaveFile();
        }
    }

    @Override
    public void onMessageLongClick(final int position, int type, String title, int state) {
        if (state == Constant.MESSAGE_SCHEDULE) {
            return;
        }

        onListItemCheck(position);
    }

    @SuppressWarnings("deprecation")
    public void copyMessage(int position) {
        try {
            IMMessage message = lstMessages.get(position);
            if (message != null) {
                int sdk = android.os.Build.VERSION.SDK_INT;
                if (sdk < android.os.Build.VERSION_CODES.HONEYCOMB) {
                    android.text.ClipboardManager clipboard = (android.text.ClipboardManager)
                            getSystemService(Context.CLIPBOARD_SERVICE);
                    clipboard.setText(message.getText());
                } else {
                    android.content.ClipboardManager clipboard = (android.content
                            .ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    android.content.ClipData clip = android.content.ClipData.newPlainText
                            ("BomChat", message.getText());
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
        pagerSticker.setCurrentItem(position);
    }

    private void setStatus(String status) {
        if (status != null && !isUpdating) {
            Log.e("updating", isUpdating + "");
            getSupportActionBar().setSubtitle(status);
        }
    }

    private void setName(String name) {
        getSupportActionBar().setTitle(name);
    }

    public void messageDelivery(int position) {
        try {
            // show dialog list delivery
            IMMessage message = lstMessages.get(position);
            // fai get lai trong db de cap nhat thong tin delivery
            message = Common.messageDb.getMessageByMsgId(message.getMsgId());
            StringBuffer textDelivery = new StringBuffer();
            String groupDiliveryId = message.getGroupDiliveryId();
            JSONArray jsonArray = new JSONArray(groupDiliveryId);
            if (jsonArray.length() == 0) {
                textDelivery.append(getString(R.string.chatsdk_delivery_by)).append(" 0.");
            } else {
                textDelivery.append(getString(R.string.chatsdk_delivery_by)).append(": ");
            }
            for (int i = 0; i < jsonArray.length(); i++) {
                int id = jsonArray.getInt(i);
                AzContact user = UserManager.getInstance().getContactUserId(id);
                if (user != null) {
                    textDelivery.append(user.getName());
                    if (i == jsonArray.length() - 1) {
                        textDelivery.append(".");
                    } else {
                        textDelivery.append(", ");
                    }
                }
            }

            final AzOkDialog okDialog = new AzOkDialog(ChatGroupActivity.this, textDelivery
                    .toString());
            okDialog.setOkListener(new BtnDialogListener() {

                @Override
                public void onClick() {
                    okDialog.dismiss();
                }
            });
            okDialog.show();
        } catch (Exception e) {
            e.printStackTrace();
        }

        adapter.removeSelection();
        if (mActionMode != null) {
            mActionMode.finish();
            mActionMode = null;
        }
    }

    public void cancelMessage(final int position) {
        AzDialog dialog = new AzDialog(ChatGroupActivity.this);
        dialog.setContent(getString(R.string.chatsdk_cancel_msg_confirm));
        dialog.setNegative(getString(R.string.chatsdk_cancel), null);
        dialog.setPositive(getString(R.string.chatsdk_ok), new BtnDialogListener() {

            @Override
            public void onClick() {
                showProgressDialog(R.string.chatsdk_loading);
                IMMessage message = lstMessages.get(position);
                int msgId = message.getMsgId();
                Packet packet = new Packet(ServiceType.CHAT_GROUP_CANCEL_MESSAGE);
                packet.setField("group", groupId);
                packet.setField("msgId", msgId);
                packet.setField("chatId", groupId);
                packet.setField("type", ListConversation.getChatTypeConvert(Constant
                        .CHAT_TYPE_GROUP));
                PacketSenderThread.getInstance().send(packet);

                // Update list,db
                message.setType(Constant.TYPE_MESSAGE_SENT);
                message.setState(Constant.MESSAGE_DELETED);
                message.setText(getString(R.string.chatsdk_msg_deleted_text));
                lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_NORMAL);
                adapter.setMessages(lstMessages);
                if (lstMessages.size() > 0)
                    vNoMessages.setVisibility(View.GONE);
                else
                    vNoMessages.setVisibility(View.VISIBLE);

                cancelMessage(msgId, groupId);

                adapter.removeSelection();
                if (mActionMode != null) {
                    mActionMode.finish();
                    mActionMode = null;
                }
            }
        });
        dialog.show();
    }

    private void showTyping() {
        if (typings.size() > 0) {
            String text = "";
            for (int i = 0; i < typings.size(); i++) {
                if (typings.get(i).getName() != null)
                    text = text + typings.get(i).getName();
                if (i < typings.size() - 1) {
                    text = text + ", ";
                }
            }
            if (typings.size() > 1)
                text = text + " " + getString(R.string.chatsdk_are_typing);
            else
                text = text + " " + getString(R.string.chatsdk_typing);
            vTyping.setVisibility(View.VISIBLE);
            vTyping.setText(text);
            vTyping.postDelayed(new Runnable() {
                @Override
                public void run() {
                    hideTyping();
                }
            }, (long) (periodTyping * 0.8));
        } else {
            vTyping.setVisibility(View.INVISIBLE);
        }
    }

    private void hideTyping() {
        double time = System.currentTimeMillis();
        double timeTyping = periodTyping * 0.8;
        AzContact removeUsers = new AzContact();
        for (int i = 0; i < typings.size(); i++) {
            // check time typing
            AzContact user = typings.get(i);
            if (time - user.getStartTyping() > timeTyping) {
                // neu lon hon thi remove khoi map
                removeUsers = user;
            }
        }
        // remove
        typings.remove(removeUsers);
        showTyping();
    }

    private void hideTyping(int userId) {
        AzContact removeUsers = new AzContact();
        for (int i = 0; i < typings.size(); i++) {
            // check time typing
            AzContact user = typings.get(i);
            if (user.getUserId() == userId) {
                // neu lon hon thi remove khoi map
                removeUsers = user;
                break;
            }
        }
        // remove
        typings.remove(removeUsers);
        showTyping();
    }

    @Override
    public void onResendMessage(IMMessage imMessage, int position) {
        // resend
        sendMessageText(imMessage.getText());

        // delete old message
        deleteMessage(position);

        // cuon xuong cuoi
        try {
            lvMessages.setSelection(lvMessages.getCount() - 1);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onResendImage(IMMessage imMessage, int position) {
        sendFile(imMessage.getPath(), imMessage.getPath(), Constant.TYPE_GROUP_IMAGE, Constant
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
        sendFile(imMessage.getPath(), filename, Constant.TYPE_GROUP_FILE, Constant
                .TYPE_FILE_SENT, null, null);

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
        if (!mGroup.isContainMe()) {
            Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_not_member_of_group));
            return;
        }

        sendAudio(groupId, imMessage.getPath(), (int) (1000 * (imMessage.getDuration() - 1)));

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
        if (!mGroup.isContainMe()) {
            Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_not_member_of_group));
            return;
        }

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
        if (!mGroup.isContainMe()) {
            Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_not_member_of_group));
            return;
        }

        IMMessage imMessage2 = SendPacketUtils.createMessageLocation(imMessage.getToUserId(),
                Double.parseDouble(imMessage.getLatitude()), Double.parseDouble(imMessage
                        .getLongitude()),
                imMessage.getAddress(), Constant.CHAT_TYPE_GROUP);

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
        Common.mSendPacketBusiness.sendLocationToGroup(imMessage2, mGroup.getGroupName());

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
        sendFile(imMessage.getPath(), filename, Constant.TYPE_GROUP_VIDEO, Constant
                .TYPE_VIDEO_SEND, null, imMessage.getThumbnail());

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
    private void sendAudio(final int userId, String filePath, final int duration) {
        // Save to db
        Log.i("TAG", "FileAudio: " + filePath);
        final File file = new File(filePath);
        final int length = (int) file.length();
        final Attachment attachment = new Attachment();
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

        final IMMessage mMessage = new IMMessage(Common.userId, userId, Utils.getCallTime
                (duration), strTime,
                Constant.TYPE_AUDIO_SENT, Constant.CHAT_TYPE_GROUP);
        mMessage.setMsgId(++Common.messageId);
        mMessage.setState(Constant.MESSAGE_SENDING);
        mMessage.setIsRead(Constant.MESSAGE_READ);
        mMessage.setAttachment(attachmentId);
        mMessage.setPath(filePath);
        mMessage.setSenderId(Common.userId);
        mMessage.setShortDate(DateTimeUtils.getTime(date));
        mMessage.setDuration((float) (duration / 1000));
        mMessage.setIsDownloadFile(2);
        int id = Common.messageDb.insertMessage(mMessage);
        mMessage.setId(id);
        attachment.setMessageId(id);
        Common.messageDb.updateMessageId(attachment);

        // send file dung upload url
        FileMessageManager.getInstance().putFileMessage(mMessage.getMsgId(), mMessage);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
            UploadFileToServer uploadFileToServer = new UploadFileToServer(mMessage.getMsgId(),
                    filePath,
                    mMessage.getToUserId(), attachment);
            uploadFileToServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(mMessage.getMsgId(),
                    uploadFileToServer);
        } else {
            UploadFileToServer uploadFileToServer = new UploadFileToServer(mMessage.getMsgId(),
                    filePath,
                    mMessage.getToUserId(), attachment);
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
    public void onButtonDoneClick(IMMessage imMessage) {
        vDimChatVoice.setVisibility(View.GONE);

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

    @Override
    public void onChangeListMessageSize(int sizeListMessage) {
        ViewGroup.LayoutParams params = (ViewGroup.LayoutParams) lvMessages.getLayoutParams();
        params.height = sizeListMessage;
        lvMessages.setLayoutParams(params);
    }

    @Override
    public void onButtonSendClick() {
        if (mGroup != null)
            if (!mGroup.isContainMe()) {
                Utils.reportMessage(getBaseContext(), getString(R.string
                        .chatsdk_not_member_of_group));
                return;
            }

        String message = etChat.getText().toString();
        if (message.length() > 0) {
            message = message.trim();
            if (message.length() > 0) {
                Common.isChatted = true;
                // Update message list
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
        if (!mGroup.isContainMe()) {
            Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_not_member_of_group));
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            List<String> lstPermissions = new ArrayList<>();
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                lstPermissions.add(Manifest.permission.ACCESS_FINE_LOCATION);
            }

            if (lstPermissions.size() == 0) {
                Intent intent3 = new Intent(ChatGroupActivity.this, SendLocationActivity.class);
                intent3.putExtra(Constant.USER_ID, groupId);
                intent3.putExtra("chatType", Constant.CHAT_TYPE_GROUP);
                startActivityForResult(intent3, ACTION_REQUEST_LOCATION);
            } else {
                String[] permissions = new String[lstPermissions.size()];
                for (int i = 0; i < lstPermissions.size(); i++) {
                    permissions[i] = lstPermissions.get(i);
                }
                ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSION_LOCATION);
            }

        } else {
            Intent intent3 = new Intent(ChatGroupActivity.this, SendLocationActivity.class);
            intent3.putExtra(Constant.USER_ID, groupId);
            intent3.putExtra("chatType", Constant.CHAT_TYPE_GROUP);
            startActivityForResult(intent3, ACTION_REQUEST_LOCATION);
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
                    voiceRecordFragment = new VoiceRecordGroupFragment(groupId, this);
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
                voiceRecordFragment = new VoiceRecordGroupFragment(groupId, this);
            FragmentTransaction fragmentTransaction = getSupportFragmentManager()
                    .beginTransaction();
            fragmentTransaction.replace(R.id.v_voice, voiceRecordFragment);
            fragmentTransaction.commit();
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
                Intent intent = new Intent(getBaseContext(), GunDrawActivity.class);
                startActivityForResult(intent, ACTION_REQUEST_FEATHER);
            }
        } else {
            Intent intent = new Intent(getBaseContext(), GunDrawActivity.class);
            startActivityForResult(intent, ACTION_REQUEST_FEATHER);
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
                Intent intent = new Intent(getBaseContext(), GunGGalleryActivity.class);
                startActivityForResult(intent, REQUEST_SELECT_PHOTO);
            } else {
                String[] permissions = new String[lstPermissions.size()];
                for (int i = 0; i < lstPermissions.size(); i++) {
                    permissions[i] = lstPermissions.get(i);
                }
                ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSION_GALLERY);
            }
        } else {
            Intent intent = new Intent(getBaseContext(), GunGGalleryActivity.class);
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
                Intent intent3 = new Intent(getBaseContext(), FileExplorerActivity.class);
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
            Intent intent3 = new Intent(getBaseContext(), FileExplorerActivity.class);
            intent3.setType("*/*");
            startActivityForResult(intent3, REQUEST_CHOOSE_FILE);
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
            mode.getMenuInflater().inflate(R.menu.azstack_menu_context_chatgroup, menu);
            return true;
        }

        @Override
        public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
            MenuItem restoreItem = menu.findItem(R.id.chatsdk_menu_cancel);
            MenuItem copyItem = menu.findItem(R.id.chatsdk_menu_copy);
            MenuItem deliveryItem = menu.findItem(R.id.chatsdk_menu_delivery);
            MenuItem forwardItem = menu.findItem(R.id.chatsdk_menu_forward);
            SparseBooleanArray selected = adapter.getSelectedIds();
            if (selected.size() > 1) {
                restoreItem.setVisible(false);
                copyItem.setVisible(false);
                deliveryItem.setVisible(false);
                forwardItem.setVisible(false);
            } else {
                deliveryItem.setVisible(true);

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
                        deliveryItem.setVisible(false);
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
                        deliveryItem.setVisible(false);
                    }
                }

                if ((type == Constant.TYPE_MESSAGE_SENT || type == Constant.TYPE_MESSAGE_SENT_L
                        || type == Constant.TYPE_PICTURE_SENT || type == Constant.TYPE_LOCATION_SENT
                        || type == Constant.TYPE_AUDIO_SENT || type == Constant.TYPE_STICKER_SENT
                        || type == Constant.TYPE_FILE_SENT || type == Constant.TYPE_VIDEO_SEND)
                        && (state != Constant.MESSAGE_SEND_ERROR)) {
                    deliveryItem.setVisible(true);
                } else {
                    deliveryItem.setVisible(false);
                }

                if (type == Constant.TYPE_MESSAGE_INCOME || type == Constant.TYPE_MESSAGE_INCOME_L
                        || type == Constant.TYPE_MESSAGE_SENT || type == Constant.TYPE_MESSAGE_SENT_L) {
                    forwardItem.setVisible(false);
                } else {
                    forwardItem.setVisible(true);
                }

                //tam an thang nay di
                deliveryItem.setVisible(false);

                if (imMessage.getFromUserId() == Common.userId) {
                    restoreItem.setVisible(true);
                } else {
                    restoreItem.setVisible(false);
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
                AlertDialog.Builder builder = new AlertDialog.Builder(ChatGroupActivity.this);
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
            } else if (menuItemId == R.id.chatsdk_menu_delivery) {
                messageDelivery(position);
            } else if (menuItemId == R.id.chatsdk_menu_forward) {
                forwardMessage(position);
            }
            return false;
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

    @Override
    public void onMessageClick(int position, int type, String title, int state) {
        if (mActionMode != null) {
            onListItemCheck(position);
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

    private void syncConversation() {
        Object[] params = new Object[1];
        params[0] = SYNC_CONVERSATION;
        DataHandler handler = new DataHandler(this, this);
        handler.execute(params);
    }

    private void doSyncConversation() {
        //dong bo xong moi seen
        Conversation conversation = Common.messageDb.getConversationByUserId(groupId,
                Constant.CHAT_TYPE_GROUP);
        if (conversation != null) {
            conversationId = conversation.getId();
            int chatType = conversation.getChatType();
            int chatId = conversation.getUserId();
            SendPacketBusiness.getListMessagePage(pageRead++, chatId, chatType, lastMsgReadCreated);
            Common.mapGetMessages.put(Constant.CHAT_TYPE_GROUP + "_" + groupId, groupId);

            handler.post(new Runnable() {
                @Override
                public void run() {
                    setStatus(getString(R.string.chatsdk_updating));
                    isUpdating = true;
                }
            });
        }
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
            outputFileUri = FileProvider.getUriForFile(getApplicationContext(), getApplication().getPackageName() + ".provider", image);
            intent1.putExtra(MediaStore.EXTRA_OUTPUT, outputFileUri);
            startActivityForResult(intent1, REQUEST_CAPTURE_PHOTO);
        }
    }
}
