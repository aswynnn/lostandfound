package edu.infosys.lostFoundLocatorApplication.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SubscribeMapping;
import org.springframework.stereotype.Controller;
import org.springframework.beans.factory.annotation.Autowired;
import edu.infosys.lostFoundLocatorApplication.bean.ChatMessage;

import java.util.HashMap;
import java.util.Map;

@Controller
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private Map<String, String> activeUsers = new HashMap<>();

    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/public")
    public ChatMessage sendMessage(ChatMessage chatMessage) {
        return chatMessage;
    }

    @MessageMapping("/chat.addUser")
    @SendTo("/topic/public")
    public ChatMessage addUser(ChatMessage chatMessage) {
        String userId = chatMessage.getSender();
        if (userId != null) {
            activeUsers.put(chatMessage.getSessionId(), userId);
        }
        return chatMessage;
    }

    public void removeUser(String sessionId) {
        if (sessionId != null && activeUsers.containsKey(sessionId)) {
            String userId = activeUsers.get(sessionId);
            activeUsers.remove(sessionId);
            
            ChatMessage disconnectMessage = new ChatMessage();
            disconnectMessage.setType("LEAVE");
            disconnectMessage.setSender(userId);
            disconnectMessage.setSessionId(sessionId);
            
            messagingTemplate.convertAndSend("/topic/public", disconnectMessage);
        }
    }

    @SubscribeMapping("/user/queue/messages")
    public synchronized Map<String, String> getActiveUsers() {
        return new HashMap<>(activeUsers);
    }
}
