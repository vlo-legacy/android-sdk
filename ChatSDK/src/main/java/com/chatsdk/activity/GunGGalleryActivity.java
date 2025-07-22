package com.chatsdk.activity;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AdapterView.OnItemClickListener;
import android.widget.GridView;

import com.chatsdk.AzUI;
import com.chatsdk.R;
import com.chatsdk.extralibs.gallery.GunGCommon;
import com.chatsdk.extralibs.gallery.GunGConfig;
import com.chatsdk.extralibs.gallery.GunGDirectory;
import com.chatsdk.extralibs.gallery.GunGDirectoryAdapter;
import com.chatsdk.extralibs.gallery.GunGPhoto;
import com.chatsdk.view.dialog.AzDialog;
import com.chatsdk.view.dialog.AzDialog.BtnDialogListener;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;

public class GunGGalleryActivity extends CusActionbarActivity {
    private ArrayList<GunGDirectory> mDirectories;
    private GridView gvGalery;
    private GunGDirectoryAdapter mAdapter;
//	private TextView tvNumSelected;
//	private ImageButton btnOk;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.chatsdk_gung_gallery);
        getSupportActionBar().setTitle(R.string.chatsdk_gallery);

        GunGCommon.mode = getIntent().getIntExtra("mode", GunGConfig.MODE_SELECT_MULTI);

        // init common
        GunGCommon.mDirectorySelected = null;
        GunGCommon.numSelected = 0;
        GunGCommon.isSendClicked = false;

        // initStorageDirectory();

        setComponentView();
        setViewListener();
        mDirectories = getListDirectory();

        mAdapter = new GunGDirectoryAdapter(getBaseContext(), mDirectories);
        gvGalery.setAdapter(mAdapter);
        mAdapter.notifyDataSetChanged();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (GunGCommon.isSendClicked) {
            onButtonSendClick();
        }
        if (GunGCommon.numSelected > 0) {
            getSupportActionBar().setSubtitle(GunGCommon.numSelected + "");
        } else {
            getSupportActionBar().setSubtitle("");
        }
        if (mAdapter != null)
            mAdapter.notifyDataSetChanged();
        invalidateOptionsMenu();
    }

    @Override
    public void onBackPressed() {
        if (GunGCommon.numSelected > 0) {
            AzDialog dialog = new AzDialog(GunGGalleryActivity.this);
            dialog.setContent(getString(R.string.chatsdk_discard_image_select, GunGCommon.numSelected));
            dialog.setNegative(getString(R.string.chatsdk_cancel), null);
            dialog.setPositive(getString(R.string.chatsdk_ok), new BtnDialogListener() {

                @Override
                public void onClick() {
                    GunGCommon.numSelected = 0;
                    onBackPressed();
                }
            });
            dialog.show();
        } else {
            finish();
            super.onBackPressed();
        }
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem sendItem = menu.findItem(R.id.chatsdk_menu_send);
        PorterDuffColorFilter greyFilter = new PorterDuffColorFilter(AzUI.getInstance(this).getIconColor(), PorterDuff.Mode.MULTIPLY);
        sendItem.getIcon().setColorFilter(greyFilter);
        sendItem.setVisible(false);
        if (GunGCommon.numSelected > 0) {
            sendItem.setVisible(true);
        } else {
            sendItem.setVisible(false);
        }
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.chatsdk_menu_send, menu);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int menuItemId = item.getItemId();
        if (menuItemId == android.R.id.home) {
            onBackPressed();
        } else if (menuItemId == R.id.chatsdk_menu_send) {
            onButtonSendClick();
        }

        return true;
    }


    private void setComponentView() {
        gvGalery = (GridView) findViewById(R.id.gv_galery);
    }

    private void setViewListener() {
        gvGalery.setOnItemClickListener(new OnItemClickListener() {

            @Override
            public void onItemClick(AdapterView<?> arg0, View arg1, int pos, long arg3) {
                Intent intent = new Intent(getBaseContext(), GunGDirectoryActivity.class);
                GunGCommon.mDirectorySelected = (GunGDirectory) mAdapter.getItem(pos);
                startActivity(intent);
            }
        });
    }

    private ArrayList<GunGDirectory> getListDirectory() {
        ArrayList<GunGDirectory> directoryList = new ArrayList<GunGDirectory>();
        HashMap<String, GunGDirectory> hashMap = new HashMap<String, GunGDirectory>();

        try {
            final String[] projection = {MediaStore.Images.Media.DISPLAY_NAME, MediaStore.Images.Media.DATA,
                    MediaStore.Images.Media._ID, MediaStore.Images.Media.DATE_ADDED};
            final String orderBy = MediaStore.Images.Media.DATE_ADDED + " DESC";

            Cursor cursor = getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, projection, null,
                    null, orderBy);

            if (cursor == null)
                return null;

            GunGDirectory dir = null;
            while (cursor.moveToNext()) {
                String imageName = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME));
                String imagePath = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA));
                String imageDate = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED));
                String parentPath = getParentPath(imagePath);
                String parentName = getParentName(imagePath);

                if (parentPath != null) {
                    dir = hashMap.get(parentPath);
                    if (dir == null) {
                        dir = new GunGDirectory();
                        dir.setPath(parentPath);
                        dir.setName(parentName);
                        dir.setDate(imageDate);

                        hashMap.put(parentPath, dir);
                    }

                    GunGPhoto image = new GunGPhoto();
                    image.setPath(imagePath);
                    image.setName(imageName);
                    image.setSelected(false);
                    dir.addImage(image);
                }
            }

            directoryList.addAll(hashMap.values());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // soft
        directoryList = softDirectory(directoryList);

        return directoryList;
    }

    public static ArrayList<GunGDirectory> softDirectory(ArrayList<GunGDirectory> dirs) {
        Collections.sort(dirs, new Comparator<GunGDirectory>() {

            @Override
            public int compare(GunGDirectory dir1, GunGDirectory dir2) {
                return dir2.getDate().compareTo(dir1.getDate());
            }
        });
        return dirs;
    }

    private String getParentPath(String filePath) {
        if (filePath == null)
            return "Other";

        File file = new File(filePath);
        if (file.exists()) {
            return file.getParent();
        } else {
            // reget with error file
            // String temp = filePath.substring(0, filePath.lastIndexOf("/"));
            return null;
        }
    }

    private String getParentName(String filePath) {
        if (filePath == null)
            return "Other";
        File file = new File(filePath);
        if (file.exists()) {
            return file.getParentFile().getName();
        } else {
            String temp = filePath.substring(0, filePath.lastIndexOf("/"));
            if (temp.indexOf("/") > 0) {
                temp = temp.substring(filePath.lastIndexOf("/"));
                return temp;
            }
        }
        return "Other";
    }

    public void onButtonSendClick() {
        GunGCommon.isSendClicked = false;
        Intent intent = new Intent();
        if (GunGCommon.numSelected > 0) {
            ArrayList<GunGPhoto> listImageSelected = new ArrayList<GunGPhoto>();
            for (GunGDirectory dir : mDirectories) {
                for (GunGPhoto image : dir.getListImage()) {
                    if (image.isSelected()) {
                        listImageSelected.add(image);
                    }
                }
            }
            intent.putExtra("listImageSelected", listImageSelected);
            setResult(RESULT_OK, intent);
        } else {
            setResult(RESULT_CANCELED);
        }
        finish();
    }
}
