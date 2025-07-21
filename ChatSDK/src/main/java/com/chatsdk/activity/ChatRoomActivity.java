package com.chatsdk.activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.media.ThumbnailUtils;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Vibrator;
import android.provider.MediaStore;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentTransaction;
import androidx.core.content.ContextCompat;
import androidx.loader.content.CursorLoader;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager.widget.ViewPager.OnPageChangeListener;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.view.ActionMode;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.SparseBooleanArray;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AbsListView;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.chatsdk.AzStackClient;
import com.chatsdk.R;
import com.chatsdk.adapter.EmoticonsPagerAdapter;
import com.chatsdk.adapter.MessageAdapter;
import com.chatsdk.adapter.MessageAdapter.OnMessageLongClick;
import com.chatsdk.adapter.StickerAdapter.EmotionClickListener;
import com.chatsdk.adapter.StickerIconAdapter;
import com.chatsdk.adapter.StickerIconAdapter.OnStickerChangeListener;
import com.chatsdk.business.AsyncTaskProgressManager;
import com.chatsdk.business.FileMessageManager;
import com.chatsdk.business.RoomManager;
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
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.Attachment;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.database.model.Sticker;
import com.chatsdk.extralibs.draw.GunDrawImage;
import com.chatsdk.extralibs.gallery.GunGPhoto;
import com.chatsdk.fragment.VoiceRecordFragment.VoiceRecordListener;
import com.chatsdk.fragment.VoiceRecordRoomFragment;
import com.chatsdk.listener.ButtonChatListener;
import com.chatsdk.listener.ICusKeyboard.ChangeListMessageSizeListener;
import com.chatsdk.sephiroth.widget.HListView;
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

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Zaider
 */

public class ChatRoomActivity extends CusActionbarActivity implements CallBack, OnMessageLongClick,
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
    public static final int REQUEST_CHOOSE_FILE = 9;
    public static final int REQUEST_REVIEW_PHOTO_SELECT = 10;
    public static final int REQUEST_VIDEO_SELECT = 11;

    public static final int REQUEST_PERMISSION_CAMERA = 1;
    public static final int REQUEST_PERMISSION_GALLERY = 2;
    public static final int REQUEST_PERMISSION_FILE = 3;
    public static final int REQUEST_PERMISSION_VOICE = 4;
    public static final int REQUEST_PERMISSION_DRAW = 5;
    public static final int REQUEST_PERMISSION_LOCATION = 6;
    public static final int REQUEST_PERMISSION_VIDEO = 8;

    private final Handler handler = new Handler();
    public static List<IMMessage> lstMessages = new ArrayList<>();
    private View btnAttachMore;
    private ImageButton btnSend;
    private BroadcastReceiver haveMessageReceiver;
    private BroadcastReceiver msgSentReceiver;
    private BroadcastReceiver downloadStickerDoneReceiver;
    private BroadcastReceiver deleteStickerDoneReceiver;
    private BroadcastReceiver checkNetworkReceiver;
    private BroadcastReceiver leaveRoomReceiver;
    private BroadcastReceiver downloadCompleteReceiver;
    private BroadcastReceiver updateInfoReceiver;
    private BroadcastReceiver authendicateReceiver;
    private BroadcastReceiver leaveRoomResponseReceiver;
    private BroadcastReceiver joinRoomResponseInfoReceiver;
    private BroadcastReceiver joinRoomInfoReceiver;

    private final String LOAD_STICKER = "load_sticker";
    private HListView lvStickers;
    private List<String> stickerIcons;
    private StickerIconAdapter stickerIconAdapter;
    private Map<Integer, List<Sticker>> stickerMap = new HashMap<Integer, List<Sticker>>();
    private View vLoading, vNoMessages;
    private ViewPager pagerSticker;
    private EmoticonsPagerAdapter emotionAdapter;
    private Vibrator vibrator;
    private AudioManager audioManager;
    private TextView tvConnect;
    private View vConnect, vNewMsg;
    private ImageButton btnAttachEmoji;
    private AzContact myContact = null;

    private CusRelativeLayout rootView;
    private CusKeyboardWidget keyboardWidget;
    private CusKeyboardController keyboardController;
    private VoiceRecordRoomFragment voiceRecordFragment;
    private View vDimChatVoice;

    // cho phan typing
    private ActionMode mActionMode;
    private boolean isVoiceShowing;
    private boolean isShowLast = true;
    private int roomId;
    private String roomName;

    @SuppressLint("ClickableViewAccessibility")
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.i("ChatGroupActivity", "ChatGroupActivity:onCreate");
        setContentView(R.layout.azstack_activity_chat);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            picturePath = extras.getString("file_path");
        } else if (savedInstanceState != null) {
            picturePath = savedInstanceState.getString("file_path");
        }

        if (RoomManager.getInstance().getCurrentRoom() == null)
            return;
        roomId = RoomManager.getInstance().getCurrentRoom().getRoomId();
        roomName = RoomManager.getInstance().getCurrentRoom().getRoomName();
        // join room
        showProgressDialog(R.string.chatsdk_loading);
        Common.mSendPacketBusiness.joinRoom(roomId);
        myContact = UserManager.getInstance().getContactUserId(Common.userId);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);

        intActionBar();
        setComponentView();
        setListenerView();

        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        keyboardController = new CusKeyboardController(ChatRoomActivity.this, rootView, keyboardWidget, this, this);

        // Load sticker
        loadSticker();

        // Register broadcasts
        registerBroadCastReceiver();

        // Get message from db
        getMessage(false);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.azstack_menu_activity_chat_room, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int menuItemId = item.getItemId();
        if (menuItemId == android.R.id.home) {
            if (voiceRecordFragment != null) {
                if (voiceRecordFragment.isRecording()) {
                    voiceRecordFragment.clickCancel();
                    return true;
                }
            }

            if (Common.isChatted) {
                NotifyService.notifyUpdateConversation(roomId, Constant.CHAT_TYPE_ROOM);
            }

            Utils.hideKeyboard2(ChatRoomActivity.this);
            Common.isChatted = false;
            unRegisterBroadCastReceiver();
            finish();
        } else if (menuItemId == R.id.chatsdk_menu_leave_room) {
            diaLogLeaveRoom();
        } else if (menuItemId == R.id.chatsdk_menu_room_member) {
            startActivity(new Intent(ChatRoomActivity.this, ChatRoomInfoActivity.class));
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
                    File file = new File(Utils.getAppSubDirectory(this, Constant.PICTURES), System.currentTimeMillis() + ".jpg");
                    picturePath = file.getPath();
                    Intent intent1 = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    intent1.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(file));
                    startActivityForResult(intent1, REQUEST_CAPTURE_PHOTO);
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
//                    if (voiceRecordFragment == null)
//                        voiceRecordFragment = new VoiceRecordRoomFragment(getGroupIdOfSupport, this);
//                    FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
//                    fragmentTransaction.replace(R.id.v_voice, voiceRecordFragment);
//                    fragmentTransaction.commit();
                }
                break;
            case REQUEST_PERMISSION_LOCATION:
                if (isGranted) {
//                    Intent intent3 = new Intent(ChatRoomActivity.this, SendLocationActivity.class);
//                    intent3.putExtra(Constant.USER_ID, getGroupIdOfSupport);
//                    intent3.putExtra("chatType", Constant.CHAT_TYPE_ROOM);
//                    startActivityForResult(intent3, ACTION_REQUEST_LOCATION);
                }
                break;

            case REQUEST_PERMISSION_VIDEO:
                if (isGranted) {
                    Log.e("video", "1");
//                    Intent intent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
                    Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Video.Media.EXTERNAL_CONTENT_URI);
                    File mediaFile = new File(MediaStore.Video.Media.EXTERNAL_CONTENT_URI.getPath()
                            + "/IRCMS_video.3gp");

