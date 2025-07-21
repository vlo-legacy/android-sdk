package com.chatsdk.business;

import java.util.HashMap;
import java.util.Map;

/**
 * 
 * @author Zaider
 */
public class ProgressManager {

	private ProgressManager() {
	}

	public static ProgressManager getInstance() {
		return FileProgressHolder.INSTANCE;
	}

	private static class FileProgressHolder {
		private static final ProgressManager INSTANCE = new ProgressManager();
	}

	public Map<Integer, Integer> mapProgress = new HashMap<Integer, Integer>();

	public boolean containProgress(int msgId) {
		return mapProgress.containsKey(msgId);
	}

	public void putProgressByMsgid(int msgId, int progress) {
		mapProgress.put(msgId, progress);
	}

	public int getProgressByMsgid(int msgId) {
		if (containProgress(msgId))
			return mapProgress.get(msgId);
		else
			return 0;
	}

	public void removeProgressByMsgid(int msgId) {
		mapProgress.remove(msgId);
	}

	public void clearAll() {
		mapProgress.clear();
	}
}
