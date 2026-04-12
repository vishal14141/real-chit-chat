package org.chitchat.repository;

import jakarta.persistence.LockModeType;
import org.chitchat.model.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChatRepository extends JpaRepository<Chat, String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Chat> findByChatKey(String chatKey);
}
