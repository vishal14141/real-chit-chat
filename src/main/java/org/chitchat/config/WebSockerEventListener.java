package org.chitchat.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class WebSockerEventListener {

    private final Set<String> onlineUsers = ConcurrentHashMap.newKeySet();


    @EventListener
    public void handleConnectEvent(SessionConnectEvent connectEvent){

        StompHeaderAccessor stompHeaderAccessor = StompHeaderAccessor.wrap(connectEvent.getMessage());
        Principal principal =  stompHeaderAccessor.getUser();

        if(principal != null){
            onlineUsers.add(principal.getName());
            log.info("User connected - {}", principal.getName());
        }
    }

    @EventListener
    public void handleDisconnectEvent(SessionDisconnectEvent disconnectEvent){
        StompHeaderAccessor stompHeaderAccessor = StompHeaderAccessor.wrap(disconnectEvent.getMessage());
        Principal principal =  stompHeaderAccessor.getUser();

        if(principal != null){
            onlineUsers.remove(principal.getName());
            log.info("User disconnected - {}", principal.getName());
        }
    }

    public boolean isUserOnline(String user){
        return onlineUsers.contains(user);
    }
}
