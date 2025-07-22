package com.chatsdk.activity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.appcompat.app.AlertDialog;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.chatsdk.AzOptions;
import com.chatsdk.ChatSdkClient;
import com.chatsdk.ChatSdkConfig;
import com.chatsdk.AzUI;
import com.chatsdk.R;
import com.chatsdk.adapter.ContactAdapter;
import com.chatsdk.adapter.GroupMemberAdapter;
import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Notify;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Group;
import com.chatsdk.listener.ChatSdkGroupListener;
import com.chatsdk.view.ExpandableHeightListView;
import com.chatsdk.view.dialog.AzEnterNameDialog;
import com.chatsdk.view.dialog.AzEnterNameDialog.BtnCreateGroupDialogListener;

import java.util.ArrayList;
import java.util.List;

public class GroupInfoActivity extends CusActionbarActivity {
    private static final int REQUEST_INVITE_FRIEND = 7;
    private static final int REQUEST_CHOOSE_NEW_ADMIN = 8;

    private BroadcastReceiver getGroupInfoReceiver;
    private BroadcastReceiver presenceReceiver;
    private BroadcastReceiver deleteMemberFromGroupReceiver;
    private BroadcastReceiver renameChatGroup;
    private BroadcastReceiver renameChatBroadcast;
    private BroadcastReceiver renameChatGroupNotify;
    private BroadcastReceiver removeMemberBroadcasrReceiver;
    private BroadcastReceiver inviteChatGroupNotify;

    private ExpandableHeightListView lvMember;
    private ImageView imvAvatar;
    private TextView tvName;
    private TextView tvNumMember;
    private View btnEditName;
    private TextView btnMessage, btnAddMember, btnLeaveGroup;
    private View vInfo;
//    private MenuItem menuEditName;

    private GroupMemberAdapter mAdapter;
    private Group mGroup;
    private int groupId;
    private int mode;
    private List<AzContact> users = new ArrayList<AzContact>();

    private final String ACTION_GET_GROUP_INFO = "get_group_info";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (AzOptions.CODE_TYPE == 0) {
            setContentView(R.layout.chatsdk_activity_group_info);
            getSupportActionBar().setBackgroundDrawable(new ColorDrawable(0xff3598DC));
        } else if (AzOptions.CODE_TYPE == 1) {
            setContentView(R.layout.emma_activity_group_info);
            getSupportActionBar().setBackgroundDrawable(new ColorDrawable(AzUI.getInstance(this).getHeaderColor()));
        }
        groupId = getIntent().getIntExtra("userId", 0);
        mode = getIntent().getIntExtra(Constant.MODE, -1);

        if (mode == ContactAdapter.MODE_CHOOSE_BROADCAST) {
            getSupportActionBar().setTitle(R.string.chatsdk_broadcast_info_menu);
        } else if (mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT) {
            getSupportActionBar().setTitle(R.string.chatsdk_channel_info);
        } else {
            getSupportActionBar().setTitle(R.string.chatsdk_group_info_menu);
        }

