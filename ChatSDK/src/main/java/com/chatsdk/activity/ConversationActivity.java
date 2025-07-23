package com.chatsdk.activity;

import android.os.Bundle;
import androidx.fragment.app.FragmentManager;
import android.view.MenuItem;
import com.chatsdk.R;
import com.chatsdk.fragment.AzConversationFragment;

public class ConversationActivity extends CusActionbarActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chatsdk_activity_contain);

        getSupportActionBar().setTitle(R.string.chatsdk_chat_history);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        AzConversationFragment azConversationFragment = new AzConversationFragment();
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction().add(R.id.v_contain, azConversationFragment).commit();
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

