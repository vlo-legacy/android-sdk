package com.chatsdk.listener;

public interface ChatSdkBlockUserListener {
	/**
	 * 
	 * @param chatSdkUserId
	 *            : client identity
	 * @param result
	 *            : =0: block/unblock successfully : !=0: block/unblock error
	 */
	public void onBlockReceiver(String chatSdkUserId, boolean isBlock, int result);
}
