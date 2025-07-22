package com.chatsdk.activity;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Bundle;
import android.os.Handler;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.RelativeLayout.LayoutParams;
import android.widget.TextView;
import android.widget.Toast;

import com.chatsdk.AzOptions;
import com.chatsdk.ChatSdkClient;
import com.chatsdk.AzUI;
import com.chatsdk.R;
import com.chatsdk.adapter.ContactAdapter;
import com.chatsdk.adapter.ContactSelectedAdapter;
import com.chatsdk.business.AppUserManager;
import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.AnimationUtils;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.GroupUtils;
import com.chatsdk.common.Notify;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.listener.ChatSdkUserPageListener;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;
import com.chatsdk.sephiroth.widget.HListView;
import com.chatsdk.view.dialog.AzEnterNameDialog;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Zaider
 */

public class SelectContactPageActivity extends CusActionbarActivity implements ContactSelectedAdapter.OnSelectedContactClick {
    private BroadcastReceiver inviteChatGroupReceiver;// receiver report invite
    private BroadcastReceiver inviteChatBroadcastReceiver;
    private BroadcastReceiver receiverCreateGroup;
    private BroadcastReceiver listUserIdByChatSdkUserId;
    private BroadcastReceiver makeGroupNotifyReceiver;
    private BroadcastReceiver getListFriendPageReceiver;
    private BroadcastReceiver searchListFriendPageReceiver;
    private BroadcastReceiver createBoadcastReceiver;

    private static final String ACTION_GET_CONTACS = "get_contacts";
    private static final String ACTION_GET_APP_CONTACTS = "get_app_contacts";
    private static final String ACTION_SEARCH_APP_CONTACTS = "search_app_contacts";

    private View vLoadMore;
    private ListView mListView;
    private ContactAdapter mAdapter;
    private ContactSelectedAdapter selectedAdapter;
    private List<AzContact> contacts = new ArrayList<AzContact>();
    private List<AzContact> selectedContacts = new ArrayList<AzContact>();
    private List<AzContact> searchContacts = new ArrayList<AzContact>();
    private Map<Integer, AzContact> mapSelected = new LinkedHashMap<Integer, AzContact>();
    private Map<Integer, AzContact> mapInHeader = new LinkedHashMap<Integer, AzContact>();
    private Map<Integer, AzContact> mapMemberInGroup = new LinkedHashMap<Integer, AzContact>();
    private int action = Constant.ChatGroup.ACTION_CREATE_GROUP;
    private int groupIdInvite;// chi dung trong truong hop invite

    private View vLoading;
    private HListView lvSelectedContacts;
    //    private View vSearch, btnSearchBack;
    private EditText etSearchName, etSearchPosition;
    private View vNoSearch;
    private LinearLayout viewCreatePublic;
    private ImageView btnBroadcast, btnChannel;
    private RelativeLayout viewListMember;
    private View vPosition;

    private int mode;
    private boolean isLoadMore = false;
    private int page = 1;
    private int done = 0;

