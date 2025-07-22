package com.chatsdk.fragment;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.chatsdk.AzOptions;
import com.chatsdk.R;
import com.chatsdk.activity.ChatBroadcastActivity;
import com.chatsdk.adapter.BroadcastAdapter;
import com.chatsdk.adapter.ContactAdapter;
import com.chatsdk.common.CallBack;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Notify;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.database.model.Group;
import com.chatsdk.view.dialog.AzConversationDialog;
import com.chatsdk.view.dialog.AzDialog;

import java.util.ArrayList;
import java.util.List;

public class AzListBroadcastFragment extends MFragment implements CallBack {
    private ListView lvConversations;

    private BroadcastAdapter broadcastAdapter;
    private List<Group> listBroadcast = new ArrayList<>();
    private final String DELETE_BROADCAST = "delete_broadcast";
    private final String GET_BROADCASTS = "get_broadcasts";
    private BroadcastReceiver listBroadcastReceiver;
    private BroadcastReceiver createBroadcastBroadcastReceiver;
    private BroadcastReceiver renameBroadcastReceiver;
    private BroadcastReceiver deleteBroadcastReceiver;

    private TextView tvNoResult;
    private String keySearch;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        registerBroadCastReceiver();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.chatsdk_fragment_conversation, null);

        lvConversations = (ListView) view.findViewById(R.id.lv_chat);
        tvNoResult = (TextView) view.findViewById(R.id.tv_no_conversations);
        tvNoResult.setText(R.string.chatsdk_no_chanel_chat);
        tvNoResult.setVisibility(View.GONE);

        if (AzOptions.CODE_TYPE == 1) {//emma
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                lvConversations.setDivider(getResources().getDrawable(R.drawable.emma_dilivery, getActivity().getTheme()));
            } else {
                lvConversations.setDivider(getResources().getDrawable(R.drawable.emma_dilivery));
            }
        }

        Common.mSendPacketBusiness.getListBroadcast(PrefUtils.getLong(Constant.PREF_LAST_UPDATE_BROADCAST_LIST, 0));

        initListenerView();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        // Get conversations
        getConversations();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        unRegisterBroadCastReceiver();
    }

    private void initListenerView() {
        lvConversations.setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int position, long arg3) {
                Group group = broadcastAdapter.get(position);
                Intent intent1 = new Intent(getActivity(), ChatBroadcastActivity.class);
                intent1.putExtra("userId", group.getGroupId());
                intent1.putExtra(Constant.FULL_NAME, group.getGroupName());
                intent1.putExtra(Constant.MODE, ContactAdapter.MODE_CHOOSE_BROADCAST);
                startActivity(intent1);
            }
        });

        lvConversations.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                final Group group = broadcastAdapter.get(position);
                AzConversationDialog dialog = new AzConversationDialog(getActivity(), position, group.getGroupName(),
                        new AzConversationDialog.ConversationDialogListener() {

                            @Override
                            public void onDeleteConversation() {
                                // delete luon conversation
                                AzDialog dialog = new AzDialog(getActivity());
                                dialog.setContent(getString(R.string.chatsdk_delete_broadcast));
                                dialog.setPositive(getString(R.string.chatsdk_ok), new AzDialog.BtnDialogListener() {

                                    @Override
                                    public void onClick() {
                                        broadcastAdapter.notifyDataSetChanged();
                                        Common.mSendPacketBusiness.requestDeleteBroadcast(group.getGroupId());
                                    }
                                });
                                dialog.setNegative(getString(R.string.chatsdk_cancel), null);
                                dialog.show();
                            }

                            @Override
                            public void onEditConversation() {
                            }

                            @Override
                            public void onConversationDialogContactInfoClick() {
                            }
                        }, Constant.CHAT_TYPE_BROADCAST);
                dialog.show();
                return true;
            }
        });
    }

    private void registerBroadCastReceiver() {
        IntentFilter filter = new IntentFilter(Notify.CREATE_BROADCAST.getValue());
        createBroadcastBroadcastReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent intent) {
                if (getActivity() != null) {
                    getConversations();
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(createBroadcastBroadcastReceiver, filter);

        IntentFilter filter1 = new IntentFilter(Notify.BROADCAST_LIST.getValue());
        listBroadcastReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent intent) {
                if (getActivity() != null) {
                    getConversations();
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(listBroadcastReceiver, filter1);

        IntentFilter filter2 = new IntentFilter(Notify.EDIT_INFO_BROADCAST.getValue());
        renameBroadcastReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                int groupId = data.getIntExtra(Constant.BROADCAST_ID, -1);
                if (listBroadcast != null) {
                    for (Group group : listBroadcast) {
                        if (groupId == group.getGroupId()) {
                            String newName = data.getStringExtra(Constant.NAME);
                            group.setGroupName(newName);
                            broadcastAdapter.setGroups(listBroadcast);
                            break;
                        }
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(renameBroadcastReceiver, filter2);

        IntentFilter filter3 = new IntentFilter(Notify.DELETE_BROADCAST.getValue());
        deleteBroadcastReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent intent) {
                if (getActivity() != null) {
                    int r = intent.getIntExtra(Constant.RESULT, -1);
                    int broadcastId = intent.getIntExtra(Constant.BROADCAST_ID, 0);
                    if(r == 0 || r == 1){
                        Common.userDb.deleteBroadcastByBroadcastId(broadcastId);
                        getConversations();
                    }else{
                        Toast.makeText(getActivity(), R.string.chatsdk_delete_broadcast_error, Toast.LENGTH_SHORT).show();
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(deleteBroadcastReceiver, filter3);
    }

    private void unRegisterBroadCastReceiver() {
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(listBroadcastReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(createBroadcastBroadcastReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(renameBroadcastReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(deleteBroadcastReceiver);
    }

    //
    private void getConversations() {
        if (getActivity() != null) {
            Object[] params = new Object[1];
            params[0] = GET_BROADCASTS;
            DataHandler dataHandler = new DataHandler(getActivity(), this);
            dataHandler.execute(params);
        }
    }

    private void doGetConversations() {
        listBroadcast = Common.userDb.getAllBroadcastContainMe();
    }

    private void doneGetConversations() {
        if (getActivity() != null) {
            if (listBroadcast.size() > 0) {
                if (broadcastAdapter == null) {
                    broadcastAdapter = new BroadcastAdapter(getActivity(), listBroadcast);
                    lvConversations.setAdapter(broadcastAdapter);
                } else {
                    broadcastAdapter.setGroups(listBroadcast);
                }
            } else {
                tvNoResult.setVisibility(View.VISIBLE);
            }
        }
    }

    private void doRemoveBroadcast(int broadcastId) {
        for (int i = 0; i < listBroadcast.size(); i++) {
            Group group = listBroadcast.get(i);
            int cGroupId = group.getGroupId();
            if (broadcastId == cGroupId) {
                listBroadcast.remove(i);
                break;
            }
        }
    }

    private void doneChangeConversation() {
        if (broadcastAdapter != null) {
            broadcastAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void start() {
    }

    @Override
    public void doWork(Object... params) {
        String strAction = (String) params[0];
        if (strAction.equals(GET_BROADCASTS)) {
            doGetConversations();
        } else if (strAction.equals(DELETE_BROADCAST)) {
            doRemoveBroadcast((Integer) params[1]);
        }
    }

    @Override
    public void end(Object[] params) {
        String strAction = (String) params[0];
        if (strAction.equals(GET_BROADCASTS)) {
            doneGetConversations();
        } else if (strAction.equals(DELETE_BROADCAST)) {
            doneChangeConversation();
        }
    }
}
