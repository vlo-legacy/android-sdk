package com.chatsdk.activity;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.appcompat.app.AlertDialog;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.R;
import com.chatsdk.business.UserManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DateTimeUtils;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.view.dialog.AzDialog;
import com.chatsdk.view.dialog.AzDialog.BtnDialogListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class RecentDetailActivity extends CusActionbarActivity {
    private static final int KEY_REQUEST_PERMISSION_CALL_PHONE = 15;
    private View btnCall, btnMessage, btnViewInfo, btnClearHistory;
    private int userId;
    private int type;
    private String chatSdkUserId;
    private String phoneNumber;
    private String name;
    private AzContact mContact = null;

    private TextView tvName, tvPhoneNumber;
    private LinearLayout vHistory;

    private List<IMMessage> messages = new ArrayList<IMMessage>();

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chatsdk_activity_recent_detail);

        chatSdkUserId = getIntent().getStringExtra("chatSdkUserId");
        phoneNumber = getIntent().getStringExtra("phoneNumber");
        name = getIntent().getStringExtra("name");
        userId = getIntent().getIntExtra("userId", 0);
        type = getIntent().getIntExtra("type", Constant.TYPE_CALL_OUT);

        if (type == Constant.TYPE_CALL_OUT || type == Constant.TYPE_CALL_IN) {
            mContact = new AzContact();
            if (phoneNumber == null)
                phoneNumber = name;

            mContact.setName(name);
            mContact.setChatSdkUserId(chatSdkUserId);
        } else
            mContact = UserManager.getInstance().getContactUserId(userId);

        initActionbar();
        initComponentView();
        initListenerView();
    }

    @Override
    public void onResume() {
        super.onResume();
        getRecents();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    private void initActionbar() {
        getSupportActionBar().setTitle(R.string.chatsdk_call_details);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int menuItemId = item.getItemId();
        if (menuItemId == android.R.id.home) {
            onBackPressed();
        }
        return true;
    }

    @SuppressLint("SetTextI18n")
    private void initComponentView() {
        btnCall = findViewById(R.id.btn_call);
        btnMessage = findViewById(R.id.btn_message);
        btnViewInfo = findViewById(R.id.btn_view_contact_info);
        btnClearHistory = findViewById(R.id.btn_delete_history);
        tvName = (TextView) findViewById(R.id.tv_name);
        tvPhoneNumber = (TextView) findViewById(R.id.tv_phone_number);
        vHistory = (LinearLayout) findViewById(R.id.v_history);

        if (type == Constant.TYPE_CALL_OUT) {
            btnMessage.setVisibility(View.GONE);
            btnViewInfo.setVisibility(View.GONE);
            if (mContact.getName() != null)
                tvName.setText(getString(R.string.chatsdk_outgoing_call) + " " + mContact.getName() + "");
            else
                tvName.setText(getString(R.string.chatsdk_outgoing_call));
        } else if (type == Constant.TYPE_CALL_IN) {
            btnMessage.setVisibility(View.GONE);
            btnViewInfo.setVisibility(View.GONE);
            tvName.setText(getString(R.string.chatsdk_incoming_call));
        } else
            tvName.setText(getString(R.string.chatsdk_call) + " " + mContact.getName() + "");

        tvPhoneNumber.setText(phoneNumber);
        if (phoneNumber == null || phoneNumber.length() == 0)
            tvPhoneNumber.setVisibility(View.GONE);
    }

    private void initListenerView() {
        btnCall.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                // goto activity call
                if (type == Constant.TYPE_CALL_OUT || type == Constant.TYPE_CALL_IN) {
                    Log.e("info call", mContact.getChatSdkUserId() + "-" + mContact.getName() + "-" + phoneNumber + "");
                    AlertDialog.Builder builder = new AlertDialog.Builder(RecentDetailActivity.this);
                    builder.setTitle(phoneNumber + "");
                    String[] action = getResources().getStringArray(R.array.list_action_callout);
                    builder.setItems(action, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            switch (which) {
                                case 0:
                                    ChatSdkClient.getInstance().startNewCallOut(RecentDetailActivity.this,
                                            mContact.getChatSdkUserId(), mContact.getName(), mContact.getAvatar(), phoneNumber, "");
                                    break;
                                case 1:
                                    try {
                                        Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + phoneNumber));
                                        if (ActivityCompat.checkSelfPermission(RecentDetailActivity.this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                                            requestPermissions(new String[]{Manifest.permission.CALL_PHONE}, KEY_REQUEST_PERMISSION_CALL_PHONE);
                                            return;
                                        }
                                        RecentDetailActivity.this.startActivity(intent);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                    break;
                                case 2:
                                    ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                                    ClipData clip = ClipData.newPlainText("phone", phoneNumber);
                                    clipboard.setPrimaryClip(clip);
                                    break;
                            }
                        }
                    });
                    builder.show();

                } else {
                    ChatSdkClient.getInstance().startCall(RecentDetailActivity.this, mContact.getChatSdkUserId(), mContact.getName(),
                            mContact.getAvatar());
                }
            }
        });
        btnMessage.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                ChatSdkClient.getInstance().startChat(RecentDetailActivity.this, mContact.getChatSdkUserId(), mContact.getName(),
                        mContact.getAvatar());
            }
        });
        btnViewInfo.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View v) {
                ChatSdkClient.getInstance().getUserListener().viewUserInfo(mContact.getChatSdkUserId());
            }
        });
        btnClearHistory.setOnClickListener(new OnClickListener() {

            @Override
            public void onClick(View arg0) {
                AzDialog dialog = new AzDialog(RecentDetailActivity.this);
                dialog.setContent(getString(R.string.chatsdk_clear_all_history));
                dialog.setNegative(getString(R.string.chatsdk_cancel), null);
                dialog.setPositive(getString(R.string.chatsdk_ok), new BtnDialogListener() {

                    @Override
                    public void onClick() {
                        for (IMMessage message : messages) {
                            Common.messageDb.deleteMessageById(message.getId());
                        }
                        finish();
                    }
                });
                dialog.show();
            }
        });
    }

    @SuppressLint("SetTextI18n")
    private void getRecents() {
        if (type == Constant.TYPE_CALL_OUT || type == Constant.TYPE_CALL_IN)
            messages = Common.messageDb.getMessageCallOutByPhoneNumber(phoneNumber);
        else
            messages = Common.messageDb.getMessageCallByUserId(userId);

        if (messages.size() > 0) {
            vHistory.setVisibility(View.VISIBLE);
        } else {
            vHistory.setVisibility(View.GONE);
        }
        // add to listview
        vHistory.removeAllViews();
        for (IMMessage message : messages) {
            try {
                LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                View child = inflater.inflate(R.layout.chatsdk_row_call_history, null);
                TextView tvDate = (TextView) child.findViewById(R.id.tv_date);
                TextView tvTime = (TextView) child.findViewById(R.id.tv_time);
                TextView tvCallTime = (TextView) child.findViewById(R.id.tv_call_time);
                ImageView imState = (ImageView) child.findViewById(R.id.im_state);

                SimpleDateFormat format = new SimpleDateFormat(Constant.DATETIME_FORMAT);
                Date date = format.parse(message.getDatetime());
                tvDate.setText(DateTimeUtils.getDay(date, getBaseContext()) + ", "
                        + DateTimeUtils.formatDate(date.getTime(), "dd/MM/yyyy"));
                tvTime.setText(DateTimeUtils.formatDate(date.getTime(), "HH:mm"));
                tvCallTime.setText(message.getText());

                switch (message.getType()) {
                    case Constant.TYPE_CALL_SENT:
                        imState.setVisibility(View.VISIBLE);
                        imState.setImageResource(R.drawable.chatsdk_ic_call_sent);
                        break;
                    case Constant.TYPE_CALL_TO:
                        imState.setVisibility(View.VISIBLE);
                        if (message.getState() == Constant.MESSAGE_CALL_MISSED)
                            imState.setImageResource(R.drawable.chatsdk_ic_call_miss);
                        else
                            imState.setImageResource(R.drawable.chatsdk_ic_call_to);
                        break;
                    default:
                        imState.setVisibility(View.GONE);
                        break;
                }
                vHistory.addView(child);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == KEY_REQUEST_PERMISSION_CALL_PHONE) {
            if (ActivityCompat.checkSelfPermission(RecentDetailActivity.this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + phoneNumber));
                RecentDetailActivity.this.startActivity(intent);
            }

        }

    }
}
