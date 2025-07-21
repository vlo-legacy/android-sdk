package com.chatsdk.business;

import java.util.HashMap;
import java.util.Map;

import com.chatsdk.common.Common;
import com.chatsdk.database.model.Group;

/**
 * @author Zaider
 */
public class GroupManager {

    private GroupManager() {
    }

    public static GroupManager getInstance() {
        return FileProgressHolder.INSTANCE;
    }

    private static class FileProgressHolder {
        private static final GroupManager INSTANCE = new GroupManager();
    }

    public Map<Integer, Group> mapGroup = new HashMap<Integer, Group>();

    public boolean containGroup(int id) {
        Group group = getGroup(id);
        return group != null;
    }

    public void putGroupById(int id, Group group) {
        mapGroup.put(id, group);
    }

    public Group getGroupOrMakeNewById(int id) {
        if (containGroup(id))
            return mapGroup.get(Integer.valueOf(id));
        else {
            Group group = new Group();
            group.setGroupId(id);
            mapGroup.put(id, group);
            return group;
        }
    }

    public Group getGroup(int id) {
        Group group = mapGroup.get(Integer.valueOf(id));
        if (group == null) {
            group = Common.userDb.getGroupByGroupId(id);
            if (group != null)
                putGroupById(id, group);
        }
        return group;
    }

    public void removeGroupById(int id) {
        mapGroup.remove(id);
    }

    public int checkGroupReady(int id) {
        Group group = getGroup(id);
        if (group.getAllUserId().size() > 0) {
            return group.getAllUserId().get(0);
        } else {
            return 0;
        }
    }

    public void clearAll() {
        mapGroup.clear();
    }
}
