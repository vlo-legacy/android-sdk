package com.chatsdk.activity;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Bundle;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RelativeLayout.LayoutParams;
import android.widget.TextView;
import android.widget.Toast;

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

public class SelectContactChatGroupActivity extends CusActionbarActivity implements ContactSelectedAdapter.OnSelectedContactClick {
    private BroadcastReceiver inviteChatGroupReceiver;// receiver report invite
    private BroadcastReceiver receiverCreateGroup;
    private BroadcastReceiver listUserIdByChatSdkUserId;
    private BroadcastReceiver makeGroupNotifyReceiver;

    private static final String ACTION_GET_CONTACS = "get_contacts";
    private static final String ACTION_GET_APP_CONTACTS = "get_app_contacts";

    private ListView mListView;
    private ContactAdapter mAdapter;
    private ContactSelectedAdapter selectedAdapter;
    private EditText etSearch;
    private List<AzContact> contacts = new ArrayList<AzContact>();
    private List<AzContact> selectedContacts = new ArrayList<AzContact>();
    private List<AzContact> rawContacts = new ArrayList<AzContact>();
    private List<AzContact> searchContacts = new ArrayList<AzContact>();
    private Map<Integer, AzContact> mapContacts = new LinkedHashMap<Integer, AzContact>();
    private Map<Integer, AzContact> mapSelected = new LinkedHashMap<Integer, AzContact>();
    private Map<Integer, AzContact> mapInHeader = new LinkedHashMap<Integer, AzContact>();
    private Map<Integer, AzContact> mapMemberInGroup = new LinkedHashMap<Integer, AzContact>();
    private int action = Constant.ChatGroup.ACTION_CREATE_GROUP;
    private int groupIdInvite;// chi dung trong truong hop invite

    private View vLoading;
    private HListView lvSelectedContacts;

    private int mode;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chatsdk_activity_choose_multi_contacts);

        mode = getIntent().getIntExtra("mode", ContactAdapter.MODE_CHOOSE_MULTI);

        // get mapSelected
