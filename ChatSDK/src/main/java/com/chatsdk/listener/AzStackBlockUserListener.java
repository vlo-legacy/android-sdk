package com.chatsdk.listener;

public interface AzStackBlockUserListener {
	/**
	 * 
	 * @param azStackUserId
	 *            : client identity
	 * @param result
	 *            : =0: block/unblock successfully : !=0: block/unblock error
	 */
	public void onBlockReceiver(String azStackUserId, boolean isBlock, int result);
}
