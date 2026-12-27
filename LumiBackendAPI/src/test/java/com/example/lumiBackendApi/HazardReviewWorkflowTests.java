package com.example.lumiBackendApi;

import com.example.lumiBackendApi.dto.HazardReviewRequest;
import com.example.lumiBackendApi.dto.HazardRequest;
import com.example.lumiBackendApi.dto.VerificationRequest;
import com.example.lumiBackendApi.entity.HazardCategory;
import com.example.lumiBackendApi.entity.HazardReport;
import com.example.lumiBackendApi.entity.HazardReviewAction;
import com.example.lumiBackendApi.entity.ReportStatus;
import com.example.lumiBackendApi.entity.Severity;
import com.example.lumiBackendApi.entity.User;
import com.example.lumiBackendApi.entity.UserRole;
import com.example.lumiBackendApi.exception.ForbiddenException;
import com.example.lumiBackendApi.repository.HazardReportRepository;
import com.example.lumiBackendApi.repository.HazardReviewRepository;
import com.example.lumiBackendApi.repository.UserRepository;
import com.example.lumiBackendApi.security.AuthUser;
import com.example.lumiBackendApi.service.HazardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class HazardReviewWorkflowTests {
    @Autowired private HazardService hazardService;
    @Autowired private HazardReportRepository hazardReportRepository;
    @Autowired private HazardReviewRepository hazardReviewRepository;
    @Autowired private UserRepository userRepository;

    @Test
    void moderatorThenAdminCanCompleteReportWithAuditedNotes() {
        User moderator = saveStaff("moderator-review@test.example", UserRole.MODERATOR);
        User admin = saveStaff("admin-review@test.example", UserRole.ADMIN);
        HazardReport report = saveReport();

        hazardService.submitReviewAction(report.getId(), new HazardReviewRequest(
                HazardReviewAction.SUBMIT_FOR_ADMIN_REVIEW, "Police confirmed the incident."), actor(moderator));
        assertEquals(ReportStatus.UNDER_REVIEW, hazardReportRepository.findById(report.getId()).orElseThrow().getStatus());

        hazardService.submitReviewAction(report.getId(), new HazardReviewRequest(
                HazardReviewAction.APPROVE, "Verified; response team dispatched."), actor(admin));
        assertEquals(ReportStatus.VERIFIED, hazardReportRepository.findById(report.getId()).orElseThrow().getStatus());

        hazardService.submitReviewAction(report.getId(), new HazardReviewRequest(
                HazardReviewAction.COMPLETE, "The road has been cleared."), actor(admin));
        assertEquals(ReportStatus.RESOLVED, hazardReportRepository.findById(report.getId()).orElseThrow().getStatus());

        var history = hazardService.getReviewHistory(report.getId(), actor(admin));
        assertEquals(3, history.size());
        assertEquals("Police confirmed the incident.", history.getFirst().message());
        assertEquals(UserRole.MODERATOR, history.getFirst().actorRole());
        assertEquals("The road has been cleared.", history.getLast().message());
        assertEquals(3, hazardReviewRepository.findByReport_IdOrderByCreatedAtAsc(report.getId()).size());

        User citizen = saveStaff("citizen-review@test.example", UserRole.USER);
        var publicHistory = hazardService.getReviewHistory(report.getId(), actor(citizen));
        assertEquals(2, publicHistory.size());
        assertEquals("The road has been cleared.", publicHistory.getLast().message());
    }

    @Test
    void moderatorCannotApproveAndAdminCannotSkipModeratorReview() {
        User moderator = saveStaff("moderator-denied@test.example", UserRole.MODERATOR);
        User admin = saveStaff("admin-denied@test.example", UserRole.ADMIN);
        HazardReport report = saveReport();

        assertThrows(ForbiddenException.class, () -> hazardService.submitReviewAction(report.getId(),
                new HazardReviewRequest(HazardReviewAction.APPROVE, "Must not bypass review."), actor(moderator)));
        assertThrows(ForbiddenException.class, () -> hazardService.submitReviewAction(report.getId(),
                new HazardReviewRequest(HazardReviewAction.APPROVE, "Must not skip moderator."), actor(admin)));
        assertEquals(0, hazardReviewRepository.count());
        assertEquals(ReportStatus.SUBMITTED, hazardReportRepository.findById(report.getId()).orElseThrow().getStatus());
    }

    @Test
    void reportIdentityIsServerDerivedAndCommunityVotesAreOnePerUser() {
        User reporter = saveStaff("reporter-identity@test.example", UserRole.USER);
        AuthUser actor = actor(reporter);

        var created = hazardService.createHazard(new HazardRequest(
                "Flooded road", "Water across the road", HazardCategory.FLOOD, Severity.MEDIUM,
                11.57, 104.89, "Phnom Penh", java.util.List.of()), actor);
        assertEquals(reporter.getId().toString(), created.reporterId());
        assertEquals(reporter.getName(), created.reporterName());

        hazardService.submitVerification(Long.valueOf(created.id()), new VerificationRequest(true, null), actor);
        hazardService.submitVerification(Long.valueOf(created.id()), new VerificationRequest(false, "Changed vote"), actor);

        var updated = hazardService.getHazardById(Long.valueOf(created.id()));
        assertEquals(1, updated.confirmationCount());
        assertEquals(0, updated.rejectionCount());
    }

    private User saveStaff(String email, UserRole role) {
        User user = new User(role.name(), email, null);
        user.setFirebaseUid("firebase-" + email);
        user.setRole(role);
        return userRepository.save(user);
    }

    private AuthUser actor(User user) {
        return new AuthUser(user.getId(), user.getFirebaseUid(), user.getRole());
    }

    private HazardReport saveReport() {
        HazardReport report = new HazardReport();
        report.setTitle("Accident report");
        report.setDescription("Vehicle blocking the road");
        report.setCategory(HazardCategory.ACCIDENT_OBSTRUCTION);
        report.setSeverity(Severity.HIGH);
        report.setLatitude(11.57);
        report.setLongitude(104.89);
        report.setAddress("Phnom Penh");
        report.setReporterId("anon");
        report.setReporterName("Anonymous Reporter");
        report.setCreatedAt(Instant.now());
        report.setUpdatedAt(Instant.now());
        return hazardReportRepository.save(report);
    }
}

