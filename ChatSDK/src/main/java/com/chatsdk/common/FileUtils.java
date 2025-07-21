package com.chatsdk.common;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.regex.PatternSyntaxException;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.os.Environment;

import com.chatsdk.database.model.CusFile;

public class FileUtils {
	public static String getStorage(Context context) {
		if (Environment.getExternalStorageState().equals(android.os.Environment.MEDIA_MOUNTED)) {
			return Environment.getExternalStorageDirectory().getAbsolutePath();
		} else
			return null;
	}

	/**
	 * Get list file of directory
	 * 
	 * @param folder
	 *            : path of directory
	 * @param fileNamePattern
	 *            :
	 * @param sort
	 *            : =0: nosort, =1:sort, =2:reverse sort
	 * @return
	 * @throws PatternSyntaxException
	 */
	public static ArrayList<CusFile> getFiles(String folder, String fileNamePattern, int sort)
			throws PatternSyntaxException {
		ArrayList<CusFile> dics = new ArrayList<CusFile>();
		ArrayList<CusFile> files = new ArrayList<CusFile>();
		File file = new File(folder);
		if (!file.exists() || !file.isDirectory())
			return null;
		String[] subfiles = file.list();
		if (subfiles.length == 0)
			return null;
		for (int i = 0; i < subfiles.length; i++) {
			if (fileNamePattern == null || subfiles[i].matches(fileNamePattern)) {
				CusFile cusFile = new CusFile();
				String filePath = folder + "/" + subfiles[i];
				cusFile.setName(subfiles[i]);
				cusFile.setPath(filePath);
				// check type file
				cusFile.setType(checkTypeFile(filePath));
				if (cusFile.getType() == CusFile.TYPE_OTHER_FILE || cusFile.getType() == CusFile.TYPE_DOCUMENT
						|| cusFile.getType() == CusFile.TYPE_IMAGE || cusFile.getType() == CusFile.TYPE_MEDIA
						|| cusFile.getType() == CusFile.TYPE_VIDEO || cusFile.getType() == CusFile.TYPE_ZIP) {
					File f = new File(filePath);
					int length = (int) f.length() / 1024;
					cusFile.setSize(length);
					if (!cusFile.getName().substring(0, 1).equals("."))
						files.add(cusFile);
				} else {
					if (!cusFile.getName().substring(0, 1).equals("."))
						dics.add(cusFile);
				}
			}
		}
		if (files.size() == 0 && dics.size() == 0)
			return null;
		if (sort == 1) {
			Collections.sort(dics, new Comparator<CusFile>() {

				@Override
				public int compare(CusFile lhs, CusFile rhs) {
					String name1 = lhs.getName();
					if (name1 != null && name1.trim().length() > 0) {
						name1 = name1.trim();
					} else {
						name1 = "";
					}
					name1 = name1.toLowerCase();

					String name2 = rhs.getName();
					if (name2 != null && name2.trim().length() > 0) {
						name2 = name2.trim();
					} else {
						name2 = "";
					}
					name2 = name2.toLowerCase();
					return name1.compareTo(name2);
				}
			});
			Collections.sort(files, new Comparator<CusFile>() {

				@Override
				public int compare(CusFile lhs, CusFile rhs) {
					String name1 = lhs.getName();
					if (name1 != null && name1.trim().length() > 0) {
						name1 = name1.trim();
					} else {
						name1 = "";
					}
					name1 = name1.toLowerCase();

					String name2 = rhs.getName();
					if (name2 != null && name2.trim().length() > 0) {
						name2 = name2.trim();
					} else {
						name2 = "";
					}
					name2 = name2.toLowerCase();
					return name1.compareTo(name2);
				}
			});
		}
		dics.addAll(files);
		return dics;
	}

	public static int checkTypeFile(String path) {
		if (isDirectory(path)) {
			return CusFile.TYPE_DIRECTORY;
		} else if (isImage(path)) {
			return CusFile.TYPE_IMAGE;
		}
		return CusFile.TYPE_OTHER_FILE;
	}

	public static boolean isDirectory(String path) {
		if (new File(path).isDirectory()) {
			return true;
		} else if (new File(path).isFile()) {
			return false;
		}
		return false;
	}

	public static boolean isImage(String path) {
		BitmapFactory.Options options = new BitmapFactory.Options();
		options.inJustDecodeBounds = true;
		BitmapFactory.decodeFile(path, options);
		return options.outWidth != -1 && options.outHeight != -1;
	}
}
