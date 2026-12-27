package com.example.lumiBackendApi.repository;

import com.example.lumiBackendApi.entity.HazardVerification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HazardVerificationRepository extends JpaRepository<HazardVerification, Long> {
    boolean existsByReport_IdAndUser_Id(Long reportId, Long userId);
    long deleteByUser_Id(Long userId);
}
