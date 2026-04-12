package org.chitchat.repository;

import org.chitchat.model.Message;
import org.chitchat.model.MessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, String> {

    List<Message> findByReceiverIdAndStatusAndCreatedAtAfter(
            String receiverId,
            MessageStatus status,
            LocalDateTime after
    );
}
