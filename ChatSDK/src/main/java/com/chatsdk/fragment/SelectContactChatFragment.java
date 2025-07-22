package com.chatsdk.fragment;

import java.util.ArrayList;
import java.util.List;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.chatsdk.R;
import com.chatsdk.activity.ChatActivity;
import com.chatsdk.adapter.ContactAdapter;
import com.chatsdk.common.CallBack;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.AzContact;

public class SelectContactChatFragment extends MFragment implements CallBack {
	private static final String ACTION_GET_CONTACS = "get_contacts";

	public ListView lvContact;
	public ContactAdapter adapter;
	public List<AzContact> contacts = new ArrayList<AzContact>();
	public List<AzContact> searchContacts = new ArrayList<AzContact>();
	private TextView tvNoResult;
	private EditText etSearch;
	private View btnHome;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);

	}

	@Override
	public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
		View view = inflater.inflate(R.layout.chatsdk_fragment_select_contact_chat, null);

		lvContact = (ListView) view.findViewById(R.id.lv_contacts);
		tvNoResult = (TextView) view.findViewById(R.id.tv_no_result);
		etSearch = (EditText) view.findViewById(R.id.et_search);
		btnHome = view.findViewById(R.id.btn_home);
		TextView tvTitle = (TextView) view.findViewById(R.id.tv_title);
		tvTitle.setText(R.string.chatsdk_select_contact_chat);

		setViewListener();

		getContacts();

		return view;
	}

	// get my contact
	private void getContacts() {
		Object[] params = new Object[1];
		params[0] = ACTION_GET_CONTACS;
		DataHandler dataHandler = new DataHandler(getActivity(), this);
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
		}
		Utils.addContactHeader(contacts);
	}

	private void doneGetContacts() {
		adapter = new ContactAdapter(getActivity(), contacts, ContactAdapter.MODE_CHOOSE_SINGLE);
		lvContact.setAdapter(adapter);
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
		btnHome.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View arg0) {
				getActivity().finish();
			}
		});
		lvContact.setOnItemClickListener(new OnItemClickListener() {

			@Override
			public void onItemClick(AdapterView<?> arg0, View arg1, int position, long arg3) {
				AzContact contact = adapter.get(position);
				if (contact.getUserId() == Common.userId) {
					Toast.makeText(getActivity(), getResources().getString(R.string.chatsdk_cannot_chat_yourself),
							Toast.LENGTH_LONG).show();
					return;
				}
				Intent intent = new Intent(getActivity(), ChatActivity.class);
				intent.putExtra("appUserId", contact.getChatSdkUserId());
				intent.putExtra("fullname", contact.getName());
				intent.putExtra("avatar", contact.getAvatar());
				intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
				Common.context.startActivity(intent);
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
					adapter = new ContactAdapter(getActivity(), contacts, ContactAdapter.MODE_CHOOSE_SINGLE);
					adapter.setMode(ContactAdapter.MODE_CHOOSE_SINGLE);
					lvContact.setAdapter(adapter);
					tvNoResult.setVisibility(View.GONE);
				} else {
					searchContacts = Utils.findContactByName(contacts, newText.trim());
					Utils.addContactHeader(searchContacts);
					adapter = new ContactAdapter(getActivity(), searchContacts, ContactAdapter.MODE_CHOOSE_SINGLE);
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
