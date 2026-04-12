package org.chitchat.config;

import lombok.extern.slf4j.Slf4j;
import org.chitchat.service.MessageService;
import org.chitchat.service.OnlineUserService;
import org.chitchat.util.Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

import java.security.Principal;

@Slf4j
@Component
public class WebSockerEventListener {

    @Autowired
    private OnlineUserService onlineUserService;

    @Autowired
    private MessageService messageService;

    @EventListener
    public void sessionSubscribeEvent(SessionSubscribeEvent sessionSubscribeEvent) {
        StompHeaderAccessor stompHeaderAccessor = StompHeaderAccessor.wrap(sessionSubscribeEvent.getMessage());

        Principal principal = stompHeaderAccessor.getUser();
        String destination = stompHeaderAccessor.getDestination();

        if (principal == null || destination == null || principal.getName() == null) return;

        if (destination.endsWith(Constants.MESSAGE_DESTINATION)) {
            messageService.processPendingMessage(principal.getName());
        }
    }


    @EventListener
    public void handleConnectEvent(SessionConnectEvent connectEvent) {

        StompHeaderAccessor stompHeaderAccessor = StompHeaderAccessor.wrap(connectEvent.getMessage());
        Principal principal = stompHeaderAccessor.getUser();
        String sessionId = stompHeaderAccessor.getSessionId();

        if (principal != null) {
            String user = principal.getName();
            onlineUserService.addUserSession(user, sessionId);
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
