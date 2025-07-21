package com.chatsdk.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.http.HttpEntity;
import org.apache.http.HttpHeaders;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.HttpClient;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

/**
 * 
 * @author Zaider
 */
@SuppressWarnings("deprecation")
public class HttpUtil {

	public static String httpGet(String url) {
		String res = null;

		HttpClient httpclient = new DefaultHttpClient();
		try {
			HttpGet httpGet = new HttpGet(url);
			httpGet.setHeader(HttpHeaders.CONNECTION, "close");

			HttpResponse response = httpclient.execute(httpGet);
			if (response.getStatusLine().getStatusCode() == 200) {
				HttpEntity resEntity = response.getEntity();
				if (resEntity != null) {
					byte[] resBytes = EntityUtils.toByteArray(resEntity);
					res = new String(resBytes);
					// EntityUtils.consume(resEntity);
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			try {
				httpclient.getConnectionManager().shutdown();
			} catch (Exception ignore) {
			}
		}

		return res;
	}

	/**
	 * 
	 * @param url
	 * @param fileParams
	 *            Cac cap param_name_file == file path
	 * @param params
	 *            Cac cap param_name == param_value
	 * @return
	 */
	public static String httpMultipartPost(String url, List<Map.Entry<String, String>> fileParams,
			Map<String, String> params) {
		MyHttpPost httpPost = new MyHttpPost(url);
		byte[] body = httpPost.createHttpPostBody(fileParams, params);
		byte[] res = httpPost.sendPost(body);
		if (res != null) {
			return new String(res);
		}
		return null;
	}

	public static String httpPost(String url, Map<String, String> params) {
		String res = null;
		HttpClient httpclient = new DefaultHttpClient();
		try {
			HttpPost httpPost = new HttpPost(url);
			ArrayList<NameValuePair> postParams = new ArrayList<NameValuePair>();
			for (Entry<String, String> entry : params.entrySet()) {
				postParams.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
			}
			httpPost.setEntity(new UrlEncodedFormEntity(postParams, "UTF-8"));
			HttpResponse response = httpclient.execute(httpPost);
			HttpEntity resEntity = response.getEntity();
			if (resEntity != null) {
				byte[] resBytes = EntityUtils.toByteArray(resEntity);
				res = new String(resBytes);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			try {
				httpclient.getConnectionManager().shutdown();
			} catch (Exception ignore) {
				ignore.printStackTrace();
			}
		}
		return res;
	}
}
