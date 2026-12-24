package com.example.lumiBackendApi.repository;

import com.example.lumiBackendApi.entity.Friendship;
import com.example.lumiBackendApi.entity.FriendshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    @Query("""
            select f from Friendship f
            join fetch f.requester
            join fetch f.recipient
            where f.status = :status
              and (f.requester.id = :userId or f.recipient.id = :userId)
            """)
    List<Friendship> findForUser(
            @Param("userId") Long userId,
            @Param("status") FriendshipStatus status
    );

    @Query("""
            select count(f) from Friendship f
            where f.status = :status
              and (f.requester.id = :userId or f.recipient.id = :userId)
            """)
    long countForUser(
            @Param("userId") Long userId,
            @Param("status") FriendshipStatus status
    );

    Optional<Friendship> findByIdAndRecipient_IdAndStatus(
            Long id,
            Long recipientId,
            FriendshipStatus status
    );

    @Query("""
            select f from Friendship f
            where (f.requester.id = :firstId and f.recipient.id = :secondId)
               or (f.requester.id = :secondId and f.recipient.id = :firstId)
            """)
    Optional<Friendship> findBetweenUsers(
            @Param("firstId") Long firstId,
            @Param("secondId") Long secondId
    );

    @Query("""
            select case when count(f) > 0 then true else false end
            from Friendship f
            where f.status = :status
              and ((f.requester.id = :firstId and f.recipient.id = :secondId)
                or (f.requester.id = :secondId and f.recipient.id = :firstId))
            """)
    boolean existsBetweenUsersWithStatus(
            @Param("firstId") Long firstId,
            @Param("secondId") Long secondId,
            @Param("status") FriendshipStatus status
    );

    @Modifying
    @Query("delete from Friendship f where f.requester.id = :userId or f.recipient.id = :userId")
    void deleteForUser(@Param("userId") Long userId);
}
