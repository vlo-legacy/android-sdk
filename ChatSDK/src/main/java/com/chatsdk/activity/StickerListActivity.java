package com.chatsdk.activity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.adapter.StickerSetAdapter;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Notify;
import com.chatsdk.database.model.StickerSet;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;

import java.util.List;

public class StickerListActivity extends CusActionbarActivity {

    private ListView lvStickers;
    private View vLoading;
    private StickerSetAdapter stickerSetAdapter;
    private BroadcastReceiver listStickerReceiver;
    private BroadcastReceiver doneLoadStickerReceiver;
    private BroadcastReceiver doneDeleteStickerReceiver;
    private TextView tvNoSticker;
    private List<StickerSet> stickerSets;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.azstack_activity_list_sticker);

        getSupportActionBar().setTitle(R.string.chatsdk_sticker_detail_title);

        lvStickers = (ListView) findViewById(R.id.lv_stickers);
        vLoading = findViewById(R.id.v_loading);
        tvNoSticker = (TextView) findViewById(R.id.tv_no_sticker);

        registerReceiver();

        // Load sticker set
        Packet packet = new Packet(ServiceType.LIST_STICKER_PACKET);
        PacketSenderThread.getInstance().send(packet);

        tvNoSticker.setVisibility(View.GONE);
        lvStickers.setVisibility(View.GONE);
        vLoading.setVisibility(View.VISIBLE);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        unregisterReceiver();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    private void registerReceiver() {
        IntentFilter filter = new IntentFilter(Notify.LIST_STICKER.getValue());
        listStickerReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context arg0, Intent data) {
                vLoading.setVisibility(View.GONE);
                stickerSets = data.getParcelableArrayListExtra(Constant.LIST_STICKER);
                if (stickerSets != null && stickerSets.size() > 0) {
                    tvNoSticker.setVisibility(View.GONE);
                    stickerSetAdapter = new StickerSetAdapter(StickerListActivity.this, stickerSets);
                    lvStickers.setAdapter(stickerSetAdapter);
                    lvStickers.setVisibility(View.VISIBLE);
                } else {
                    tvNoSticker.setVisibility(View.VISIBLE);
                    lvStickers.setVisibility(View.GONE);
                }
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(listStickerReceiver, filter);

        IntentFilter filter1 = new IntentFilter(Notify.DONE_LOAD_STICKER.getValue());
        doneLoadStickerReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context arg0, Intent data) {
                int id = data.getIntExtra(Constant.ID, 0);
                for (int i = 0; i < stickerSets.size(); i++) {
                    if (stickerSets.get(i).getId() == id) {
                        stickerSets.get(i).setDownloaded(true);
                        stickerSetAdapter.setStickerSets(stickerSets);
                        break;
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(doneLoadStickerReceiver, filter1);

        IntentFilter filter2 = new IntentFilter(Notify.DONE_DELETE_STICKER.getValue());
        doneDeleteStickerReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context arg0, Intent data) {
                int id = data.getIntExtra(Constant.ID, 0);
                for (int i = 0; i < stickerSets.size(); i++) {
                    if (stickerSets.get(i).getId() == id) {
                        stickerSets.get(i).setDownloaded(false);
                        stickerSetAdapter.setStickerSets(stickerSets);
                        break;
                    }
                }
            }
        };
        LocalBroadcastManager.getInstance(this).registerReceiver(doneDeleteStickerReceiver, filter2);
    }

    private void unregisterReceiver() {
        LocalBroadcastManager.getInstance(this).unregisterReceiver(listStickerReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(doneLoadStickerReceiver);
        LocalBroadcastManager.getInstance(this).unregisterReceiver(doneDeleteStickerReceiver);
    }
}
