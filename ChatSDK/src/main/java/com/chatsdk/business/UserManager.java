package com.chatsdk.business;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import com.chatsdk.common.Common;
import com.chatsdk.database.model.AzContact;

/**
 * @author Zaider
 */
public class UserManager {

    private UserManager() {
    }

    public static UserManager getInstance() {
        return UserManagerHolder.INSTANCE;
    }

    private static class UserManagerHolder {
        private static final UserManager INSTANCE = new UserManager();
    }

    private Map<Integer, AzContact> contacts = new HashMap<Integer, AzContact>();

    /**
     * Day la nhung contact can lan thong tin cua
     * Luu theo azStackUserId - contact
     */
    private Map<String, AzContact> contactNeedGetInfos = new HashMap<>();

    public AzContact getContactUserId(int userId) {
        AzContact contact = contacts.get(Integer.valueOf(userId));
        // khong co thi get trong db
        if (contact == null) {
            contact = Common.userDb.getContactByUserId(userId);
            if (contact != null) {
                addContact(contact);
            }
        }
        return contact;
    }

    public AzContact getContactByAzStackUserId(String azStackUserId) {
        if (contacts != null) {
            Iterator<Entry<Integer, AzContact>> iterator = contacts.entrySet().iterator();
            while (iterator.hasNext()) {
                Entry<Integer, AzContact> entry = iterator.next();
                AzContact contact2 = entry.getValue();
                if (contact2.getAzStackUserId() != null && contact2.getAzStackUserId().equals(azStackUserId)) {
                    return contact2;
                }
            }
        }
        AzContact contact = Common.userDb.getContactByAzStackUserId(azStackUserId);
        if (contact != null) {
            addContact(contact);
        }
        return contact;
    }

    public void addContact(AzContact contact) {
        contacts.put(contact.getUserId(), contact);
    }

    public Map<Integer, AzContact> getContacts() {
        return contacts;
    }

    public void setContacts(Map<Integer, AzContact> users) {
        this.contacts = users;
    }

    public void removeContactByUserId(int userId) {
        contacts.remove(userId);
    }

    public void clearAll() {
        contacts.clear();
        contactNeedGetInfos.clear();
    }

    public void addContactNeedGetInfo(AzContact contact) {
        contactNeedGetInfos.put(contact.getAzStackUserId(), contact);
    }

    public AzContact getContactNeedGetInfoByAzStackUserId(String azStackUserId) {
        return contactNeedGetInfos.get(azStackUserId);
    }

    public void removeContactNeedGetInfo(String azStackUserId) {
        contactNeedGetInfos.remove(azStackUserId);
    }
}
