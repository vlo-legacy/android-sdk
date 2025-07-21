package com.chatsdk.extralibs.gallery;

import java.io.File;
import java.util.ArrayList;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;

import com.chatsdk.R;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;

public class GunGPhotoAdapter extends BaseAdapter {
	private ArrayList<GunGPhoto> mImages;
	private LayoutInflater mInflater;
	private Context mContext;
	private GunGPhotoAdapterListener gunGPhotoAdapterListener;

	public GunGPhotoAdapter(Context context, ArrayList<GunGPhoto> images, GunGPhotoAdapterListener listener) {
		mContext = context;
		mImages = images;
		mInflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		gunGPhotoAdapterListener = listener;
	}

	@Override
	public int getCount() {
		return mImages.size();
	}

	@Override
	public Object getItem(int pos) {
		return mImages.get(pos);
	}

	@Override
	public long getItemId(int pos) {
		return pos;
	}

	public void selectImage(int pos) {
		boolean select = !mImages.get(pos).isSelected();
		if (select)
			GunGCommon.numSelected++;
		else if (GunGCommon.numSelected > 0)
			GunGCommon.numSelected--;
		mImages.get(pos).setSelected(select);
		notifyDataSetChanged();
	}

	public boolean isSelected(int pos) {
		return mImages.get(pos).isSelected();
	}

	@Override
	public View getView(final int position, View convertView, ViewGroup arg2) {
		ViewHolder holder;
		GunGPhoto image = mImages.get(position);
		if (convertView == null) {
			convertView = mInflater.inflate(R.layout.azstack_gung_item_photo, null);
			holder = new ViewHolder();
			holder.imvPhoto = (ImageView) convertView.findViewById(R.id.imv_photo);
			holder.cbSelect = (CheckBox) convertView.findViewById(R.id.cb_select);
			holder.vSelect = convertView.findViewById(R.id.v_select);
			if (GunGCommon.mode == GunGConfig.MODE_SELECT_ONE) {
				holder.cbSelect.setVisibility(View.GONE);
			}
			convertView.setTag(holder);
		} else {
			holder = (ViewHolder) convertView.getTag();
		}

		holder.cbSelect.setChecked(image.isSelected());
		displayPhoto(image, holder.imvPhoto);

		holder.vSelect.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				gunGPhotoAdapterListener.onCheckboxClick(position);
			}
		});

		holder.imvPhoto.setOnClickListener(new OnClickListener() {

			@Override
			public void onClick(View v) {
				gunGPhotoAdapterListener.onContentClick(position);
			}
		});

		return convertView;
	}

	private void displayPhoto(GunGPhoto image, ImageView imvPhoto) {
		try {
			String fileName = image.getName();
			// gen cache file path
			// String cacheFilePath = GunGConfig.GALARY_FOLDER + "/" + "IMG_" +
			// fileName + ".jpg";
			File file = new File(Utils.getAppSubDirectory(mContext, Constant.GALLERY_CACHE), "IMG_" + fileName + ".jpg");
			String cacheFilePath = file.getPath();

			Bitmap bm = GunGBitmapMemCacheManager.getInstance(mContext).getBitmapFromMemCache(cacheFilePath);

			if (bm == null) { // neu anh tuong ung filePath da duoc cache
				GunGBitmapWorkerTask task = new GunGBitmapWorkerTask(mContext, imvPhoto);
				task.setGenCacheFile(true);
				task.execute(image.getPath());
			} else {
				imvPhoto.setImageBitmap(bm);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private class ViewHolder {
		ImageView imvPhoto;
		CheckBox cbSelect;
		View vSelect;
	}

	public interface GunGPhotoAdapterListener {
		public void onContentClick(int position);

		public void onCheckboxClick(int position);
	}
}
