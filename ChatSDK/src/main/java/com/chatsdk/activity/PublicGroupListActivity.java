package com.chatsdk.activity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.appcompat.app.ActionBar;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;

import com.chatsdk.R;
import com.chatsdk.adapter.ContactAdapter;
import com.chatsdk.adapter.GroupAdapter;
import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Notify;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.Group;
import com.chatsdk.view.dialog.AzEnterNameDialog;

import java.util.ArrayList;
import java.util.List;

public class PublicGroupListActivity extends CusActionbarActivity {
    private BroadcastReceiver makeGroupReceiver;
    private BroadcastReceiver groupListReceiver;
    private BroadcastReceiver renameChatGroupNotify;

    private GroupAdapter groupAdapter;
    private List<Group> groups = new ArrayList<Group>();
    private List<Group> searchGroups = new ArrayList<Group>();
    private ListView lvGroup;
    private View vSearch, btnSearchBack;
    private EditText etSearch;
    private ImageView btnClearText;
    private View tvNoResult;

    private final String GET_GROUPS = "get_groups";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);

        setContentView(R.layout.chatsdk_activity_group_list);

        lvGroup = (ListView) findViewById(R.id.groups);
        vSearch = findViewById(R.id.v_search);
        btnSearchBack = findViewById(R.id.btn_search_back);
        etSearch = (EditText) findViewById(R.id.et_search_name);
        btnClearText = (ImageView)findViewById(R.id.clearSearch);
        tvNoResult = findViewById(R.id.tv_no_result);

        Common.mSendPacketBusiness.getListGroup();

        initActionbar();
        setListenerView();

        SendPacketBusiness.getListGroupPublic();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
        getGroups();
        registerReceiver();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        unregisterReceiver();
    }

    private void initActionbar() {
        ColorDrawable colorDrawable = new ColorDrawable(Color.parseColor("#f9f9f9"));
        ActionBar actionBar = getSupportActionBar();
        actionBar.setBackgroundDrawable(colorDrawable);
        actionBar.setDisplayShowTitleEnabled(true);
        actionBar.setTitle(R.string.chatsdk_all_channel);
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeButtonEnabled(true);
    }

    public void closeLayout() {
        lvGroup.setVisibility(View.VISIBLE);
        vSearch.setVisibility(View.GONE);
        getSupportActionBar().show();
        Animation animation = android.view.animation.AnimationUtils.loadAnimation(PublicGroupListActivity.this, R.anim.chatsdk_layout_close);
        animation.setDuration(250);
        vSearch.setAnimation(animation);
        vSearch.animate();
        animation.start();

        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            public void run() {
                Utils.hideKeyboard(PublicGroupListActivity.this);
            }
        }, 500);

        getGroups();
    }

    private void setListenerView() {
        lvGroup.setOnItemClickListener(new OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int position, long arg3) {
                // go to chat group
                Group group = groupAdapter.get(position);
                Intent intent1 = new Intent(getBaseContext(), GroupInfoActivity.class);
                intent1.putExtra("userId", group.getGroupId());
                intent1.putExtra(Constant.MODE, ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT);
                startActivity(intent1);
            }
        });
        btnSearchBack.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if (vSearch.getVisibility() == View.VISIBLE) {
                    closeLayout();
                    getSupportActionBar().setHomeAsUpIndicator(R.drawable.chatsdk_type_back);

                    getGroups();
                    getSupportActionBar().show();
                }
            }
        });
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (etSearch.getText().toString().length() == 0) {
                    btnClearText.setVisibility(View.GONE);
                } else {
                    btnClearText.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
                try {
                    String name = etSearch.getText().toString().trim();
                    search(name);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        btnClearText.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (etSearch.getText().toString().length() > 0) {
                    etSearch.setText("");
                }
            }
        });
    }

    private void search(String text) {
        if (groups != null && text != null) {
            if (text.length() == 0) {
                searchGroups = new ArrayList<>(groups);
            } else {
                searchGroups = Utils.findGroupByName(groups, text);
            }

            if (groupAdapter == null) {
                groupAdapter = new GroupAdapter(getBaseContext(), searchGroups, ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT);
                lvGroup.setAdapter(groupAdapter);
            } else {
                groupAdapter.setGroups(searchGroups);
            }

            if (searchGroups.size() == 0) {
                tvNoResult.setVisibility(View.VISIBLE);
                lvGroup.setVisibility(View.GONE);
            } else {
                tvNoResult.setVisibility(View.GONE);
                lvGroup.setVisibility(View.VISIBLE);
            }
        }
    }

    /**
     * Register broadcast receiver
     */
    private void registerReceiver() {
        IntentFilter filter1 = new IntentFilter(Notify.MAKE_CHAT_GROUP_NOTIFICATION.getValue());
        makeGroupReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent intent) {
                dismissProgressDialog();
                int groupId = intent.getIntExtra(Constant.GROUP_ID, 0);
                Intent newIntent = new Intent(PublicGroupListActivity.this, ChatGroupActivity.class);
                newIntent.putExtra(Constant.USER_ID, groupId);
                newIntent.putExtra(Constant.MODE, ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT);
                startActivity(newIntent);
                finish();
            }
        };

        LocalBroadcastManager.getInstance(getBaseContext()).registerReceiver(makeGroupReceiver, filter1);

        IntentFilter filter2 = new IntentFilter(Notify.GROUP_LIST.getValue());
        groupListReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                getGroups();
            }
        };
        LocalBroadcastManager.getInstance(getBaseContext()).registerReceiver(groupListReceiver, filter2);

        IntentFilter filter3 = new IntentFilter(Notify.CHAT_GROUP_RENAME_NOTIFICATION.getValue());
        renameChatGroupNotify = new BroadcastReceiver() {

            @Override
            public void onReceive(Context arg0, Intent data) {
                int groupId = data.getIntExtra(Constant.GROUP_ID, -1);
                if (groups != null) {
                    for (Group group : groups) {
                        if (groupId == group.getGroupId()) {
                            String newName = data.getStringExtra(Constant.GROUP_NAME);
                            group.setGroupName(newName);
                            groupAdapter.setGroups(groups);
                            break;
                        }
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(getBaseContext()).registerReceiver(renameChatGroupNotify, filter3);
    }

    /**
     * Register broadcast receiver
     */
    private void unregisterReceiver() {
        LocalBroadcastManager.getInstance(getBaseContext()).unregisterReceiver(makeGroupReceiver);
        LocalBroadcastManager.getInstance(getBaseContext()).unregisterReceiver(groupListReceiver);
        LocalBroadcastManager.getInstance(getBaseContext()).unregisterReceiver(renameChatGroupNotify);
    }

    private void getGroups() {
        Object[] params = new Object[1];
        params[0] = GET_GROUPS;
        DataHandler handler = new DataHandler(getBaseContext(), this);
        handler.execute(params);
    }

    private void doGetGroups() {
        groups = Common.userDb.getAllGroupPublic();
    }

    private void doneGetGroups() {
        if (groupAdapter == null) {
            groupAdapter = new GroupAdapter(getBaseContext(), groups, ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT);
            lvGroup.setAdapter(groupAdapter);
        } else {
            groupAdapter.setGroups(groups);
        }

        if (groups.size() == 0) {
            tvNoResult.setVisibility(View.VISIBLE);
            lvGroup.setVisibility(View.GONE);
        } else {
            tvNoResult.setVisibility(View.GONE);
            lvGroup.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_public_group_list, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            onBackPressed();
        } else if (id == R.id.action_invite) {
            final AzEnterNameDialog dialog = new AzEnterNameDialog(PublicGroupListActivity.this);
            dialog.setTitle(R.string.chatsdk_new_chanel);
            dialog.setHintName(R.string.chatsdk_enter_name_channel);
            dialog.setNegative(getString(R.string.chatsdk_cancel), null);
            String textBtn = getString(R.string.chatsdk_public_chanel);
            dialog.setPositive(textBtn,
                    new AzEnterNameDialog.BtnCreateGroupDialogListener() {

                        @Override
                        public void onClick() {
                            List<Integer> userIds = new ArrayList<Integer>();
                            showProgressDialog(R.string.chatsdk_new_chanel);
                            SendPacketBusiness.sendMakePublicChat(dialog.getName(), userIds);
                        }
                    });
            dialog.show();
        } else if (id == R.id.chatsdk_action_search) {
            if (vSearch.getVisibility() == View.GONE) {
                etSearch.requestFocus();

                etSearch.setText("");
                vSearch.setVisibility(View.VISIBLE);
                getSupportActionBar().hide();
                Animation animation1 = android.view.animation.AnimationUtils.loadAnimation(PublicGroupListActivity.this, R.anim.chatsdk_layout_open);
                animation1.setDuration(250);
                vSearch.setAnimation(animation1);
                vSearch.animate();
                animation1.start();

                Handler handler = new Handler();
                handler.postDelayed(new Runnable() {
                    public void run() {
                        Utils.showSoftKeyboard(PublicGroupListActivity.this, etSearch);
                    }
                }, 500);
            }
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void start() {

    }

    @Override
    public void doWork(Object... params) {
        String action = (String) params[0];
        if (action.equals(GET_GROUPS)) {
            doGetGroups();
        }
    }

    @Override
    public void end(Object[] params) {
        String action = (String) params[0];
        if (action.equals(GET_GROUPS)) {
            doneGetGroups();
        }
    }
}
