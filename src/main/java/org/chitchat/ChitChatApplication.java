package org.chitchat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.web.socket.messaging.SessionSubscribeEvent;

@SpringBootApplication
public class ChitChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChitChatApplication.class);
    }

    @Bean
    public ApplicationListener<SessionSubscribeEvent> subscribeEvent() {
        return event -> {
            StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
            System.out.println("SUBSCRIBED TO: " + accessor.getDestination());
        };
    }
}