        setComponentView();
        setListenerView();
    }

    @Override
    public void onResume() {
        super.onResume();
        registerBroadcastReceiver();
        getGroupData();
        // send request to server to update info
        Common.mSendPacketBusiness.getGroupInfoFromServer(groupId);

        Utils.hideKeyboard(GroupInfoActivity.this);
    }

    @Override
    public void onPause() {
        super.onPause();
        unRegisterBroadcastReceiver();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case REQUEST_CHOOSE_NEW_ADMIN: {
                    int newAdminId = data.getIntExtra(Constant.USER_ID, -1);
                    if (newAdminId > 1) {
                        doLeaveGroup(newAdminId);
                    }
                }
                break;
                default:
                    break;
            }
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem menuEditName = menu.findItem(R.id.action_edit);
        if (mGroup != null && mGroup.getAdminId() == Common.userId) {
            menuEditName.setVisible(true);
        } else {

        }
        return super.onPrepareOptionsMenu(menu);
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_edit, menu);

        return super.onCreateOptionsMenu(menu);

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int menuItemId = item.getItemId();
        if (menuItemId == android.R.id.home) {
            onBackPressed();
        } else if (menuItemId == R.id.action_edit) {
            actionRename();
        }
        return true;
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater()
                .inflate(R.menu.chatsdk_menu_context_group_info, menu);
    }

    private void setComponentView() {
        vInfo = findViewById(R.id.v_info);
        lvMember = (ExpandableHeightListView) findViewById(R.id.lv_member);
        lvMember.setExpanded(true);
        imvAvatar = (ImageView) findViewById(R.id.imv_avatar);
        tvName = (TextView) findViewById(R.id.tv_name);
        tvNumMember = (TextView) findViewById(R.id.tv_num_member);
        btnMessage = (TextView) findViewById(R.id.btn_message);
        btnEditName = findViewById(R.id.btn_edit);
        btnAddMember = (TextView) findViewById(R.id.btn_add_member);
        btnLeaveGroup = (TextView) findViewById(R.id.btn_leave_group);
        if (mode == ContactAdapter.MODE_CHOOSE_BROADCAST) {
            btnLeaveGroup.setVisibility(View.GONE);
            btnLeaveGroup.setText(getString(R.string.chatsdk_btn_delete_broadcast));
        } else if (mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT) {
            btnLeaveGroup.setText(getString(R.string.chatsdk_leave_channel));
        } else {
            btnLeaveGroup.setText(getString(R.string.chatsdk_leave_group_menu));
        }
    }

    private void setListenerView() {
        lvMember.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> adapterView, View view, int position, long l) {
                final AzContact user = mAdapter.get(position);
                if (mode == ContactAdapter.MODE_CHOOSE_BROADCAST) {
                    if (user.getUserId() == Common.userId || !mGroup.isContainMe()) {
                        return false;
                    }
                    dialogRemoveMember(getString(R.string.chatsdk_remove_from_broadcast),
                            getString(R.string.chatsdk_delete_member_broadcast_confirm), user);
                } else if (mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT) {
                    if (user.getUserId() == Common.userId || !mGroup.isContainMe() || mGroup.getAdminId() != Common.userId) {
                        return false;
                    }
                    dialogRemoveMember(getString(R.string.chatsdk_remove_from_channel),
                            getString(R.string.chatsdk_delete_member_channel), user);
                } else {
                    if (user.getUserId() == Common.userId || !mGroup.isContainMe() || mGroup.getAdminId() != Common.userId) {
                        return false;
                    }
                    dialogRemoveMember(getString(R.string.chatsdk_remove_from_group),
                            getString(R.string.chatsdk_delete_member_confirm), user);
                }
                return true;
            }
        });
        lvMember.setOnItemClickListener(new OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int position, long arg3) {
                // go to contact info
                try {
                    AzContact user = mAdapter.getUsers().get(position);
                    ChatSdkClient.getInstance().getUserListener().viewUserInfo(user.getChatSdkUserId());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        btnMessage.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                if (mode == ContactAdapter.MODE_CHOOSE_BROADCAST) {
                    onBackPressed();
                } else {
                    // go to chat group
                    Intent intent1 = new Intent(getBaseContext(), ChatGroupActivity.class);
                    intent1.putExtra(Constant.USER_ID, groupId);
                    if (mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT) {
                        intent1.putExtra(Constant.MODE, ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT);
                    }
                    startActivity(intent1);
                }
            }
        });
        btnAddMember.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                if (!mGroup.isContainMe()) {
                    Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_not_member_of_group));
                } else {
                    ChatSdkGroupListener groupListener = ChatSdkClient.getInstance().getGroupListener();
                    if (groupListener != null) {
                        groupListener.onAddUsersToGroup(groupId);
                    } else {
                        addMember();
                    }
                }
            }
        });
        btnLeaveGroup.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                if (!mGroup.isContainMe()) {
                    if (mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT) {
                        Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_not_member_of_channel));
                    } else {
                        Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_not_member_of_group));
                    }
                } else {
                    if (mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT) {
                        leaveGroup(getString(R.string.chatsdk_leave_channel_confirm));
                    } else {
                        leaveGroup(getString(R.string.chatsdk_leave_group_confirm));
                    }
                }
            }
        });

        //tam thoi bo cai nut nay di, thay bang menu
        btnEditName.setVisibility(View.GONE);
        btnEditName.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                actionRename();
            }
        });
    }

    private void actionRename() {
        if (mode != ContactAdapter.MODE_CHOOSE_BROADCAST) {
            if (mGroup.getAdminId() != Common.userId || !mGroup.isContainMe()) {
                return;
            } else {
                if (mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT) {
                    dialogEditName(R.string.chatsdk_rename_channel, R.string.chatsdk_enter_name_channel);
                } else {
                    dialogEditName(R.string.chatsdk_rename_group, R.string.chatsdk_enter_group_name);
                }
            }
        } else if (mode == ContactAdapter.MODE_CHOOSE_BROADCAST) {
            dialogEditName(R.string.chatsdk_rename_broadcast, R.string.chatsdk_enter_name_broadcast);
        }
    }

    private void getGroupData() {
        Object[] params = new Object[1];
        params[0] = ACTION_GET_GROUP_INFO;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    private void doGetGroupData() {
        // get group in db
        if (mode == ContactAdapter.MODE_CHOOSE_BROADCAST) {
            mGroup = Common.userDb.getBroadcastByBroadcastId(groupId);
        } else {
            mGroup = Common.userDb.getGroupByGroupId(groupId);
        }
    }

    private void doneGetGroupData() {
        if (mGroup != null) {
            users = mGroup.getUsers();
            fillData();
        }
    }

    private void fillData() {
        if (mGroup == null) {
            //TODO: hide het giao dien di
            vInfo.setVisibility(View.GONE);
            showProgressDialog(R.string.chatsdk_loading);
            return;
        }

        if (mGroup.getGroupName() != null)
            tvName.setText(mGroup.getGroupName());

        invalidateOptionsMenu();

        Utils.displayAvatarGroup(getBaseContext(), mGroup, imvAvatar, true);
        if (users != null) {
            for (AzContact user : users) {
                AzContact user2 = UserManager.getInstance().getContactUserId(user.getUserId());
                if (user2 != null) {
                    user.setStatus(user2.getStatus());
                    user.setLastVisitDate(user2.getLastVisitDate());
                } else {
                    user.setStatus(Constant.STATUS_OFFLINE);
                }
            }
            users = Utils.softContact(users);
            for (AzContact user : users) {
                if (user.getUserId() == mGroup.getAdminId()) {
                    users.remove(user);
                    users.add(0, user);
                    break;
                }
            }
            if (mAdapter == null) {
                mAdapter = new GroupMemberAdapter(getBaseContext(), users, mGroup.getAdminId());
                lvMember.setAdapter(mAdapter);
            } else {
                mAdapter.setUser(users);
            }
        }
        if (users.size() > 1)
            tvNumMember.setText(users.size() + " " + getString(R.string.chatsdk_members));
        else tvNumMember.setText(users.size() + " " + getString(R.string.chatsdk_member));
        
        //check xem co thuoc group khong
        if (!mGroup.isContainMe()) {
            btnLeaveGroup.setEnabled(false);
            btnLeaveGroup.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
            btnAddMember.setEnabled(false);
            btnAddMember.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
        } else {
            btnLeaveGroup.setEnabled(true);
            btnAddMember.setEnabled(true);
            if (AzOptions.CODE_TYPE == ChatSdkConfig.CodeType.TYPE_EMMA) {
                btnLeaveGroup.setTextColor(getResources().getColor(R.color.chatsdk_green));
                btnAddMember.setTextColor(getResources().getColor(R.color.chatsdk_app_color));
            } else {
                btnLeaveGroup.setTextColor(getResources().getColor(R.color.chatsdk_white));
                btnAddMember.setTextColor(getResources().getColor(R.color.chatsdk_white));
            }
        }

        dismissProgressDialog();
        vInfo.setVisibility(View.VISIBLE);
    }

    private void deleteMemberFromGroup(int leaveUserId) {
        showProgressDialog(R.string.chatsdk_loading);
        if (mode != ContactAdapter.MODE_CHOOSE_BROADCAST) {
            Common.mSendPacketBusiness.sendRequestDeleteMemberFromGroup(groupId, leaveUserId);
        } else if (mode == ContactAdapter.MODE_CHOOSE_BROADCAST) {
            List<Integer> listRemove = new ArrayList<>();
            listRemove.add(leaveUserId);
            Common.mSendPacketBusiness.sendRequestEditBroadcast(groupId, null, null, listRemove, ++Common.messageId);
        }
    }

    private void addMember() {
//        AzOptions.CODE_TYPE = 0; // fix = 0;
        // request list contact tu ben ngoai vao

        int sdkId = 0;
        AzOptions options = ChatSdkClient.getInstance().getOptions();
        if (options != null) {
            sdkId = options.getSdkId();
        }
        // go to add
        if (sdkId == 0) {
            Intent intent = new Intent(getBaseContext(), SelectContactChatGroupActivity.class);
            intent.putParcelableArrayListExtra("members", (ArrayList<AzContact>) users);
            intent.putExtra(Constant.GROUP_ID, mGroup.getGroupId());
            intent.putExtra(Constant.ACTION, Constant.ChatGroup.ACTION_INVITE_MEMBER);
            startActivityForResult(intent, REQUEST_INVITE_FRIEND);
        } else {
            if (mode == ContactAdapter.MODE_CHOOSE_BROADCAST) {
                Intent intent = new Intent(getBaseContext(), SelectContactPageActivity.class);
                intent.putParcelableArrayListExtra("members", (ArrayList<AzContact>) users);
                intent.putExtra(Constant.GROUP_ID, mGroup.getGroupId());
                intent.putExtra(Constant.ACTION, Constant.ChatGroup.ACTION_BROADCAST);
                intent.putExtra(Constant.MODE, ContactAdapter.MODE_CHOOSE_BROADCAST);
                startActivityForResult(intent, REQUEST_INVITE_FRIEND);
            } else if (mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT) {
                Intent intent = new Intent(getBaseContext(), SelectContactPageActivity.class);
                intent.putParcelableArrayListExtra("members", (ArrayList<AzContact>) users);
                intent.putExtra(Constant.GROUP_ID, mGroup.getGroupId());
                intent.putExtra(Constant.MODE, ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT);
                intent.putExtra(Constant.ACTION, Constant.ChatGroup.ACTION_CREATE_PUBLIC_CHAT);
                startActivityForResult(intent, REQUEST_INVITE_FRIEND);
            } else {
                Intent intent = new Intent(getBaseContext(), SelectContactPageActivity.class); // cho azgram
//                Intent intent = new Intent(getBaseContext(), SelectContactChatGroupActivity.class);// cho tingting
                intent.putParcelableArrayListExtra("members", (ArrayList<AzContact>) users);
                intent.putExtra(Constant.GROUP_ID, mGroup.getGroupId());
                intent.putExtra(Constant.ACTION, Constant.ChatGroup.ACTION_INVITE_MEMBER);
                startActivityForResult(intent, REQUEST_INVITE_FRIEND);
            }
        }
    }

    private void leaveGroup(String leaveGroup) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(leaveGroup);
        builder.setNegativeButton(R.string.chatsdk_cancel, null);
        builder.setPositiveButton(R.string.chatsdk_ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // check is admin
                if (mGroup.getAdminId() == Common.userId) {
                    if (users.size() == 1) {
                        doLeaveGroup(0);
                    } else {
                        // check xem thang nao co lastVisitDate lon' nhat
                        AzContact newAdmin = users.get(0);
                        for (AzContact user : users) {
                            if (newAdmin.getLastVisitDate() < user.getLastVisitDate() && newAdmin.getUserId() != Common.userId) {
                                newAdmin = user;
                            }
                        }
                        doLeaveGroup(newAdmin.getUserId());
                    }
                } else {
                    // leave group
                    doLeaveGroup(-1);
                }
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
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

    private void registerBroadcastReceiver() {
        IntentFilter filter1 = new IntentFilter(Notify.GROUP_INFO.getValue());
        getGroupInfoReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent intent) {
                int groupId = intent.getIntExtra(Constant.GROUP_ID, -1);
                if (groupId == GroupInfoActivity.this.groupId) {
                    getGroupData();
                }

            }
        };
        LocalBroadcastManager.getInstance(getBaseContext()).registerReceiver(getGroupInfoReceiver, filter1);

        IntentFilter filter2 = new IntentFilter(Notify.PRESENCE.getValue());
        presenceReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context arg0, Intent data) {
                int userId = data.getIntExtra(Constant.USER_ID, 0);
                int status = data.getIntExtra(Constant.STATUS, Constant.STATUS_OFFLINE);
                // check xem co trong list users k
                if (users != null) {
                    for (AzContact user : users) {
                        if (user.getUserId() == userId) {
                            // chi nhung user la friend moi lay dk status
                            AzContact contact = UserManager.getInstance().getContactUserId(userId);
                            if (contact != null) {
                                user.setStatus(status);
                                user.setLastVisitDate(contact.getLastVisitDate());

                                // save to db
                                mAdapter.setUser(users);
                            }
                            break;
                        }
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(presenceReceiver, filter2);

        IntentFilter filter3 = new IntentFilter(Notify.LEAVE_CHAT_GROUP.getValue());
        deleteMemberFromGroupReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context arg0, Intent data) {
                mGroup = Common.userDb.getGroupByGroupId(groupId);
                if (mGroup != null) {
                    if (!mGroup.isContainMe()) {
                        finish();
                        return;
                    }
                    getGroupData();
                    Toast.makeText(GroupInfoActivity.this, R.string.chatsdk_remove_member_successfully, Toast.LENGTH_SHORT).show();
                } else {
                    return;
                }
                dismissProgressDialog();
                if (data.getIntExtra("finish_chat", -1) == 1) {
                    Utils.reportMessage(Common.context, Common.context.getString(R.string.chatsdk_leave_group_successfully));
                    finish();
                }
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(deleteMemberFromGroupReceiver, filter3);

        IntentFilter filter4 = new IntentFilter(Notify.CHAT_GROUP_RENAME.getValue());
        renameChatGroup = new BroadcastReceiver() {

            @Override
            public void onReceive(Context arg0, Intent data) {
                dismissProgressDialog();
                int groupId = data.getIntExtra(Constant.GROUP_ID, -1);
                if (groupId == mGroup.getGroupId()) {
                    int r = data.getIntExtra(Constant.RESULT, 1);
                    if (r == 0) {// thanh cong
                        String newName = data.getStringExtra(Constant.GROUP_NAME);
                        mGroup.setGroupName(newName);
                        tvName.setText(newName);
                        if (mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT) {
                            Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_rename_channel_successfull));
                        } else {
                            Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_rename_group_successfull));
                        }
                    } else {// khong thanh cong
                        if (mode == ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT) {
                            Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_rename_channel_fail));
                        } else {
                            Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_rename_group_fail));
                        }
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(renameChatGroup, filter4);

        IntentFilter filter5 = new IntentFilter(Notify.CHAT_GROUP_RENAME_NOTIFICATION.getValue());
        renameChatGroupNotify = new BroadcastReceiver() {

            @Override
            public void onReceive(Context arg0, Intent data) {
                int groupId = data.getIntExtra(Constant.GROUP_ID, -1);
                if (groupId == mGroup.getGroupId()) {
                    String newName = data.getStringExtra(Constant.GROUP_NAME);
                    mGroup.setGroupName(newName);
                    tvName.setText(newName);
                }
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(renameChatGroupNotify, filter5);

        IntentFilter filter6 = new IntentFilter(Notify.EDIT_INFO_BROADCAST.getValue());
        renameChatBroadcast = new BroadcastReceiver() {

            @Override
            public void onReceive(Context arg0, Intent data) {
                dismissProgressDialog();
                int groupId = data.getIntExtra(Constant.BROADCAST_ID, -1);
                if (groupId == mGroup.getGroupId()) {
                    int r = data.getIntExtra(Constant.RESULT, 1);
                    if (r == 0) {// thanh cong
                        String newName = data.getStringExtra(Constant.NAME);
                        mGroup.setGroupName(newName);
                        tvName.setText(newName);
                        Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_rename_broadcast_successfull));
                    } else {// khong thanh cong
                        Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_rename_broadcast_fail));
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(renameChatBroadcast, filter6);

        IntentFilter filter7 = new IntentFilter(Notify.REMOVE_MEMBER_BROADCAST.getValue());
        removeMemberBroadcasrReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context arg0, Intent data) {
                mGroup = Common.userDb.getBroadcastByBroadcastId(groupId);
                if (mGroup != null) {
                    if (!mGroup.isContainMe()) {
                        finish();
                        return;
                    }
                    getGroupData();
                } else {
                    return;
                }
                dismissProgressDialog();
                if (data.getIntExtra("finish_chat", -1) == 1) {
                    Utils.reportMessage(Common.context, Common.context.getString(R.string.chatsdk_leave_broadcast_successfully));
                    finish();
                }
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(removeMemberBroadcasrReceiver, filter7);

        IntentFilter filter8 = new IntentFilter(Notify.INVITE_CHAT_GROUP_NOTIFY.getValue());
        inviteChatGroupNotify = new BroadcastReceiver() {

            @Override
            public void onReceive(Context arg0, Intent data) {
                getGroupData();
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(inviteChatGroupNotify, filter8);
    }

    private void unRegisterBroadcastReceiver() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(getGroupInfoReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(presenceReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(deleteMemberFromGroupReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(renameChatGroup);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(renameChatGroupNotify);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(renameChatBroadcast);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(removeMemberBroadcasrReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(inviteChatGroupNotify);
    }

    @Override
    public void start() {
    }

    @Override
    public void doWork(Object... params) {
        String strAction = (String) params[0];
        if (strAction.equals(ACTION_GET_GROUP_INFO)) {
            doGetGroupData();
        }
    }

    private void dialogRemoveMember(final String removeFrom, final String confirm, final AzContact user) {
        AlertDialog.Builder builder = new AlertDialog.Builder(GroupInfoActivity.this);
//        builder.setTitle(user.getName());
        String[] str = new String[]{removeFrom};

        builder.setItems(str, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int position) {
                if (position == 0) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(GroupInfoActivity.this);
                    builder.setMessage(confirm);
                    builder.setNegativeButton(R.string.chatsdk_cancel, null);
                    builder.setPositiveButton(R.string.chatsdk_ok, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            deleteMemberFromGroup(user.getUserId());
                        }
                    });
                    AlertDialog dialog = builder.create();
                    dialog.show();
                }
                dialogInterface.dismiss();
            }
        });
        builder.show();
    }

    private void dialogEditName(final int rename, final int enterName) {
        final AzEnterNameDialog dialog = new AzEnterNameDialog(GroupInfoActivity.this);
//        if (mode != ContactAdapter.MODE_CHOOSE_BROADCAST) {
        dialog.setTitle(rename);
        dialog.setHintName(enterName);
//        } else if (mode == ContactAdapter.MODE_CHOOSE_BROADCAST) {
//            dialog.setTitle(R.string.chatsdk_rename_broadcast);
//            dialog.setHintName(R.string.chatsdk_enter_name_broadcast);
//        }
        dialog.setRename(mGroup.getGroupName());
        dialog.setNegative(getString(R.string.chatsdk_cancel), null);
        dialog.setPositive(getString(R.string.chatsdk_ok), new BtnCreateGroupDialogListener() {

            @Override
            public void onClick() {
                if (Utils.checkNetwork(getBaseContext())) {
                    String name = dialog.getName();
                    if (!name.equals(mGroup.getGroupName())) {
                        if (mode == ContactAdapter.MODE_CHOOSE_BROADCAST) {
                            SendPacketBusiness.sendRequestEditBroadcast(groupId, name, null, null, ++Common.messageId);
                        } else {
                            SendPacketBusiness.sendRequestRenameGroup(groupId, name);
                        }
                        showProgressDialog(rename);
                    }
                } else {
                    Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_no_connection));
                }
            }
        });
        dialog.show();
    }

    @Override
    public void end(Object[] params) {
        String strAction = (String) params[0];
        if (strAction.equals(ACTION_GET_GROUP_INFO)) {
            doneGetGroupData();
        }
    }
}
