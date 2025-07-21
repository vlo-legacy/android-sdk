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
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;

import com.chatsdk.AzStackClient;
import com.chatsdk.R;
import com.chatsdk.activity.FileDetailActivity;
import com.chatsdk.adapter.FileFolderAdapter;
import com.chatsdk.adapter.FilterFileAdapter;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.CallBack;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Notify;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.Conversation;
import com.chatsdk.database.model.IMFile;
import com.chatsdk.database.model.IMMessage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

;

/**
 * Created by tantn on 21/01/2016.
 */
public class AzFileFragment extends MFragment implements CallBack, FilterFileAdapter.FilterFileAdapterListener {
    private static final String ACTION_GET_ALL_FILE = "get_all_file";
    private static final String ACTION_FILTER_FILE = "action_filter_file";

    private BroadcastReceiver getFileReceiver;
    private BroadcastReceiver addNewFileReceiver;
    private BroadcastReceiver getFileByPageReceiver;

    private ListView lvFile;
    private TextView tabChat, tabMember, tabFile;
    private TextView tvNoFiles;
    private View vLoading;
    private ListView lvFilter;

    private FileFolderAdapter fileFolderAdapter;
    private List<IMFile> messages = new ArrayList<>();
    private List<IMFile> searchMessage = new ArrayList<>();
    private List<IMFile> allMessages = new ArrayList<>();
    private List<IMFile> allMessagesPhoto = new ArrayList<>();
    private List<IMFile> searchAllMessagesPhoto = new ArrayList<>();
    private List<AzContact> members = new ArrayList<>();
    private List<Integer> idMembers = new ArrayList<>();
    private List<Conversation> conversations = new ArrayList<>();
    private List<Integer> idConversations = new ArrayList<>();
    private List<String> strConversations = new ArrayList<>();
    private FilterFileAdapter filterFileAdapter;

    private String keySearch;

    private int currentIdMemberSelected, currentIdChatSelected, currentTypeFileSelected;
    private int currentPosMemberSelected, currentPosChatSelected, currentPosTypeFileSelected;
    private int positionTabSelected = -1;//ko chon tab nao

    private List<String> fileTypes;

    private Animation animationOpen, animationClose;

