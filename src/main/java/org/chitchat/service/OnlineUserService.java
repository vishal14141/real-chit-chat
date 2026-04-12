package org.chitchat.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class OnlineUserService {

    private final Map<String, Set<String>> onlineUserMap = new ConcurrentHashMap<>();

    public void addUserSession(String user, String sessionId) {
        if (!onlineUserMap.containsKey(user)) {
            onlineUserMap.put(user, ConcurrentHashMap.newKeySet());

            log.info("User Connected : {}", user);
        }
        onlineUserMap.get(user).add(sessionId);
    }

    public void removeUserSession(String user, String sessionId) {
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

    public boolean isUserOnline(String user) {
        return onlineUserMap.containsKey(user);
    }

}
