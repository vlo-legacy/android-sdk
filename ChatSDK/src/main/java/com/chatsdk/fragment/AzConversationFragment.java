package com.chatsdk.fragment;

import java.util.ArrayList;
import java.util.List;

import android.app.NotificationManager;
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
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.TextView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.AdapterView.OnItemLongClickListener;
import android.widget.ListView;

import com.chatsdk.AzOptions;
import com.chatsdk.ChatSdkClient;
import com.chatsdk.R;
import com.chatsdk.activity.ChatActivity;
import com.chatsdk.activity.ChatGroupActivity;
import com.chatsdk.activity.ChatRoomActivity;
import com.chatsdk.activity.GroupInfoActivity;
import com.chatsdk.adapter.ContactAdapter;
import com.chatsdk.adapter.ConversationAdapter;
import com.chatsdk.business.SendPacketBusiness;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.CallBack;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Notify;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.Group;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.service.NotifyService;
import com.chatsdk.view.dialog.AzConversationDialog;
import com.chatsdk.view.dialog.AzConversationDialog.ConversationDialogListener;
import com.chatsdk.view.dialog.AzDialog;
import com.chatsdk.view.dialog.AzDialog.BtnDialogListener;

public class AzConversationFragment extends MFragment implements CallBack {
    private ListView lvConversations;
    private View vLoadMore;
    private boolean isLoadMoreDone = false;
    private boolean isLoadMore = false;

    private ConversationAdapter adapter;
    private List<Conversation> conversations = new ArrayList<Conversation>();
    private List<Conversation> searchConversations = new ArrayList<Conversation>();
    private final String GET_CONVERSATIONS = "get_conversations";
    private final String UPDATE_CONVERSATION = "update_conversation";
    private final String DELETE_CONVERSATION = "delete_conversation";
    private BroadcastReceiver updateConversationReceiver;
    private BroadcastReceiver messageSentReceiver;
    private BroadcastReceiver messageDeliveredReceiver;
    private BroadcastReceiver userinfoReceiver;
    private BroadcastReceiver cancelMessageReceiver;
    private BroadcastReceiver conversationReadReceiver;
    private BroadcastReceiver updateInfoReceiver;
    private BroadcastReceiver makeGroupReceiver;
    private BroadcastReceiver listConversationReceiver;
    private BroadcastReceiver appStatusReceiver;

    private TextView tvNoResult;
    private String keySearch;

    //cac field cho forward
    private int isForward;//isForward =1 la forward
    private int msgForwardId;

    private int page = 2;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //get bundle
        Bundle bundle = getArguments();
        if (bundle != null) {
            isForward = bundle.getInt("isForward", 0);
            msgForwardId = bundle.getInt("msgForwardId", 0);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.chatsdk_fragment_conversation, null);

        lvConversations = (ListView) view.findViewById(R.id.lv_chat);
        vLoadMore = view.findViewById(R.id.v_loading);
        tvNoResult = (TextView) view.findViewById(R.id.tv_no_conversations);

