package com.chatsdk.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.util.List;
import java.util.Map;

/**
 * 
 * @author Zaider
 */
public class MyHttpPost {

	private String boundary;
	private static final String newLine = "\r\n";
	private URL url;

	// public static void main(String[] args) throws Exception {
	// List<Map.Entry<String, String>> files = new ArrayList<Map.Entry<String,
	// String>>();
	// {
	// Map.Entry entry = new AbstractMap.SimpleEntry("image[]", "11.jpg");
	// files.add(entry);
	// }
	//
	// {
	// Map.Entry entry = new AbstractMap.SimpleEntry("voice",
	// "rrrrrrrrrrrrrr.m4a");
	// files.add(entry);
	// }
	//
	// Map<String, String> params = new HashMap<String, String>();
	// params.put("voiceDuration", "15");
	// params.put("tmpId", "124");
	//
	// System.out.println(simplePost(ChangeAvatarUtil.baseUrl +
	// "b/uploadphototmp", files, params));
	// }
	//
	// public static String simplePost(String url, List<Map.Entry<String,
	// String>> fileParams, Map<String, String> params) {
	// HuyHttpPost httpPost = new HuyHttpPost(url);
	// byte[] body = httpPost.createHttpPostBody(fileParams, params);
	// byte[] res = httpPost.sendPost(body);
	// if (res != null) {
	// return new String(res);
	// }
	// return null;
	// }

	public MyHttpPost(String stringUrl) {
		try {
			url = new URL(stringUrl);
			boundary = genBoundary();
		} catch (MalformedURLException ex) {
			ex.printStackTrace();
		}
	}

	public byte[] createHttpPostBody(
			List<Map.Entry<String, String>> fileParams,
			Map<String, String> params) {
		ByteArrayOutputStream bos = new ByteArrayOutputStream();

		// Params
		if (params != null && params.size() > 0) {
			StringBuilder res = new StringBuilder();

			for (Map.Entry<String, String> param : params.entrySet()) {
				String key = param.getKey();
				String value = param.getValue();

				// -----------------------------114852542324920
				// Content-Disposition: form-data; name="password"
				//
				// 123456
				res.append("--").append(boundary).append(newLine);
				res.append("Content-Disposition: form-data; name=\"")
						.append(key).append("\"").append(newLine);
				res.append(newLine);
				res.append(value).append(newLine);
			}

			// write to bos
			try {
				bos.write(res.toString().getBytes());
			} catch (IOException ex) {
				ex.printStackTrace();
			}
		}

		// Files
		if (fileParams != null && fileParams.size() > 0) {
			for (Map.Entry<String, String> entry : fileParams) {
				String fileParam = entry.getKey();
				String filePath = entry.getValue();

				File file = new File(filePath);
				byte[] fileBytes = Util.fileToBytes(file);
				if (fileBytes != null) {
					StringBuilder res = new StringBuilder();
					// -----------------------------114852542324920
					// Content-Disposition: form-data; name="image[]";
					// filename="test1.txt"
					// Content-Type: text/plain
					//
					// noi_dung_file_1
					res.append("--").append(boundary).append(newLine);
					res.append("Content-Disposition: form-data; name=\"")
							.append(fileParam).append("\"; filename=\"")
							.append(file.getName()).append("\"")
							.append(newLine);
					res.append("Content-Type: application/octet-stream")
							.append(newLine);
					res.append(newLine);

					// write to bos
					try {
						bos.write(res.toString().getBytes());
						bos.write(fileBytes);
						bos.write(newLine.getBytes());
					} catch (IOException ex) {
						ex.printStackTrace();
					}
				}
			}
		}

		// End
		StringBuilder res = new StringBuilder("--").append(boundary)
				.append("--").append(newLine);
		try {
			bos.write(res.toString().getBytes());
		} catch (IOException ex) {
			ex.printStackTrace();
		}

		return bos.toByteArray();
	}

	public byte[] sendPost(byte[] postBytes) {
		URLConnection connection;
		InputStream inputStream = null;
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		byte[] res = null;
		try {
			connection = (URLConnection) url.openConnection();
			connection.setRequestProperty("Connection", "close");
			connection.setRequestProperty("Content-Type",
					"multipart/form-data; boundary=" + boundary);
			connection.setDoOutput(true);
			OutputStream dout = connection.getOutputStream();
			dout.write(postBytes);
			dout.close();

			int ch;
			inputStream = connection.getInputStream();
			while ((ch = inputStream.read()) != -1) {
				bos.write(ch);
			}
			res = bos.toByteArray();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				if (bos != null) {
					bos.close();
				}
				if (inputStream != null) {
					inputStream.close();
				}
			} catch (Exception e2) {
				e2.printStackTrace();
			}
		}
		return res;
	}

	private static String genBoundary() {
		return "---------------------------" + System.currentTimeMillis();
	}
}
