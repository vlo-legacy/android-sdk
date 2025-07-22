package com.chatsdk.activity;

import java.util.ArrayList;
import java.util.List;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnTouchListener;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.R;
import com.chatsdk.adapter.ContactAdapter;
import com.chatsdk.common.CallBack;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;

public class SelectContactChatActivity extends CusActionbarActivity implements CallBack {
    private static final String ACTION_GET_CONTACS = "get_contacts";

    public ListView lvContact;
    public ContactAdapter adapter;
    public List<AzContact> contacts = new ArrayList<AzContact>();
    public List<AzContact> searchContacts = new ArrayList<AzContact>();
    private TextView tvNoResult;
    private EditText etSearch;

    private int mode = 0;// chat, =1: call

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chatsdk_activity_choose_one_contact);

        mode = getIntent().getIntExtra("mode", ContactAdapter.MODE_CHOOSE_SINGLE);
        contacts = Utils.getListContactFromApp();

        initActionBar();
        setContentView();
        setViewListener();
        getContacts();
    }

    private void initActionBar() {
        TextView tvTitle = (TextView) findViewById(R.id.tv_title);
        if (mode == 0)
            tvTitle.setText(R.string.chatsdk_select_contact_chat);
        else
            tvTitle.setText(R.string.chatsdk_select_contact_call);
        View btnHome = findViewById(R.id.btn_home);
        btnHome.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
    }

    private void setContentView() {
        lvContact = (ListView) findViewById(R.id.lv_contacts);
        tvNoResult = (TextView) findViewById(R.id.tv_no_result);
        etSearch = (EditText) findViewById(R.id.et_search);
    }

    // get my contact
    private void getContacts() {
        Object[] params = new Object[1];
        params[0] = ACTION_GET_CONTACS;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    private void doGetContacts() {
        // yeu cau truyen vao list contact
        // contacts =
        // ChatSdkClient.getInstance().getContactListener().getListFriend();

        if (contacts == null) {
            return;
        } else {
            AzContact contactDb = null;
            for (AzContact contact : contacts) {
                if (contact.getUserId() == Constant.SERVICE_ID) {
                    contactDb = contact;
                    break;
                }
            }
            contacts.remove(contactDb);
            Utils.addContactHeader(contacts);
        }
    }

    private void doneGetContacts() {
        if (contacts != null) {
            adapter = new ContactAdapter(this, contacts, ContactAdapter.MODE_CHOOSE_SINGLE);
            lvContact.setAdapter(adapter);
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
        }
    }

    @Override
    public void end(Object[] params) {
        String action = (String) params[0];
        if (action.equals(ACTION_GET_CONTACS)) {
            doneGetContacts();
        }
    }

    private void setViewListener() {
        lvContact.setOnItemClickListener(new OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int position, long arg3) {
                AzContact contact = adapter.get(position);
                if (contact.getUserId() == Common.userId) {
                    Toast.makeText(getBaseContext(), getResources().getString(R.string.chatsdk_cannot_chat_yourself),
                            Toast.LENGTH_LONG).show();
                    return;
                }
                if (mode == 0) {
                    ChatSdkClient.getInstance().startChat(SelectContactChatActivity.this, contact.getChatSdkUserId(), contact.getName(),
                            contact.getAvatar());
                } else {
                    ChatSdkClient.getInstance().startCall(SelectContactChatActivity.this, contact.getChatSdkUserId(), contact.getName(),
                            contact.getAvatar());
                }
            }
        });
        lvContact.setOnTouchListener(new OnTouchListener() {

            @SuppressLint("ClickableViewAccessibility")
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                Utils.hideKeyboard(SelectContactChatActivity.this);
                return false;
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
                    adapter = new ContactAdapter(getBaseContext(), contacts, ContactAdapter.MODE_CHOOSE_SINGLE);
                    adapter.setMode(ContactAdapter.MODE_CHOOSE_SINGLE);
                    lvContact.setAdapter(adapter);
                    tvNoResult.setVisibility(View.GONE);
                } else {
                    searchContacts = Utils.findContactByName(contacts, newText.trim());
                    Utils.addContactHeader(searchContacts);
                    adapter = new ContactAdapter(getBaseContext(), searchContacts, ContactAdapter.MODE_CHOOSE_SINGLE);
                    adapter.setMode(ContactAdapter.MODE_CHOOSE_SINGLE);
                    lvContact.setAdapter(adapter);
                    if (searchContacts.size() != 0)
                        tvNoResult.setVisibility(View.GONE);
                    else
                        tvNoResult.setVisibility(View.VISIBLE);
                }
            }
        });
    }
}