    private Handler handler = new Handler();
    private boolean isLoadMoreSearch = false;
    private int doneSearch;
    private int pageSearch = 1;
    private boolean isBroadcast = false;
    private boolean isChannel = false;
    private MenuItem createItem;
    private long lastTime = 0;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chatsdk_activity_select_contact_page);

        mode = getIntent().getIntExtra("mode", ContactAdapter.MODE_CHOOSE_MULTI);

        // get mapSelected
        List<AzContact> members = getIntent().getParcelableArrayListExtra("members");
        groupIdInvite = getIntent().getIntExtra(Constant.GROUP_ID, -1);
        action = getIntent().getIntExtra("action", Constant.ChatGroup.ACTION_CREATE_GROUP);
        if (members != null) {
            for (AzContact user : members) {
                if (user.getUserId() == Common.userId)
                    continue;
                AzContact contact = new AzContact();
                contact.setUserId(user.getUserId());
                contact.setName(user.getName());
                contact.setNameAscii(user.getNameAscii());
                contact.setAvatar(user.getAvatar());
                mapMemberInGroup.put(user.getUserId(), contact);
                mapMemberInGroup.remove(Common.userId); // remove me
                mapSelected.putAll(mapMemberInGroup);
            }
        }

        initActionBar();
        setComponentView();
        setViewListener();

        registerBroadcastReceiver();

        // Get app contacts
        ChatSdkUserPageListener userPageListener = ChatSdkClient.getInstance().getUserPageListener();
        if (userPageListener != null) {
            userPageListener.getListFriendPage(page);
        }
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem searchItem = menu.findItem(R.id.chatsdk_action_search);
        searchItem.setVisible(true);

        int sdkId = 0;
        AzOptions azOptions = ChatSdkClient.getInstance().getOptions();
        if (azOptions != null) {
            sdkId = azOptions.getSdkId();
        }

        if (sdkId == 0) {
            searchItem.setIcon(R.drawable.chatsdk_ic_search_white);
        } else if (sdkId == 1) {
//            searchItem.setIcon(R.drawable.chatsdk_ic_search_dark);
            searchItem.setVisible(false);
        }

        createItem = menu.findItem(R.id.chatsdk_menu_send);
        PorterDuffColorFilter filter = new PorterDuffColorFilter(AzUI.getInstance(this).getIconColor(), PorterDuff.Mode.MULTIPLY);
        createItem.getIcon().setColorFilter(filter);
        if (mode == ContactAdapter.MODE_CHOOSE_MULTI) {
            if (mapInHeader.size() > mapMemberInGroup.size()) {
                createItem.setVisible(true);
            } else {
                createItem.setVisible(false);
            }
        } else if (mode == ContactAdapter.MODE_CHOOSE_SINGLE) {
            createItem.setVisible(false);
        } else if (mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT) {
            createItem.setVisible(true);
        } else if (mode == ContactAdapter.MODE_CHOOSE_BROADCAST) {
            if (mapInHeader.size() > 1) {
                createItem.setVisible(true);
            } else {
                createItem.setVisible(false);
            }
        }
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.chatsdk_menu_send, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int menuItemId = item.getItemId();
        if (menuItemId == android.R.id.home) {
//            if (vSearch.getVisibility() == View.VISIBLE) {
//                closeLayout();
//
//                int sdkId = 0;
//                AzOptions azOptions = ChatSdkClient.getInstance().getOptions();
//                if (azOptions != null) {
//                    sdkId = azOptions.getSdkId();
//                }
//                if (sdkId == 1) {
//                    getSupportActionBar().setHomeAsUpIndicator(R.drawable.chatsdk_type_back);
//                }
//
//                if (mListView.getVisibility() == View.GONE) {
//                    mListView.setVisibility(View.VISIBLE);
//                    Animation animation4 = android.view.animation.AnimationUtils.loadAnimation(SelectContactPageActivity.this, R.anim.chatsdk_layout_up);
//                    animation4.setDuration(250);
//                    mListView.setAnimation(animation4);
//                    mListView.animate();
//                    animation4.start();
//                }
//            } else
            onBackPressed();
        } else if (menuItemId == R.id.chatsdk_menu_send) {
            if (!Utils.checkNetwork(getBaseContext())) {
                Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_no_connection));
                return true;
            }
            if (action == Constant.ChatGroup.ACTION_CREATE_GROUP) {
                if (mapInHeader != null) {
                    if (mapInHeader.size() >= 2 || action == Constant.ChatGroup.ACTION_CREATE_PUBLIC_CHAT) {
                        // hien dialog yeu cau nhap ten
                        final AzEnterNameDialog dialog = new AzEnterNameDialog(SelectContactPageActivity.this);
                        dialog.setNegative(getString(R.string.chatsdk_cancel), null);
                        String textBtn = getString(R.string.chatsdk_create_group);
//                        if (action == Constant.ChatGroup.ACTION_CREATE_PUBLIC_CHAT) {
//                            textBtn = getString(R.string.chatsdk_new_chanel);
//                        }
                        dialog.setPositive(textBtn,
                                new AzEnterNameDialog.BtnCreateGroupDialogListener() {

                                    @Override
                                    public void onClick() {
                                        List<Integer> userIds = new ArrayList<Integer>();
                                        for (AzContact contact : new ArrayList<>(mapInHeader.values())) {
                                            userIds.add(contact.getUserId());
                                        }
                                        showProgressDialog(R.string.chatsdk_create_chat_group);

                                        if (action == Constant.ChatGroup.ACTION_CREATE_PUBLIC_CHAT) {
                                            SendPacketBusiness.sendMakePublicChat(dialog.getName(), userIds);
                                        } else if (action == Constant.ChatGroup.ACTION_CREATE_GROUP) {
                                            GroupUtils.tag="";
                                            SendPacketBusiness.sendMakeChatGroup(dialog.getName(), userIds);
                                        }
                                    }
                                });
                        dialog.show();
                    } else if (mapInHeader.size() == 1) {
                        // goto chat 1-1
                        List<AzContact> contacts = new ArrayList<AzContact>(mapInHeader.values());
                        int userId = contacts.get(0).getUserId();
                        if (userId > 1) {
                            Intent intent1 = new Intent(SelectContactPageActivity.this, ChatActivity.class);
                            intent1.putExtra(Constant.USER_ID, userId);
                            startActivity(intent1);
                            finish();
                        }
                    } else if (mapInHeader.size() == 0) {
                        Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_no_selected_contact));
                    }
                }
            } else if (action == Constant.ChatGroup.ACTION_INVITE_MEMBER || action == Constant.ChatGroup.ACTION_CREATE_PUBLIC_CHAT) {
                // check invite
                if (mapInHeader.size() == mapMemberInGroup.size()) {
                    finish();
                } else {
                    // get list invite
                    Iterator<Integer> keyIterator = mapInHeader.keySet().iterator();
                    List<Integer> userIds = new ArrayList<Integer>();
                    while (keyIterator.hasNext()) {
                        Integer key = keyIterator.next();
                        if (!mapMemberInGroup.containsKey(key)) {
                            AzContact contact = mapInHeader.get(key);
                            userIds.add(contact.getUserId());
                        }
                    }

                    if (userIds.size() > 0) {
                        // send to request
                        showProgressDialog(R.string.chatsdk_loading);
                        Common.mSendPacketBusiness.sendInviteChatGroup(groupIdInvite, userIds);
                    }
                }
            } else if (action == Constant.ChatGroup.ACTION_CREATE_BROADCAST) {
                if (mapInHeader.size() >= 2) {
                    // hien dialog yeu cau nhap ten
                    final AzEnterNameDialog dialog = new AzEnterNameDialog(SelectContactPageActivity.this);
                    dialog.setTitle(R.string.chatsdk_create_broadcast);
                    dialog.setHintName(R.string.chatsdk_enter_name_broadcast);
                    dialog.setNegative(getString(R.string.chatsdk_cancel), null);
                    dialog.setPositive(getString(R.string.chatsdk_create_broadcast),
                            new AzEnterNameDialog.BtnCreateGroupDialogListener() {

                                @Override
                                public void onClick() {
                                    List<Integer> userIds = new ArrayList<Integer>();
                                    for (AzContact contact : new ArrayList<AzContact>(mapInHeader.values())) {
                                        userIds.add(contact.getUserId());
                                    }
                                    showProgressDialog(R.string.chatsdk_create_broadcast);
                                    SendPacketBusiness.sendCreateBroadcast(dialog.getName(), userIds);
                                }
                            });
                    dialog.show();
                } else if (mapInHeader.size() == 1) {
                    Toast.makeText(SelectContactPageActivity.this, R.string.chatsdk_please_select_contact, Toast.LENGTH_SHORT).show();
                }
            } else if (action == Constant.ChatGroup.ACTION_BROADCAST) {

                viewCreatePublic.setVisibility(View.GONE);
                // check invite
                if (mapInHeader.size() == mapMemberInGroup.size()) {
                    finish();
                } else {
                    // get list invite
                    Iterator<Integer> keyIterator = mapInHeader.keySet().iterator();
                    List<Integer> userIds = new ArrayList<Integer>();
                    while (keyIterator.hasNext()) {
                        Integer key = keyIterator.next();
                        if (!mapMemberInGroup.containsKey(key)) {
                            AzContact contact = mapInHeader.get(key);
                            userIds.add(contact.getUserId());
                        }
                    }

                    if (userIds.size() > 0) {
                        // send to request
                        Common.messageId += userIds.size();
                        showProgressDialog(R.string.chatsdk_loading);
                        Common.mSendPacketBusiness.sendRequestEditBroadcast(groupIdInvite, null, userIds, null, Common.messageId);
                    }
                }
            }
        }
