package com.chatsdk.business;

import com.chatsdk.common.Common;
import com.chatsdk.database.model.Group;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Zaider
 */
public class BroadcastManager {

    private BroadcastManager() {
    }

    public static BroadcastManager getInstance() {
        return FileProgressHolder.INSTANCE;
    }

    private static class FileProgressHolder {
        private static final BroadcastManager INSTANCE = new BroadcastManager();
    }

    public Map<Integer, Group> mapBroadcast = new HashMap<Integer, Group>();

    public boolean containBroadcast(int id) {
        Group group = getBroadcast(id);
        return group != null;
    }

    public void putGroupById(int id, Group group) {
        mapBroadcast.put(id, group);
    }

    public Group getGroupOrMakeNewById(int id) {
        if (containBroadcast(id))
            return mapBroadcast.get(Integer.valueOf(id));
        else {
            Group group = new Group();
            group.setGroupId(id);
            mapBroadcast.put(id, group);
            return group;
        }
    }

    public Group getBroadcast(int id) {
        Group group = mapBroadcast.get(Integer.valueOf(id));
        if (group == null) {
            group = Common.userDb.getBroadcastByBroadcastId(id);
            if (group != null)
                putGroupById(id, group);
        }
        return group;
    }

    public void removeGroupById(int id) {
        mapBroadcast.remove(id);
    }

    public int checkBroadcastReady(int id) {
        Group group = getBroadcast(id);
        if (group.getAllUserId().size() > 0) {
            return group.getAllUserId().get(0);
        } else {
            return 0;
        }
    }

    public void clearAll() {
        mapBroadcast.clear();
    }
}
