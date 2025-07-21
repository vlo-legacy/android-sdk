package com.chatsdk.business;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;

import android.os.AsyncTask;
import android.util.Log;

import com.chatsdk.R;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.IMMessage;

public class DownloadFileFromServer extends AsyncTask<Void, Integer, String> {
	private IMMessage imMessage;

	private InputStream input = null;
	private OutputStream output = null;
	private HttpURLConnection connection = null;
	boolean isStop = false;

	public void stop() {
		Log.i("UploadFileToServer", "UploadFileToServer: stop");
		if (connection != null) {
			try {
				isStop = true;
				connection.disconnect();
				connection = null;
			} catch (Exception e) {
			}
		}
		ProgressManager.getInstance().removeProgressByMsgid(imMessage.getMsgId());
	}

	public DownloadFileFromServer(IMMessage imMessage) {
		this.imMessage = imMessage;
	}

	@Override
	protected void onPreExecute() {
		// setting progress bar to zero
		super.onPreExecute();
		ProgressManager.getInstance().putProgressByMsgid(imMessage.getMsgId(), 0);
	}

	@Override
	protected String doInBackground(Void... params) {
		try {
			Log.i("DownloadFileFromServer", "url=" + imMessage.getFileUrl());
			URL url = new URL(imMessage.getFileUrl());
			connection = (HttpURLConnection) url.openConnection();
			connection.connect();

			// expect HTTP 200 OK, so we don't mistakenly save error report
			// instead of the file
			if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
				return "Server returned HTTP " + connection.getResponseCode() + " " + connection.getResponseMessage();
			}

			// this will be useful to display download percentage
			// might be -1: server did not report the length
			int fileLength = connection.getContentLength();

			// download the file
			input = connection.getInputStream();
			File file = new File(Utils.getAppSubDirectory(Common.context, Constant.FILE), imMessage.getText());
			output = new FileOutputStream(file);

			byte data[] = new byte[4096];
			long total = 0;
			int count;
			while (((count = input.read(data)) != -1)) {
				if (isStop) {
					break;
				}
				// allow canceling with back button
				if (isCancelled()) {
					input.close();
					return null;
				}
				total += count;
				// publishing the progress....
				if (fileLength > 0) { // only if total length is known
					int pr = (int) (total * 100 / fileLength);
					publishProgress(pr);
					ProgressManager.getInstance().putProgressByMsgid(imMessage.getMsgId(), pr);
				}
				output.write(data, 0, count);
			}
		} catch (SocketTimeoutException e) {
			e.printStackTrace();

			// xu ly timeout
			stop();
		} catch (Exception e) {
			e.printStackTrace();
			return e.toString();
		} finally {
			try {
				if (output != null)
					output.close();
				if (input != null)
					input.close();
			} catch (IOException ignored) {
			}

			if (connection != null)
				connection.disconnect();
		}
		return null;
	}

	@Override
	protected void onPostExecute(String resultUrl) {
		// neu progress<100 thi remove progress
		Log.i("DownloadFileFromServer", "resultUrl=" + resultUrl);
		try {
			int progress = ProgressManager.getInstance().getProgressByMsgid(imMessage.getMsgId());
			if (progress < 100 && !isStop) {
				ProgressManager.getInstance().removeProgressByMsgid(imMessage.getMsgId());
				Utils.reportMessage(Common.context, Common.context.getString(R.string.chatsdk_download_file_fail) + " "
						+ imMessage.getText());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		super.onPostExecute(resultUrl);
	}
}