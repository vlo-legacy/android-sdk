package com.chatsdk.activity;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.appcompat.app.AlertDialog;
import android.util.Log;
import android.view.Display;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.chatsdk.R;
import com.chatsdk.common.BitmapUtils;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.DataHandler;
import com.chatsdk.common.Notify;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.StickerSet;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class StickerDetailActivity extends CusActionbarActivity {
    private StickerSet mStickerSet;
    private ProgressBar prLoading;
    private Handler handler = new Handler();
    private TextView tvPercent;
    private boolean isStartedDownload = false;
    private View vLoadSticker;
    private boolean isDownloadDone = false;
    private boolean isCancel = false;
    private Button btnDownload;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.azstack_activity_sticker_detail);

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            mStickerSet = extras.getParcelable(Constant.STICKER_SET);
        } else if (savedInstanceState != null) {
            mStickerSet = savedInstanceState.getParcelable(Constant.STICKER_SET);
        }

        getSupportActionBar().setTitle(R.string.chatsdk_sticker);

        vLoadSticker = findViewById(R.id.v_loading);
        prLoading = (ProgressBar) findViewById(R.id.pr_loading);
        tvPercent = (TextView) findViewById(R.id.tv_percent);
        btnDownload = (Button) findViewById(R.id.btn_download);
        if (mStickerSet.getId() != 1) {
            btnDownload.setOnClickListener(this);
        }
        if (mStickerSet.isDownloaded()) {
            if (mStickerSet.getId() != 1) {
                btnDownload.setText(R.string.chatsdk_delete);
            } else {
                btnDownload.setText(R.string.chatsdk_downloaded);
            }
        } else {
            btnDownload.setText(R.string.chatsdk_download);
        }

        TextView tvName = (TextView) findViewById(R.id.tv_name);
        tvName.setText(mStickerSet.getName());

        ImageView imMiniCover = (ImageView) findViewById(R.id.im_mini_cover);
        Utils.displayPhoto(getBaseContext(), mStickerSet.getMiniCover(), imMiniCover);
        ImageView imFullCover = (ImageView) findViewById(R.id.im_full_cover);
        Utils.displayPhoto(getBaseContext(), mStickerSet.getFullCover(), imFullCover);
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        outState.putParcelable(Constant.STICKER_SET, mStickerSet);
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

    @Override
    public void onBackPressed() {
        if (!isStartedDownload) {
            super.onBackPressed();
        }
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btn_download) {
            if (!mStickerSet.isDownloaded()) {
                if (!isStartedDownload) {
                    isCancel = false;
                    isStartedDownload = true;
                    vLoadSticker.setVisibility(View.VISIBLE);
                    prLoading.setProgress(0);
                    btnDownload.setText(R.string.chatsdk_cancel);
                    loadSticker();
                } else {
                    if (isDownloadDone) {
                        Intent intent = new Intent(Notify.DONE_LOAD_STICKER.getValue());
                        intent.putExtra(Constant.ID, mStickerSet.getId());
                        LocalBroadcastManager.getInstance(StickerDetailActivity.this).sendBroadcast(intent);
                        finish();
                    } else {
                        isCancel = true;
                        isStartedDownload = false;
                        File file = new File(Utils.getAppSubDirectory(this, Constant.STICKER), String.valueOf(mStickerSet
                                .getId()));
                        File file2 = new File(Utils.getAppSubDirectory(this, Constant.STICKER), mStickerSet.getId() + ".zip");
                        Utils.deleteDirectory(file);
                        Utils.deleteFile(file2.getPath());
                        vLoadSticker.setVisibility(View.GONE);
                        btnDownload.setText(R.string.chatsdk_download);
                    }
                }
            } else {
                // Delete sticker
                AlertDialog.Builder builder = new AlertDialog.Builder(StickerDetailActivity.this);
                builder.setMessage(R.string.chatsdk_delete_sticker_set);
                builder.setNegativeButton(R.string.chatsdk_cancel, null);
                builder.setPositiveButton(R.string.chatsdk_ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String path = Common.stickerPath + "/" + mStickerSet.getId();
                        if (Utils.deleteDirectory(new File(path))) {
                            Common.modifiedStickerDone = true;
                            mStickerSet.setDownloaded(false);
                            btnDownload.setText(R.string.chatsdk_download);
                            Intent intent = new Intent(Notify.DONE_DELETE_STICKER.getValue());
                            intent.putExtra(Constant.ID, mStickerSet.getId());
                            LocalBroadcastManager.getInstance(StickerDetailActivity.this).sendBroadcast(intent);
                        } else {
                            Utils.reportMessage(StickerDetailActivity.this, getString(R.string.chatsdk_del_sticker_fail));
                        }
                    }
                });
                AlertDialog dialog = builder.create();
                dialog.show();
            }
        }
    }

    private void loadSticker() {
        DataHandler handler = new DataHandler(this, this);
        handler.execute(new Object[]{});
    }

    private void doLoadSticker() {
        try {
            URL url = new URL(mStickerSet.getUrl());
            final HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
            urlConnection.setRequestMethod("GET");
            urlConnection.setDoOutput(true);
            urlConnection.connect();
            Utils.log(mStickerSet.getUrl());
            if (urlConnection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                Log.e("TAG", "Bad server response : " + urlConnection.getResponseMessage());
                this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        isCancel = true;
                        isStartedDownload = false;
                        btnDownload.setText(R.string.chatsdk_download);
                        vLoadSticker.setVisibility(View.GONE);
                        Utils.reportMessage(getBaseContext(), getString(R.string.chatsdk_download_sticker_unsuccess));
                    }
                });
                return;
            }
            File file = new File(Utils.getAppSubDirectory(this, Constant.STICKER), mStickerSet.getId() + ".zip");
            FileOutputStream fileOutput = new FileOutputStream(file);
            InputStream inputStream = urlConnection.getInputStream();
            int totalSize = urlConnection.getContentLength();
            int downloadedSize = 0;
            byte[] buffer = new byte[1024];
            int bufferLength = 0;
            while (!isCancel && (bufferLength = inputStream.read(buffer)) > 0) {
                fileOutput.write(buffer, 0, bufferLength);
                downloadedSize += bufferLength;
                final int progress = (int) (downloadedSize * 100 / totalSize);
                handler.post(new Runnable() {

                    @Override
                    public void run() {
                        prLoading.setProgress(progress);
                        tvPercent.setText(progress + "%");
                    }
                });
            }
            fileOutput.close();
            File dest = Utils.getAppSubDirectory(this, Constant.STICKER);
            if (!dest.exists()) {
                dest.mkdir();
            }

            if (unzip(file.getPath(), dest.getPath())) {
                Utils.deleteFile(file.getPath());

                // Create sticker icons
                Display dm = ((WindowManager) getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay();
                @SuppressWarnings("deprecation")
                int iconWidth = dm.getWidth() / 4;
                String[] files = dest.list();
                if (files != null && files.length > 0) {
                    for (int i = 0; i < files.length; i++) {
                        String filename = files[i];
                        if (!filename.equals("icon.png") && filename.contains(".png")) {
                            File stickerFile = new File(dest, filename);
                            Bitmap bitmap = BitmapUtils.decodeFile(stickerFile);
                            bitmap = Bitmap.createScaledBitmap(bitmap, iconWidth, iconWidth, true);
                            File iconFile = new File(dest, filename);
                            FileOutputStream out = new FileOutputStream(iconFile);
                            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                            out.flush();
                            out.close();
                        }
                    }
                }

                isDownloadDone = true;
                isStartedDownload = false;
                Common.modifiedStickerDone = true;
                // notify done download sticker
                Intent intent = new Intent(Notify.DONE_LOAD_STICKER.getValue());
                intent.putExtra(Constant.ID, mStickerSet.getId());
                LocalBroadcastManager.getInstance(StickerDetailActivity.this).sendBroadcast(intent);

                handler.post(new Runnable() {

                    @Override
                    public void run() {
                        mStickerSet.setDownloaded(true);
                        vLoadSticker.setVisibility(View.GONE);
                        btnDownload.setText(R.string.chatsdk_delete);
                    }
                });
            }
            if (isCancel) {
                // Utils.deleteFile(dir.getPath());
                Utils.deleteFile(file.getPath());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean unzip(String _zipFile, String _location) {
        if (isCancel) {
            return false;
        }
        try {
            FileInputStream fin = new FileInputStream(_zipFile);
            ZipInputStream zin = new ZipInputStream(fin);
            ZipEntry ze = null;
            byte[] buffer = new byte[1024];
            int count;
            while ((ze = zin.getNextEntry()) != null) {
                if (ze.isDirectory()) {
                    String fileName = ze.getName();
                    File fmd = new File(_location, fileName);
                    fmd.mkdirs();
                    continue;
                }

                if (!isCancel && !ze.isDirectory()) {
                    String fileName = ze.getName();
                    File fileLocation = new File(_location, fileName);
                    FileOutputStream fout = new FileOutputStream(fileLocation);
                    while (!isCancel && (count = zin.read(buffer)) != -1) {
                        fout.write(buffer, 0, count);
                    }

                    zin.closeEntry();
                    fout.close();
                }

            }
            zin.close();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    @Override
    public void start() {

    }

    @Override
    public void doWork(Object... params) {
        doLoadSticker();
    }

    @Override
    public void end(Object[] params) {

    }
}
