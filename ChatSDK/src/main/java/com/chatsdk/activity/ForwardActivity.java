package com.chatsdk.activity;

import android.os.Bundle;
import androidx.fragment.app.FragmentManager;
import android.view.MenuItem;
import android.view.WindowManager;

import com.chatsdk.R;
import com.chatsdk.fragment.AzConversationFragment;

/**
 * Created by tantn on 7/25/2016.
 */
public class ForwardActivity extends CusActionbarActivity {
    private int msgForwardId;
    private int forwardId;
    private String forwardName;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        setContentView(R.layout.azstack_activity_contain);

        getSupportActionBar().setTitle(R.string.chatsdk_forward);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        msgForwardId = getIntent().getIntExtra("msgForwardId", -1);
        forwardId = getIntent().getIntExtra("forwardId", 0);
        forwardName = getIntent().getStringExtra("forwardName");

        //add fragment conversation
        AzConversationFragment azConversationFragment = new AzConversationFragment();
        Bundle bundle = new Bundle();
        bundle.putInt("isForward", 1);//forward
        bundle.putInt("msgForwardId", msgForwardId);
        azConversationFragment.setArguments(bundle);
        FragmentManager fragmentManager = getSupportFragmentManager();
        fragmentManager.beginTransaction().add(R.id.v_contain, azConversationFragment).commit();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int menuItemId = item.getItemId();
        if (menuItemId == android.R.id.home) {
            onBackPressed();
        }
        return true;
    }
}
