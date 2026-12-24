package com.example.lumiBackendApi.repository;

import com.example.lumiBackendApi.entity.HazardLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface HazardLikeRepository extends JpaRepository<HazardLike, Long> {

    long countByReport_Id(Long reportId);

    boolean existsByReport_IdAndUser_Id(Long reportId, Long userId);

    Optional<HazardLike> findByReport_IdAndUser_Id(Long reportId, Long userId);

    @Modifying
    @Query("delete from HazardLike l where l.user.id = :userId")
    void deleteForUser(@Param("userId") Long userId);
}
