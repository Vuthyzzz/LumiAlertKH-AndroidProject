package com.example.lumiBackendApi.service;

import com.example.lumiBackendApi.dto.HazardRequest;
import com.example.lumiBackendApi.dto.HazardResponse;
import com.example.lumiBackendApi.dto.StatusUpdateRequest;
import com.example.lumiBackendApi.dto.VerificationRequest;
import com.example.lumiBackendApi.entity.HazardReport;
import com.example.lumiBackendApi.entity.ReportStatus;
import com.example.lumiBackendApi.exception.ResourceNotFoundException;
import com.example.lumiBackendApi.repository.HazardReportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class HazardService {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    private final HazardReportRepository hazardReportRepository;
    private final NotificationService notificationService;

    public HazardService(HazardReportRepository hazardReportRepository,
                         NotificationService notificationService) {
        this.hazardReportRepository = hazardReportRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<HazardResponse> getAllHazards() {
        return hazardReportRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(HazardReport::getCreatedAt).reversed())
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public HazardResponse getHazardById(Long id) {
        return convertToResponse(findReport(id));
    }

    public HazardResponse createHazard(HazardRequest request) {
        Instant now = Instant.now();

        HazardReport report = new HazardReport();
        report.setTitle(request.title());
        report.setDescription(request.description());
        report.setCategory(request.category());
        report.setSeverity(request.severity());
        report.setLatitude(request.latitude());
        report.setLongitude(request.longitude());
        report.setAddress(request.address());
        report.setImageUrls(request.imageUrls());
        report.setReporterId(request.reporterId());
        report.setReporterName(
                request.reporterName() == null || request.reporterName().isBlank()
                        ? "Anonymous Reporter"
                        : request.reporterName()
        );
        report.setStatus(ReportStatus.SUBMITTED);
        report.setCreatedAt(now);
        report.setUpdatedAt(now);
        report.setConfirmationCount(0);
        report.setRejectionCount(0);

        HazardReport saved = hazardReportRepository.save(report);

        // Notify every moderator and admin that a new report awaits review.
        notificationService.notifyStaffOfNewReport(saved);

        return convertToResponse(saved);
    }

    public HazardResponse submitVerification(Long id, VerificationRequest request) {
        HazardReport report = findReport(id);
        ReportStatus statusBefore = report.getStatus();

        if (Boolean.TRUE.equals(request.stillPresent())) {
            report.setConfirmationCount(report.getConfirmationCount() + 1);
            if (report.getStatus() == ReportStatus.SUBMITTED
                    && report.getConfirmationCount() >= 3) {
                report.setStatus(ReportStatus.VERIFIED);
            }
        } else {
            report.setRejectionCount(report.getRejectionCount() + 1);
            if (report.getStatus() != ReportStatus.RESOLVED
                    && report.getRejectionCount() >= 3) {
                report.setStatus(ReportStatus.RESOLVED);
            }
        }

        report.setUpdatedAt(Instant.now());

        // If community votes pushed the report to VERIFIED/RESOLVED, tell the reporter.
        if (report.getStatus() != statusBefore) {
            notificationService.notifyVerificationMilestone(report, report.getStatus());
        }

        return convertToResponse(hazardReportRepository.save(report));
    }

    public HazardResponse updateStatus(Long id, StatusUpdateRequest request) {
        HazardReport report = findReport(id);
        ReportStatus statusBefore = report.getStatus();
        report.setStatus(request.status());
        report.setUpdatedAt(Instant.now());

        // Tell the reporter their report moved on (moderator approve/reject etc.).
        notificationService.notifyReporterOfStatusChange(report, statusBefore, request.status());

        return convertToResponse(hazardReportRepository.save(report));
    }

    private HazardReport findReport(Long id) {
        return hazardReportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Hazard report not found with ID: " + id
                ));
    }

    private HazardResponse convertToResponse(HazardReport report) {
        return new HazardResponse(
                report.getId(),
                report.getTitle(),
                report.getDescription(),
                report.getCategory(),
                report.getSeverity(),
                report.getLatitude(),
                report.getLongitude(),
                report.getAddress(),
                report.getStatus(),
                report.getImageUrls(),
                report.getReporterId(),
                report.getReporterName(),
                TIME_FORMAT.format(report.getCreatedAt()),
                TIME_FORMAT.format(report.getUpdatedAt()),
                report.getConfirmationCount(),
                report.getRejectionCount()
        );
    }
}
