package org.chitchat.repository;

import org.chitchat.model.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChatRepository extends JpaRepository<Chat, String> {

    boolean existsByChatKey(String chatKey);
    Optional<Chat> findByChatKey(String chatKey);
}
