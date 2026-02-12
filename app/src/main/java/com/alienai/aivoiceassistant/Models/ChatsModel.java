package com.alienai.aivoiceassistant.Models;

import java.util.Map;

public class ChatsModel {

    String chatName;

    public ChatsModel() {
    }

    public ChatsModel(String chatName) {
        this.chatName = chatName;
    }

    public ChatsModel(Map<String, ?> all) {
        this.chatName = all+"";
    }

    public String getChatName() {
        return chatName;
    }

    public void setChatName(String chatName) {
        this.chatName = chatName;
    }
}
