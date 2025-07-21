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
import android.widget.TextView;
import android.widget.Toast;

import com.chatsdk.AzStackClient;
import com.chatsdk.R;
import com.chatsdk.activity.ChatActivity;
import com.chatsdk.activity.ChatBroadcastActivity;
import com.chatsdk.activity.ChatGroupActivity;
import com.chatsdk.activity.PublicGroupListActivity;
import com.chatsdk.adapter.ContactAdapter;
import com.chatsdk.adapter.SpecialChatAdapter;
import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.common.CallBack;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Notify;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.SpecialChat;
import com.chatsdk.listener.OnClickLiveSupportListener;
import com.chatsdk.view.dialog.AzConversationDialog;
import com.chatsdk.view.dialog.AzDialog;

import java.util.ArrayList;
import java.util.List;

public class AzFavoriteConversationFragmentLiveSupport extends MFragment implements CallBack {
    private ListView lvConversations;

    private SpecialChatAdapter adapter;
    private List<SpecialChat> specialChats = new ArrayList<>();
    private List<Conversation> favoriteConversaions = new ArrayList<>();
    private List<Group> broadcastGroups = new ArrayList<>();
    private List<Group> publicChatGroups = new ArrayList<>();
    private List<SpecialChat> liveSupports = new ArrayList<>();
    private final String GET_SPECIAL_CHAT = "get_special_chat";
    private BroadcastReceiver favoriteReceiver;
    private BroadcastReceiver listConversationReceiver;
    private BroadcastReceiver listBroadcastReceiver;
    private BroadcastReceiver createBroadcastBroadcastReceiver;
    private BroadcastReceiver createChannelReceiver;
    private BroadcastReceiver renameBroadcastReceiver;
    private BroadcastReceiver deleteBroadcastReceiver;
    private BroadcastReceiver groupListReceiver;
    private BroadcastReceiver leaveChannelReceiver;
    private BroadcastReceiver renameChannelReceiver;

    private OnClickLiveSupportListener onClickLiveSupportListener;

    private boolean isAgent;

    private TextView tvNoResult;

    public List<SpecialChat> getLiveSupports() {
        return liveSupports;
    }

    public void setLiveSupports(List<SpecialChat> liveSupports) {
        this.liveSupports = liveSupports;
       doneGetSpecialChats();
    }

    public OnClickLiveSupportListener getOnClickLiveSupportListener() {
        return onClickLiveSupportListener;
    }

    public void setOnClickLiveSupportListener(OnClickLiveSupportListener onClickLiveSupportListener) {
        this.onClickLiveSupportListener = onClickLiveSupportListener;
    }

    public boolean isAgent() {
        return isAgent;
    }

    public void setAgent(boolean agent) {
        isAgent = agent;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        registerBroadCastReceiver();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.azstack_fragment_conversation, null);

        lvConversations = (ListView) view.findViewById(R.id.lv_chat);
        tvNoResult = (TextView) view.findViewById(R.id.tv_no_conversations);
        tvNoResult.setText(R.string.chatsdk_no_favorites_chat);

        initListenerView();

        // Get specialChats
        getConversations();

