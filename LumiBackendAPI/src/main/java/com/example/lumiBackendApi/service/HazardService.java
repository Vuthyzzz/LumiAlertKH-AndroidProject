package com.example.lumiBackendApi.service;

import com.example.lumiBackendApi.dto.HazardRequest;
import com.example.lumiBackendApi.dto.HazardResponse;
import com.example.lumiBackendApi.dto.HazardReviewRequest;
import com.example.lumiBackendApi.dto.HazardReviewResponse;
import com.example.lumiBackendApi.dto.VerificationRequest;
import com.example.lumiBackendApi.entity.HazardReview;
import com.example.lumiBackendApi.entity.HazardReviewAction;
import com.example.lumiBackendApi.entity.HazardReport;
import com.example.lumiBackendApi.entity.ReportStatus;
import com.example.lumiBackendApi.entity.HazardVerification;
import com.example.lumiBackendApi.entity.User;
import com.example.lumiBackendApi.entity.UserRole;
import com.example.lumiBackendApi.exception.ForbiddenException;
import com.example.lumiBackendApi.exception.ResourceNotFoundException;
import com.example.lumiBackendApi.repository.HazardReviewRepository;
import com.example.lumiBackendApi.repository.HazardReportRepository;
import com.example.lumiBackendApi.repository.HazardVerificationRepository;
import com.example.lumiBackendApi.repository.UserRepository;
import com.example.lumiBackendApi.security.AuthUser;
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
    private final HazardReviewRepository hazardReviewRepository;
    private final HazardVerificationRepository hazardVerificationRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public HazardService(HazardReportRepository hazardReportRepository,
                         HazardReviewRepository hazardReviewRepository,
                         HazardVerificationRepository hazardVerificationRepository,
                         UserRepository userRepository,
                         NotificationService notificationService) {
        this.hazardReportRepository = hazardReportRepository;
        this.hazardReviewRepository = hazardReviewRepository;
        this.hazardVerificationRepository = hazardVerificationRepository;
        this.userRepository = userRepository;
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

    public HazardResponse createHazard(HazardRequest request, AuthUser actor) {
        Instant now = Instant.now();
        User reporter = userRepository.findById(actor.id())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        HazardReport report = new HazardReport();
        report.setTitle(request.title());
        report.setDescription(request.description());
        report.setCategory(request.category());
        report.setSeverity(request.severity());
        report.setLatitude(request.latitude());
        report.setLongitude(request.longitude());
        report.setAddress(request.address());
        report.setImageUrls(request.imageUrls());
        report.setReporterId(String.valueOf(reporter.getId()));
        report.setReporterName(reporter.getName());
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

    public HazardResponse submitVerification(Long id, VerificationRequest request, AuthUser actor) {
        HazardReport report = findReport(id);
        if (report.getStatus() == ReportStatus.SUBMITTED || report.getStatus() == ReportStatus.UNDER_REVIEW) {
            if (!hazardVerificationRepository.existsByReport_IdAndUser_Id(id, actor.id())) {
                User voter = userRepository.findById(actor.id())
                        .orElseThrow(() -> new ResourceNotFoundException("User not found"));
                HazardVerification verification = new HazardVerification();
                verification.setReport(report);
                verification.setUser(voter);
                verification.setStillPresent(request.stillPresent());
                verification.setComment(request.comment());
                verification.setCreatedAt(Instant.now());
                hazardVerificationRepository.save(verification);
                if (request.stillPresent()) {
                    report.setConfirmationCount(report.getConfirmationCount() + 1);
                } else {
                    report.setRejectionCount(report.getRejectionCount() + 1);
                }
                report.setUpdatedAt(Instant.now());
            }
        }
        return convertToResponse(hazardReportRepository.save(report));
    }

    public HazardResponse submitReviewAction(Long id, HazardReviewRequest request, AuthUser actor) {
        HazardReport report = findReport(id);
        ReportStatus statusBefore = report.getStatus();
        HazardReviewAction action = request.action();

        if (actor.role() == UserRole.MODERATOR) {
            if (action != HazardReviewAction.SUBMIT_FOR_ADMIN_REVIEW
                    || report.getStatus() != ReportStatus.SUBMITTED) {
                throw new ForbiddenException("Moderators can only submit a new report for admin review");
            }
            report.setStatus(ReportStatus.UNDER_REVIEW);
        } else if (actor.role() == UserRole.ADMIN) {
            if (report.getStatus() == ReportStatus.UNDER_REVIEW
                    && action == HazardReviewAction.APPROVE) {
                report.setStatus(ReportStatus.VERIFIED);
            } else if (report.getStatus() == ReportStatus.UNDER_REVIEW
                    && action == HazardReviewAction.REJECT) {
                report.setStatus(ReportStatus.REJECTED);
            } else if (report.getStatus() == ReportStatus.VERIFIED
                    && action == HazardReviewAction.COMPLETE) {
                report.setStatus(ReportStatus.RESOLVED);
            } else {
                throw new ForbiddenException("This admin action is not valid for the report's current status");
            }
        } else {
            throw new ForbiddenException("Staff role required");
        }

        report.setUpdatedAt(Instant.now());
        HazardReport savedReport = hazardReportRepository.save(report);

        User actorUser = userRepository.findById(actor.id()).orElse(null);
        HazardReview review = new HazardReview();
        review.setReport(savedReport);
        review.setActorId(actor.id());
        review.setActorName(actorUser == null ? "Staff member" : actorUser.getName());
        review.setActorRole(actor.role());
        review.setAction(action.name());
        review.setMessage(request.message().trim());
        review.setCreatedAt(Instant.now());
        hazardReviewRepository.save(review);

        notificationService.notifyReporterOfStatusChange(
                savedReport, statusBefore, savedReport.getStatus(), request.message().trim());
        return convertToResponse(savedReport);
    }

    @Transactional(readOnly = true)
    public List<HazardReviewResponse> getReviewHistory(Long id, AuthUser viewer) {
        findReport(id);
        return hazardReviewRepository.findByReport_IdOrderByCreatedAtAsc(id).stream()
                .filter(review -> viewer.role() != UserRole.USER
                        || !HazardReviewAction.SUBMIT_FOR_ADMIN_REVIEW.name().equals(review.getAction()))
                .map(review -> new HazardReviewResponse(
                        review.getId(), review.getAction(), review.getMessage(), review.getActorName(),
                        review.getActorRole(), TIME_FORMAT.format(review.getCreatedAt())))
                .toList();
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
