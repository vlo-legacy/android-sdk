package com.chatsdk.business;

import java.util.HashMap;
import java.util.Map;

import com.chatsdk.database.model.IMMessage;

/**
 * 
 * @author Zaider
 */
public class FileMessageManager {

	private FileMessageManager() {
	}

	public static FileMessageManager getInstance() {
		return FileProgressHolder.INSTANCE;
	}

	private static class FileProgressHolder {
		private static final FileMessageManager INSTANCE = new FileMessageManager();
	}

	public Map<Integer, IMMessage> mapFileMessage = new HashMap<Integer, IMMessage>();
	public Map<Integer, String> mapFileUrl = new HashMap<Integer, String>();

	public boolean containFileMessage(int msgId) {
		return mapFileMessage.containsKey(msgId);
	}

	public void putFileMessage(int msgId, IMMessage message) {
		mapFileMessage.put(msgId, message);
	}

	public IMMessage getFileMessageByMsgid(int msgId) {
		return mapFileMessage.get(msgId);
	}

	public void removeFileMessageByMsgid(int msgId) {
		mapFileMessage.remove(msgId);
	}

	public boolean containFileUrl(int msgId) {
		return mapFileUrl.containsKey(msgId);
	}

	public void putFileUrl(int msgId, String url) {
		mapFileUrl.put(msgId, url);
	}

	public String getFileUrlByMsgid(int msgId) {
		return mapFileUrl.get(msgId);
	}

	public void removeFileUrlByMsgid(int msgId) {
		mapFileUrl.remove(msgId);
	}

	public void clearAll() {
		mapFileMessage.clear();
		mapFileUrl.clear();
	}
}