        if (AzOptions.CODE_TYPE == 1) {//emma
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                lvConversations.setDivider(getResources().getDrawable(R.drawable.emma_dilivery, getActivity().getTheme()));
            } else {
                lvConversations.setDivider(getResources().getDrawable(R.drawable.emma_dilivery));
            }
        }

        initListenerView();

        registerBroadCastReceiver();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        // Get conversations
        getConversations();

        if (adapter != null) {
            try {
                adapter.removeSelection();
            } catch (NullPointerException e) {
            }
        }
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
                if (!adapter.getDeleteMode()) {
                    final Conversation conversation = (Conversation) adapter.getItem(position);
                    final int chatType = conversation.getChatType();
                    if (chatType == Constant.CHAT_TYPE_PRIVATE) {
                        Intent intent = new Intent(getActivity(), ChatActivity.class);
                        intent.putExtra("userId", conversation.getUserId());
                        intent.putExtra("fullname", conversation.getName());
                        intent.putExtra("avatar", conversation.getAvatar());
                        startActivity(intent);
                    } else if (chatType == Constant.CHAT_TYPE_GROUP) {
                        Group group = Common.userDb.getGroupByGroupId(conversation.getUserId());
                        Intent intent = new Intent(getActivity(), ChatGroupActivity.class);
                        intent.putExtra(Constant.USER_ID, conversation.getUserId());
                        intent.putExtra(Constant.FULL_NAME, conversation.getName());
                        intent.putExtra(Constant.AVATAR, conversation.getAvatar());
                        if (group != null && group.getPublicChat() == 1) {
                            intent.putExtra(Constant.MODE, ContactAdapter.MODE_CHOOSE_PUBLIC_CHAT);
                        }
                        startActivity(intent);
                    } else if (chatType == Constant.CHAT_TYPE_ROOM) {
                        Intent intent = new Intent(getActivity(), ChatRoomActivity.class);
                        startActivity(intent);
                    }

                    if (isForward == 1) {//co ban tin forward
                        IMMessage message = Common.messageDb.getMessageByMsgId(msgForwardId);
                        if (message != null) {
                            Utils.forward(message, conversation.getUserId(), conversation.getChatType());
                        }
                        getActivity().finish();
                    }
                } else {
                    // check
                    adapter.toggleSelection(position);
                }
            }
        });

        lvConversations.setOnItemLongClickListener(new OnItemLongClickListener() {

            @Override
            public boolean onItemLongClick(AdapterView<?> arg0, View view, final int position, long arg3) {
                if (isForward == 1) {
                    return true;
                }
                // onListItemCheck(position);
                // show delete dialog
                final Conversation conversation = (Conversation) adapter.getItem(position);
                AzConversationDialog dialog = new AzConversationDialog(getActivity(), position, conversation.getName(),
                        new ConversationDialogListener() {

                            @Override
                            public void onDeleteConversation() {
                                // delete luon conversation
                                AzDialog dialog = new AzDialog(getActivity());
                                dialog.setContent(getString(R.string.chatsdk_delete_conversation));
                                dialog.setPositive(getString(R.string.chatsdk_ok), new BtnDialogListener() {

                                    @Override
                                    public void onClick() {
                                        deleteConversation(position);
                                        adapter.notifyDataSetChanged();

                                        LocalBroadcastManager.getInstance(getActivity()).sendBroadcast(
                                                new Intent(Notify.UPDATE_NOTIFY.getValue()));
                                    }
                                });
                                dialog.setNegative(getString(R.string.chatsdk_cancel), null);
                                dialog.show();
                            }

                            @Override
                            public void onEditConversation() {
                                // hien thi check box delete
                                adapter.setDeleteMode();
                            }

                            @Override
                            public void onConversationDialogContactInfoClick() {
                                if (conversation.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
                                    AzContact azContact = UserManager.getInstance().getContactUserId(
                                            conversation.getUserId());
                                    ChatSdkClient.getInstance().getUserListener()
                                            .viewUserInfo(azContact.getChatSdkUserId());
                                } else {
                                    Intent intent = new Intent(getActivity(), GroupInfoActivity.class);
                                    intent.putExtra("userId", conversation.getUserId());
                                    startActivity(intent);
                                }
                            }
                        }, conversation.getChatType());
                dialog.show();
                return true;
            }
        });

        lvConversations.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView absListView, int scrollState) {
            }

            @Override
            public void onScroll(AbsListView absListView, int firstVisibleItem, int visibleItemCount, int totalItem) {
                if (firstVisibleItem > 0 && firstVisibleItem + visibleItemCount >= totalItem) {
                    if (keySearch != null && keySearch.length() > 0) {
                        //nothing
                    } else if (!isLoadMoreDone && !isLoadMore) {
                        isLoadMore = true;
                        vLoadMore.setVisibility(View.VISIBLE);
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                String minDateTime = "";
                                if (conversations.size() > 0)
                                    minDateTime = conversations.get(conversations.size() - 1).getDatetime();
                                final List<Conversation> newConversation = Common.messageDb.getConversations(minDateTime);
                                getActivity().runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (newConversation != null && newConversation.size() > 0) {
                                            for (int i = 0; i < newConversation.size(); i++) {
                                                Conversation conversation = newConversation.get(i);
                                                String datetime = conversation.getDatetime();
                                                conversation.setShortDate(Utils.getConversationTime(datetime, getActivity()));
                                            }
                                            conversations.addAll(newConversation);
                                            if (adapter == null) {
                                                adapter = new ConversationAdapter(getActivity(), conversations, Constant.CONVERSATION_TYPE_FRAGMENT);
                                                lvConversations.setAdapter(adapter);
                                            } else {
                                                adapter.setConversations(conversations);
                                            }
                                            isLoadMoreDone = false;
                                        } else {
                                            isLoadMoreDone = true;
                                        }
                                        vLoadMore.setVisibility(View.GONE);
                                        isLoadMore = false;

                                        //request lay them page conversation
                                        if (isLoadMoreDone) {
                                            SendPacketBusiness.getListConversation(page++);
                                        }
                                    }
                                });
                            }
                        }).start();
                    }
                }
            }
        });
    }

    private void registerBroadCastReceiver() {
        IntentFilter filter = new IntentFilter(Notify.UPDATE_CONVERSATION.getValue());
        updateConversationReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent intent) {
                if (getActivity() != null) {
                    int chatId = intent.getIntExtra("chatId", 0);
                    int chatType = intent.getIntExtra("chatType", 0);
                    if (chatType == Constant.CHAT_TYPE_BROADCAST)
                        return;
                    boolean isDelete = intent.getBooleanExtra("isDelete", false);
                    if (isDelete) {//delete message
                        if (Common.messageDb.getMessagesReadByUserId(chatId).size() == 0 && Common.messageDb.getMessagesUnreadByUserId(chatId).size() == 0) {
                            removeConversation(chatId);
                            Common.messageDb.deleteConversationByUserId(chatId);
                        }
                    } else {
                        Conversation conversation = Common.messageDb.getConversationByUserId(chatId, chatType);
                        if (conversation != null) {
                            boolean isUpdated = false;
                            for (Conversation conversation1 : conversations) {
                                if (conversation.getId() == conversation1.getId() && conversation.getChatType() == conversation1.getChatType()) {
                                    String datetime = conversation.getDatetime();
                                    conversation1.setShortDate(Utils.getConversationTime(datetime, getActivity()));
                                    conversation1.setMsgType(conversation.getMsgType());
                                    conversation1.setLastMsgId(conversation.getLastMsgId());
                                    conversation1.setDatetime(conversation.getDatetime());
                                    conversation1.setText(conversation.getText());
                                    conversation1.setName(conversation.getName());
                                    conversation1.setModified(conversation.getModified());
                                    conversation1.setAvatar(conversation.getAvatar());
                                    conversation1.setTotalUnread(conversation.getTotalUnread());
                                    conversation1.setState(conversation.getState());
                                    conversation1.setType(conversation.getType());
                                    isUpdated = true;
                                    break;
                                }
                            }
                            if (!isUpdated) {
                                conversations.add(conversation);
                            }
                            Utils.softConversation(conversations);

                            if (keySearch != null && keySearch.length() > 0) {
                                searchConversation(keySearch);
                            } else {
                                if (adapter == null) {
                                    adapter = new ConversationAdapter(getActivity(), conversations, Constant.CONVERSATION_TYPE_FRAGMENT);
                                    lvConversations.setAdapter(adapter);
                                } else {
                                    adapter.setConversations(conversations);
                                }

                                if (conversations.size() > 0) {
                                    tvNoResult.setVisibility(View.GONE);
                                } else {
                                    tvNoResult.setVisibility(View.VISIBLE);
                                }
                            }
                        }
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(updateConversationReceiver, filter);

        IntentFilter filter3 = new IntentFilter(Notify.MESSAGE_SENT.getValue());
        messageSentReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                int userId = data.getIntExtra(Constant.USER_ID, -1);
                updateConversation(userId, Constant.MESSAGE_SENT);
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(messageSentReceiver, filter3);

        IntentFilter filter4 = new IntentFilter(Notify.MESSAGE_DELIVER.getValue());
        messageDeliveredReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                int userId = data.getIntExtra(Constant.USER_ID, -1);
                updateConversation(userId, Constant.MESSAGE_DELIVERED);
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(messageDeliveredReceiver, filter4);

        IntentFilter filter5 = new IntentFilter(Notify.GET_USER_INFO.getValue());
        userinfoReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                AzContact contact = data.getParcelableExtra(Constant.CONTACT);
                for (int i = 0; i < conversations.size(); i++) {
                    Conversation conversation = conversations.get(i);
                    int userId = conversation.getUserId();
                    if (userId > 0 && userId == contact.getUserId()) {
                        String name = contact.getName();

                        String contactName = conversation.getName();
                        String avatar = contact.getAvatar();
                        String conAvatar = conversation.getAvatar();

                        if (!(name != null && contactName != null && name.equals(contactName) && avatar != null
                                && conAvatar != null && avatar.equals(conAvatar))) {
                            conversation.setAvatar(avatar);
                            conversation.setName(name);
                            adapter.notifyDataSetChanged();
                            Common.messageDb.updateConversation(conversation);
                        }
                        adapter.notifyDataSetChanged();
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(userinfoReceiver, filter5);

        IntentFilter filter6 = new IntentFilter(Notify.CANCEL_MESSAGE.getValue());
        cancelMessageReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                int msgId = data.getIntExtra(Constant.MESSAGE_ID, 0);
                int from = data.getIntExtra(Constant.USER_ID, 0);
                for (int i = 0; i < conversations.size(); i++) {
                    Conversation conversation = conversations.get(i);
                    if (conversation.getUserId() == from && conversation.getLastMsgId() == msgId) {
                        conversation.setState(Constant.MESSAGE_DELETED);
                        conversation.setText(getString(R.string.chatsdk_msg_deleted_text));
                        adapter.notifyDataSetChanged();
                        break;
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(cancelMessageReceiver, filter6);

        IntentFilter filter7 = new IntentFilter(Notify.UPDATE_CON_READ.getValue());
        conversationReadReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                int from = data.getIntExtra(Constant.USER_ID, 0);
                int chatType = data.getIntExtra("chatType", Constant.CHAT_TYPE_PRIVATE);
                updateConversationRead(from, chatType);
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(conversationReadReceiver, filter7);

        IntentFilter filter8 = new IntentFilter(Notify.UPDATE_INFO.getValue());
        updateInfoReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                int userId = data.getIntExtra(Constant.USER_ID, 0);
                AzContact contact = UserManager.getInstance().getContactUserId(userId);
                if (contact != null) {
                    for (int i = 0; i < conversations.size(); i++) {
                        Conversation conversation = conversations.get(i);
                        if (conversation.getUserId() == userId) {
                            conversation.setAvatar(contact.getAvatar());
                            String name = contact.getName();

                            conversation.setName(name);

                            adapter.notifyDataSetChanged();
                            updateConversation(conversation);
                            break;
                        }
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(updateInfoReceiver, filter8);

        IntentFilter filter11 = new IntentFilter(Notify.MAKE_CHAT_GROUP_NOTIFICATION.getValue());
        makeGroupReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                getConversations();
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(makeGroupReceiver, filter11);

        IntentFilter filter12 = new IntentFilter(Notify.GET_LIST_CONVERSATION.getValue());
        listConversationReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                isLoadMoreDone = intent.getIntExtra("done", 0) == 1;
                ArrayList<Conversation> conversations2 = intent.getParcelableArrayListExtra("conversations");

                for (Conversation conversation2 : conversations2) {
                    boolean isAdd = true;
                    for (Conversation conversation1 : conversations) {
                        if (conversation1.getUserId() == conversation2.getUserId() && conversation1.getChatType() == conversation2.getChatType()) {
                            conversations.set(conversations.indexOf(conversation1), conversation2);
                            isAdd = false;
                            break;
                        }
                    }
                    if (isAdd) {
                        conversations.add(conversation2);
                    }
                }
                Utils.softConversation(conversations);

                if (conversations.size() > 0) {
                    lvConversations.setVisibility(View.VISIBLE);
                    tvNoResult.setVisibility(View.GONE);
                } else {
                    lvConversations.setVisibility(View.GONE);
                    tvNoResult.setVisibility(View.VISIBLE);
                }

                if (keySearch != null && keySearch.length() > 0) {
                    searchConversation(keySearch);
                } else {
                    if (adapter == null) {
                        adapter = new ConversationAdapter(getActivity(), conversations, Constant.CONVERSATION_TYPE_FRAGMENT);
                        lvConversations.setAdapter(adapter);
                    } else {
                        adapter.setConversations(conversations);
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(listConversationReceiver, filter12);

        appStatusReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                //loading conversation
//                if (Common.appStatus == Constant.APP_STATUS_UPDATING_COMPLETE)
//                    getConversations();
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(appStatusReceiver, new IntentFilter(Notify.APP_STATUS.getValue()));
    }

    private void unRegisterBroadCastReceiver() {
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(updateConversationReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(messageSentReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(messageDeliveredReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(userinfoReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(cancelMessageReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(conversationReadReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(updateInfoReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(makeGroupReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(listConversationReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(appStatusReceiver);
    }

    private void deleteConversation(final int position) {
        final Conversation conversation = (Conversation) adapter.getItem(position);
        if (conversation == null) {
            return;
        }
        for (int i = 0; i < conversations.size(); i++) {
            if (conversations != null && conversations.size() >= (i + 1)
                    && conversations.get(i).getId() == conversation.getId())
                conversations.remove(i);
        }
        //send request to server
//        SendPacketBusiness.favoriteConversation(conversation.getUserId(), 2, conversation.getChatType());
        SendPacketBusiness.deleteConversation(conversation.getUserId(), Common.messageDb.getLastMsgCreatedByUserId(conversation.getUserId()), conversation.getChatType());

        NotifyService.favoriteConversation(0, conversation.getUserId(), 2, conversation.getChatType());
        conversation.setFavorite(0);
        Common.messageDb.updateConversationFavorite(conversation);
        Common.messageDb.deleteConversation(conversation.getId());
        Common.messageDb.clearMessagesByUserId(conversation.getUserId());

        // Clear notification
        @SuppressWarnings("static-access")
        NotificationManager nm = (NotificationManager) getActivity().getSystemService(
                getActivity().NOTIFICATION_SERVICE);
        nm.cancel(conversation.getUserId());
    }

    private void updateConversation(int fromUserId, int state) {
        int length = conversations.size();
        for (int i = 0; i < length; i++) {
            Conversation conversation = conversations.get(i);
            if (conversation.getUserId() == fromUserId) {
                conversation.setState(state);
                if (adapter != null) {
                    adapter.notifyDataSetChanged();
                }
                break;
            }
        }
    }

    private void updateConversationRead(int fromUserId, int chatType) {
        int length = conversations.size();
        for (int i = 0; i < length; i++) {
            Conversation conversation = conversations.get(i);
            if (conversation.getUserId() == fromUserId && conversation.getChatType() == chatType) {
                conversation.setTotalUnread(0);
                if (adapter != null) {
                    adapter.notifyDataSetChanged();
                }
                break;
            }
        }
    }

    private void getConversations() {
        if (getActivity() != null) {
            Object[] params = new Object[1];
            params[0] = GET_CONVERSATIONS;
            DataHandler dataHandler = new DataHandler(getActivity(), this);
            dataHandler.execute(params);
        }
    }

    private void doGetConversations() {
        conversations = Common.messageDb.getConversations("");
        isLoadMoreDone = false;
    }

    private void doneGetConversations() {
        if (getActivity() != null) {
            if (conversations.size() > 0) {
                tvNoResult.setVisibility(View.GONE);
                lvConversations.setVisibility(View.VISIBLE);
                for (int i = 0; i < conversations.size(); i++) {
                    Conversation conversation = conversations.get(i);
                    String datetime = conversation.getDatetime();
                    conversation.setShortDate(Utils.getConversationTime(datetime, getActivity()));
                }
            } else {
                tvNoResult.setVisibility(View.VISIBLE);
                lvConversations.setVisibility(View.GONE);
            }

            if (keySearch != null && keySearch.length() > 0) {
                searchConversation(keySearch);
            } else {
                if (adapter == null) {
                    adapter = new ConversationAdapter(getActivity(), conversations, Constant.CONVERSATION_TYPE_FRAGMENT);
                    lvConversations.setAdapter(adapter);
                } else {
                    adapter.setConversations(conversations);
                }
            }
        }
    }

    public void searchConversation(String key) {
        this.keySearch = key;
        searchConversations.clear();
        if (key.length() == 0) {
            if (adapter == null) {
                adapter = new ConversationAdapter(getActivity(), conversations, Constant.CONVERSATION_TYPE_FRAGMENT);
                lvConversations.setAdapter(adapter);
            } else {
                adapter.setConversations(conversations);
            }
            if (conversations.size() > 0) {
                tvNoResult.setVisibility(View.GONE);
                lvConversations.setVisibility(View.VISIBLE);
            } else {
                tvNoResult.setVisibility(View.VISIBLE);
                lvConversations.setVisibility(View.GONE);
            }
        } else {
            searchConversations = Utils.findConversationsByName(conversations, key);
            if (adapter == null) {
                adapter = new ConversationAdapter(getActivity(), searchConversations, Constant.CONVERSATION_TYPE_FRAGMENT);
                lvConversations.setAdapter(adapter);
            } else {
                adapter.setConversations(searchConversations);
            }
            if (searchConversations.size() > 0) {
                tvNoResult.setVisibility(View.GONE);
                lvConversations.setVisibility(View.VISIBLE);
            } else {
                tvNoResult.setVisibility(View.VISIBLE);
                lvConversations.setVisibility(View.GONE);
            }
        }
    }

    private void updateConversation(Conversation conversation) {
        Object[] params = new Object[2];
        params[0] = UPDATE_CONVERSATION;
        params[1] = conversation;
        DataHandler dataHandler = new DataHandler(getActivity(), this);
        dataHandler.execute(params);
    }

    private void doUpdateConversation(Conversation conversation) {
        Common.messageDb.updateConversation(conversation);
    }

    private void doneRemoveConversation() {
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void removeConversation(int userId) {
        Object[] params = new Object[2];
        params[0] = DELETE_CONVERSATION;
        params[1] = userId;
        DataHandler dataHandler = new DataHandler(getActivity(), this);
        dataHandler.execute(params);
    }

    private void doRemoveConversation(int userId) {
        for (int i = 0; i < conversations.size(); i++) {
            Conversation conversation = conversations.get(i);
            int cUserId = conversation.getUserId();
            if (userId == cUserId) {
                conversations.remove(i);
                break;
            }
        }
    }

    @Override
    public void start() {
    }

    @Override
    public void doWork(Object... params) {
        String strAction = (String) params[0];
        if (strAction.equals(GET_CONVERSATIONS)) {
            doGetConversations();
        } else if (strAction.equals(UPDATE_CONVERSATION)) {
            doUpdateConversation((Conversation) params[1]);
        } else if (strAction.equals(DELETE_CONVERSATION)) {
            doRemoveConversation((Integer) params[1]);
        }
    }

    @Override
    public void end(Object[] params) {
        String strAction = (String) params[0];
        if (strAction.equals(GET_CONVERSATIONS)) {
            doneGetConversations();
        } else if (strAction.equals(DELETE_CONVERSATION)) {
            doneRemoveConversation();
        }
    }
}
