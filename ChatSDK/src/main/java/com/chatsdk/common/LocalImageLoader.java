package com.chatsdk.common;

import com.chatsdk.universalimageloader.core.ImageLoader;

public class LocalImageLoader extends ImageLoader {

	private static LocalImageLoader instance;

	public static LocalImageLoader getInstance() {
		if (instance == null) {
			synchronized (ImageLoader.class) {
				if (instance == null) {
					instance = new LocalImageLoader();
				}
			}
		}
		return instance;
	}

}
