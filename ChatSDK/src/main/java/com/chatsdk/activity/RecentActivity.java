package com.chatsdk.activity;

import android.os.Bundle;
import androidx.fragment.app.FragmentManager;
import android.view.MenuItem;

import com.chatsdk.R;
import com.chatsdk.fragment.AzCallLogFragment;

public class RecentActivity extends CusActionbarActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.azstack_activity_contain);

        getSupportActionBar().setTitle(R.string.chatsdk_call_history);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        final AzCallLogFragment azRecentFragment = new AzCallLogFragment();
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction().add(R.id.v_contain, azRecentFragment).commit();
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
