package com.chatsdk.fragment;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ListView;

import com.chatsdk.R;
import com.chatsdk.activity.ChatGroupActivity;
import com.chatsdk.adapter.ContactAdapter;
import com.chatsdk.adapter.GroupAdapter;
import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.common.CallBack;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Notify;
import com.chatsdk.database.model.Group;

import java.util.ArrayList;
import java.util.List;

public class AzChannelListFragment extends MFragment implements CallBack {
    private BroadcastReceiver makeGroupReceiver;
    private BroadcastReceiver groupListReceiver;
    private BroadcastReceiver renameChatGroupNotify;

    private GroupAdapter groupAdapter;
    private List<Group> groups = new ArrayList<Group>();
    private ListView lvGroup;
    private View tvNoResult;

    private final String GET_GROUPS = "get_groups";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.azstack_activity_group_list, null);

        lvGroup = (ListView) view.findViewById(R.id.groups);
        tvNoResult = view.findViewById(R.id.tv_no_result);

        setListenerView();

        SendPacketBusiness.getListGroupPublic();
        return view;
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

    private void setListenerView() {
        lvGroup.setOnItemClickListener(new OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int position, long arg3) {
                // go to chat group
                Group group = groupAdapter.get(position);
                Intent intent1 = new Intent(getActivity(), ChatGroupActivity.class);
                intent1.putExtra(Constant.USER_ID, group.getGroupId());
                intent1.putExtra(Constant.MODE, ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT);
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
            public void onReceive(Context context, Intent intent) {
                dismissProgressDialog();
                int groupId = intent.getIntExtra(Constant.GROUP_ID, 0);
                Intent newIntent = new Intent(getActivity(), ChatGroupActivity.class);
                newIntent.putExtra(Constant.USER_ID, groupId);
                newIntent.putExtra(Constant.MODE, ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT);
                startActivity(newIntent);
                getActivity().finish();
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(makeGroupReceiver, filter1);

        IntentFilter filter2 = new IntentFilter(Notify.GROUP_LIST.getValue());
        groupListReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                getGroups();
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(groupListReceiver, filter2);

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
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(renameChatGroupNotify, filter3);
    }

    /**
     * Register broadcast receiver
     */
    private void unregisterReceiver() {
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(makeGroupReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(groupListReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(renameChatGroupNotify);
    }

    private void getGroups() {
        Object[] params = new Object[1];
        params[0] = GET_GROUPS;
        DataHandler handler = new DataHandler(getActivity(), this);
        handler.execute(params);
    }

    private void doGetGroups() {
        groups = Common.userDb.getAllGroupPublic();
    }

    private void doneGetGroups() {
        if (groupAdapter == null) {
            groupAdapter = new GroupAdapter(getActivity(), groups, ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT);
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
