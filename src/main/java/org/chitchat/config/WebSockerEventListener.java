package org.chitchat.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class WebSockerEventListener {

    private final Map<String, Set<String>> onlineUserMap = new ConcurrentHashMap<>();


    @EventListener
    public void handleConnectEvent(SessionConnectEvent connectEvent) {

        StompHeaderAccessor stompHeaderAccessor = StompHeaderAccessor.wrap(connectEvent.getMessage());
        Principal principal = stompHeaderAccessor.getUser();
        String sessionId = stompHeaderAccessor.getSessionId();

        if (principal != null) {

            String user = principal.getName();

            if (!onlineUserMap.containsKey(user)) {
                onlineUserMap.put(user, ConcurrentHashMap.newKeySet());
                log.info("User Connected : {}", user);
            }
            onlineUserMap.get(user).add(sessionId);
        }
    }

    @EventListener
    public void handleDisconnectEvent(SessionDisconnectEvent disconnectEvent) {
        StompHeaderAccessor stompHeaderAccessor = StompHeaderAccessor.wrap(disconnectEvent.getMessage());
        Principal principal = stompHeaderAccessor.getUser();
        String sessionId = stompHeaderAccessor.getSessionId();

        if (principal != null) {
            String user = principal.getName();

            Set<String> activeSessions = onlineUserMap.get(user);
            if (activeSessions != null && activeSessions.contains(sessionId)) {
                activeSessions.remove(sessionId);

                // remove user is no active session for the user is there
                if (activeSessions.isEmpty()) {
                    onlineUserMap.remove(user);
                    log.info("User Disconnected : {}", user);
                }
            }
        }
    }

    public boolean isUserOnline(String user) {
        return onlineUserMap.containsKey(user);
    }
}
