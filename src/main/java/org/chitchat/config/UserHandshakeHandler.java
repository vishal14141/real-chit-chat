package org.chitchat.config;

import org.chitchat.util.Constants;
import org.jspecify.annotations.Nullable;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;

@Component
public class UserHandshakeHandler extends DefaultHandshakeHandler {


    @Override
    protected @Nullable Principal determineUser(
            ServerHttpRequest request, WebSocketHandler wsHandler, Map<String, Object> attributes) {

        String query = request.getURI().getQuery(); // userId=A
        String userId = Constants.ANONYMOUS_USER;

        if (query != null && query.startsWith("userId=")) userId = query.substring(7);
        String finalUserId = userId;
        return () -> finalUserId;
    }

}
