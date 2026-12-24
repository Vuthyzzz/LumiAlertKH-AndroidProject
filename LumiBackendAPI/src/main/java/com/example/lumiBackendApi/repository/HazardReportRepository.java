package com.example.lumiBackendApi.repository;

import com.example.lumiBackendApi.entity.HazardReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HazardReportRepository extends JpaRepository<HazardReport, Long> {

    @Modifying
    @Query("""
            update HazardReport h
            set h.reporterId = 'anon', h.reporterName = 'Anonymous Reporter'
            where h.reporterId in :reporterReferences
            """)
    int anonymizeReporter(@Param("reporterReferences") java.util.Collection<String> reporterReferences);
}
