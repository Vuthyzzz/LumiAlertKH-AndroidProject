package com.example.lumiBackendApi.repository;

import com.example.lumiBackendApi.entity.HazardReport;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HazardReportRepository extends JpaRepository<HazardReport, Long> {
}
