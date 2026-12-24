package com.example.lumiBackendApi.repository;

import com.example.lumiBackendApi.dto.UnreadChatConversationResponse;
import com.example.lumiBackendApi.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    @Query("""
            select m from ChatMessage m
            join fetch m.sender
            join fetch m.recipient
            where (m.sender.id = :firstId and m.recipient.id = :secondId)
               or (m.sender.id = :secondId and m.recipient.id = :firstId)
            order by m.createdAt asc, m.id asc
            """)
    List<ChatMessage> findConversation(
            @Param("firstId") Long firstId,
            @Param("secondId") Long secondId
    );

    @Query("""
            select count(m) from ChatMessage m
            where m.recipient.id = :userId and m.readAt is null
            """)
    long countUnreadForUser(@Param("userId") Long userId);

    @Query("""
            select new com.example.lumiBackendApi.dto.UnreadChatConversationResponse(
                m.sender.id, count(m)
            )
            from ChatMessage m
            where m.recipient.id = :userId and m.readAt is null
            group by m.sender.id
            """)
    List<UnreadChatConversationResponse> countUnreadBySenderForUser(
            @Param("userId") Long userId
    );

    @Modifying
    @Query("""
            update ChatMessage m
            set m.readAt = :readAt
            where m.recipient.id = :userId
              and m.sender.id = :friendId
              and m.readAt is null
            """)
    int markConversationRead(
            @Param("userId") Long userId,
            @Param("friendId") Long friendId,
            @Param("readAt") Instant readAt
    );

    @Modifying
    @Query("delete from ChatMessage m where m.sender.id = :userId or m.recipient.id = :userId")
    void deleteForUser(@Param("userId") Long userId);
}
