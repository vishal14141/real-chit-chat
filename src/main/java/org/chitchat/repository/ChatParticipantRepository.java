package org.chitchat.repository;

import org.chitchat.model.Chat;
import org.chitchat.model.ChatParticipant;
import org.chitchat.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatParticipantRepository extends JpaRepository<ChatParticipant, String> {
    ChatParticipant findByChatAndUser(Chat chat, User sender);

    ChatParticipant findByChatAndUser_UserId(Chat chat, String userId);

}
