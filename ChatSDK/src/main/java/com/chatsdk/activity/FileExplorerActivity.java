package com.chatsdk.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.ListView;

import com.chatsdk.AzStackClient;
import com.chatsdk.R;
import com.chatsdk.adapter.FileAdapter;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.FileUtils;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.CusFile;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FileExplorerActivity extends CusActionbarActivity {
    private List<CusFile> files = new ArrayList<CusFile>();
    private ListView lvFile;
    private FileAdapter fileAdapter;
    //	private TextView tvTitle;
    int count = 0;// dung de tinh xem dang o trang nao
    String pathCurrentFile;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.azstack_activity_file_explorer);
        initActionbar();
        setComponentView();
        setListenerView();
        initData();
    }

    @Override
    public void onBackPressed() {
        if (count > 1) {
            File file = new File(pathCurrentFile);
            getFiles(file.getParent());
            count--;
        } else if (count == 1) {
            initData();
        } else {
            finish();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                break;
            default:
                return super.onOptionsItemSelected(item);
        }
        return true;
    }

    private void initActionbar() {
//        tvTitle = (TextView) findViewById(R.id.tv_title);
        getSupportActionBar().setTitle(R.string.chatsdk_app_explorer);
//        View btnHome = findViewById(R.id.btn_home);
//        btnHome.setOnClickListener(new OnClickListener() {
//
//            @Override
//            public void onClick(View v) {
//                onBackPressed();
//            }
//        });
    }

    private void setComponentView() {
        lvFile = (ListView) findViewById(R.id.lv_file);
    }

    private void setListenerView() {
        lvFile.setOnItemClickListener(new OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int position, long arg3) {
                CusFile cusFile = (CusFile) fileAdapter.getItem(position);
                // check directory
                if (cusFile.getType() == CusFile.TYPE_BACK) {
                    onBackPressed();
                } else if (cusFile.getType() == CusFile.TYPE_DIRECTORY) {
                    getFiles(cusFile.getPath());
                    count++;
                } else {
                    // la file thi return
                    Intent intent = getIntent();
                    intent.putExtra("path", cusFile.getPath());
                    setResult(RESULT_OK, intent);
                    finish();
                }
            }
        });
    }

    private void initData() {
        count = 0;
        getSupportActionBar().setTitle(R.string.chatsdk_app_explorer);

        files = new ArrayList<CusFile>();
        String storagePath = FileUtils.getStorage(getBaseContext());
        CusFile storageFile = new CusFile();
        storageFile.setPath(storagePath);
        storageFile.setName(getString(R.string.chatsdk_external_storage));
        storageFile.setType(CusFile.TYPE_DIRECTORY);
        files.add(storageFile);

        String chatsdkPath = Utils.getAppDirectory(getBaseContext()).getAbsolutePath();
        CusFile azstacFile = new CusFile();
        azstacFile.setPath(chatsdkPath);
        azstacFile.setName(AzStackClient.getInstance().getAppName());
        azstacFile.setType(CusFile.TYPE_DIRECTORY);
        files.add(azstacFile);

        if (files == null)
            return;
        if (fileAdapter == null) {
            fileAdapter = new FileAdapter(getBaseContext(), files);
            lvFile.setAdapter(fileAdapter);
        } else
            fileAdapter.setFiles(files);
    }

    private void getFiles(String folder) {
        pathCurrentFile = folder;
        showProgressDialog(R.string.chatsdk_loading);
        Object[] params = new Object[2];
        params[1] = folder;
        DataHandler dataHandler = new DataHandler(this, this);
        dataHandler.execute(params);
    }

    @Override
    public void start() {
    }

    @Override
    public void doWork(Object... params) {
        String folder = (String) params[1];
        files = new ArrayList<CusFile>();
        CusFile cusFile = new CusFile();
        cusFile.setType(CusFile.TYPE_BACK);
        cusFile.setName("...");
        files.add(cusFile);
        List<CusFile> fs = FileUtils.getFiles(folder, null, 1);
        if (fs != null)
            if (fs.size() > 0)
                files.addAll(fs);
    }

    @Override
    public void end(Object[] params) {
        dismissProgressDialog();
        if (files == null)
            return;
        if (files.size() == 0)
            return;
        if (fileAdapter == null) {
            fileAdapter = new FileAdapter(getBaseContext(), files);
            lvFile.setAdapter(fileAdapter);
        } else
            fileAdapter.setFiles(files);
        getSupportActionBar().setTitle(pathCurrentFile);
    }
}
