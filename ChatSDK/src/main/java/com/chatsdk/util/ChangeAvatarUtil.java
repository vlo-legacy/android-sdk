package com.chatsdk.util;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.chatsdk.common.NetworkCommon;

/**
 * 
 * @author Zaider
 */
public class ChangeAvatarUtil {

	/**
	 * Thay doi avatar cho nguoi dung
	 * 
	 * @param userId
	 * @param filePath
	 * @param width
	 *            Chieu rong vung` anh muon crop
	 * param height
	 *            Chieu cao vung` anh muon crop
	 * @param x
	 *            Vi tri X vung` anh muon crop
	 * param y
	 *            Vi tri Y vung` anh muon crop
	 * @return avatarSmall URL moi'
	 */
	public static String simpleChange(int userId, String filePath, int width,
			int height, int x, int y) {
		String httpUploadResponse = uploadAvatarToTmpDir(filePath, width,
				height, x, y);
		if (httpUploadResponse != null) {
			String changeRes = moveAvatarFromTmp(httpUploadResponse, userId);

			if (changeRes != null) {
				try {
					JSONObject json = new JSONObject(changeRes);
					int r = json.getInt("r");
					if (r == 1) {
						JSONArray photos = json.getJSONArray("photos");
						if (photos.length() > 0) {
							JSONObject photo = (JSONObject) photos.get(0);
							String newAvatarSmall = photo.getString("url");
							return newAvatarSmall;
						}
					}
				} catch (JSONException e) {
					e.printStackTrace();
				}
			}
		}
		return null;
	}

	/**
	 * Di chuyen avatar tu` thu muc tmp sang chinh thuc
	 * 
	 * @param uploadAvatarToTmpDirResponse
	 * @param userId
	 *            ID cua user muon di chuyen avatar
	 * @return
	 */
	public static String moveAvatarFromTmp(String uploadAvatarToTmpDirResponse,
			int userId) {
		if (uploadAvatarToTmpDirResponse != null) {
			try {
				// {"ids":"","hash":"081ee9b2c075549d9e0119ccce27d0e7","tmpId":null,"time":1383720756}
				JSONObject httpResJson = new JSONObject(
						uploadAvatarToTmpDirResponse);
				String ids = httpResJson.getString("ids");
				String hash = httpResJson.getString("hash");
				int time = httpResJson.getInt("time");
				String key = Util.md5(userId + "_publicKey_postPhoto_" + time);

				String url = NetworkCommon.UPLOAD_BASE_URL + "moveavatar"
						+ "?ids=" + ids + "&hash=" + hash + "&time=" + time
						+ "&userId=" + userId + "&key=" + key;
				return HttpUtil.httpGet(url);
			} catch (JSONException e) {
				e.printStackTrace();
			}
		}

		return null;
	}

	/**
	 * Upload file anh len thu muc tmp tren server de chuan bi lam` avatar
	 * 
	 * param filePath
	 * param width
	 *            Chieu rong vung` anh muon crop
	 * param height
	 *            Chieu cao vung` anh muon crop
	 * param x
	 *            Vi tri X vung` anh muon crop
	 * param y
	 *            Vi tri Y vung` anh muon crop
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public static String uploadAvatarToTmpDir(String filePath, int width,
			int height, int x, int y) {
		List<Map.Entry<String, String>> files = new ArrayList<Map.Entry<String, String>>();
		Map.Entry entry = new AbstractMap.SimpleEntry("avatar", filePath);
		files.add(entry);

		Map<String, String> params = new HashMap<String, String>();
		params.put("width", width + "");
		params.put("height", height + "");
		params.put("x", x + "");
		params.put("y", y + "");
		return HttpUtil.httpMultipartPost(NetworkCommon.UPLOAD_BASE_URL, files, params);
	}
}