    private boolean isLoadMoreDone = false;
    private boolean isLoadMore = false;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);

        animationOpen = AnimationUtils.loadAnimation(getActivity(), R.anim.azstack_filter_file_open);
        animationClose = AnimationUtils.loadAnimation(getActivity(), R.anim.azstack_filter_file_close);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        unregisterBroadcastReceiver();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    private void registerBroadcastReceiver() {
        IntentFilter filter1 = new IntentFilter(Notify.UPDATE_ONE_PAGE_FILE.getValue());
        getFileReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                getAllFile(true);
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(getFileReceiver, filter1);

        IntentFilter filter2 = new IntentFilter(Notify.ADD_NEW_FILE.getValue());
        addNewFileReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                try {
                    IMMessage imMessage = intent.getParcelableExtra("message");
                    IMFile message = Utils.messageToFile(imMessage);
                    for (IMFile msg : messages) {
                        if (message.getMsgId() == msg.getMsgId())
                            return;
                    }
                    allMessages.add(0, message);
                    if (message.getType() == Constant.TYPE_PICTURE_SENT ||
                            message.getType() == Constant.TYPE_PICTURE_INCOME ||
                            message.getType() == Constant.TYPE_PICTURE_URL) {
                        allMessagesPhoto.add(0, message);
                    }
                    String datetime = message.getDatetime();
                    message.setShortDate(Utils.getConversationTime(datetime, getActivity()));

                    int fromId = message.getFromUserId();
                    AzContact contact = UserManager.getInstance().getContactUserId(fromId);
                    if (contact == null)
                        return;
                    if (!idMembers.contains(Integer.valueOf(contact.getUserId()))) {
                        idMembers.add(contact.getUserId());
                        members.add(contact);
                    }
                    if (!idConversations.contains(Integer.valueOf(message.getConversationId()))) {
                        idConversations.add(message.getConversationId());
                        Conversation conversation = Common.messageDb.getConversationByUserId(message.getFromUserId() == Common.userId ? message.getToUserId() : message.getFromUserId(), message.getChatType());
                        if (conversation != null) {
                            conversations.add(conversation);
                            strConversations.add(conversation.getName());
                        }
                    }
                    getFilterFile();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(addNewFileReceiver, filter2);

        IntentFilter filter3 = new IntentFilter(Notify.GET_FILE_BY_PAGE.getValue());
        getFileByPageReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                vLoading.setVisibility(View.GONE);
                int done = intent.getIntExtra("done", 0);
                if (done == 1) {
                    isLoadMoreDone = true;
                }
                int length = allMessages.size();
                List<IMFile> imFiles = intent.getParcelableArrayListExtra("files");
                for (IMFile imFile : imFiles) {
                    boolean isAdd = true;
                    for (IMFile imFile1 : allMessages) {
                        if (imFile.getSenderId() == imFile1.getSenderId() && imFile.getMsgId() == imFile1.getMsgId()) {
                            allMessages.set(allMessages.indexOf(imFile1), imFile);
                            isAdd = false;
                            break;
                        }
                    }
                    if (isAdd) {
                        allMessages.add(imFile);
                    }
                }

                Utils.sortFile(allMessages);
                if (allMessages.size() > length) {
                    getAllFile(false);
                } else {
                    messages = new ArrayList<>(allMessages);
                    if (fileFolderAdapter != null) {
                        fileFolderAdapter.setMessage(messages);
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(getFileByPageReceiver, filter3);
    }

    private void unregisterBroadcastReceiver() {
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(getFileReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(addNewFileReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(getFileByPageReceiver);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.azstack_fragment_file, container, false);
        lvFilter = (ListView) view.findViewById(R.id.lv_filter);
        lvFile = (ListView) view.findViewById(R.id.lv_file_all);
        tabChat = (TextView) view.findViewById(R.id.sp_chat);
        tabMember = (TextView) view.findViewById(R.id.sp_member);
        tabFile = (TextView) view.findViewById(R.id.sp_file);
        tvNoFiles = (TextView) view.findViewById(R.id.tv_no_result);
        vLoading = view.findViewById(R.id.v_loading);
        fileTypes = Arrays.asList(getResources().getStringArray(R.array.chatsdk_list_file_type));
        initComponentView();
        registerBroadcastReceiver();
        getAllFile(true);
        return view;
    }

    private void initComponentView() {
        tabChat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (lvFilter.getVisibility() == View.VISIBLE && positionTabSelected == 0) {
                    tabChat.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
                    tabMember.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
                    tabFile.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
                    tabChat.setBackgroundResource(R.color.chatsdk_tab_file_normal);
                    tabMember.setBackgroundResource(R.color.chatsdk_tab_file_normal);
                    tabFile.setBackgroundResource(R.color.chatsdk_tab_file_normal);
                    lvFile.setVisibility(View.VISIBLE);
                    closeListFilter(lvFilter);

                    if (currentPosChatSelected > 0) {
                        tabChat.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
                    }
                    if (currentPosMemberSelected > 0) {
                        tabMember.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
                    }
                    if (currentPosTypeFileSelected > 0) {
                        tabFile.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
                    }
                } else {
                    positionTabSelected = 0;
                    tabChat.setTextColor(getResources().getColor(R.color.chatsdk_app_color));
                    tabMember.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
                    tabFile.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
                    tabChat.setBackgroundResource(R.color.chatsdk_white);
                    tabMember.setBackgroundResource(R.color.chatsdk_tab_file_normal);
                    tabFile.setBackgroundResource(R.color.chatsdk_tab_file_normal);
                    filterFileAdapter = new FilterFileAdapter(getActivity(), null, strConversations, 0, AzFileFragment.this, currentPosMemberSelected, currentPosChatSelected, currentPosTypeFileSelected);
                    lvFilter.setAdapter(filterFileAdapter);
                    lvFilter.setVisibility(View.VISIBLE);
                    lvFile.setVisibility(View.GONE);
                    lvFilter.startAnimation(animationOpen);
                }
            }
        });
        tabMember.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (lvFilter.getVisibility() == View.VISIBLE && positionTabSelected == 1) {
                    tabChat.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
                    tabMember.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
                    tabFile.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
                    tabChat.setBackgroundResource(R.color.chatsdk_tab_file_normal);
                    tabMember.setBackgroundResource(R.color.chatsdk_tab_file_normal);
                    tabFile.setBackgroundResource(R.color.chatsdk_tab_file_normal);
                    lvFile.setVisibility(View.VISIBLE);
                    closeListFilter(lvFilter);

                    if (currentPosChatSelected > 0) {
                        tabChat.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
                    }
                    if (currentPosMemberSelected > 0) {
                        tabMember.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
                    }
                    if (currentPosTypeFileSelected > 0) {
                        tabFile.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
                    }
                } else {
                    positionTabSelected = 1;
                    tabChat.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
                    tabMember.setTextColor(getResources().getColor(R.color.chatsdk_app_color));
                    tabFile.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
                    tabChat.setBackgroundResource(R.color.chatsdk_tab_file_normal);
                    tabMember.setBackgroundResource(R.color.chatsdk_white);
                    tabFile.setBackgroundResource(R.color.chatsdk_tab_file_normal);
                    filterFileAdapter = new FilterFileAdapter(getActivity(), members, null, 1, AzFileFragment.this, currentPosMemberSelected, currentPosChatSelected, currentPosTypeFileSelected);
                    lvFilter.setAdapter(filterFileAdapter);
                    lvFilter.setVisibility(View.VISIBLE);
                    lvFile.setVisibility(View.GONE);
                    lvFilter.startAnimation(animationOpen);
                }
            }
        });
        tabFile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (lvFilter.getVisibility() == View.VISIBLE && positionTabSelected == 2) {
                    tabChat.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
                    tabMember.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
                    tabFile.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
                    tabChat.setBackgroundResource(R.color.chatsdk_tab_file_normal);
                    tabMember.setBackgroundResource(R.color.chatsdk_tab_file_normal);
                    tabFile.setBackgroundResource(R.color.chatsdk_tab_file_normal);
                    lvFile.setVisibility(View.VISIBLE);
                    closeListFilter(lvFilter);

                    if (currentPosChatSelected > 0) {
                        tabChat.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
                    }
                    if (currentPosMemberSelected > 0) {
                        tabMember.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
                    }
                    if (currentPosTypeFileSelected > 0) {
                        tabFile.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
                    }
                } else {
                    positionTabSelected = 2;
                    tabChat.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
                    tabMember.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
                    tabFile.setTextColor(getResources().getColor(R.color.chatsdk_app_color));
                    tabChat.setBackgroundResource(R.color.chatsdk_tab_file_normal);
                    tabMember.setBackgroundResource(R.color.chatsdk_tab_file_normal);
                    tabFile.setBackgroundResource(R.color.chatsdk_white);
                    filterFileAdapter = new FilterFileAdapter(getActivity(), null, fileTypes, 2, AzFileFragment.this, currentPosMemberSelected, currentPosChatSelected, currentPosTypeFileSelected);
                    lvFilter.setAdapter(filterFileAdapter);
                    lvFilter.setVisibility(View.VISIBLE);
                    lvFile.setVisibility(View.GONE);
                    lvFilter.startAnimation(animationOpen);
                }
            }
        });

        Utils.log("AzFileFragment init o day");
        lvFile.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long l) {
                try {
                    Utils.log("AzFileFragment click item");
                    Intent intent = new Intent(getActivity(), FileDetailActivity.class);
                    if (searchMessage.size() > 0) {
                        intent.putExtra("message", searchMessage.get(position));
//                        intent.putParcelableArrayListExtra("listPhoto", (ArrayList<? extends Parcelable>) searchAllMessagesPhoto);
                    } else {
                        intent.putExtra("message", messages.get(position));
//                        intent.putParcelableArrayListExtra("listPhoto", (ArrayList<? extends Parcelable>) allMessagesPhoto);
                    }
                    startActivity(intent);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        lvFile.setOnScrollListener(new AbsListView.OnScrollListener() {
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
                        vLoading.setVisibility(View.VISIBLE);
                        long lastUpdate = PrefUtils.getLong(Constant.PREF_OLDEST_LOADED_FILE, 0);
                        AzStackClient.getInstance().getFilesByPage(lastUpdate);
                    }
                }
            }
        });
    }

    private void getAllFile(boolean isLoadFromDb) {
        if (getActivity() != null) {
            Object[] params = new Object[2];
            params[0] = ACTION_GET_ALL_FILE;
            params[1] = isLoadFromDb;
            DataHandler dataHandler = new DataHandler(getActivity(), this);
            dataHandler.execute(params);
        }
    }

    private void doGetAllFile(boolean isLoadFromDb) {
        if (getActivity() != null) {
            if (isLoadFromDb) {
                allMessages = Common.messageDb.getAllFile();
            }
            members = new ArrayList<>();
            idMembers = new ArrayList<>();
            AzContact contactAll = new AzContact();
            contactAll.setName(getString(R.string.chatsdk_all_member));
            members.add(contactAll);
            conversations = new ArrayList<>();
            idConversations = new ArrayList<>();
            strConversations = new ArrayList<>();
            strConversations.add(getString(R.string.chatsdk_all_chat));
            for (int i = 0; i < allMessages.size(); i++) {
                IMFile message = allMessages.get(i);
                String datetime = message.getDatetime();
                message.setShortDate(Utils.getConversationTime(datetime, getActivity()));

                int fromId = message.getFromUserId();
                if (message.getChatType() == Constant.CHAT_TYPE_GROUP)
                    fromId = message.getSenderId();
                AzContact contact = UserManager.getInstance().getContactUserId(fromId);
                if (contact == null) {
                    continue;
                }
                if (!idMembers.contains(Integer.valueOf(contact.getUserId()))) {
                    idMembers.add(contact.getUserId());
                    members.add(contact);
                }
                if (!idConversations.contains(Integer.valueOf(message.getConversationId()))) {
                    idConversations.add(message.getConversationId());
                    Conversation conversation = Common.messageDb.getConversationByUserId(message.getFromUserId() == Common.userId ? message.getToUserId() : message.getFromUserId(), message.getChatType());
                    if (conversation != null) {
                        conversations.add(conversation);
                        strConversations.add(conversation.getName());
                    }
                }
                if (allMessages.get(i).getType() == Constant.TYPE_PICTURE_SENT ||
                        allMessages.get(i).getType() == Constant.TYPE_PICTURE_INCOME ||
                        allMessages.get(i).getType() == Constant.TYPE_PICTURE_URL) {
                    allMessagesPhoto.add(allMessages.get(i));
                }
            }
            doGetFilterFile();
        }
    }

    private void getFilterFile() {
        if (getActivity() != null) {
            lvFile.setVisibility(View.GONE);
            tvNoFiles.setVisibility(View.GONE);
            Object[] params = new Object[1];
            params[0] = ACTION_FILTER_FILE;
            DataHandler dataHandler = new DataHandler(getActivity(), this);
            dataHandler.execute(params);
        }
    }

    private void doGetFilterFile() {
        if (getActivity() != null) {
            messages = new ArrayList<>();
            //filter theo member
            if (currentIdMemberSelected == 0 && currentIdChatSelected == 0 && currentTypeFileSelected == 0) {
                messages = new ArrayList<>(allMessages);
            } else if (currentIdMemberSelected > 0 && currentIdChatSelected == 0 && currentTypeFileSelected == 0) {
                for (IMFile message : allMessages) {
                    int fromId = message.getChatType() == Constant.CHAT_TYPE_PRIVATE ? message.getFromUserId() : message.getSenderId();
                    if (fromId == currentIdMemberSelected) {
                        messages.add(message);
                    }
                }
            } else if (currentIdMemberSelected == 0 && currentIdChatSelected > 0 && currentTypeFileSelected == 0) {
                for (IMFile message : allMessages) {
                    if (message.getFromUserId() == currentIdChatSelected || message.getToUserId() == currentIdChatSelected) {
                        messages.add(message);
                    }
                }
            } else if (currentIdMemberSelected == 0 && currentIdChatSelected == 0 && currentTypeFileSelected > 0) {
                for (IMFile message : allMessages) {
                    if (message.getFileType() == currentTypeFileSelected) {
                        messages.add(message);
                    }
                }
            } else if (currentIdMemberSelected > 0 && currentIdChatSelected > 0 && currentTypeFileSelected == 0) {
                for (IMFile message : allMessages) {
                    int fromId = message.getChatType() == Constant.CHAT_TYPE_PRIVATE ? message.getFromUserId() : message.getSenderId();
                    if (fromId == currentIdMemberSelected && (message.getFromUserId() == currentIdChatSelected || message.getToUserId() == currentIdChatSelected)) {
                        messages.add(message);
                    }
                }
            } else if (currentIdMemberSelected == 0 && currentIdChatSelected > 0 && currentTypeFileSelected > 0) {
                for (IMFile message : allMessages) {
                    if (message.getFileType() == currentTypeFileSelected && (message.getFromUserId() == currentIdChatSelected || message.getToUserId() == currentIdChatSelected)) {
                        messages.add(message);
                    }
                }
            } else if (currentIdMemberSelected > 0 && currentIdChatSelected == 0 && currentTypeFileSelected > 0) {
                for (IMFile message : allMessages) {
                    int fromId = message.getChatType() == Constant.CHAT_TYPE_PRIVATE ? message.getFromUserId() : message.getSenderId();
                    if (fromId == currentIdMemberSelected && message.getFileType() == currentTypeFileSelected) {
                        messages.add(message);
                    }
                }
            } else if (currentIdMemberSelected > 0 && currentIdChatSelected > 0 && currentTypeFileSelected > 0) {
                for (IMFile message : allMessages) {
                    int fromId = message.getChatType() == Constant.CHAT_TYPE_PRIVATE ? message.getFromUserId() : message.getSenderId();
                    if (fromId == currentIdMemberSelected && message.getFileType() == currentTypeFileSelected && (message.getFromUserId() == currentIdChatSelected || message.getToUserId() == currentIdChatSelected)) {
                        messages.add(message);
                    }
                }
            }
        }
    }

    private void doneGetAllFile() {
        if (getActivity() != null) {
            if (messages.size() > 0) {
                lvFile.setVisibility(View.VISIBLE);
                tvNoFiles.setVisibility(View.GONE);
            } else {
                lvFile.setVisibility(View.GONE);
                tvNoFiles.setVisibility(View.VISIBLE);
            }

            if (keySearch != null && keySearch.length() > 0) {
                searchFile(keySearch);
            } else {
                if (fileFolderAdapter == null) {
                    fileFolderAdapter = new FileFolderAdapter(getActivity(), messages);
                    lvFile.setAdapter(fileFolderAdapter);
                } else {
                    fileFolderAdapter.setMessage(messages);
                }
            }
            isLoadMore = false;
        }
    }

    public void clearSearchMessage() {
        searchMessage.clear();
    }

    public void searchFile(String key) {
        this.keySearch = key;
        clearSearchMessage();
        if (key.length() == 0) {
            if (fileFolderAdapter == null) {
                fileFolderAdapter = new FileFolderAdapter(getActivity(), messages);
                lvFile.setAdapter(fileFolderAdapter);
            } else {
                fileFolderAdapter.setMessage(messages);
            }

            if (messages.size() > 0) {
                lvFile.setVisibility(View.VISIBLE);
                tvNoFiles.setVisibility(View.GONE);
            } else {
                lvFile.setVisibility(View.GONE);
                tvNoFiles.setVisibility(View.VISIBLE);
            }
        } else {
            searchMessage = Utils.findFileByName(messages, key);
            if (fileFolderAdapter == null) {
                fileFolderAdapter = new FileFolderAdapter(getActivity(), searchMessage);
                lvFile.setAdapter(fileFolderAdapter);
            } else {
                fileFolderAdapter.setMessage(searchMessage);
            }

            if (searchMessage.size() > 0) {
                lvFile.setVisibility(View.VISIBLE);
                tvNoFiles.setVisibility(View.GONE);
            } else {
                lvFile.setVisibility(View.GONE);
                tvNoFiles.setVisibility(View.VISIBLE);
            }
            for (int i = 0; i < searchMessage.size(); i++) {
                if (searchMessage.get(i).getType() == Constant.TYPE_PICTURE_SENT ||
                        searchMessage.get(i).getType() == Constant.TYPE_PICTURE_INCOME ||
                        searchMessage.get(i).getType() == Constant.TYPE_PICTURE_URL) {
                    searchAllMessagesPhoto.add(searchMessage.get(i));
                }
            }
        }
    }

    @Override
    public void start() {
    }

    @Override
    public void doWork(Object... params) {
        String action = (String) params[0];
        if (action.equals(ACTION_GET_ALL_FILE)) {
            doGetAllFile((Boolean) params[1]);
        } else if (action.equals(ACTION_FILTER_FILE)) {
            doGetFilterFile();
        }
    }

    @Override
    public void end(Object[] params) {
        String action = (String) params[0];
        if (action.equals(ACTION_GET_ALL_FILE)) {
            doneGetAllFile();
        } else if (action.equals(ACTION_FILTER_FILE)) {
            doneGetAllFile();
        }
    }

    @Override
    public void onMemberClick(String text, int position) {
        try {
            currentPosMemberSelected = position;
            if (position == 0) {//select all
                currentIdMemberSelected = 0;
                getFilterFile();
            } else {
                AzContact contact = members.get(position);
                currentIdMemberSelected = contact.getUserId();
                getFilterFile();
            }
            tabChat.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
            tabMember.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
            tabFile.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
            tabChat.setBackgroundResource(R.color.chatsdk_tab_file_normal);
            tabMember.setBackgroundResource(R.color.chatsdk_tab_file_normal);
            tabFile.setBackgroundResource(R.color.chatsdk_tab_file_normal);

            if (currentPosChatSelected > 0) {
                tabChat.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
            }
            if (currentPosMemberSelected > 0) {
                tabMember.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
            }
            if (currentPosTypeFileSelected > 0) {
                tabFile.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
            }

            tabMember.setText(text);
            closeListFilter(lvFilter);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onConversationClick(String text, int position) {
        try {
            currentPosChatSelected = position;
            if (position == 0) {//select all
                currentIdChatSelected = 0;
                getFilterFile();
            } else {
                Conversation conversation = conversations.get(position - 1);
                currentIdChatSelected = conversation.getUserId();
                getFilterFile();
            }
            tabChat.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
            tabMember.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
            tabFile.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
            tabChat.setBackgroundResource(R.color.chatsdk_tab_file_normal);
            tabMember.setBackgroundResource(R.color.chatsdk_tab_file_normal);
            tabFile.setBackgroundResource(R.color.chatsdk_tab_file_normal);

            if (currentPosChatSelected > 0) {
                tabChat.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
            }
            if (currentPosMemberSelected > 0) {
                tabMember.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
            }
            if (currentPosTypeFileSelected > 0) {
                tabFile.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
            }

            closeListFilter(lvFilter);
            tabChat.setText(text);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onFileTypeClick(String text, int position) {
        try {
            currentPosTypeFileSelected = position;
            if (position == 0) {//select all
                currentTypeFileSelected = 0;
                getFilterFile();
            } else {
                if (position == 3) {
                    currentTypeFileSelected = IMFile.FILE_TYPE_FILE;
                } else if (position == 2) {
                    currentTypeFileSelected = IMFile.FILE_TYPE_IMAGE;
                } else if (position == 1) {
                    currentTypeFileSelected = IMFile.FILE_TYPE_AUDIO;
                }
                getFilterFile();
            }
            tabChat.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
            tabMember.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
            tabFile.setTextColor(getResources().getColor(R.color.chatsdk_app_disable));
            tabChat.setBackgroundResource(R.color.chatsdk_tab_file_normal);
            tabMember.setBackgroundResource(R.color.chatsdk_tab_file_normal);
            tabFile.setBackgroundResource(R.color.chatsdk_tab_file_normal);

            if (currentPosChatSelected > 0) {
                tabChat.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
            }
            if (currentPosMemberSelected > 0) {
                tabMember.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
            }
            if (currentPosTypeFileSelected > 0) {
                tabFile.setTextColor(getResources().getColor(R.color.chatsdk_text_color));
            }

            closeListFilter(lvFilter);
            tabFile.setText(text);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // show button new msg trong contact information
    public void closeListFilter(final View mView) {
        positionTabSelected = -1;
        mView.clearAnimation();
        Animation animationClose = AnimationUtils.loadAnimation(getActivity(), R.anim.azstack_filter_file_close);
        animationClose.setAnimationListener(new Animation.AnimationListener() {

            @Override
            public void onAnimationStart(Animation animation) {
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                mView.setVisibility(View.GONE);
            }
        });
        mView.startAnimation(animationClose);
    }
}
