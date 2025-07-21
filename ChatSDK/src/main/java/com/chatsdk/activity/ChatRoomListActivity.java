package com.chatsdk.activity;

import android.os.Bundle;
import androidx.fragment.app.FragmentManager;
import android.view.MenuItem;

import com.chatsdk.R;
import com.chatsdk.fragment.AzListRoomFragment;

/**
 * Created by tantn on 05/04/2016.
 */
public class ChatRoomListActivity extends CusActionbarActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.azstack_activity_contain);

        getSupportActionBar().setTitle(R.string.chatsdk_call_history);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        AzListRoomFragment azListRoomFragment = new AzListRoomFragment();
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction().add(R.id.v_contain, azListRoomFragment).commit();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            onBackPressed();
        }
        return true;
    }
}
