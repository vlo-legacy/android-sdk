package com.chatsdk.activity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.appcompat.app.ActionBar;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.chatsdk.AzStackClient;
import com.chatsdk.R;
import com.chatsdk.adapter.ChatRoomMemberAdapter;
import com.chatsdk.business.RoomManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Notify;
import com.chatsdk.database.model.AzContact;
import com.chatsdk.view.dialog.AzDialog;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by VuVan on 05/04/2016.
 */
public class ChatRoomInfoActivity extends CusActionbarActivity {

    private BroadcastReceiver roomInfoReceiver;
    private BroadcastReceiver joinRoomResponseInfoReceiver;
    private BroadcastReceiver joinRoomInfoReceiver;
    private BroadcastReceiver leaveRoomReceiver;
    private BroadcastReceiver leaveRoomResponseReceiver;

    private ListView lvMemberRoom;
    private ChatRoomMemberAdapter memberAdapter;
    private LinearLayout btnJoinRoom;
    private ImageButton btnLeaveRoom;
    private List<AzContact> listRoomContact = new ArrayList<>();

    private int roomId;
    private String roomName;
    private MenuItem mMenu;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.azstack_activity_group_list);

        Bundle extras = getIntent().getExtras();
        if(RoomManager.getInstance().getCurrentRoom() != null){
            roomId = RoomManager.getInstance().getCurrentRoom().getRoomId();
            roomName = RoomManager.getInstance().getCurrentRoom().getRoomName();
        }else {
            roomId = extras.getInt(Constant.ROOM_ID, 0);
            roomName = extras.getString(Constant.ROOM_NAME);
        }

        initActionBar();
        showProgressDialog(R.string.chatsdk_loading);
        initComponentView();
