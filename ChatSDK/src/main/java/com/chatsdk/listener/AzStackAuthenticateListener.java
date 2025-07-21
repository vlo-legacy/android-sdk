package com.chatsdk.listener;

import com.chatsdk.AzStackClient;
import com.chatsdk.exception.AzStackException;

public interface AzStackAuthenticateListener {

	public void onAuthenticationChallenge(final AzStackClient client,
			final String nonce);

	public void onAuthenticated(AzStackClient client, String arg1);

	public void onAuthenticationError(AzStackClient client, AzStackException e);

	public void onDeauthenticated(AzStackClient client);
}
