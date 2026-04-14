package org.chitchat.repository;

import org.chitchat.model.Message;
import org.chitchat.model.MessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, String> {

    @Query("""
                SELECT m FROM Message m
                JOIN m.chat c
                JOIN c.participants cp
                WHERE cp.user.userId = :receiverId
                  AND m.sender.userId <> :receiverId
                  AND m.status = :status
                  AND m.createdAt > :time
            """)
    List<Message> findPendingMessages(
            @Param("receiverId") String receiverId,
            @Param("status") MessageStatus status,
            @Param("time") LocalDateTime time
    );
}
