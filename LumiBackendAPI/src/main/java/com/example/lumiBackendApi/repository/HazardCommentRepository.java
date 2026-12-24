package com.example.lumiBackendApi.repository;

import com.example.lumiBackendApi.entity.HazardComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface HazardCommentRepository extends JpaRepository<HazardComment, Long> {

    List<HazardComment> findByReport_IdOrderByCreatedAtAscIdAsc(Long reportId);

    long countByReport_Id(Long reportId);

    @Modifying
    @Query("delete from HazardComment c where c.user.id = :userId")
    void deleteForUser(@Param("userId") Long userId);
}
