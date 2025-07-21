package com.chatsdk.listener;

/**
 * Created by luannguyen on 12/10/2015.
 */
public interface AzStackGroupListener {

    public void onDoneCreateGroup(int groupId, int result, String tag);

    public void onAddUsersToGroup(int groupId);

    public void onDoneAddUsersToGroup(int groupId, int result);

    public void onCreateOrAddUsersToGroupError(int r);
}
