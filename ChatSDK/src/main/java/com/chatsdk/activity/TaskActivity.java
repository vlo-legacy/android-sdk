package com.chatsdk.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RelativeLayout;

import com.chatsdk.R;

/**
 * Created by VuVan on 19/05/2016.
 */
public class TaskActivity extends CusActionbarActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.view_msg_task);

        RelativeLayout view = (RelativeLayout)findViewById(R.id.bgTask);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(TaskActivity.this, TaskDetailActivity.class));
            }
        });
    }
}