//        else if (menuItemId == R.id.chatsdk_action_search) {
//            if (vSearch.getVisibility() == View.GONE) {
//                etSearchName.requestFocus();
////                getSupportActionBar().setTitle(R.string.chatsdk_search);
//
//                etSearchName.setText("");
//                etSearchPosition.setText("");
//                vSearch.setVisibility(View.VISIBLE);
//                getSupportActionBar().hide();
//                Animation animation1 = android.view.animation.AnimationUtils.loadAnimation(SelectContactPageActivity.this, R.anim.chatsdk_layout_open);
//                animation1.setDuration(250);
//                vSearch.setAnimation(animation1);
//                vSearch.animate();
//                animation1.start();
//
//                Handler handler = new Handler();
//                handler.postDelayed(new Runnable() {
//                    public void run() {
//                        Utils.showSoftKeyboard(SelectContactPageActivity.this, etSearchName);
//                    }
//                }, 500);
//            } else {
//                closeLayout();
//
//                int sdkId = 0;
//                AzOptions azOptions = ChatSdkClient.getInstance().getOptions();
//                if (azOptions != null) {
//                    sdkId = azOptions.getSdkId();
//                }
//                if (sdkId == 1) {
//                    getSupportActionBar().setHomeAsUpIndicator(R.drawable.chatsdk_type_back);
//                }
//
//                mListView.setVisibility(View.VISIBLE);
//                Animation animation4 = android.view.animation.AnimationUtils.loadAnimation(SelectContactPageActivity.this, R.anim.chatsdk_layout_up);
//                animation4.setDuration(250);
//                mListView.setAnimation(animation4);
//                mListView.animate();
//                animation4.start();
//            }
//        }

        return true;
    }