        SendPacketBusiness.getListGroupPublic();
        Common.mSendPacketBusiness.getListBroadcast(PrefUtils.getLong(Constant.PREF_LAST_UPDATE_BROADCAST_LIST, 0));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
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
                                                       final SpecialChat specialChat = specialChats.get(position);
                                                       if (specialChat.type == SpecialChat.SPECIAL_TYPE_FAVORITE_CHAT) {
                                                           Conversation conversation = specialChat.conversation;
                                                           final int chatType = conversation.getChatType();
                                                           if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                                                               Intent intent = new Intent(getActivity(), ChatActivity.class);
                                                               intent.putExtra("userId", conversation.getUserId());
                                                               intent.putExtra("fullname", conversation.getName());
                                                               intent.putExtra("avatar", conversation.getAvatar());
                                                               startActivity(intent);
                                                           } else if (chatType == Constant.CHAT_TYPE_GROUP) {
                                                               Intent intent = new Intent(getActivity(), ChatGroupActivity.class);
                                                               intent.putExtra(Constant.USER_ID, conversation.getUserId());
                                                               intent.putExtra(Constant.FULL_NAME, conversation.getName());
                                                               intent.putExtra(Constant.AVATAR, conversation.getAvatar());
                                                               startActivity(intent);
                                                           }
                                                       } else if (specialChat.type == SpecialChat.SPECIAL_TYPE_BROADCAST) {
                                                           Intent intent1 = new Intent(getActivity(), ChatBroadcastActivity.class);
                                                           intent1.putExtra("userId", specialChat.group.getGroupId());
                                                           intent1.putExtra(Constant.FULL_NAME, specialChat.group.getGroupName());
                                                           intent1.putExtra(Constant.MODE, ContactAdapter.MODE_CHOOSE_BROADCAST);
                                                           startActivity(intent1);
                                                       } else if (specialChat.type == SpecialChat.SPECIAL_TYPE_PUBLIC_CHAT) {
                                                           Intent intent = new Intent(getActivity(), ChatGroupActivity.class);
                                                           intent.putExtra(Constant.USER_ID, specialChat.group.getGroupId());
                                                           intent.putExtra(Constant.FULL_NAME, specialChat.group.getGroupName());
                                                           intent.putExtra(Constant.AVATAR, specialChat.group.getAvatarSmall());
                                                           intent.putExtra(Constant.MODE, ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT);
                                                           startActivity(intent);
                                                       } else if (specialChat.type == SpecialChat.SPECIAL_TYPE_TITLE) {
                                                           if (specialChat.typeTitle == SpecialChat.SPECIAL_TYPE_BROADCAST) {//add broadcast
                                                               AzStackClient.getInstance().createBroadcastWithPageUser(getActivity());
                                                           } else if (specialChat.typeTitle == SpecialChat.SPECIAL_TYPE_PUBLIC_CHAT) {//add public chat
//                                                               AzStackClient.getInstance().createPublicChatWithPageUser(getActivity());
                                                               startActivity(new Intent(getActivity(), PublicGroupListActivity.class));
                                                           } else if (specialChat.typeTitle == SpecialChat.SPECIAL_TYPE_LIVE_SUPPORT) {
                                                               if (onClickLiveSupportListener != null) {
                                                                   onClickLiveSupportListener.onClickTitle();
                                                               }
                                                           }
                                                       } else if (specialChat.type == SpecialChat.SPECIAL_TYPE_LIVE_SUPPORT) {
                                                           if (onClickLiveSupportListener != null) {
                                                               onClickLiveSupportListener.onClickLiveSupport(specialChat);
                                                           }
                                                       }
                                                   }
                                               }
        );

        lvConversations.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                final SpecialChat specialChat = specialChats.get(position);
                if (specialChat.type == SpecialChat.SPECIAL_TYPE_BROADCAST && specialChat.group != null) {
                    AzConversationDialog dialog = new AzConversationDialog(getActivity(), position, specialChat.group.getGroupName(),
                            new AzConversationDialog.ConversationDialogListener() {

                                @Override
                                public void onDeleteConversation() {
                                    // delete luon conversation
                                    AzDialog dialog = new AzDialog(getActivity());
                                    dialog.setContent(getString(R.string.chatsdk_delete_broadcast));
                                    dialog.setPositive(getString(R.string.chatsdk_ok), new AzDialog.BtnDialogListener() {

                                        @Override
                                        public void onClick() {
                                            showProgressDialog(getString(R.string.chatsdk_loading));
                                            Common.mSendPacketBusiness.requestDeleteBroadcast(specialChat.group.getGroupId());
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
                }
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
                if (specialChats != null) {
                    for (SpecialChat specialChat : specialChats) {
                        if (specialChat.type == SpecialChat.SPECIAL_TYPE_BROADCAST && specialChat.group != null && groupId == specialChat.group.getGroupId()) {
                            String newName = data.getStringExtra(Constant.NAME);
                            specialChat.group.setGroupName(newName);
                            adapter.setSpecialChats(specialChats);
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
                    if (r == 0 || r == 1) {
                        dismissProgressDialog();
                        int broadcastId = intent.getIntExtra(Constant.BROADCAST_ID, 0);
                        Common.userDb.deleteBroadcastByBroadcastId(broadcastId);
                        getConversations();
//                        Toast.makeText(getActivity(), R.string.chatsdk_delete_broadcast_successfully, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getActivity(), R.string.chatsdk_delete_broadcast_error, Toast.LENGTH_SHORT).show();
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(deleteBroadcastReceiver, filter3);
        IntentFilter filter4 = new IntentFilter(Notify.REFESH_FAVORITE.getValue());
        favoriteReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent intent) {
                if (getActivity() != null) {
                    getConversations();
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(favoriteReceiver, filter4);

        IntentFilter filter5 = new IntentFilter(Notify.GET_LIST_CONVERSATION.getValue());
        listConversationReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (getActivity() != null) {
                    getConversations();
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(listConversationReceiver, filter5);

        IntentFilter filter6 = new IntentFilter(Notify.GROUP_LIST.getValue());
        groupListReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                if (getActivity() != null) {
                    getConversations();
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(groupListReceiver, filter6);

        IntentFilter filter7 = new IntentFilter(Notify.MAKE_CHAT_GROUP_NOTIFICATION.getValue());
        createChannelReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent intent) {
                if (getActivity() != null) {
                    getConversations();
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(createChannelReceiver, filter7);

        IntentFilter filter8 = new IntentFilter(Notify.LEAVE_CHAT_GROUP.getValue());
        leaveChannelReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent intent) {
                if (getActivity() != null) {
                    int id = intent.getIntExtra(Constant.GROUP_ID, 0);
                    if (specialChats != null) {
                        for (SpecialChat specialChat : specialChats) {
                            if (specialChat.type == SpecialChat.SPECIAL_TYPE_PUBLIC_CHAT && specialChat.group != null && id == specialChat.group.getGroupId()) {
                                publicChatGroups.remove(specialChat);
                                adapter.setSpecialChats(specialChats);
                                break;
                            }
                        }
                        getConversations();
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(leaveChannelReceiver, filter8);

        IntentFilter filter9 = new IntentFilter(Notify.CHAT_GROUP_RENAME.getValue());
        renameChannelReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                int groupId = data.getIntExtra(Constant.BROADCAST_ID, -1);
                if (specialChats != null) {
                    for (SpecialChat specialChat : specialChats) {
                        if (specialChat.type == SpecialChat.SPECIAL_TYPE_PUBLIC_CHAT && specialChat.group != null && groupId == specialChat.group.getGroupId()) {
                            String newName = data.getStringExtra(Constant.GROUP_NAME);
                            specialChat.group.setGroupName(newName);
                            adapter.setSpecialChats(specialChats);
                            break;
                        }
                    }
                    getConversations();
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(renameChannelReceiver, filter9);
    }

    private void unRegisterBroadCastReceiver() {
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(favoriteReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(listConversationReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(listBroadcastReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(createBroadcastBroadcastReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(renameBroadcastReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(deleteBroadcastReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(groupListReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(createChannelReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(leaveChannelReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(renameChannelReceiver);
    }

    private void getConversations() {
        if (getActivity() != null) {
            Object[] params = new Object[1];
            params[0] = GET_SPECIAL_CHAT;
            DataHandler dataHandler = new DataHandler(getActivity(), this);
            dataHandler.execute(params);
        }
    }

    private void doGetSpecialChats() {
        broadcastGroups = Common.userDb.getAllBroadcastContainMe();
        favoriteConversaions = Common.messageDb.getListFavorite();
        publicChatGroups = Common.userDb.getAllGroupPublicContainMe();
    }

    private void doneGetSpecialChats() {
        if (getActivity() != null) {
            specialChats = new ArrayList<>();
            //add title
            SpecialChat broadcastTitle = new SpecialChat();
            broadcastTitle.title = getString(R.string.chatsdk_broadcast_title);
            broadcastTitle.type = SpecialChat.SPECIAL_TYPE_TITLE;
            broadcastTitle.typeTitle = SpecialChat.SPECIAL_TYPE_BROADCAST;
            specialChats.add(broadcastTitle);
            for (Group group : broadcastGroups) {
                SpecialChat specialChat = new SpecialChat();
                specialChat.type = SpecialChat.SPECIAL_TYPE_BROADCAST;
                specialChat.group = group;
                specialChats.add(specialChat);
            }

            SpecialChat publicChatTitle = new SpecialChat();
            publicChatTitle.title = getString(R.string.chatsdk_public_chat_title);
            publicChatTitle.type = SpecialChat.SPECIAL_TYPE_TITLE;
            publicChatTitle.typeTitle = SpecialChat.SPECIAL_TYPE_PUBLIC_CHAT;
            specialChats.add(publicChatTitle);
            for (Group group : publicChatGroups) {
                SpecialChat specialChat = new SpecialChat();
                specialChat.type = SpecialChat.SPECIAL_TYPE_PUBLIC_CHAT;
                specialChat.group = group;
                specialChats.add(specialChat);
            }

            SpecialChat favoriteChatTitle = new SpecialChat();
            favoriteChatTitle.title = getString(R.string.chatsdk_favorite_chat_title);
            favoriteChatTitle.type = SpecialChat.SPECIAL_TYPE_TITLE;
            favoriteChatTitle.typeTitle = SpecialChat.SPECIAL_TYPE_FAVORITE_CHAT;
            specialChats.add(favoriteChatTitle);
            for (Conversation conversation : favoriteConversaions) {
                String datetime = conversation.getDatetime();
                conversation.setShortDate(Utils.getConversationTime(datetime, getActivity()));
                SpecialChat specialChat = new SpecialChat();
                specialChat.type = SpecialChat.SPECIAL_TYPE_FAVORITE_CHAT;
                specialChat.conversation = conversation;
                specialChats.add(specialChat);
            }

            if (isAgent) {
                specialChats.addAll(0, liveSupports);
            }

            if (specialChats.size() > 0) {
                tvNoResult.setVisibility(View.GONE);
                if (adapter == null) {
                    adapter = new SpecialChatAdapter(getActivity(), specialChats);
                    lvConversations.setAdapter(adapter);
                } else {
                    adapter.setSpecialChats(specialChats);
                }
            } else {
                tvNoResult.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void start() {
    }

    @Override
    public void doWork(Object... params) {
        String strAction = (String) params[0];
        if (strAction.equals(GET_SPECIAL_CHAT)) {
            doGetSpecialChats();
        }
    }

    @Override
    public void end(Object[] params) {
        String strAction = (String) params[0];
        if (strAction.equals(GET_SPECIAL_CHAT)) {
            doneGetSpecialChats();
        }
    }
}
