package com.example.lumiBackendApi.repository;

import com.example.lumiBackendApi.entity.HazardReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HazardReviewRepository extends JpaRepository<HazardReview, Long> {
    List<HazardReview> findByReport_IdOrderByCreatedAtAsc(Long reportId);
}