//    public void closeLayout() {
//        mListView.setVisibility(View.VISIBLE);
//        vSearch.setVisibility(View.GONE);
//        getSupportActionBar().show();
//        Animation animation = android.view.animation.AnimationUtils.loadAnimation(SelectContactPageActivity.this, R.anim.chatsdk_layout_close);
//        animation.setDuration(250);
//        vSearch.setAnimation(animation);
//        vSearch.animate();
//        animation.start();
//
//        Handler handler = new Handler();
//        handler.postDelayed(new Runnable() {
//            public void run() {
//                Utils.hideKeyboard(SelectContactPageActivity.this);
//            }
//        }, 500);
//
//        getContacts();
//    }

    private void initActionBar() {
        if (mode == ContactAdapter.MODE_CHOOSE_SINGLE) {
            getSupportActionBar().setTitle(R.string.chatsdk_select_contact);
        } else if (mode == ContactAdapter.MODE_CHOOSE_MULTI) {
            if (mapMemberInGroup.size() > 0) {//invite member
                getSupportActionBar().setTitle(R.string.chatsdk_add_member);
            } else {//create group
                getSupportActionBar().setTitle(R.string.chatsdk_create_group);
            }
        } else if (mode == ContactAdapter.MODE_CHOOSE_BROADCAST) {
            if (mapMemberInGroup.size() > 0) {//invite member
                getSupportActionBar().setTitle(R.string.chatsdk_add_member);
            } else {//create group
                getSupportActionBar().setTitle(R.string.chatsdk_create_broadcast);
            }
        } else if (mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT) {
            getSupportActionBar().setTitle(R.string.chatsdk_add_member);
        }
    }

    @SuppressLint("InflateParams")
    private void setComponentView() {
//        btnSearchBack = findViewById(R.id.btn_search_back);
        vNoSearch = findViewById(R.id.tv_no_search);
//        vSearch = findViewById(R.id.v_search);
        etSearchName = (EditText) findViewById(R.id.et_search_name);
        etSearchPosition = (EditText) findViewById(R.id.et_search_position);
        viewCreatePublic = (LinearLayout) findViewById(R.id.view_create_public);
        viewListMember = (RelativeLayout) findViewById(R.id.v_member);
        btnBroadcast = (ImageView) findViewById(R.id.cb_create_broadcast);
        btnChannel = (ImageView) findViewById(R.id.cb_create_chanel);

        lvSelectedContacts = (HListView) findViewById(R.id.lv_selectec_contacts);
        selectedAdapter = new ContactSelectedAdapter(this, selectedContacts);
        lvSelectedContacts.setAdapter(selectedAdapter);
        vLoading = findViewById(R.id.v_loading);
        mListView = (ListView) findViewById(R.id.lv_contacts);
        vLoadMore = findViewById(R.id.tv_load_more);
        vPosition = findViewById(R.id.v_position);

        int sdkId = 0;
        AzOptions azOptions = ChatSdkClient.getInstance().getOptions();
        if (azOptions != null) {
            sdkId = azOptions.getSdkId();
        }
        if (sdkId == 1) {
            vPosition.setVisibility(View.VISIBLE);
        } else {
            vPosition.setVisibility(View.GONE);
        }
    }

    private void setViewListener() {
//        btnSearchBack.setOnClickListener(new OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                if (vSearch.getVisibility() == View.VISIBLE) {
//                    closeLayout();
//                    int sdkId = 0;
//                    AzOptions azOptions = ChatSdkClient.getInstance().getOptions();
//                    if (azOptions != null) {
//                        sdkId = azOptions.getSdkId();
//                    }
//                    if (sdkId == 1) {
//                        getSupportActionBar().setHomeAsUpIndicator(R.drawable.chatsdk_type_back);
//                    }
//
//                    if (mListView.getVisibility() == View.GONE) {
//                        mListView.setVisibility(View.VISIBLE);
//                        Animation animation4 = android.view.animation.AnimationUtils.loadAnimation(SelectContactPageActivity.this, R.anim.chatsdk_layout_up);
//                        animation4.setDuration(250);
//                        mListView.setAnimation(animation4);
//                        mListView.animate();
//                        animation4.start();
//                    }
//                    getSupportActionBar().show();
//                }
//            }
//        });
        mListView.setOnItemClickListener(new OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int position, long arg3) {
                AzContact contact = mAdapter.get(position);
                if (mode == ContactAdapter.MODE_CHOOSE_MULTI || mode == ContactAdapter.MODE_CHOOSE_BROADCAST || mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT) {
//                    if (!mAdapter.isContactSelected(position)) {
//                        if (mapInHeader.size() >= Constant.Param.MAX_CONTACT_OF_GROUP - 1) {
//                            Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_max_50_members_in_group));
//                            return;// k lam gi ca
//                        }
//                    }
                    if (!mapMemberInGroup.containsKey(contact.getUserId())) {
                        mAdapter.selectContact(position);
                        refeshHeaderView();
                        invalidateOptionsMenu();
                    }
                } else if (mode == ContactAdapter.MODE_CHOOSE_SINGLE) {
                    if (contact.getUserId() == Common.userId) {
                        Toast.makeText(getBaseContext(),
                                getResources().getString(R.string.chatsdk_cannot_chat_yourself), Toast.LENGTH_LONG)
                                .show();
                        return;
                    }
                    ChatSdkClient.getInstance().startChat(SelectContactPageActivity.this, contact.getChatSdkUserId(), contact.getName(),
                            contact.getAvatar());
                    invalidateOptionsMenu();
                }

                if (mapInHeader.size() == 0) {
                    AnimationUtils.slideViewFromBottom(lvSelectedContacts, SelectContactPageActivity.this);
                }
            }
        });

        mListView.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView absListView, int scrollState) {
            }

            @Override
            public void onScroll(AbsListView absListView, int firstVisibleItem, int visibleItemCount, int totalItem) {
                if (firstVisibleItem > 0 && firstVisibleItem + visibleItemCount >= totalItem) {
                    if (!isSearching()) {
                        if (!isLoadMore && done == 0) {
                            isLoadMore = true;
                            vLoadMore.setVisibility(View.VISIBLE);
                            ChatSdkClient.getInstance().getUserPageListener().getListFriendPage(++page);
                        }
                    } else {
                        if (!isLoadMoreSearch && doneSearch == 0) {
                            isLoadMoreSearch = true;
                            vLoadMore.setVisibility(View.VISIBLE);
                            handler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    getSearchMember(++pageSearch);
                                }
                            }, 1000);
                        }
                    }
                }
            }
        });

        etSearchName.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    String name = etSearchName.getText().toString().trim();
                    String position = etSearchPosition.getText().toString().trim();
                    if (name.isEmpty() && position.isEmpty()) {
                        Toast.makeText(SelectContactPageActivity.this, R.string.chatsdk_invalid_text_search,
                                Toast.LENGTH_LONG).show();
                    } else {
                        if (Utils.checkNetwork(getBaseContext())) {
                            mListView.setVisibility(View.GONE);
                            getSearchMember(pageSearch);
                        } else {
                            Toast.makeText(getBaseContext(), R.string.chatsdk_no_connection, Toast.LENGTH_SHORT).show();
                        }
                    }
                    return true;
                }
                return false;
            }
        });
        etSearchPosition.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
