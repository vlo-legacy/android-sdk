package com.chatsdk.extralibs.gallery;

import android.graphics.Bitmap;
import androidx.collection.LruCache;

public class GunGBitmapLruCache extends LruCache<String, Bitmap> {
	public static int getDefaultLruCacheSize() {
		final int maxMemory = (int) (Runtime.getRuntime().maxMemory() / 1024);
		final int cacheSize = maxMemory / 8;

		return cacheSize;
	}

	public GunGBitmapLruCache() {
		this(getDefaultLruCacheSize());
	}

	public GunGBitmapLruCache(int sizeInKiloBytes) {
		super(sizeInKiloBytes);
	}

	@Override
	protected int sizeOf(String key, Bitmap value) {
		return value.getRowBytes() * value.getHeight() / 1024;
	}
}