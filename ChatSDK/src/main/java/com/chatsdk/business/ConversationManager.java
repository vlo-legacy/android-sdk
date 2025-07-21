package com.chatsdk.business;

import com.chatsdk.database.model.Conversation;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Zaider
 */
public class ConversationManager {

    private ConversationManager() {
    }

    public static ConversationManager getInstance() {
        return ConversationManagerHolder.INSTANCE;
    }

    private static class ConversationManagerHolder {
        private static final ConversationManager INSTANCE = new ConversationManager();
    }

    private Map<Integer, Conversation> conversationMap = new HashMap<>();
    private Map<Integer, Integer> conversationLastMsgMap = new HashMap<>();

    public void addConversation(Conversation conversation) {
        conversationMap.put(Integer.valueOf(conversation.getId()), conversation);
    }

    public Conversation getConversation(int id) {
        return conversationMap.get(Integer.valueOf(id));
    }

    public void addConversationLastMsg(int id, int msgId) {
        conversationLastMsgMap.put(Integer.valueOf(id), Integer.valueOf(msgId));
    }

    public int getConversationLastMsg(int id) {
        return conversationLastMsgMap.get(Integer.valueOf(id));
    }

    public void clearAll() {
        conversationMap.clear();
        conversationLastMsgMap.clear();
    }
}