//                    linearSearch.setVisibility(View.VISIBLE);
                    String name = etSearchName.getText().toString().trim();
                    String position = etSearchPosition.getText().toString().trim();
                    if (name.isEmpty() && position.isEmpty()) {
                        Toast.makeText(SelectContactPageActivity.this, R.string.chatsdk_invalid_text_search,
                                Toast.LENGTH_LONG).show();
                    } else {
                        if (Utils.checkNetwork(getBaseContext())) {
                            mListView.setVisibility(View.GONE);
                            getSearchMember(pageSearch);
                        } else {
                            Toast.makeText(getBaseContext(), R.string.chatsdk_no_connection, Toast.LENGTH_SHORT).show();
                        }
                    }
                    return true;
                }
                return false;
            }
        });

        etSearchName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(final Editable s) {
                final long currentTime = System.currentTimeMillis();
                lastTime = currentTime;
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (lastTime == currentTime) {
                            mListView.setVisibility(View.GONE);
                            if (s.toString().trim().length() == 0 && etSearchPosition.getText().toString().trim().length() == 0) {
                                ChatSdkUserPageListener userPageListener = ChatSdkClient.getInstance().getUserPageListener();
                                if (userPageListener != null) {
                                    contacts.clear();
                                    userPageListener.getListFriendPage(page);
                                }
                            } else {
                                getSearchMember(pageSearch);
                            }
                        }
                    }
                }, 500);
            }
        });

        etSearchPosition.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(final Editable s) {
                final long currentTime = System.currentTimeMillis();
                lastTime = currentTime;
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (lastTime == currentTime) {
                            mListView.setVisibility(View.GONE);
                            if (s.toString().trim().length() == 0 && etSearchPosition.getText().toString().trim().length() == 0) {
                                ChatSdkUserPageListener userPageListener = ChatSdkClient.getInstance().getUserPageListener();
                                if (userPageListener != null) {
                                    contacts.clear();
                                    userPageListener.getListFriendPage(page);
                                }
                            } else {
                                getSearchMember(pageSearch);
                            }
                        }
                    }
                }, 500);
            }
        });

        btnBroadcast.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                isBroadcast = true;
                isChannel = false;
                btnBroadcast.setImageDrawable(getResources().getDrawable(R.drawable.chatsdk_abc_checkbox_on));
                btnChannel.setImageDrawable(getResources().getDrawable(R.drawable.chatsdk_abc_checkbox_off));

                if (mapInHeader.size() > 0) {
                    lvSelectedContacts.setVisibility(View.VISIBLE);
                }
            }
        });
        btnChannel.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                isBroadcast = false;
                isChannel = true;
                btnBroadcast.setImageDrawable(getResources().getDrawable(R.drawable.chatsdk_abc_checkbox_off));
                btnChannel.setImageDrawable(getResources().getDrawable(R.drawable.chatsdk_abc_checkbox_on));
                if (mapInHeader.size() > 0) {
                    lvSelectedContacts.setVisibility(View.GONE);
                }
            }
        });
    }

    private void getSearchMember(int page) {
        if (pageSearch == 1) {
//            showProgressDialog(R.string.chatsdk_loading);
            searchContacts = new ArrayList<>();
        }
        if (ChatSdkClient.getInstance().getUserPageListener() != null)
            ChatSdkClient.getInstance().getUserPageListener().searchListFriendPage(page, etSearchName.getText().toString().trim(), etSearchPosition.getText().toString().trim());
    }

    @SuppressLint("InflateParams")
    private void refeshHeaderView() {
        mapSelected = mAdapter.getMapSelected();

        // lay width cua view chua list suggestion
        float sizeSuggestion = getResources().getDimension(R.dimen.chatsdk_row_size);
        if (mapSelected != null) {
            Iterator<Integer> keyIterator1 = mapInHeader.keySet().iterator();
            while (keyIterator1.hasNext()) {
                Integer key = keyIterator1.next();
                AzContact contact = mapInHeader.get(key);
                if (!mapSelected.containsKey(key)) {
                    mapInHeader.remove(key);
                    removeSelectedContact(key);
//                    if (mode == ContactAdapter.MODE_CHOOSE_MULTI || mode == ContactAdapter.MODE_CHOOSE_BROADCAST || mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT)
//                        getSupportActionBar().setSubtitle(mapInHeader.size() + "/" + (Constant.Param.MAX_CONTACT_OF_GROUP - 1));
                    return;
                }
            }

            Iterator<Integer> keyIterator2 = mapSelected.keySet().iterator();
            while (keyIterator2.hasNext()) {
                Integer key = keyIterator2.next();
                if (!mapInHeader.containsKey(key)) {
                    AzContact contact = mapSelected.get(key);
                    LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                    final View child = inflater.inflate(R.layout.chatsdk_item_suggestion, null);
                    LayoutParams paramsCell = new LayoutParams((int) sizeSuggestion, LayoutParams.MATCH_PARENT);
                    child.setLayoutParams(paramsCell);
                    child.setTag(String.valueOf(contact.getUserId()));
                    ImageView avatar = (ImageView) child.findViewById(R.id.imv_avatar);
                    Utils.displayAvatar(getBaseContext(), contact, avatar);
                    TextView tvName = (TextView) child.findViewById(R.id.tv_name);
                    String name = contact.getName();

                    tvName.setText(name);
                    mapInHeader.put(key, contact);
                    selectedContacts.add(contact);
                    if (selectedContacts.size() == 1) {
                        AnimationUtils.slideViewFromTop(lvSelectedContacts, SelectContactPageActivity.this);
                    }
                    selectedAdapter.notifyDataSetChanged();
                    lvSelectedContacts.smoothScrollToPosition(lvSelectedContacts.getCount() - 1);

                    child.setOnClickListener(new OnClickListener() {

                        @Override
                        public void onClick(View arg0) {
                            scrollListViewToView(child);
                        }
                    });
//                    if (mode == ContactAdapter.MODE_CHOOSE_MULTI || mode == ContactAdapter.MODE_CHOOSE_BROADCAST || mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT)
//                        getSupportActionBar().setSubtitle(mapInHeader.size() + "/" + (Constant.Param.MAX_CONTACT_OF_GROUP - 1));
                    return;
                }
            }
        }
//        if (mode == ContactAdapter.MODE_CHOOSE_MULTI || mode == ContactAdapter.MODE_CHOOSE_BROADCAST || mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT)
//            getSupportActionBar().setSubtitle(mapInHeader.size() + "/" + (Constant.Param.MAX_CONTACT_OF_GROUP - 1));
    }

    private void scrollListViewToView(View child) {
        try {
            final int position = getPositionOfView(child);
            if (position == -1)
                return;
            mListView.smoothScrollToPosition(position);
            mAdapter.highlightRow(position);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private int getPositionOfView(View child) {
        int userId = Integer.valueOf((String) child.getTag());
        if (searchContacts != null && searchContacts.size() > 0) {
            for (AzContact contact : searchContacts) {
                if (contact.getUserId() == userId) {
                    return searchContacts.indexOf(contact);
                }
            }
        }
        mAdapter.setContacts(contacts);
        if (contacts != null) {
            for (AzContact contact : contacts) {
                if (contact.getUserId() == userId) {
                    return contacts.indexOf(contact);
                }
            }
        }
        return -1;
    }

    private View getViewsByTag(ViewGroup root, String tag) {
        final int childCount = root.getChildCount();
        for (int i = 0; i < childCount; i++) {
            final View child = root.getChildAt(i);
            final Object tagObj = child.getTag();
            if (tagObj != null && tagObj.equals(tag)) {
                return child;
            }
        }
        return null;
    }

//    @Override
//    public void onResume() {
//        super.onResume();
//        registerBroadcastReceiver();
//    }
//
//    @Override
//    public void onPause() {
//        super.onPause();
//        unRegisterBroadcastReceiver();
//    }

    @Override
    public void onDestroy() {
        unRegisterBroadcastReceiver();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        finish();
    }

    // get my contact
    private void getContacts() {
        Object[] params = new Object[1];
        params[0] = ACTION_GET_CONTACS;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    private void doGetContacts() {
    }

    private void doneGetContacts() {
        if (!isSearching()) {
            AzContact contactChatSdk = null;
            for (AzContact contact : contacts) {
                if (contact.getUserId() == Constant.SERVICE_ID) {
                    contactChatSdk = contact;
                    break;
                }
            }
            if (contactChatSdk != null)
                contacts.remove(contactChatSdk);

            Utils.addContactHeader(contacts);

            if (mAdapter == null) {
                mAdapter = new ContactAdapter(this, contacts, mode);
                mAdapter.setMapMemberInGroup(mapMemberInGroup);
                mListView.setAdapter(mAdapter);
            } else {
                mAdapter.setContacts(contacts);
            }
            for (int i = 0; i < mapMemberInGroup.size(); i++) {
                refeshHeaderView();
            }
            vLoading.setVisibility(View.GONE);
            mListView.setVisibility(View.VISIBLE);
            vNoSearch.setVisibility(View.GONE);
        } else {
            AzContact contactChatSdk = null;
            for (AzContact contact : searchContacts) {
                if (contact.getUserId() == Constant.SERVICE_ID) {
                    contactChatSdk = contact;
                    break;
                }
            }
            if (contactChatSdk != null)
                searchContacts.remove(contactChatSdk);

            Utils.addContactHeader(searchContacts);

            if (mAdapter == null) {
                mAdapter = new ContactAdapter(this, searchContacts, mode);
                mAdapter.setMapMemberInGroup(mapMemberInGroup);
                mListView.setAdapter(mAdapter);
            } else {
                mAdapter.setContacts(searchContacts);
            }
            for (int i = 0; i < mapMemberInGroup.size(); i++) {
                refeshHeaderView();
            }
            vLoadMore.setVisibility(View.GONE);

            if (searchContacts.size() > 0) {
                mListView.setVisibility(View.VISIBLE);
                vNoSearch.setVisibility(View.GONE);
            } else {
                mListView.setVisibility(View.GONE);
                vNoSearch.setVisibility(View.VISIBLE);
            }
        }
    }

    private void getAppContacts(List<AzContact> rawContacts) {
        Object[] params = new Object[2];
        params[0] = ACTION_GET_APP_CONTACTS;
        params[1] = rawContacts;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    List<AzContact> contacts2 = new ArrayList<>();

    private int doGetAppContacts(List<AzContact> rawContacts) {
        contacts2 = new ArrayList<>();
        JSONArray jsonArray = new JSONArray();
        for (AzContact contact : rawContacts) {
            if (contact.getUserId() == Common.userId || contact.getChatSdkUserId().equals(ChatSdkClient.getInstance().getChatSdkUserId()))
                continue;
            AzContact contact2 = UserManager.getInstance().getContactByChatSdkUserId(contact.getChatSdkUserId());
            if (contact2 == null) {
                AppUserManager.getInstance().add(contact);
                jsonArray.put(contact.getChatSdkUserId());
            } else {
                contact.setUserId(contact2.getUserId());
                contacts2.add(contact);
            }
        }

        if (jsonArray.length() > 0) {
            Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERNAME);
            packet.setField("purpose", Constant.GET_USER_INFO_TO_LIST_CONTACT);
            packet.setField("appId", ChatSdkClient.getAppId());
            packet.setField("usernameList", jsonArray);
            PacketSenderThread.getInstance().send(packet);
        }
        return jsonArray.length();
    }

    private void doneGetAppContacts(int numContacts) {
        contacts.addAll(contacts2);
        if (mAdapter == null) {
            mAdapter = new ContactAdapter(this, contacts, mode);
            mAdapter.setMapMemberInGroup(mapMemberInGroup);
            mListView.setAdapter(mAdapter);
        } else {
            mAdapter.setContacts(contacts);
        }
        for (int i = 0; i < mapMemberInGroup.size(); i++) {
            refeshHeaderView();
        }
        vLoading.setVisibility(View.GONE);
        if (numContacts == 0) {
            getContacts();
        }
    }

    private void searchAppContacts(List<AzContact> rawContacts) {
        Object[] params = new Object[2];
        params[0] = ACTION_SEARCH_APP_CONTACTS;
        params[1] = rawContacts;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    List<AzContact> contacts3 = new ArrayList<>();

    private int doSearchAppContacts(List<AzContact> rawContacts) {
        contacts3 = new ArrayList<>();
        JSONArray jsonArray = new JSONArray();
        for (AzContact contact : rawContacts) {
            if (contact.getUserId() == Common.userId || contact.getChatSdkUserId().equals(ChatSdkClient.getInstance().getChatSdkUserId()))
                continue;
            AzContact contact2 = UserManager.getInstance().getContactByChatSdkUserId(contact.getChatSdkUserId());
            if (contact2 == null) {
                AppUserManager.getInstance().add(contact);
                jsonArray.put(contact.getChatSdkUserId());
            } else {
                contact.setUserId(contact2.getUserId());
                contacts3.add(contact);
            }
        }

        if (jsonArray.length() > 0) {
            Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERNAME);
            packet.setField("purpose", Constant.GET_USER_INFO_TO_LIST_CONTACT);
            packet.setField("appId", ChatSdkClient.getAppId());
            packet.setField("usernameList", jsonArray);
            PacketSenderThread.getInstance().send(packet);
        }
        return jsonArray.length();
    }

    private void doneSearchAppContacts(int numContacts) {
        searchContacts.addAll(contacts3);
        if (mAdapter == null) {
            mAdapter = new ContactAdapter(this, searchContacts, mode);
            mAdapter.setMapMemberInGroup(mapMemberInGroup);
            mListView.setAdapter(mAdapter);
        } else {
            mAdapter.setContacts(searchContacts);
        }
        for (int i = 0; i < mapMemberInGroup.size(); i++) {
            refeshHeaderView();
        }
        mListView.setVisibility(View.VISIBLE);
        vLoadMore.setVisibility(View.GONE);
        if (searchContacts.size() > 0) {
            mListView.setVisibility(View.VISIBLE);
            vNoSearch.setVisibility(View.GONE);
        } else {
            mListView.setVisibility(View.GONE);
            vNoSearch.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void start() {
    }

    @Override
    public void doWork(Object... params) {
        String action = (String) params[0];
        if (action.equals(ACTION_GET_CONTACS)) {
            doGetContacts();
        } else if (action.equals(ACTION_GET_APP_CONTACTS)) {
            params[1] = doGetAppContacts((List<AzContact>) params[1]);
        } else if (action.equals(ACTION_SEARCH_APP_CONTACTS)) {
            params[1] = doSearchAppContacts((List<AzContact>) params[1]);
        }
    }

    @Override
    public void end(Object[] params) {
        String action = (String) params[0];
        if (action.equals(ACTION_GET_CONTACS)) {
            doneGetContacts();
        } else if (action.equals(ACTION_GET_APP_CONTACTS)) {
            doneGetAppContacts((Integer) params[1]);
        } else if (action.equals(ACTION_SEARCH_APP_CONTACTS)) {
            doneSearchAppContacts((Integer) params[1]);
        }
    }

    private void registerBroadcastReceiver() {
        IntentFilter filter1 = new IntentFilter(Notify.INVITE_CHAT_GROUP.getValue());
        inviteChatGroupReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context arg0, Intent data) {
                // TODO: 13/02/2017  
                finish();
                Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_add_member_success));
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(inviteChatGroupReceiver, filter1);

        IntentFilter filter2 = new IntentFilter(Notify.MAKE_NEW_GROUP.getValue());
        receiverCreateGroup = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                int r = intent.getIntExtra(Constant.RESULT, 0);
                if (r == Constant.ChatGroup.Create.RESULT_NEW_GROUP) {
//                    Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_create_new_group_successfully));
                    int groupId = intent.getIntExtra(Constant.GROUP_ID, -1);
                    if (groupId > 0) {
                        // goto chat
                        Intent intent1 = new Intent(getBaseContext(), ChatGroupActivity.class);
                        intent1.putExtra(Constant.USER_ID, groupId);
                        startActivity(intent1);
                        finish();
                    }
                } else if (r == Constant.ChatGroup.Create.RESULT_EXIST_GROUP) {
//                    Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_create_exist_group_successfully));
                    int groupId = intent.getIntExtra(Constant.GROUP_ID, -1);
                    if (groupId > 0) {
                        // goto chat
                        Intent intent1 = new Intent(getBaseContext(), ChatGroupActivity.class);
                        intent1.putExtra(Constant.USER_ID, groupId);
                        startActivity(intent1);
                        finish();
                    }
                } else {
                    Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_error));
                }
                dismissProgressDialog();
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(receiverCreateGroup, filter2);

        IntentFilter filter3 = new IntentFilter(Notify.LIST_USER_ID_BY_USER_NAME.getValue());
        listUserIdByChatSdkUserId = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                List<AzContact> contacts2 = intent.getParcelableArrayListExtra("contacts");
                if (!isSearching()) {
                    contacts.addAll(contacts2);
                    getContacts();
                } else {
                    searchContacts.addAll(contacts2);
                    getContacts();
                }
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(listUserIdByChatSdkUserId, filter3);

        IntentFilter filter4 = new IntentFilter(Notify.MAKE_CHAT_GROUP_NOTIFICATION.getValue());
        makeGroupNotifyReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                dismissProgressDialog();
                int groupId = intent.getIntExtra(Constant.GROUP_ID, 0);
                Intent newIntent = new Intent(SelectContactPageActivity.this, ChatGroupActivity.class);
                newIntent.putExtra(Constant.USER_ID, groupId);
                startActivity(newIntent);
                finish();
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(makeGroupNotifyReceiver, filter4);

        IntentFilter filter5 = new IntentFilter(Notify.GET_LIST_FRIEND_PAGE.getValue());
        getListFriendPageReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                done = intent.getIntExtra("done", 0);
                vLoadMore.setVisibility(View.GONE);
                isLoadMore = false;
                List<AzContact> contacts2 = intent.getParcelableArrayListExtra("contacts");
                if (contacts2 != null && contacts2.size() > 0) {
                    getAppContacts(contacts2);
                }
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(getListFriendPageReceiver, filter5);

        IntentFilter filter6 = new IntentFilter(Notify.SEARCH_LIST_FRIEND_PAGE.getValue());
        searchListFriendPageReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
//                dismissProgressDialog();
                doneSearch = intent.getIntExtra("done", 0);
                vLoadMore.setVisibility(View.GONE);
                isLoadMoreSearch = false;
                List<AzContact> contacts2 = intent.getParcelableArrayListExtra("contacts");
                searchAppContacts(contacts2);
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(searchListFriendPageReceiver, filter6);

        IntentFilter filter7 = new IntentFilter(Notify.CREATE_BROADCAST.getValue());
        createBoadcastReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                int r = intent.getIntExtra(Constant.RESULT, -1);
                if (r == 0) {
//                    Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_create_new_group_successfully));
                    int broadcastId = intent.getIntExtra(Constant.BROADCAST_ID, -1);
                    if (broadcastId > 0) {
                        // goto chat
                        Intent intent1 = new Intent(getBaseContext(), ChatBroadcastActivity.class);
                        intent1.putExtra(Constant.USER_ID, broadcastId);
                        intent1.putExtra("mode", ContactAdapter.MODE_CHOOSE_BROADCAST);
                        startActivity(intent1);
                        finish();
                    }
                } else {
                    Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_error));
                }
                dismissProgressDialog();
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(createBoadcastReceiver, filter7);

        IntentFilter filter8 = new IntentFilter(Notify.ADD_MEMBER_BROADCAST.getValue());
        inviteChatBroadcastReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context arg0, Intent data) {
                // TODO: 13/02/2017
                finish();
                Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_add_member_success));
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(inviteChatBroadcastReceiver, filter8);
    }

    private void unRegisterBroadcastReceiver() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(inviteChatGroupReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(receiverCreateGroup);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(listUserIdByChatSdkUserId);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(makeGroupNotifyReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(getListFriendPageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(searchListFriendPageReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(createBoadcastReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(inviteChatBroadcastReceiver);
    }

    @Override
    public void onSelectedContactClick(int userId, int selectedPos) {
        if (selectedPos == selectedAdapter.getSelectedPos()) {
            selectedAdapter.setSelectedPos(-1);
            selectedAdapter.notifyDataSetChanged();

            mAdapter.removeHighLight();
            mAdapter.notifyDataSetChanged();
        } else {
            // hight light selected contact
            selectedAdapter.setSelectedPos(selectedPos);
            selectedAdapter.notifyDataSetChanged();

            int position = -1;
            for (int i = 0; i < contacts.size(); i++) {
                if (userId == contacts.get(i).getUserId()) {
                    position = i;
                    break;
                }
            }

            if (position >= 0) {
                mAdapter.highlightRow(position);
                mListView.smoothScrollToPosition(position);
            }
        }
    }

    private void removeSelectedContact(int userId) {
        for (int i = 0; i < selectedContacts.size(); i++) {
            if (userId == selectedContacts.get(i).getUserId()) {
                selectedContacts.remove(i);
                selectedAdapter.setSelectedPos(-1);
                selectedAdapter.notifyDataSetChanged();
                break;
            }
        }
    }

    private boolean isSearching() {
        if (etSearchName.getText().toString().trim().length() > 0 || etSearchPosition.getText().toString().trim().length() > 0) {
            return true;
        } else {
            return false;
        }
    }
}
