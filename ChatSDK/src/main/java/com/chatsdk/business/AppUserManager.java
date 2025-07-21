package com.chatsdk.business;

import java.util.HashMap;
import java.util.Map;

import com.chatsdk.database.model.AzContact;

public class AppUserManager {

	private AppUserManager() {
	}

	public static AppUserManager getInstance() {
		return AppUserManagerHolder.INSTANCE;
	}

	private static class AppUserManagerHolder {
		private static final AppUserManager INSTANCE = new AppUserManager();
	}

	private Map<String, AzContact> users = new HashMap<String, AzContact>();

	public void add(AzContact user) {
		users.put(user.getAzStackUserId(), user);
	}

	public AzContact get(String appUserId) {
		return users.get(appUserId);
	}
}