//        Common.mSendPacketBusiness.joinRoom(roomId);

        registerReceiver();
    }

    @Override
    public void onPause() {
        super.onPause();
//        unregisterReceiver();
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        unregisterReceiver();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    private void initActionBar() {
        ColorDrawable colorDrawable = new ColorDrawable(Color.parseColor("#f9f9f9"));
        ActionBar actionBar = getSupportActionBar();
        actionBar.setBackgroundDrawable(colorDrawable);
        actionBar.setDisplayShowTitleEnabled(true);
        actionBar.setTitle(roomName);
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setHomeButtonEnabled(true);
    }

    public boolean onCreateOptionsMenu(Menu menu) {
//        getMenuInflater().inflate(R.menu.azstack_menu_activity_chat_room, menu);
//        mMenu = menu.findItem(R.id.chatsdk_menu_room_member);
//        mMenu.setVisible(false);
        return true;
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            onBackPressed();
        }
//        else if (id == R.id.chatsdk_menu_leave_room) {
//            diaLogLeaveRoom();
//        }
        return super.onOptionsItemSelected(item);
    }

    private void initComponentView() {
//        AzActionbarRelativeLayout layout = (AzActionbarRelativeLayout) findViewById(R.id.actionbar_left);
//        layout.setVisibility(View.GONE);
        RelativeLayout layoutList = (RelativeLayout) findViewById(R.id.layout_list);
        layoutList.setBackgroundColor(getResources().getColor(R.color.chatsdk_white));

        lvMemberRoom = (ListView) findViewById(R.id.groups);
        dismissProgressDialog();
        listRoomContact = RoomManager.getInstance().getListMembers();
        Log.e("size", listRoomContact.size()+"");
        memberAdapter = new ChatRoomMemberAdapter(this, listRoomContact);
        lvMemberRoom.setAdapter(memberAdapter);

        btnJoinRoom = (LinearLayout) findViewById(R.id.btn_join_room);
        btnJoinRoom.setVisibility(View.GONE);
        btnJoinRoom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ChatRoomInfoActivity.this, ChatRoomActivity.class);
                startActivity(intent);
            }
        });

        lvMemberRoom.setOnItemClickListener(new AdapterView.OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int position, long arg3) {
                // go to contact info
                try {
                    AzContact user = listRoomContact.get(position);
                    AzStackClient.getInstance().getUserListener().viewUserInfo(user.getAzStackUserId());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void registerReceiver() {
        IntentFilter filter = new IntentFilter(Notify.JOIN_ROOM.getValue());
        roomInfoReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
            }
        };

        LocalBroadcastManager.getInstance(getBaseContext()).registerReceiver(roomInfoReceiver, filter);

        IntentFilter filter1 = new IntentFilter(Notify.JOIN_ROOM_INFO.getValue());
        joinRoomInfoReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                listRoomContact = RoomManager.getInstance().getListMembers();
                memberAdapter = new ChatRoomMemberAdapter(context, listRoomContact);
                lvMemberRoom.setAdapter(memberAdapter);
                memberAdapter.notifyDataSetChanged();
            }
        };

        LocalBroadcastManager.getInstance(getBaseContext()).registerReceiver(joinRoomInfoReceiver, filter1);

        IntentFilter filter2 = new IntentFilter(Notify.JOIN_ROOM_RESPONE.getValue());
        joinRoomResponseInfoReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                dismissProgressDialog();
                int r = data.getIntExtra("r", 0);
                int roomId = data.getIntExtra("roomId", 0);
                if (RoomManager.getInstance().getCurrentRoom().getRoomId() == roomId) {
                    if (r == -2) {
                        listRoomContact = RoomManager.getInstance().getListMembers();
                        memberAdapter = new ChatRoomMemberAdapter(context, listRoomContact);
                        lvMemberRoom.setAdapter(memberAdapter);
                        memberAdapter.notifyDataSetChanged();
                    } else if (r == -3) {
                        Toast.makeText(ChatRoomInfoActivity.this, R.string.chatsdk_room_full,
                                Toast.LENGTH_SHORT).show();
                    }
                }
            }
        };

        LocalBroadcastManager.getInstance(getBaseContext()).registerReceiver(joinRoomResponseInfoReceiver, filter2);

        IntentFilter filter3 = new IntentFilter(Notify.LEAVE_ROOM.getValue());
        leaveRoomReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                AzContact contact = data.getParcelableExtra("member");
                memberAdapter.setList(contact);
            }
        };

        LocalBroadcastManager.getInstance(getBaseContext()).registerReceiver(leaveRoomReceiver, filter3);

        IntentFilter filter4 = new IntentFilter(Notify.LEAVE_ROOM_RESPONSE.getValue());
        leaveRoomResponseReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                int r = data.getIntExtra("r", -1);
                if (r == 0) {
                    unregisterReceiver();
                    RoomManager.getInstance().leaveRoom();
                    onBackPressed();
                }
            }
        };

        LocalBroadcastManager.getInstance(getBaseContext()).registerReceiver(leaveRoomResponseReceiver, filter4);
    }

    private void unregisterReceiver() {
        LocalBroadcastManager.getInstance(getBaseContext()).unregisterReceiver(roomInfoReceiver);
        LocalBroadcastManager.getInstance(getBaseContext()).unregisterReceiver(joinRoomResponseInfoReceiver);
        LocalBroadcastManager.getInstance(getBaseContext()).unregisterReceiver(joinRoomInfoReceiver);
        LocalBroadcastManager.getInstance(getBaseContext()).unregisterReceiver(leaveRoomReceiver);
        LocalBroadcastManager.getInstance(getBaseContext()).unregisterReceiver(leaveRoomResponseReceiver);
    }

    private void diaLogLeaveRoom() {
        AzDialog dialog = new AzDialog(ChatRoomInfoActivity.this);
        dialog.setContent(getString(R.string.chatsdk_content_leave_room, roomName));
        dialog.setNegative(ChatRoomInfoActivity.this.getString(com.chatsdk.R.string.chatsdk_cancel),
                new AzDialog.BtnDialogListener() {
                    @Override
                    public void onClick() {
                    }
                });
        dialog.setPositive(ChatRoomInfoActivity.this.getString(com.chatsdk.R.string.chatsdk_ok),
                new AzDialog.BtnDialogListener() {
                    public void onClick() {
                        Common.mSendPacketBusiness.sendRequestLeaveRoom(Common.userId, roomId);
                    }
                });
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }
}
