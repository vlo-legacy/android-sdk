package com.chatsdk.business;

import java.util.HashMap;
import java.util.Map;

import android.os.AsyncTask;

/**
 * 
 * @author Zaider
 */
public class AsyncTaskProgressManager {

	private AsyncTaskProgressManager() {
	}

	public static AsyncTaskProgressManager getInstance() {
		return FileProgressHolder.INSTANCE;
	}

	private static class FileProgressHolder {
		private static final AsyncTaskProgressManager INSTANCE = new AsyncTaskProgressManager();
	}

	public Map<Integer, AsyncTask<Void, Integer, String>> mapProgress = new HashMap<Integer, AsyncTask<Void, Integer, String>>();

	public boolean containProgress(int msgId) {
		return mapProgress.containsKey(msgId);
	}

	public void putAsyncTaskByMsgid(int msgId, AsyncTask<Void, Integer, String> async) {
		mapProgress.put(msgId, async);
	}

	public AsyncTask<Void, Integer, String> getProgressByMsgid(int msgId) {
		return mapProgress.get(msgId);
	}

	public void removeAsyncTaskByMsgid(int msgId) {
		mapProgress.remove(msgId);
	}

	public void clearAll() {
		mapProgress.clear();
	}
}
