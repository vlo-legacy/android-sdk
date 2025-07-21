package com.chatsdk.common;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.json.JSONException;
import org.json.JSONObject;

import android.util.Log;

import com.chatsdk.database.model.Attachment;
import com.chatsdk.util.HttpUtil;

public class UploadFileUtils {
	/**
	 * Ham nay upload data len sever, tra ve duong dan cua file sau khi upload
	 * thanh cong
	 * 
	 * @param attachment
	 * @return
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static String uploadImageToServer(Attachment attachment) {
		List<Map.Entry<String, String>> files = new ArrayList<Map.Entry<String, String>>();
		Map.Entry entry = new AbstractMap.SimpleEntry("imgToUpload", attachment.getPath());
		files.add(entry);

		Map<String, String> params = new HashMap<String, String>();
		params.put("uid", Common.userId + "");
		params.put("msgId", attachment.getMessageId() + "");
		params.put("hash", Utils.md5(attachment.getMessageId() + Constant.HASH + Common.userId));
		String result = HttpUtil.httpMultipartPost(Constant.URL_UPLOAD_FILE_IMAGE, files, params);

		String strUrl = null;
		if (result != null) {
			try {
				JSONObject jsonResult = new JSONObject(result);
				if (jsonResult.getInt("status") > 0) {// upload successfully
					strUrl = jsonResult.getString("data");
				}
			} catch (JSONException e) {
				e.printStackTrace();
			}
		}
		return strUrl;
	}

	/**
	 * Ham nay upload data len sever, tra ve duong dan cua file sau khi upload
	 * thanh cong
	 * 
	 * @param attachment
	 * @return
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static String uploadAudioToServer(Attachment attachment) {
		List<Map.Entry<String, String>> files = new ArrayList<Map.Entry<String, String>>();
		Map.Entry entry = new AbstractMap.SimpleEntry("fileToUpload", attachment.getPath());
		files.add(entry);

		Map<String, String> params = new HashMap<String, String>();
		params.put("uid", Common.userId + "");
		params.put("msgId", attachment.getMessageId() + "");
		params.put("hash", Utils.md5(attachment.getMessageId() + Constant.HASH + Common.userId));
		String result = HttpUtil.httpMultipartPost(Constant.URL_UPLOAD_FILE, files, params);
		Log.i("TAG", "upload audio result" + result);
		String strUrl = null;
		if (result != null) {
			try {
				JSONObject jsonResult = new JSONObject(result);
				if (jsonResult.getInt("status") > 0) {// upload successfully
					strUrl = jsonResult.getString("data");
				}
			} catch (JSONException e) {
				e.printStackTrace();
			}
		}
		return strUrl;
	}

	/**
	 * Ham xu ly upload file
	 * 
	 * Dau vao truyen vao view va du lieu, type
	 * Upload len server va hien thi trang thai dang upload
	 * 
	 * thamso type: =0 image =1 voice =2 file
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public String uploadFileToServer(int msgId, String path, int type) {
		List<Map.Entry<String, String>> files = new ArrayList<Map.Entry<String, String>>();
		Entry entry = new AbstractMap.SimpleEntry("fileToUpload", path);
		files.add(entry);

		Map<String, String> params = new HashMap<String, String>();
		params.put("uid", Common.userId + "");
		params.put("msgId", msgId + "");
		params.put("hash", Utils.md5(msgId + Constant.HASH + Common.userId));
		String result = HttpUtil.httpMultipartPost(Constant.URL_UPLOAD_FILE, files, params);
		Log.i("TAG", "upload audio result" + result);
		String strUrl = null;
		if (result != null) {
			try {
				JSONObject jsonResult = new JSONObject(result);
				if (jsonResult.getInt("status") > 0) {// upload successfully
					strUrl = jsonResult.getString("data");
				}
			} catch (JSONException e) {
				e.printStackTrace();
			}
		}
		return strUrl;
	}
}
