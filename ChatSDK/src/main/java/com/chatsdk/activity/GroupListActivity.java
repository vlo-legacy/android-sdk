package com.chatsdk.activity;

import java.util.ArrayList;
import java.util.List;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.adapter.ContactAdapter;
import com.chatsdk.adapter.GroupAdapter;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Notify;
import com.chatsdk.database.model.Group;

public class GroupListActivity extends CusActionbarActivity {
	private BroadcastReceiver makeGroupReceiver;
	private BroadcastReceiver groupListReceiver;
	private BroadcastReceiver renameChatGroupNotify;

	private GroupAdapter groupAdapter;
	private List<Group> groups = new ArrayList<Group>();
	private ListView lvGroup;

	private final String GET_GROUPS = "get_groups";

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.chatsdk_activity_group_list);

		lvGroup = (ListView) findViewById(R.id.groups);

		Common.mSendPacketBusiness.getListGroup();

		initActionbar();
		setListenerView();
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
		TextView tvTitle = (TextView) findViewById(R.id.tv_title);
		tvTitle.setText(R.string.chatsdk_groups);

		findViewById(R.id.btn_home).setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View arg0) {
				onBackPressed();
			}
		});

		ImageButton imAddGroup = (ImageButton) findViewById(R.id.btn_menu_right);
		imAddGroup.setImageResource(R.drawable.chatsdk_add_group);
		imAddGroup.setVisibility(View.VISIBLE);
		imAddGroup.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View arg0) {
				startActivity(new Intent(getBaseContext(), SelectContactChatGroupActivity.class));
			}
		});
	}

	private void setListenerView() {
		lvGroup.setOnItemClickListener(new OnItemClickListener() {

			@Override
			public void onItemClick(AdapterView<?> arg0, View arg1, int position, long arg3) {
				// go to chat group
				Group group = groupAdapter.get(position);
				Intent intent1 = new Intent(getBaseContext(), GroupInfoActivity.class);
				intent1.putExtra("userId", group.getGroupId());
				startActivity(intent1);
			}
		});
	}

	/**
	 * Register broadcast receiver
	 */
	private void registerReceiver() {
		IntentFilter filter1 = new IntentFilter(Notify.MAKE_CHAT_GROUP_NOTIFICATION.getValue());
		makeGroupReceiver = new BroadcastReceiver() {

			@Override
			public void onReceive(Context context, Intent data) {
				getGroups();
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
		groups = Common.userDb.getAllGroupPrivateContainMe();
	}

	private void doneGetGroups() {
		if (groupAdapter == null) {
			groupAdapter = new GroupAdapter(getBaseContext(), groups, ContactAdapter.MODE_CHOOSE_MULTI);
			lvGroup.setAdapter(groupAdapter);
		} else {
			groupAdapter.setGroups(groups);
		}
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
