package com.chatsdk.view.chat;

import android.content.SharedPreferences.Editor;
import android.graphics.Rect;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnFocusChangeListener;
import android.view.View.OnTouchListener;
import android.view.ViewTreeObserver.OnGlobalLayoutListener;
import android.widget.EditText;
import android.widget.ImageView;

import com.chatsdk.AzOptions;
import com.chatsdk.R;
import com.chatsdk.activity.CusActionbarActivity;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.listener.ButtonChatListener;
import com.chatsdk.listener.ICusKeyboard.ChangeListMessageSizeListener;
import com.chatsdk.view.chat.CusKeyboardWidget.OnDrawerCloseListener;
import com.chatsdk.view.chat.CusKeyboardWidget.OnDrawerOpenListener;
import com.chatsdk.view.chat.CusKeyboardWidget.OnDrawerScrollListener;
import com.chatsdk.view.chat.CusRelativeLayout.IKeyboardChanged;

public class CusKeyboardController implements IKeyboardChanged, OnDrawerOpenListener, OnDrawerScrollListener,
        OnDrawerCloseListener, OnTouchListener {
    private String TAG = CusKeyboardController.class.getSimpleName();

    private CusActionbarActivity activity;
    private ButtonChatListener buttonChatListener;
    private ChangeListMessageSizeListener changeListMessageSizeListener;

    private View atVoice, atPhoto, atCamera, atFile, atLocation, atDraw, btnDownloadSticker, atVideo, atTask;
    private View rootView, vSticker, vAttach, vVoice, vChatbar;
    private View menuAttachMore, menuAttachEmoji;
    private View btnSend;
    private CusKeyboardWidget keyboardWidget;
    private int mChatbarHeight;
    private int mKeyboardHeight;
    private int mTopOffset;
    private int mScreenHeight;
    private int mActionbarHeight;
    private EditText etChat;

    public CusKeyboardController(CusActionbarActivity activity, CusRelativeLayout rootView,
                                 CusKeyboardWidget keyboardWidget, ButtonChatListener buttonChatListener,
                                 ChangeListMessageSizeListener changeListMessageSizeListener) {
        this.activity = activity;
        this.buttonChatListener = buttonChatListener;
        this.changeListMessageSizeListener = changeListMessageSizeListener;
        this.rootView = rootView;
        this.keyboardWidget = keyboardWidget;
        mTopOffset = Common.preferences.getInt(Constant.PREF_CHAT_TOP_OFFSET, Common.screenSize.y / 2);
        Log.i("TAG", "CREATE mTopOffset = " + mTopOffset);
        this.keyboardWidget.setTopOffset(mTopOffset);
        this.keyboardWidget.lock();
        rootView.addKeyboardStateChangedListener(this);
        registerChatbarHeightChange(rootView);
        registerKeyboardHeightChange(rootView);

        // cac view
        vChatbar = keyboardWidget.findViewById(R.id.v_chatbar);
        vSticker = keyboardWidget.findViewById(R.id.v_sticker);
        vAttach = keyboardWidget.findViewById(R.id.v_attach);
        vVoice = keyboardWidget.findViewById(R.id.v_voice);

        // menu tren chat bar
        etChat = (EditText) keyboardWidget.findViewById(R.id.et_chat);
        menuAttachEmoji = keyboardWidget.findViewById(R.id.menu_chat_attach_emoji);
        menuAttachMore = keyboardWidget.findViewById(R.id.menu_chat_attach_more);
        btnSend = keyboardWidget.findViewById(R.id.btn_send);

        // attach
        atVoice = keyboardWidget.findViewById(R.id.btn_attach_voice);
        atPhoto = keyboardWidget.findViewById(R.id.btn_attach_photo);
        atCamera = keyboardWidget.findViewById(R.id.btn_attach_camera);
        atFile = keyboardWidget.findViewById(R.id.btn_attach_file);
        atLocation = keyboardWidget.findViewById(R.id.btn_attach_location);
        atDraw = keyboardWidget.findViewById(R.id.btn_attach_draw);
        atVideo = keyboardWidget.findViewById(R.id.btn_attach_video);
        atTask = keyboardWidget.findViewById(R.id.btn_attach_task);
        btnDownloadSticker = keyboardWidget.findViewById(R.id.btn_download);

        ImageView imAttachPhoto = (ImageView) keyboardWidget.findViewById(R.id.im_attach_photo);
        ImageView imAttachCamera = (ImageView) keyboardWidget.findViewById(R.id.im_attach_camera);
        ImageView imAttachFile = (ImageView) keyboardWidget.findViewById(R.id.im_attach_file);
        ImageView imAttachLocation = (ImageView) keyboardWidget.findViewById(R.id.im_attach_location);
        ImageView imAttachVoice = (ImageView) keyboardWidget.findViewById(R.id.im_attach_voice);
        ImageView imAttachDraw = (ImageView) keyboardWidget.findViewById(R.id.im_attach_paint);
        ImageView imAttachVideo = (ImageView) keyboardWidget.findViewById(R.id.im_attach_video);
        ImageView imAttachTask = (ImageView) keyboardWidget.findViewById(R.id.im_attach_task);
        if (AzOptions.CODE_TYPE == 1) {//emma
            imAttachPhoto.setImageResource(R.drawable.emma_attach_photo);
            imAttachCamera.setImageResource(R.drawable.emma_attach_camera);
            imAttachFile.setImageResource(R.drawable.emma_attach_file);
            imAttachLocation.setImageResource(R.drawable.emma_attach_location);
            imAttachVoice.setImageResource(R.drawable.emma_attach_voice);
            imAttachDraw.setImageResource(R.drawable.emma_attach_paint);
            imAttachVideo.setImageResource(R.drawable.azstack_ic_video);
            imAttachTask.setImageResource(R.drawable.emma_attach_task);
        }

        initClick();

        etChat.setOnFocusChangeListener(new OnFocusChangeListener() {

            @Override
            public void onFocusChange(View arg0, boolean arg1) {
                CusKeyboardController.this.keyboardWidget.open();
                Utils.showSoftKeyboard(CusKeyboardController.this.activity, etChat);
            }
        });

        keyboardWidget.setOnDrawerOpenListener(this);
        keyboardWidget.setOnDrawerCloseListener(this);
        keyboardWidget.setOnDrawerScrollListener(this);

        mChatbarHeight = vChatbar.getHeight();
        mActionbarHeight = (int) activity.getResources().getDimension(R.dimen.chatsdk_actionbar_height);
        // mActionbarHeight = 0;
    }

    @Override
    public void onKeyboardShown() {
        isHiddenKeyboard = false;
        keyboardWidget.open();
        flagHiddenKeyboardByCharbar = false;
    }

    @Override
    public void onKeyboardHidden() {
        isHiddenKeyboard = true;
        if (!flagHiddenKeyboardByCharbar) {
            closeCusKeyboardFolowRootView();
        }
    }

    private void registerKeyboardHeightChange(final View rootView) {
        rootView.getViewTreeObserver().addOnGlobalLayoutListener(new OnGlobalLayoutListener() {

            @Override
            public void onGlobalLayout() {
                Rect rect = new Rect();
                rootView.getWindowVisibleDisplayFrame(rect);

                int screenHeight = rootView.getRootView().getHeight();
                int heightDifference = screenHeight - rect.bottom;

                if (heightDifference > 0 && heightDifference != mKeyboardHeight) {
                    mKeyboardHeight = heightDifference;

                    if (mKeyboardHeight > 0.15 * screenHeight) {
                        mTopOffset = rootView.getHeight() - mChatbarHeight;
                        rootView.post(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    Thread.sleep(50);
                                } catch (Exception ex) {
                                }
                                setOffsetKeyboard();// set keyboard height
                                keyboardWidget.open();
                                // change height list
                                if (keyboardWidget != null) {
                                    changeListMessageSizeListener.onChangeListMessageSize(mTopOffset + mActionbarHeight);
                                }
                            }
                        });

                        Editor editor = Common.preferences.edit();
                        editor.putInt(Constant.PREF_CHAT_TOP_OFFSET, mTopOffset + mChatbarHeight);
                        editor.commit();
                    }
                }

                if (rootView.getHeight() > 0 && mScreenHeight != rootView.getHeight()) {
                    if (keyboardWidget != null && !keyboardWidget.isOpened()) {
                        if (changeListMessageSizeListener != null) {
                            changeListMessageSizeListener.onChangeListMessageSize(rootView.getHeight() - mChatbarHeight
                                    + mActionbarHeight);
                        }
                    }
                    mScreenHeight = rootView.getHeight();
                }
            }
        });
    }

    private void registerChatbarHeightChange(final View rootView) {
        final View chatBarView = rootView.findViewById(R.id.v_chatbar);
        chatBarView.getViewTreeObserver().addOnGlobalLayoutListener(new OnGlobalLayoutListener() {

            @Override
            public void onGlobalLayout() {
                if (mChatbarHeight != chatBarView.getHeight()) {
                    int delta = chatBarView.getHeight() - mChatbarHeight;
                    mChatbarHeight = chatBarView.getHeight();
                    mTopOffset = mTopOffset - delta;

                    setOffsetKeyboard();
                    if (isOpened()) {
                        // change height list
                        changeListMessageSizeListener.onChangeListMessageSize(mTopOffset + mActionbarHeight);
                    } else {
                        changeListMessageSizeListener.onChangeListMessageSize(mScreenHeight - mChatbarHeight
                                + mActionbarHeight);
                        // changeListMessageSizeListener.onChangeListMessageSize(mTopOffset
                        // + mActionbarHeight);
                    }
                }
            }
        });
    }

    private void setOffsetKeyboard() {
        Log.i("TAG", "setOffsetKeyboard mTopOffset = " + mTopOffset);
        keyboardWidget.setTopOffset(mTopOffset);
        // int h = Common.screenSize.y - mTopOffset;
        // Log.i("TAG", "TESST=" + Utils.pxToDp(activity, h));
    }

    public boolean isOpened() {
        return keyboardWidget.isOpened();
    }

    private static final int SLIDE_OFF_CONTENT_AND_CLOSE_CUSTOM_KEYBOARD = 2;
    boolean isHidening = false;
    boolean flagHiddenKeyboardByCharbar = false;
    private boolean isHiddenKeyboard = true;

    public synchronized void hideCusKeyboardController() {
        if (isOpened() && !isHidening) {
            isHidening = true;
            hideKeyboardController();
        }
    }

    private void hideKeyboardController() {
        if (isHiddenKeyboard) {
            startContentSlidingOffAnd(SLIDE_OFF_CONTENT_AND_CLOSE_CUSTOM_KEYBOARD);
        } else {
            Utils.hideSoftKeyboardWithEditText(activity, etChat);
        }
    }

    /**
     * @param isFlag 1: Do nothing; 2: Close Custom Keyboard; 3: Show system
     *               Keyboard
     */
    private synchronized void startContentSlidingOffAnd(final int isFlag) {
        if (isFlag == SLIDE_OFF_CONTENT_AND_CLOSE_CUSTOM_KEYBOARD) {
            if (keyboardWidget != null && keyboardWidget.isOpened()) {
                removeAllViewInContainLayout();
                closeCusKeyboardFolowRootView();
            }
        }
    }

    private void closeCusKeyboardFolowRootView() {
        rootView.post(new Runnable() {
            @Override
            public void run() {
                if (keyboardWidget != null && keyboardWidget.isOpened()) {
                    try {
                        Thread.sleep(50);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                    keyboardWidget.animateClose();
                    // keyboardWidget.close();
                }
            }
        });
    }

    private void removeAllViewInContainLayout() {
        vSticker.setVisibility(View.GONE);
        vAttach.setVisibility(View.GONE);
        vVoice.setVisibility(View.GONE);
    }

    public void initClick() {
        menuAttachMore.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                flagHiddenKeyboardByCharbar = true;
                keyboardWidget.open();
                Utils.hideSoftKeyboardWithEditText(activity, etChat);
                vAttach.setVisibility(View.VISIBLE);
                vSticker.setVisibility(View.GONE);
                vVoice.setVisibility(View.GONE);
                buttonChatListener.onButtonAttachClick();
            }
        });

        menuAttachEmoji.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                flagHiddenKeyboardByCharbar = true;
                keyboardWidget.open();
                Utils.hideSoftKeyboardWithEditText(activity, etChat);
                vSticker.setVisibility(View.VISIBLE);
                vAttach.setVisibility(View.GONE);
                vVoice.setVisibility(View.GONE);
                buttonChatListener.onButtonEmojiClick();
            }
        });

        btnSend.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                buttonChatListener.onButtonSendClick();
            }
        });

        etChat.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                keyboardWidget.open();
                Utils.showSoftKeyboard(activity, etChat);
            }
        });

        atPhoto.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                buttonChatListener.onAttachPhotoClick();
            }
        });

        atCamera.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                buttonChatListener.onAttachCameraClick();
            }
        });

        atLocation.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                buttonChatListener.onAttachLocationClick();
            }
        });

        atFile.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                buttonChatListener.onAttachFileClick();
            }
        });

        atVoice.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                keyboardWidget.open();
                Utils.hideSoftKeyboardWithEditText(activity, etChat);
                vSticker.setVisibility(View.GONE);
                vAttach.setVisibility(View.GONE);
                vVoice.setVisibility(View.VISIBLE);
                buttonChatListener.onAttachVoiceClick();
            }
        });

        atDraw.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                buttonChatListener.onAttachDrawClick();
            }
        });

        btnDownloadSticker.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                buttonChatListener.onButtonDownloadStickerClick();
            }
        });

        atVideo.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                buttonChatListener.onAttachVideoClick();
            }
        });

        atTask.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                buttonChatListener.onAttachTaskClick();
            }
        });
    }

    @Override
    public void onCusKeyboardOpened(String openCode) {
        Log.i(TAG, "onCusKeyboardOpened");
        if (changeListMessageSizeListener != null) {
            changeListMessageSizeListener.onChangeListMessageSize(mTopOffset + mActionbarHeight);
        }
        isHidening = false;
    }

    @Override
    public void onCusKeyboardScrollStarted() {
    }

    @Override
    public synchronized void onCusKeyboardScrollEnded() {
        Log.i(TAG, "onCusKeyboardScrollEnded");
        flagHiddenKeyboardByCharbar = false;
    }

    @Override
    public synchronized void onCusKeyboardClosed() {
        Log.i(TAG, "onCusKeyboardClosed");
        if (changeListMessageSizeListener != null) {
            changeListMessageSizeListener.onChangeListMessageSize(mScreenHeight - mChatbarHeight + mActionbarHeight);
        }
        isHidening = true;
    }

    @Override
    public boolean onTouch(View v, MotionEvent arg1) {
        if (v.getId() == R.id.et_chat) {
            keyboardWidget.open();
            Utils.showSoftKeyboard(activity, etChat);
        }
        return false;
    }
}
