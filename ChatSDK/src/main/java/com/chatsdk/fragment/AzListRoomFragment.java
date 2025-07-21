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
import android.widget.ListView;

import com.chatsdk.R;
import com.chatsdk.activity.ChatRoomActivity;
import com.chatsdk.adapter.ChatRoomAdapter;
import com.chatsdk.business.RoomManager;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Notify;
import com.chatsdk.database.model.AzRoom;
import com.chatsdk.view.dialog.AzDialog;

import java.util.ArrayList;
import java.util.List;

;

/**
 * Created by tantn on 21/01/2016.
 */
public class AzListRoomFragment extends MFragment {
    private BroadcastReceiver roomListReceiver;
    private BroadcastReceiver updateMemberReceiver;

    private ChatRoomAdapter chatRoomAdapter;
    private List<AzRoom> listRoom = new ArrayList<>();
    private ListView lvChatRoom;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
        registerReceiver();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.azstack_fragment_list_room, null);
        lvChatRoom = (ListView) view.findViewById(R.id.lv_list_room);
        setListenerView();

        showProgressDialog(getString(R.string.chatsdk_loading));
        Common.mSendPacketBusiness.getListRoom();
        return view;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        unregisterReceiver();
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    private void registerReceiver() {
        IntentFilter filter = new IntentFilter(Notify.LOAD_ROOM.getValue());
        roomListReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                dismissProgressDialog();
                listRoom = data.getParcelableArrayListExtra(Constant.LIST_ROOM);
                chatRoomAdapter = new ChatRoomAdapter(getActivity(), listRoom);
                lvChatRoom.setAdapter(chatRoomAdapter);
            }
        };

        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(roomListReceiver, filter);

        IntentFilter filter1 = new IntentFilter(Notify.UPDATE_MEMBER_ROOM.getValue());
        updateMemberReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent data) {
                int r = data.getIntExtra("r", 0);
                int state = data.getIntExtra("type", 0);
                int roomId = data.getIntExtra("roomId", 0);
                if (r == 0) {
                    chatRoomAdapter.setUpdateMember(state, roomId);
                }
            }
        };

        LocalBroadcastManager.getInstance(getActivity()).registerReceiver(updateMemberReceiver, filter1);
    }

    private void setListenerView() {
        lvChatRoom.setOnItemClickListener(new AdapterView.OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int position, long arg3) {
                // go to info room chat
                AzRoom room = listRoom.get(position);
                if (RoomManager.getInstance().getCurrentRoom() != null) {
                    if (RoomManager.getInstance().getCurrentRoom().getRoomId() == room.getRoomId()) {
                        Intent intent = new Intent(getActivity(), ChatRoomActivity.class);
                        intent.putExtra(Constant.ROOM_ID, room.getRoomId());
                        intent.putExtra(Constant.ROOM_NAME, room.getRoomName());
                        startActivity(intent);
                    } else {
                        dialogLeaveRoom(RoomManager.getInstance().getCurrentRoom(), room);
                    }
                } else {
                    Intent intent1 = new Intent(getActivity(), ChatRoomActivity.class);
                    intent1.putExtra(Constant.ROOM_ID, room.getRoomId());
                    intent1.putExtra(Constant.ROOM_NAME, room.getRoomName());
                    RoomManager.getInstance().joinNewRoom(room);
                    startActivity(intent1);
                }
            }
        });
    }

    private void unregisterReceiver() {
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(roomListReceiver);
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(updateMemberReceiver);
    }

    private void dialogLeaveRoom(final AzRoom room, final AzRoom newRoom) {
        AzDialog dialog = new AzDialog(getActivity());
        dialog.setContent(getString(R.string.chatsdk_content_leave_room_and_join_new_room, room.getRoomName(), newRoom.getRoomName()));
        dialog.setNegative(getString(com.chatsdk.R.string.chatsdk_cancel),
                new AzDialog.BtnDialogListener() {
                    @Override
                    public void onClick() {
                    }
                });
        dialog.setPositive(getString(com.chatsdk.R.string.chatsdk_ok),
                new AzDialog.BtnDialogListener() {

                    public void onClick() {
                        Intent intent1 = new Intent(getActivity(), ChatRoomActivity.class);
                        intent1.putExtra(Constant.ROOM_ID, newRoom.getRoomId());
                        intent1.putExtra(Constant.ROOM_NAME, newRoom.getRoomName());
                        RoomManager.getInstance().leaveRoom();
                        RoomManager.getInstance().joinNewRoom(newRoom);
                        startActivity(intent1);
                    }
                });
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

}
