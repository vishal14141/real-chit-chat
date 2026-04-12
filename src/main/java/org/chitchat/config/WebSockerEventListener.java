package org.chitchat.config;

import lombok.extern.slf4j.Slf4j;
import org.chitchat.service.MessageService;
import org.chitchat.service.OnlineUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;

@Slf4j
@Component
public class WebSockerEventListener {

    @Autowired
    private OnlineUserService onlineUserService;

    @Autowired
    private MessageService messageService;


    @EventListener
    public void handleConnectEvent(SessionConnectEvent connectEvent) {

        StompHeaderAccessor stompHeaderAccessor = StompHeaderAccessor.wrap(connectEvent.getMessage());
        Principal principal = stompHeaderAccessor.getUser();
        String sessionId = stompHeaderAccessor.getSessionId();

        if (principal != null) {
            String user = principal.getName();
            onlineUserService.addUserSession(user, sessionId);
            messageService.processPendingMessage(user);
        }
    }

    @EventListener
    public void handleDisconnectEvent(SessionDisconnectEvent disconnectEvent) {
        StompHeaderAccessor stompHeaderAccessor = StompHeaderAccessor.wrap(disconnectEvent.getMessage());
        Principal principal = stompHeaderAccessor.getUser();
        String sessionId = stompHeaderAccessor.getSessionId();

        if (principal != null) {
            String user = principal.getName();
            onlineUserService.removeUserSession(user, sessionId);
        }
    }
}