//        rawContacts = Utils.getListContactFromApp();
        List<AzContact> members = getIntent().getParcelableArrayListExtra("members");
        groupIdInvite = getIntent().getIntExtra(Constant.GROUP_ID, -1);
        action = getIntent().getIntExtra(Constant.ACTION, Constant.ChatGroup.ACTION_CREATE_GROUP);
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

        // Get app contacts
        getAppContacts();
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem createItem = menu.findItem(R.id.chatsdk_menu_send);
        PorterDuffColorFilter filter = new PorterDuffColorFilter(AzUI.getInstance(this).getIconColor(), PorterDuff.Mode.MULTIPLY);
        createItem.getIcon().setColorFilter(filter);
        if (mode != ContactAdapter.MODE_CHOOSE_SINGLE) {
            if (mapInHeader.size() > 0) {
                createItem.setVisible(true);
            } else {
                createItem.setVisible(false);
            }
        } else if (mode == ContactAdapter.MODE_CHOOSE_SINGLE) {
            createItem.setVisible(false);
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
            onBackPressed();
        } else if (menuItemId == R.id.chatsdk_menu_send) {
            if (!Utils.checkNetwork(getBaseContext())) {
                Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_no_connection));
                return true;
            }
            if (action == Constant.ChatGroup.ACTION_CREATE_GROUP) {
                if (mapInHeader != null) {
                    if (mapInHeader.size() >= 2) {
                        // hien dialog yeu cau nhap ten
                        final AzEnterNameDialog dialog = new AzEnterNameDialog(SelectContactChatGroupActivity.this);
                        dialog.setNegative(getString(R.string.chatsdk_cancel), null);
                        dialog.setPositive(getString(R.string.chatsdk_create_group),
                                new AzEnterNameDialog.BtnCreateGroupDialogListener() {

                                    @Override
                                    public void onClick() {
                                        List<Integer> userIds = new ArrayList<Integer>();
                                        for (AzContact contact : new ArrayList<AzContact>(mapInHeader.values())) {
                                            userIds.add(contact.getUserId());
                                        }
                                        showProgressDialog(R.string.chatsdk_create_chat_group);
                                        GroupUtils.tag="";
                                        SendPacketBusiness.sendMakeChatGroup(dialog.getName(), userIds);
                                    }
                                });
                        dialog.show();
                    } else if (mapInHeader.size() == 1) {
                        // goto chat 1-1
                        List<AzContact> contacts = new ArrayList<AzContact>(mapInHeader.values());
                        int userId = contacts.get(0).getUserId();
                        if (userId > 1) {
                            Intent intent1 = new Intent(SelectContactChatGroupActivity.this, ChatActivity.class);
                            intent1.putExtra(Constant.USER_ID, userId);
                            startActivity(intent1);
                            finish();
                        }
                    } else if (mapInHeader.size() == 0) {
                        Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_no_selected_contact));
                    }
                }
            } else if (action == Constant.ChatGroup.ACTION_INVITE_MEMBER) {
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
            }
        }

        return true;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        boolean ret = super.dispatchTouchEvent(event);
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            int[] scoord = new int[2];
            etSearch.getLocationOnScreen(scoord);
            if (!(event.getX() > scoord[0] && event.getX() < scoord[0] + etSearch.getWidth()
                    && event.getY() > scoord[1] && event.getY() < scoord[1] + etSearch.getHeight())) {
                Utils.hideKeyboard(SelectContactChatGroupActivity.this);
            }
        }
        if (mAdapter != null)
            mAdapter.removeHighLight();
        return ret;
    }

    private void initActionBar() {
        if (mode == ContactAdapter.MODE_CHOOSE_SINGLE) {
            getSupportActionBar().setTitle(R.string.chatsdk_select_contact);
        } else {
            if (mapMemberInGroup.size() > 0) {//invite member
                getSupportActionBar().setTitle(R.string.chatsdk_invited_members);
            } else {//create group
                getSupportActionBar().setTitle(R.string.chatsdk_create_group);
            }
        }
    }

    @SuppressLint("InflateParams")
    private void setComponentView() {
        lvSelectedContacts = (HListView) findViewById(R.id.lv_selectec_contacts);
        selectedAdapter = new ContactSelectedAdapter(this, selectedContacts);
        lvSelectedContacts.setAdapter(selectedAdapter);
        etSearch = (EditText) findViewById(R.id.et_search);
        vLoading = findViewById(R.id.v_loading);
        mListView = (ListView) findViewById(R.id.lv_contacts);
        getSupportActionBar().setSubtitle(mapInHeader.size() + "/" + (Constant.Param.MAX_CONTACT_OF_GROUP - 1));
    }

    private void setViewListener() {
        mListView.setOnItemClickListener(new OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int position, long arg3) {
                AzContact contact = mAdapter.get(position);
                if (mode == ContactAdapter.MODE_CHOOSE_MULTI) {
                    if (!mAdapter.isContactSelected(position)) {
                        if (mapInHeader.size() >= Constant.Param.MAX_CONTACT_OF_GROUP - 1) {
                            Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_max_50_members_in_group));
                            return;// k lam gi ca
                        }
                    }
                    if (!mapMemberInGroup.containsKey(contact.getUserId())) {
                        mAdapter.selectContact(position);
                        refeshHeaderView();
                    }
                } else if (mode == ContactAdapter.MODE_CHOOSE_SINGLE) {
                    if (contact.getUserId() == Common.userId) {
                        Toast.makeText(getBaseContext(),
                                getResources().getString(R.string.chatsdk_cannot_chat_yourself), Toast.LENGTH_LONG)
                                .show();
                        return;
                    }
                    ChatSdkClient.getInstance().startChat(SelectContactChatGroupActivity.this, contact.getChatSdkUserId(), contact.getName(),
                            contact.getAvatar());
                }
                invalidateOptionsMenu();
                if (mapInHeader.size() == 0) {
                    AnimationUtils.slideViewFromBottom(lvSelectedContacts, SelectContactChatGroupActivity.this);
                }
                if (etSearch.getText().toString().trim().length() > 0) {
                    etSearch.setText("");
                }
            }
        });

        etSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String newText = etSearch.getText().toString();
                if (newText.length() == 0) {
                    searchContacts.clear();
                    mAdapter.setContacts(contacts);
                } else {
                    searchContacts = Utils.findContactByName(contacts, newText.trim());
                    Utils.addContactHeader(searchContacts);
                    mAdapter.setContacts(searchContacts);
                }
            }
        });
    }

    @SuppressLint("InflateParams")
    private void refeshHeaderView() {
        mapSelected = mAdapter.getMapSelected();
        // lay width cua view chua list suggestion
        int numContactDisplay = 0;// so contact hien thi tren vSuggestion
        float sizeSuggestion = getResources().getDimension(R.dimen.chatsdk_row_size);
        numContactDisplay = (int) (Common.screenSize.x / sizeSuggestion);
        sizeSuggestion = Common.screenSize.x / numContactDisplay;

        if (mapSelected != null) {
            if (mapSelected.size() < numContactDisplay)
                numContactDisplay = mapSelected.size();

            Iterator<Integer> keyIterator1 = mapInHeader.keySet().iterator();
            while (keyIterator1.hasNext()) {
                Integer key = keyIterator1.next();
                AzContact contact = mapInHeader.get(key);
                if (!mapSelected.containsKey(key)) {
                    mapInHeader.remove(key);
                    removeSelectedContact(key);
                    getSupportActionBar().setSubtitle(mapInHeader.size() + "/" + (Constant.Param.MAX_CONTACT_OF_GROUP - 1));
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
                        AnimationUtils.slideViewFromTop(lvSelectedContacts, SelectContactChatGroupActivity.this);
                    }
                    selectedAdapter.notifyDataSetChanged();
                    lvSelectedContacts.smoothScrollToPosition(lvSelectedContacts.getCount() - 1);

                    child.setOnClickListener(new OnClickListener() {

                        @Override
                        public void onClick(View arg0) {
                            scrollListViewToView(child);
                        }
                    });

                    getSupportActionBar().setSubtitle(mapInHeader.size() + "/" + (Constant.Param.MAX_CONTACT_OF_GROUP - 1));
                    return;
                }
            }
        }
        getSupportActionBar().setSubtitle(mapInHeader.size() + "/" + (Constant.Param.MAX_CONTACT_OF_GROUP - 1));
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

    @Override
    public void onResume() {
        super.onResume();
        registerBroadcastReceiver();
    }

    @Override
    public void onPause() {
        super.onPause();
        unRegisterBroadcastReceiver();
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
        // do nothing
    }

    private void doneGetContacts() {
        AzContact contactChatSdk = null;
        for (AzContact contact : contacts) {
            if (contact.getUserId() == Constant.SERVICE_ID) {
                contactChatSdk = contact;
                continue;
            } else {
                mapContacts.put(contact.getUserId(), contact);
            }
        }
        if (contactChatSdk != null)
            contacts.remove(contactChatSdk);

        Utils.addContactHeader(contacts);

        mAdapter = new ContactAdapter(this, contacts, mode);
        mAdapter.setMapMemberInGroup(mapMemberInGroup);
        mListView.setAdapter(mAdapter);
        for (int i = 0; i < mapMemberInGroup.size(); i++) {
            refeshHeaderView();
        }

        vLoading.setVisibility(View.GONE);
    }

    private void getAppContacts() {
        Object[] params = new Object[2];
        params[0] = ACTION_GET_APP_CONTACTS;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    private int doGetAppContacts() {
        rawContacts = Utils.getListContactFromApp();

        JSONArray jsonArray = new JSONArray();
        for (AzContact contact : rawContacts) {
            AzContact contact2 = UserManager.getInstance().getContactByChatSdkUserId(contact.getChatSdkUserId());
            if (contact2 == null) {
                AppUserManager.getInstance().add(contact);
                jsonArray.put(contact.getChatSdkUserId());
            } else {
                contact.setUserId(contact2.getUserId());
                contacts.add(contact);
            }
        }

        Packet packet = new Packet(ServiceType.LIST_USERINFO_BY_USERNAME);
        packet.setField("purpose", Constant.GET_USER_INFO_TO_LIST_CONTACT);
        packet.setField("appId", ChatSdkClient.getAppId());
        packet.setField("usernameList", jsonArray);
        PacketSenderThread.getInstance().send(packet);
        return jsonArray.length();
    }

    private void doneGetAppContacts(int numContacts) {
        mAdapter = new ContactAdapter(this, contacts, mode);
        mAdapter.setMapMemberInGroup(mapMemberInGroup);
        mListView.setAdapter(mAdapter);
        for (int i = 0; i < mapMemberInGroup.size(); i++) {
            refeshHeaderView();
        }
        vLoading.setVisibility(View.GONE);
        if (numContacts == 0) {
            getContacts();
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
            params[1] = doGetAppContacts();
        }
    }

    @Override
    public void end(Object[] params) {
        String action = (String) params[0];
        if (action.equals(ACTION_GET_CONTACS)) {
            doneGetContacts();
        } else if (action.equals(ACTION_GET_APP_CONTACTS)) {
            doneGetAppContacts((Integer) params[1]);
        }
    }

    private void registerBroadcastReceiver() {
        IntentFilter filter1 = new IntentFilter(Notify.INVITE_CHAT_GROUP.getValue());
        inviteChatGroupReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context arg0, Intent data) {
                finish();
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
                contacts.addAll(contacts2);
                getContacts();
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(listUserIdByChatSdkUserId, filter3);

        IntentFilter filter4 = new IntentFilter(Notify.MAKE_CHAT_GROUP_NOTIFICATION.getValue());
        makeGroupNotifyReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                dismissProgressDialog();
                int groupId = intent.getIntExtra(Constant.GROUP_ID, 0);
                Intent newIntent = new Intent(SelectContactChatGroupActivity.this, ChatGroupActivity.class);
                newIntent.putExtra(Constant.USER_ID, groupId);
                startActivity(newIntent);
                finish();
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(makeGroupNotifyReceiver, filter4);
    }

    private void unRegisterBroadcastReceiver() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(inviteChatGroupReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(receiverCreateGroup);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(listUserIdByChatSdkUserId);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(makeGroupNotifyReceiver);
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
}