//                    intent.setType("video/*");

                    Uri videoUri = Uri.fromFile(mediaFile);

                    intent.putExtra(MediaStore.EXTRA_OUTPUT, videoUri);
                    intent.putExtra(MediaStore.EXTRA_SIZE_LIMIT, 41943040);
                    intent.putExtra(MediaStore.EXTRA_DURATION_LIMIT, 30);
                    intent.putExtra(MediaStore.EXTRA_VIDEO_QUALITY, 0);
                    startActivityForResult(intent, REQUEST_VIDEO_SELECT);
                }
                break;
        }
    }

    private void intActionBar() {
        ColorDrawable colorDrawable = new ColorDrawable(Color.parseColor("#f9f9f9"));
        ActionBar actionBar = getSupportActionBar();
        actionBar.setBackgroundDrawable(colorDrawable);
        actionBar.setDisplayShowTitleEnabled(true);
        actionBar.setTitle(roomName);
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeButtonEnabled(true);
    }

    private void setComponentView() {
        btnAttachEmoji = (ImageButton) findViewById(R.id.menu_chat_attach_emoji);
        btnAttachMore = findViewById(R.id.menu_chat_attach_more);
        etChat = (CusEdittextChat) findViewById(R.id.et_chat);
        btnSend = (ImageButton) findViewById(R.id.btn_send);
        rootView = (CusRelativeLayout) findViewById(R.id.root_view);
        tvConnect = (TextView) findViewById(R.id.tv_no_connection);
        vConnect = findViewById(R.id.v_connect);
        pagerSticker = (ViewPager) findViewById(R.id.emoticons_pager);
        lvStickers = (HListView) findViewById(R.id.lv_stickers);
        lvMessages = (CusListView) findViewById(R.id.lv_message);
        vNoMessages = findViewById(R.id.tv_no_messages);
        vLoading = findViewById(R.id.v_loading);
        vNewMsg = findViewById(R.id.v_new_msg);
        vNewMsg.setVisibility(View.GONE);
        TextView tvLoading = (TextView) findViewById(R.id.tv_loading);
        tvLoading.setText(R.string.chatsdk_loading);
        vDimChatVoice = findViewById(R.id.v_dim_chat_voice);
        keyboardWidget = (CusKeyboardWidget) findViewById(R.id.drawer);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setListenerView() {
        AbsListView.OnScrollListener scrollListener = new AbsListView.OnScrollListener() {

            @Override
            public void onScrollStateChanged(AbsListView arg0, int scrollState) {
            }

            @Override
            public void onScroll(AbsListView arg0, int firstVisibleItem, int itemVisibleCount, int totalItem) {
                if (firstVisibleItem + itemVisibleCount >= totalItem) {
                    isShowLast = true;
                } else {
                    isShowLast = false;
                }
            }
        };
        lvMessages.setOnScrollListener(new PauseOnScrollListener(ImageLoader.getInstance(), false, false, scrollListener));
        etChat.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence arg0, int arg1, int arg2, int arg3) {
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

        if (Common.modifiedStickerDone) {
            loadSticker();
            Common.modifiedStickerDone = false;
        }

        if (!isVoiceShowing) {
            Utils.hideKeyboard(ChatRoomActivity.this);
            keyboardController.hideCusKeyboardController();
        } else {
            isVoiceShowing = false;
        }

        Common.isChatting = true;
        Common.chatId = roomId;
        Common.chatType = Constant.CHAT_TYPE_ROOM;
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
            picturePath = extras.getString("file_path", null);
        }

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
            NotifyService.notifyUpdateConversation(roomId, Constant.CHAT_TYPE_ROOM);
        }

        Utils.hideKeyboard2(ChatRoomActivity.this);

        Intent intent2 = new Intent(Notify.UPDATE_NOTIFY.getValue());
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent2);
        Common.isChatted = false;
        unRegisterBroadCastReceiver();

        if (AzStackClient.getInstance().getChatBackListener() != null) {
            AzStackClient.getInstance().getChatBackListener().onChatBackClick(ChatRoomActivity.this);
        }

        finish();
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        outState.putString("file_path", picturePath);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == RESULT_OK) {
            switch (requestCode) {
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
                            sendFile(picturePath, fileName, Constant.TYPE_PICTURE_SENT, null);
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
                            Toast.makeText(ChatRoomActivity.this,
                                    ChatRoomActivity.this.getString(R.string.chatsdk_invalid_file_format),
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
                        sendFile(picturePath, filename, Constant.TYPE_PICTURE_SENT, null);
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
                        sendFile(picturePath, filename, Constant.TYPE_PICTURE_SENT, null);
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
                            sendFile(filePath, filename, Constant.TYPE_FILE_SENT, null);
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
                        // Check to add time header
                        if (lstMessages.size() == 1) { // fist message
                            lstMessages = Utils.addSectionHeader(lstMessages, 0);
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
                        Common.mSendPacketBusiness.sendMessageRoom(imMessage, roomId);
                    }
                }
                break;
                case ACTION_REQUEST_FEATHER: {
                    GunDrawImage gunDrawImage = new GunDrawImage();
                    gunDrawImage = (GunDrawImage) data.getSerializableExtra("image");

                    String filepath = gunDrawImage.getPath();
                    String filename = gunDrawImage.getName();

                    sendFile(filepath, filename, Constant.TYPE_PICTURE_SENT, null);
                }
                break;
                case ACTION_SEND_VOICE: {
                    Common.isChatted = true;
                    IMMessage imMessage = data.getParcelableExtra(Constant.MESSAGE);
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
                            lstMessages = Utils.addSectionHeader(lstMessages, 0);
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
                        updateConversationAudio(imMessage);
                    }
                }
                break;

                case REQUEST_VIDEO_SELECT: {
                    try {
                        Uri selectedImageUri = data.getData();
                        String[] projection = {MediaStore.MediaColumns.DATA, MediaStore.Video.Thumbnails.DATA,
                                MediaStore.Video.VideoColumns.DATA};
                        CursorLoader cursorLoader = new CursorLoader(this, selectedImageUri, projection,
                                null, null, null);
                        Cursor cursor = cursorLoader.loadInBackground();
                        int column_index = cursor.getColumnIndexOrThrow(MediaStore.Video.VideoColumns.DATA);
                        cursor.moveToFirst();
                        String selectedImagePath = cursor.getString(column_index);
                        String fileName = selectedImagePath.substring(selectedImagePath.lastIndexOf("/") + 1);
                        Log.e("path", selectedImagePath);

                        // compress video
//                        String demoVideoFolder = Environment.getExternalStorageDirectory().getAbsolutePath() + "/VideoAzgram/";
//                        String demoVideoPath = demoVideoFolder + fileName;
//
//                        String workFolder = getApplicationContext().getFilesDir().getAbsolutePath() + "/";
//
//                        GeneralUtils.copyLicenseFromAssetsToSDIfNeeded(this, workFolder);
//                        GeneralUtils.copyDemoVideoFromAssetsToSDIfNeeded(this, demoVideoFolder);
//
//                        PowerManager powerManager = (PowerManager) getSystemService(Activity.POWER_SERVICE);
//                        PowerManager.WakeLock wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "VK_LOCK");
//                        wakeLock.acquire();
//
//                        String  commandStr = "ffmpeg -y -i /storage/emulated/0/DCIM/Camera/"+fileName+" -strict experimental -s " +
//                                "320x240 -r 30 -ab 48000 -ac 2 -ar 22050 -vcodec mpeg4 -b 2097152 /sdcard/VideoAzgram/video.mp4";
//
////                        Log.e("path =", demoVideoFolder+"\n"+demoVideoPath +"\n"+workFolder);
//
//                        LoadJNI vk = new LoadJNI();
//                        try {
//                            vk.run(GeneralUtils.utilConvertToComplex(commandStr), workFolder, getApplicationContext());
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

                        sendFile(selectedImagePath, fileName, picturePath, Constant.TYPE_VIDEO_SEND, null);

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

    //send text
    private void sendText(String message) {
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);
        IMMessage imMessage = new IMMessage(Common.userId, roomId, message, strTime, Constant.TYPE_MESSAGE_SENT,
                Constant.CHAT_TYPE_ROOM);
        imMessage.setFullname("");
        imMessage.setMsgId(RoomManager.getInstance().getTmpMessageId());
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setState(Constant.MESSAGE_SENDING);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setSenderId(Common.userId);
        lstMessages.add(imMessage);
        // Check to add time header
        if (lstMessages.size() == 1) { // fist message
            lstMessages = Utils.addSectionHeader(lstMessages, 0);
        }
        if (lstMessages.size() > 0) { // check if 2 last message
            IMMessage message0 = lstMessages.get(lstMessages.size() - 1);
            IMMessage message1 = lstMessages.get(lstMessages.size() - 2);
            String datetime0 = message0.getDatetime();
            String datetime1 = message1.getDatetime();
            if (!(DateTimeUtils.isSameDay(datetime0, datetime1))) {
                lstMessages = Utils.addSectionHeader(lstMessages, 0);
            }
        }
        lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_ALWAYS_SCROLL);
        adapter.setMessages(lstMessages);
        lvMessages.setSelection(lvMessages.getCount());
        etChat.setText("");

        //update conversation
        Conversation conversation = RoomManager.getInstance().conversation;
        conversation.setUserId(imMessage.getToUserId());
        conversation.setText(myContact.getName() + ": " + imMessage.getText());
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(Constant.TYPE_MESSAGE_SENT);
        conversation.setChatType(Constant.CHAT_TYPE_ROOM);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), this));
        conversation.setName(RoomManager.getInstance().getCurrentRoom().getRoomName());
        conversation.setAvatar(RoomManager.getInstance().getCurrentRoom().getAvatar());
        conversation.setState(imMessage.getState());

        Common.mSendPacketBusiness.sendMessageRoom(imMessage, roomId);
    }

    //send file
    private void sendFile(final String filePath, final String fileName, int messageType, String text) {
        Common.isChatted = true;

        // Update list message
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        String message = "";
        if (messageType == Constant.TYPE_PICTURE_SENT) {
            message = getString(R.string.chatsdk_photo_message);
        } else if (messageType == Constant.TYPE_AUDIO_SENT && text != null) {
            message = text;
        }
        IMMessage imMessage = new IMMessage(Common.userId, roomId, message, strTime, messageType,
                Constant.CHAT_TYPE_ROOM);
        imMessage.setMsgId(RoomManager.getInstance().getTmpMessageId());
        imMessage.setState(Constant.MESSAGE_UP_DOWNLOAD);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setPath(filePath);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setSenderId(Common.userId);
        imMessage.setIsDownloadFile(2);
        File file = new File(filePath);
        imMessage.setFileSize((int) (file.length() / 1024.0));
        if (messageType == Constant.TYPE_FILE_SENT || messageType == Constant.TYPE_VIDEO_SEND)
            imMessage.setText(fileName);
        if (messageType == Constant.TYPE_PICTURE_SENT) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(filePath, options);
            imMessage.setLatitude(options.outWidth + "");
            imMessage.setLongitude(options.outHeight + "");
        }

        lstMessages.add(imMessage);
        // Check to add time header
        if (lstMessages.size() == 1) { // fist message
            lstMessages = Utils.addSectionHeader(lstMessages, 0);
        }
        if (lstMessages.size() > 0) { // check if 2 last message
            IMMessage message0 = lstMessages.get(lstMessages.size() - 1);
            IMMessage message1 = lstMessages.get(lstMessages.size() - 2);
            String datetime0 = message0.getDatetime();
            String datetime1 = message1.getDatetime();
            if (!(DateTimeUtils.isSameDay(datetime0, datetime1))) {
                lstMessages = Utils.addSectionHeader(lstMessages, 0);
            }
        }
        lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_ALWAYS_SCROLL);
        adapter.setMessages(lstMessages);
        lvMessages.setSelection(lvMessages.getCount());

        //update conversation
        Conversation conversation = RoomManager.getInstance().conversation;
        conversation.setUserId(imMessage.getToUserId());
        conversation.setText(myContact.getName() + ": " + getString(R.string.chatsdk_file_message));
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(messageType);
        conversation.setChatType(Constant.CHAT_TYPE_ROOM);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), this));
        conversation.setName(RoomManager.getInstance().getCurrentRoom().getRoomName());
        conversation.setAvatar(RoomManager.getInstance().getCurrentRoom().getAvatar());
        conversation.setState(imMessage.getState());

        //tao attach
        int length = (int) (file.length() / 1024.0);
        // Save attachment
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

        //upload to server
        FileMessageManager.getInstance().putFileMessage(imMessage.getMsgId(), imMessage);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
            UploadFileToServer uploadFileToServer = new UploadFileToServer(imMessage.getMsgId(), filePath,
                    imMessage.getToUserId(), attachment);
            uploadFileToServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(), uploadFileToServer);
        } else {
            UploadFileToServer uploadFileToServer = new UploadFileToServer(imMessage.getMsgId(), filePath,
                    imMessage.getToUserId(), attachment);
            uploadFileToServer.execute();
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(), uploadFileToServer);
        }
    }

    // send video
    private void sendFile(final String filePath, final String fileName, final String fileThumb, int messageType, String text) {
        Common.isChatted = true;

        // Update list message
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        String message = "";
        if (messageType == Constant.TYPE_PICTURE_SENT) {
            message = getString(R.string.chatsdk_photo_message);
        } else if (messageType == Constant.TYPE_AUDIO_SENT && text != null) {
            message = text;
        }
        IMMessage imMessage = new IMMessage(Common.userId, roomId, message, strTime, messageType,
                Constant.CHAT_TYPE_ROOM);
        imMessage.setMsgId(RoomManager.getInstance().getTmpMessageId());
        imMessage.setState(Constant.MESSAGE_UP_DOWNLOAD);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setPath(filePath);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setSenderId(Common.userId);
        imMessage.setIsDownloadFile(2);
        imMessage.setThumbnail(fileThumb);
        File file = new File(filePath);
        imMessage.setFileSize((int) (file.length() / 1024.0));
        if (messageType == Constant.TYPE_FILE_SENT || messageType == Constant.TYPE_VIDEO_SEND)
            imMessage.setText(fileName);

        lstMessages.add(imMessage);
        // Check to add time header
        if (lstMessages.size() == 1) { // fist message
            lstMessages = Utils.addSectionHeader(lstMessages, 0);
        }
        if (lstMessages.size() > 0) { // check if 2 last message
            IMMessage message0 = lstMessages.get(lstMessages.size() - 1);
            IMMessage message1 = lstMessages.get(lstMessages.size() - 2);
            String datetime0 = message0.getDatetime();
            String datetime1 = message1.getDatetime();
            if (!(DateTimeUtils.isSameDay(datetime0, datetime1))) {
                lstMessages = Utils.addSectionHeader(lstMessages, 0);
            }
        }
        lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_ALWAYS_SCROLL);
        adapter.setMessages(lstMessages);
        lvMessages.setSelection(lvMessages.getCount());

        //update conversation
        Conversation conversation = RoomManager.getInstance().conversation;
        conversation.setUserId(imMessage.getToUserId());
        conversation.setText(myContact.getName() + ": " + getString(R.string.chatsdk_file_message));
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(messageType);
        conversation.setChatType(Constant.CHAT_TYPE_ROOM);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), this));
        conversation.setName(RoomManager.getInstance().getCurrentRoom().getRoomName());
        conversation.setAvatar(RoomManager.getInstance().getCurrentRoom().getAvatar());
        conversation.setState(imMessage.getState());

        //tao attach
        int length = (int) (file.length() / 1024.0);
        // Save attachment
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

        //upload to server
        FileMessageManager.getInstance().putFileMessage(imMessage.getMsgId(), imMessage);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
            UploadFileThumbToServer uploadFileThumbToServer = new UploadFileThumbToServer(imMessage.getMsgId(), filePath,
                    imMessage.getToUserId(), attachment, fileThumb);
            uploadFileThumbToServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(), uploadFileThumbToServer);

            UploadFileToServer uploadFileToServer = new UploadFileToServer(imMessage.getMsgId(), filePath,
                    imMessage.getToUserId(), attachment);
            uploadFileToServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(), uploadFileToServer);
        } else {
            UploadFileThumbToServer uploadFileThumbToServer = new UploadFileThumbToServer(imMessage.getMsgId(), filePath,
                    imMessage.getToUserId(), attachment, fileThumb);
            uploadFileThumbToServer.execute();
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(), uploadFileThumbToServer);

            UploadFileToServer uploadFileToServer = new UploadFileToServer(imMessage.getMsgId(), filePath,
                    imMessage.getToUserId(), attachment);
            uploadFileToServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(), uploadFileToServer);
        }
    }

    //send sticker
    private void sendSticker(Sticker sticker) {
        Common.isChatted = true;
        // Save message to db
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        IMMessage imMessage = new IMMessage(Common.userId, roomId, getString(R.string.chatsdk_emotion), strTime,
                Constant.TYPE_STICKER_SENT, Constant.CHAT_TYPE_ROOM);
        imMessage.setMsgId(RoomManager.getInstance().getTmpMessageId());
        imMessage.setState(Constant.MESSAGE_SENDING);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setStickerCategory(sticker.getCatId());
        imMessage.setStickerName(sticker.getName());
        imMessage.setSenderId(Common.userId);
        String path = "";
        if (sticker.getCatId() == 1) {
            path = "assets://01/" + imMessage.getStickerName();
        } else {
            path = "file://" + Common.stickerPath + "/" + sticker.getCatId() + "/" + sticker.getName();
        }
        imMessage.setPath(path);
        lstMessages.add(imMessage);
        // Check to add time header
        if (lstMessages.size() == 1) { // fist message
            lstMessages = Utils.addSectionHeader(lstMessages, 0);
        }
        if (lstMessages.size() > 0) { // check if 2 last message
            IMMessage message0 = lstMessages.get(lstMessages.size() - 1);
            IMMessage message1 = lstMessages.get(lstMessages.size() - 2);
            String datetime0 = message0.getDatetime();
            String datetime1 = message1.getDatetime();
            if (!(DateTimeUtils.isSameDay(datetime0, datetime1))) {
                lstMessages = Utils.addSectionHeader(lstMessages, 0);
            }
        }
        lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_ALWAYS_SCROLL);
        adapter.setMessages(lstMessages);
        lvMessages.setSelection(lvMessages.getCount());

        //update conversation
        Conversation conversation = RoomManager.getInstance().conversation;
        conversation.setUserId(imMessage.getToUserId());
        conversation.setText(myContact.getName() + ": " + imMessage.getText());
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(Constant.TYPE_STICKER_SENT);
        conversation.setChatType(Constant.CHAT_TYPE_ROOM);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), this));
        conversation.setName(RoomManager.getInstance().getCurrentRoom().getRoomName());
        conversation.setAvatar(RoomManager.getInstance().getCurrentRoom().getAvatar());
        conversation.setState(imMessage.getState());

        //send sticker
        Common.mSendPacketBusiness.sendMessageRoom(imMessage, roomId);
    }

    //send audio
    private void sendAudio(final int userId, String filePath, final int duration) {
        //tao message
        final File file = new File(filePath);
        final int length = (int) file.length();
        Date date = new Date();
        SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
        String strTime = format.format(date);

        final IMMessage imMessage = new IMMessage(Common.userId, userId, Utils.getCallTime(duration), strTime,
                Constant.TYPE_AUDIO_SENT, Constant.CHAT_TYPE_ROOM);
        imMessage.setMsgId(RoomManager.getInstance().getTmpMessageId());
        imMessage.setState(Constant.MESSAGE_SENDING);
        imMessage.setIsRead(Constant.MESSAGE_READ);
        imMessage.setPath(filePath);
        imMessage.setSenderId(Common.userId);
        imMessage.setShortDate(DateTimeUtils.getTime(date));
        imMessage.setDuration((float) (duration / 1000));
        imMessage.setIsDownloadFile(2);
        imMessage.setFileSize(length);

        lstMessages.add(imMessage);
        // Check to add time header
        if (lstMessages.size() == 1) { // fist message
            lstMessages = Utils.addSectionHeader(lstMessages, 0);
        }
        if (lstMessages.size() > 0) { // check if 2 last message
            IMMessage message0 = lstMessages.get(lstMessages.size() - 1);
            IMMessage message1 = lstMessages.get(lstMessages.size() - 2);
            String datetime0 = message0.getDatetime();
            String datetime1 = message1.getDatetime();
            if (!(DateTimeUtils.isSameDay(datetime0, datetime1))) {
                lstMessages = Utils.addSectionHeader(lstMessages, 0);
            }
        }
        lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_ALWAYS_SCROLL);
        adapter.setMessages(lstMessages);
        lvMessages.setSelection(lvMessages.getCount());

        //tao attach
        Attachment attachment = new Attachment();
        attachment.setFileSize(length);
        attachment.setType(Constant.ATTACHMENT_TYPE_IMAGE);
        attachment.setPath(filePath);
        attachment.setName(getString(R.string.chatsdk_voice_msg));

        // send file dung upload url
        FileMessageManager.getInstance().putFileMessage(imMessage.getMsgId(), imMessage);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.HONEYCOMB) {
            UploadFileToServer uploadFileToServer = new UploadFileToServer(imMessage.getMsgId(), filePath,
                    imMessage.getToUserId(), attachment);
            uploadFileToServer.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(), uploadFileToServer);
        } else {
            UploadFileToServer uploadFileToServer = new UploadFileToServer(imMessage.getMsgId(), filePath,
                    imMessage.getToUserId(), attachment);
            uploadFileToServer.execute();
            AsyncTaskProgressManager.getInstance().putAsyncTaskByMsgid(imMessage.getMsgId(), uploadFileToServer);
        }

        updateConversationAudio(imMessage);
    }

    private void updateConversationAudio(IMMessage imMessage) {
        //tao conversation
        Conversation conversation = RoomManager.getInstance().conversation;
        conversation.setUserId(imMessage.getToUserId());
        conversation.setText(myContact.getName() + ": " + getString(R.string.chatsdk_voice_msg));
        conversation.setDatetime(imMessage.getDatetime());
        conversation.setType(Constant.TYPE_AUDIO_SENT);
        conversation.setChatType(Constant.CHAT_TYPE_ROOM);
        conversation.setLastMsgId(imMessage.getMsgId());
        conversation.setMsgType(Constant.CON_MSG_SEND);
        conversation.setShortDate(Utils.getConversationTime(imMessage.getDatetime(), this));
        conversation.setName(RoomManager.getInstance().getCurrentRoom().getRoomName());
        conversation.setAvatar(RoomManager.getInstance().getCurrentRoom().getAvatar());
        conversation.setState(imMessage.getState());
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
                    if (roomId == message.getFromUserId() && message.getChatType() == Constant.CHAT_TYPE_ROOM) {
                        if (Common.preferences.getBoolean(Constant.PREF_NEW_MSG_SOUND, true)
                                && audioManager.getRingerMode() == AudioManager.RINGER_MODE_NORMAL) {
                            Common.receivedSoundPool.play(Common.receivedId, 0.5f, 0.5f, 0, 0, 1);
                        }
                        if (Common.preferences.getBoolean(Constant.PREF_NEW_MSG_VIBRATE, true)
                                && audioManager.getRingerMode() != AudioManager.RINGER_MODE_SILENT) {
                            vibrator.vibrate(100);
                        }
                        updateListMessage(message);
                    } else if (message.getSenderId() == Common.userId) {//tin nhan cua minh
                        updateListMessage(message);
                    } else if (message.getChatType() != Constant.CHAT_TYPE_ROOM) {
//                    Notification.showNotification(ChatRoomActivity.this, message);
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(haveMessageReceiver, filter1);

            IntentFilter filter2 = new IntentFilter();
            filter2.addAction(Notify.MESSAGE_SENT.getValue());
            msgSentReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context context, Intent intent) {
                    int roomId2 = intent.getIntExtra("room", 0);
                    if (roomId2 != roomId)
                        return;
                    if (lvMessages != null && adapter != null) {
                        lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_NORMAL);
                        adapter.setMessages(lstMessages);
                    }
                    if (Common.preferences.getBoolean(Constant.PREF_SENT_MSG_SOUND, true)
                            && audioManager.getRingerMode() == AudioManager.RINGER_MODE_NORMAL) {
                        Common.sentSoundPool.play(Common.sentId, 1, 1, 0, 0, 1);
                    }
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(msgSentReceiver, filter2);

            IntentFilter filter6 = new IntentFilter(Notify.DONE_LOAD_STICKER.getValue());
            downloadStickerDoneReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    loadSticker();
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(downloadStickerDoneReceiver, filter6);

            IntentFilter filter7 = new IntentFilter(Notify.DONE_DELETE_STICKER.getValue());
            deleteStickerDoneReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    loadSticker();
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(deleteStickerDoneReceiver, filter7);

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

            IntentFilter filter13 = new IntentFilter(Notify.LEAVE_ROOM.getValue());
            leaveRoomReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context arg0, Intent data) {
                    getMessage(false);
                    updateRoomInfo();
                }
            };
            LocalBroadcastManager.getInstance(this).registerReceiver(leaveRoomReceiver, filter13);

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
            LocalBroadcastManager.getInstance(this).registerReceiver(downloadCompleteReceiver, filter16);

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
                    if (Utils.checkNetwork(getBaseContext()) && AzStackClient.getInstance().isAuthenticated()) {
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
            LocalBroadcastManager.getInstance(this).registerReceiver(authendicateReceiver, filter18);

            IntentFilter filter19 = new IntentFilter(Notify.LEAVE_ROOM_RESPONSE.getValue());
            leaveRoomResponseReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context context, Intent data) {
                    int r = data.getIntExtra("r", -1);
                    if (r == 0) {
                        unRegisterBroadCastReceiver();
                        RoomManager.getInstance().leaveRoom();
                        Intent intent = new Intent(ChatRoomActivity.this, ChatRoomListActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        finish();
                    }
                }
            };

            LocalBroadcastManager.getInstance(getBaseContext()).registerReceiver(leaveRoomResponseReceiver, filter19);


            IntentFilter filter20 = new IntentFilter(Notify.JOIN_ROOM_RESPONE.getValue());
            joinRoomResponseInfoReceiver = new BroadcastReceiver() {

                @Override
                public void onReceive(Context context, Intent data) {
                    dismissProgressDialog();
                    int r = data.getIntExtra("r", 0);
                    int roomId = data.getIntExtra("roomId", 0);
                    if (RoomManager.getInstance().getCurrentRoom().getRoomId() == roomId) {
                        if (r == -2 || r == 0) {
                            dismissProgressDialog();
                        } else if (r == -3) {
                            Toast.makeText(ChatRoomActivity.this, R.string.chatsdk_room_full,
                                    Toast.LENGTH_SHORT).show();
                            onBackPressed();
                        }
                    }
                }
            };
            LocalBroadcastManager.getInstance(getBaseContext()).registerReceiver(joinRoomResponseInfoReceiver, filter20);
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
            LocalBroadcastManager.getInstance(this).unregisterReceiver(downloadStickerDoneReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(deleteStickerDoneReceiver);
            unregisterReceiver(checkNetworkReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(leaveRoomReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(downloadCompleteReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(updateInfoReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(authendicateReceiver);
            LocalBroadcastManager.getInstance(this).unregisterReceiver(joinRoomResponseInfoReceiver);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void updateListMessage(IMMessage message) {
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
        }
    }

    private void getMessage(boolean scrollToBottom) {
        if (adapter == null) {
            adapter = new MessageAdapter(ChatRoomActivity.this, lstMessages);
            lvMessages.setAdapter(adapter);
            lvMessages.setSelection(lvMessages.getCount());
        } else {
            adapter.setMessages(lstMessages);
        }
        lvMessages.setVisibility(View.VISIBLE);
        vLoading.setVisibility(View.GONE);

        // check xem co draft khong
        if (lstMessages.size() > 0) {
            if (scrollToBottom) {
                lvMessages.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        lvMessages.setSelection(lvMessages.getCount());
                    }
                }, 200);
            }
        }
    }

    private void loadSticker() {
        Object[] params = new Object[1];
        params[0] = LOAD_STICKER;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    private void doLoadSticker() {
        stickerMap = new HashMap<Integer, List<Sticker>>();
        stickerIcons = new ArrayList<String>();
        stickerIcons.add("drawable://" + R.drawable.azstack_st_07);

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
                                sticker.setPath("file://" + dir.getAbsolutePath() + "/" + sticker.getIconName());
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

    @Override
    public void start() {

    }

    @Override
    public void doWork(Object... params) {
        String strAction = (String) params[0];
        if (strAction.equals(LOAD_STICKER)) {
            doLoadSticker();
        }
    }

    @Override
    public void end(Object[] params) {
        String strAction = (String) params[0];
        if (strAction.equals(LOAD_STICKER)) {
            doneLoadSticker();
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
                int sdk = Build.VERSION.SDK_INT;
                if (sdk < Build.VERSION_CODES.HONEYCOMB) {
                    android.text.ClipboardManager clipboard = (android.text.ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    clipboard.setText(message.getText());
                } else {
                    android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    android.content.ClipData clip = android.content.ClipData.newPlainText("BomChat", message.getText());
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

    @Override
    public void onResendMessage(IMMessage imMessage, int position) {
        // resend
        sendText(imMessage.getText());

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
        sendFile(imMessage.getPath(), imMessage.getPath(), Constant.TYPE_PICTURE_SENT, null);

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
        sendFile(imMessage.getPath(), filename, Constant.TYPE_FILE_SENT, null);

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
        sendAudio(roomId, imMessage.getPath(), (int) (1000 * (imMessage.getDuration() - 1)));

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
                Double.parseDouble(imMessage.getLatitude()), Double.parseDouble(imMessage.getLongitude()),
                imMessage.getAddress(), Constant.CHAT_TYPE_ROOM);

        Common.isChatted = true;

        if (lstMessages != null) {
            lstMessages.add(imMessage2);
        }
        // Check to add time header
        if (lstMessages.size() == 1) { // fist message
            lstMessages = Utils.addSectionHeader(lstMessages, 0);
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
        Common.mSendPacketBusiness.sendMessageRoom(imMessage2, roomId);

        // delete old message
        deleteMessage(position);
    }

    @Override
    public void onResendVideo(IMMessage imMessage, int position) {

    }

    @Override
    public void onGotoContactInfo(int userId) {
        try {
            AzContact azContact = UserManager.getInstance().getContactUserId(userId);
            AzStackClient.getInstance().getUserListener().viewUserInfo(azContact.getAzStackUserId());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onButtonDoneClick(IMMessage imMessage) {
        vDimChatVoice.setVisibility(View.GONE);

        Common.isChatted = true;
        if (imMessage != null) {
            if (lstMessages != null) {
                lstMessages.add(imMessage);
            }
            // Check to add time header
            if (lstMessages.size() == 1) { // fist message
                lstMessages = Utils.addSectionHeader(lstMessages, 0);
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
            updateConversationAudio(imMessage);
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
        int mTopOffset = Common.preferences.getInt(Constant.PREF_CHAT_TOP_OFFSET, Common.topOffsetKeyboardDefault);
        RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) vDimChatVoice.getLayoutParams();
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
        String message = etChat.getText().toString();
        if (message.length() > 0) {
            message = message.trim();
            if (message.length() > 0) {
                Common.isChatted = true;
                // Update message list
                sendText(message);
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
                Intent intent3 = new Intent(ChatRoomActivity.this, SendLocationActivity.class);
                intent3.putExtra(Constant.USER_ID, roomId);
                intent3.putExtra("chatType", Constant.CHAT_TYPE_ROOM);
                startActivityForResult(intent3, ACTION_REQUEST_LOCATION);
            } else {
                String[] permissions = new String[lstPermissions.size()];
                for (int i = 0; i < lstPermissions.size(); i++) {
                    permissions[i] = lstPermissions.get(i);
                }
                ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSION_LOCATION);
            }

        } else {
            Intent intent3 = new Intent(ChatRoomActivity.this, SendLocationActivity.class);
            intent3.putExtra(Constant.USER_ID, roomId);
            intent3.putExtra("chatType", Constant.CHAT_TYPE_ROOM);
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
                    voiceRecordFragment = new VoiceRecordRoomFragment(roomId, this);
                FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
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
                voiceRecordFragment = new VoiceRecordRoomFragment(roomId, this);
            FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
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
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_PERMISSION_DRAW);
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
                File file = new File(Utils.getAppSubDirectory(this, Constant.PICTURES), System.currentTimeMillis() + ".jpg");
                picturePath = file.getPath();
                Intent intent1 = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                intent1.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(file));
                startActivityForResult(intent1, REQUEST_CAPTURE_PHOTO);
            } else {
                String[] permissions = new String[lstPermissions.size()];
                for (int i = 0; i < lstPermissions.size(); i++) {
                    permissions[i] = lstPermissions.get(i);
                }
                ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSION_CAMERA);
            }
        } else {
            File file = new File(Utils.getAppSubDirectory(this, Constant.PICTURES), System.currentTimeMillis() + ".jpg");
            picturePath = file.getPath();
            Intent intent1 = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent1.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(file));
            startActivityForResult(intent1, REQUEST_CAPTURE_PHOTO);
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
                Intent intent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
//                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Video.Media.EXTERNAL_CONTENT_URI);

                File mediaFile = new File(MediaStore.Images.Media.EXTERNAL_CONTENT_URI.getPath()
                        + "/IRCMS_video.3gp");
//                intent.setType("video/*");
                Uri videoUri = Uri.fromFile(mediaFile);

                intent.putExtra(MediaStore.EXTRA_OUTPUT, videoUri);
                intent.putExtra(MediaStore.EXTRA_SIZE_LIMIT, 41943040);
                intent.putExtra(MediaStore.EXTRA_DURATION_LIMIT, 30);
                intent.putExtra(MediaStore.EXTRA_VIDEO_QUALITY, 0);

                startActivityForResult(intent, REQUEST_VIDEO_SELECT);
            } else {
                String[] permissions = new String[lstPermissions.size()];
                for (int i = 0; i < lstPermissions.size(); i++) {
                    permissions[i] = lstPermissions.get(i);
                }
                ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSION_VIDEO);
            }
        } else {
//            Intent intent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Video.Media.EXTERNAL_CONTENT_URI);

            File mediaFile = new File(MediaStore.Video.Media.EXTERNAL_CONTENT_URI.getPath()
                    + "/IRCMS_video.3gp");
//            intent.setType("video/*");
            Uri videoUri = Uri.fromFile(mediaFile);

            intent.putExtra(MediaStore.EXTRA_OUTPUT, videoUri);
            intent.putExtra(MediaStore.EXTRA_SIZE_LIMIT, 41943040);
            intent.putExtra(MediaStore.EXTRA_DURATION_LIMIT, 30);
            intent.putExtra(MediaStore.EXTRA_VIDEO_QUALITY, 0);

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
                    if (type == Constant.TYPE_MESSAGE_SENT || type == Constant.TYPE_MESSAGE_SENT_L) {
                        copyItem.setVisible(true);
                        forwardItem.setVisible(false);
                    } else {
                        copyItem.setVisible(false);
                        forwardItem.setVisible(true);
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
                    if (type != Constant.TYPE_MESSAGE_INCOME && type != Constant.TYPE_MESSAGE_INCOME_L) {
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
            if (menuItemId == R.id.chatsdk_menu_copy) {
                copyMessage(position);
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

    private void deleteMessage(int position) {
        IMMessage message = lstMessages.get(position);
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
            lstMessages.remove(position);
            if (position >= 1 && position < lstMessages.size() - 1) {
                if (lstMessages.get(position - 1).getType() == Constant.TYPE_TIME_HEADER
                        && lstMessages.get(position).getType() == Constant.TYPE_TIME_HEADER) {
                    lstMessages.remove(position - 1);
                }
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
            lvMessages.setTranscriptMode(ListView.TRANSCRIPT_MODE_NORMAL);
            adapter.setMessages(lstMessages);
        }

        NotifyService.deleteConversation(roomId, Constant.CHAT_TYPE_GROUP);
    }

    private void updateRoomInfo() {

    }

    private void diaLogLeaveRoom() {
        AzDialog dialog = new AzDialog(ChatRoomActivity.this);
        dialog.setContent(getString(R.string.chatsdk_content_leave_room, roomName));
        dialog.setNegative(ChatRoomActivity.this.getString(com.chatsdk.R.string.chatsdk_cancel),
                new AzDialog.BtnDialogListener() {
                    @Override
                    public void onClick() {
                    }
                });
        dialog.setPositive(ChatRoomActivity.this.getString(com.chatsdk.R.string.chatsdk_ok),
                new AzDialog.BtnDialogListener() {
                    public void onClick() {
                        Common.mSendPacketBusiness.sendRequestLeaveRoom(Common.userId, roomId);
                    }
                });
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }
}
