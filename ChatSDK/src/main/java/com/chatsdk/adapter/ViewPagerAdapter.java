package com.chatsdk.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ProgressBar;

import com.chatsdk.R;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.sephiroth.imagezoom.ImageViewTouch;
import com.chatsdk.sephiroth.imagezoom.ImageViewTouchBase;
import com.chatsdk.universalimageloader.core.ImageLoader;
import com.chatsdk.universalimageloader.core.assist.FailReason;
import com.chatsdk.universalimageloader.core.listener.ImageLoadingListener;

import java.util.ArrayList;

/**
 * Created by VuVan on 05/05/2016.
 */
public class ViewPagerAdapter extends PagerAdapter{

    private ArrayList<IMMessage> lstPhoto;
    private LayoutInflater inflater;
    private Context context;
    private ImageViewTouch imageView;
    private View headerView;
    private FrameLayout btnDownload, btnBack;
    private ProgressBar progressBar;
    private String fileUrl;

    private boolean downloadAble = true;
    private DownloadListener downloadListener;

    public ViewPagerAdapter(Context context, ArrayList<IMMessage> lstPhoto, DownloadListener downloadListener) {
        this.lstPhoto = lstPhoto;
        this.context = context;
        this.downloadListener = downloadListener;
        inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return lstPhoto.size();
    }

    @Override
    public boolean isViewFromObject(View view, Object object) {
        return view == ((FrameLayout) object);
    }

    @Override
    public Object instantiateItem(final ViewGroup container, final int position) {
        View itemView = inflater.inflate(R.layout.azstack_view_photo, container, false);
        imageView = (ImageViewTouch)itemView.findViewById(R.id.im_photo);
        imageView.setDisplayType(ImageViewTouchBase.DisplayType.FIT_TO_SCREEN);

        progressBar = (ProgressBar) itemView.findViewById(R.id.pr_loading);
        headerView = itemView.findViewById(R.id.v_header);
        headerView.setBackgroundColor(Color.parseColor("#00000000"));
        btnDownload = (FrameLayout)itemView.findViewById(R.id.btn_download);
        btnBack = (FrameLayout)itemView.findViewById(R.id.btn_home);
        btnBack.setVisibility(itemView.GONE);

        final IMMessage message = lstPhoto.get(position);
        fileUrl = message.getFileUrl();
        String path = message.getPath();
        if (path != null && path.length() > 10 && !path.equals(fileUrl)) {
            fileUrl = "file://" + path;
        }
        ImageLoader.getInstance().displayImage(fileUrl, imageView, new ImageLoadingListener() {
            @Override
            public void onLoadingStarted(String imageUri, View view) {
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onLoadingFailed(String imageUri, View view, FailReason failReason) {
                downloadAble = false;
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onLoadingComplete(String imageUri, View view, Bitmap loadedImage) {
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onLoadingCancelled(String imageUri, View view) {
                progressBar.setVisibility(View.GONE);
            }
        });

        btnDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (downloadAble) {
                    downloadListener.downloadClick(position, message.getPath());
                }
            }
        });

        imageView.setSingleTapListener(new ImageViewTouch.OnImageViewTouchSingleTapListener() {

            @Override
            public void onSingleTapConfirmed() {
                downloadListener.tabHintHeader();
//                if (btnDownload.getVisibility() == View.VISIBLE) {
//                    btnDownload.setVisibility(View.GONE);
//                } else {
//                    btnDownload.setVisibility(View.VISIBLE);
//                }
            }
        });
        downloadListener.disEnableViewPager(imageView);

        ((ViewPager) container).addView(itemView);
        return itemView;
    }

    @Override
    public void destroyItem(final ViewGroup container, int position, final Object object) {
        ((ViewPager) container).removeView((FrameLayout) object);
    }

    public interface DownloadListener {
        public void downloadClick(int position, String filePath);
        public void disEnableViewPager(ImageViewTouch image);
        public void tabHintHeader();
    }
}
