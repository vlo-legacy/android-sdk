package com.chatsdk.extralibs.draw;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.provider.MediaStore;
import android.provider.MediaStore.Images;

public class GunDrawBitmapUtils {
	@SuppressLint("DefaultLocale")
	public static void saveMediaEntry(Context context, File file, String displayName, long dateTaken) {
		ContentValues values = new ContentValues();
		values.put(Images.Media.DISPLAY_NAME, displayName);
		values.put(Images.Media.DATE_ADDED, dateTaken);
		values.put(Images.Media.DATE_TAKEN, dateTaken);
		values.put(Images.Media.DATE_MODIFIED, dateTaken);
		values.put(Images.Media.MIME_TYPE, "image/jpeg");

		File parentFile = file.getParentFile();
		String path = parentFile.getPath().toLowerCase();
		String name = parentFile.getName().toLowerCase();
		values.put(Images.ImageColumns.BUCKET_ID, path.hashCode());
		values.put(Images.ImageColumns.BUCKET_DISPLAY_NAME, name);
		values.put(Images.Media.SIZE, file.length());

		values.put(Images.Media.DATA, file.getPath());
		ContentResolver contentResolver = context.getContentResolver();
		contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
	}

	public static boolean saveBitmap(Context context, Bitmap bitmap) {
		saveMediaEntry(context, GunDrawSessionCommon.file, GunDrawSessionCommon.name, System.currentTimeMillis());

		String filePath = GunDrawSessionCommon.file.getPath();
		FileOutputStream out = null;
		try {
			out = new FileOutputStream(filePath);
			bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
			out.flush();
			out.close();
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		} finally {
			try {
				if (out != null) {
					out.close();
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return true;
	}
}
