package com.chatsdk.activity;

import android.content.Intent;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.GridView;
import android.widget.Toast;

import com.chatsdk.AzUI;
import com.chatsdk.R;
import com.chatsdk.common.LocalImageLoader;
import com.chatsdk.extralibs.gallery.GunGCommon;
import com.chatsdk.extralibs.gallery.GunGConfig;
import com.chatsdk.extralibs.gallery.GunGDirectory;
import com.chatsdk.extralibs.gallery.GunGPhotoAdapter;
import com.chatsdk.extralibs.gallery.GunGPhotoAdapter.GunGPhotoAdapterListener;
import com.chatsdk.universalimageloader.core.listener.PauseOnScrollListener;

public class GunGDirectoryActivity extends CusActionbarActivity implements GunGPhotoAdapterListener {
    private GridView gvGalery;
    private GunGPhotoAdapter mAdapter;
    //	private TextView tvActionbarTitle;
    private GunGDirectory mDirectory;
//	private TextView tvNumSelected;
//	private ImageButton btnOk;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.azstack_gung_directory);

        mDirectory = GunGCommon.mDirectorySelected;
        if (mDirectory == null)
            finish();

        setComponentView();
        setViewListener();

        mAdapter = new GunGPhotoAdapter(getBaseContext(), mDirectory.getListImage(), this);
        gvGalery.setAdapter(mAdapter);
        mAdapter.notifyDataSetChanged();
    }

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
        inflater.inflate(R.menu.azstack_menu_send, menu);

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int menuItemId = item.getItemId();
        if (menuItemId == android.R.id.home) {
            onBackPressed();
        } else if (menuItemId == R.id.chatsdk_menu_send) {
            GunGCommon.isSendClicked = true;
            finish();
        }

        return true;
    }


    private void setComponentView() {
        if (mDirectory.getName() != null)
            getSupportActionBar().setTitle(mDirectory.getName());
        gvGalery = (GridView) findViewById(R.id.gv_galery);
    }

    private void setViewListener() {
        gvGalery.setOnScrollListener(new PauseOnScrollListener(LocalImageLoader.getInstance(), false, false, null));
    }

    @Override
    public void onContentClick(int position) {
        if (GunGCommon.mode == GunGConfig.MODE_SELECT_MULTI) {
            // view photo
            String filePath = mDirectory.getPathImage(position);
            // goto previewview
            Intent intent = new Intent(GunGDirectoryActivity.this, ReviewPhotoActivity.class);
            intent.putExtra("path_ext", "file:///" + filePath);
            intent.putExtra("path", filePath);
            startActivity(intent);
        } else if (GunGCommon.mode == GunGConfig.MODE_SELECT_ONE) {
            // send luon
            onCheckboxClick(position);
            GunGCommon.isSendClicked = true;
            finish();
        }
    }

    @Override
    public void onCheckboxClick(int position) {
        if (GunGCommon.numSelected == GunGConfig.NUM_IMAGE_SEND_MAX && !mAdapter.isSelected(position)) {
            Toast.makeText(getBaseContext(), R.string.chatsdk_max_image_select, Toast.LENGTH_LONG).show();
        } else {
            if (!mAdapter.isSelected(position)) {
                mDirectory.setNumImageSelected(mDirectory.getNumImageSelected() + 1);

                // trong che do select one thi send luon
                if (GunGCommon.mode == GunGConfig.MODE_SELECT_ONE) {
                    GunGCommon.isSendClicked = true;
                    finish();
                }
            } else {
                mDirectory.setNumImageSelected(mDirectory.getNumImageSelected() - 1);
            }
            mAdapter.selectImage(position);
        }
        // update info
        if (GunGCommon.numSelected > 0) {
            getSupportActionBar().setSubtitle(GunGCommon.numSelected + "");
        } else {
            getSupportActionBar().setSubtitle("");
        }
        invalidateOptionsMenu();
    }
}
