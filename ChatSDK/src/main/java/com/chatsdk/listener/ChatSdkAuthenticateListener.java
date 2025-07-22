package com.chatsdk.listener;

import com.chatsdk.ChatSdkClient;
import com.chatsdk.exception.ChatSdkException;

public interface ChatSdkAuthenticateListener {

	public void onAuthenticationChallenge(final ChatSdkClient client,
			final String nonce);

	public void onAuthenticated(ChatSdkClient client, String arg1);

	public void onAuthenticationError(ChatSdkClient client, ChatSdkException e);

	public void onDeauthenticated(ChatSdkClient client);
}
