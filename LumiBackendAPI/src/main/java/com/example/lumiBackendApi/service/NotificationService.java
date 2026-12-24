package com.example.lumiBackendApi.service;

import com.example.lumiBackendApi.dto.NotificationResponse;
import com.example.lumiBackendApi.entity.HazardReport;
import com.example.lumiBackendApi.entity.Notification;
import com.example.lumiBackendApi.entity.NotificationType;
import com.example.lumiBackendApi.entity.ReportStatus;
import com.example.lumiBackendApi.entity.User;
import com.example.lumiBackendApi.entity.UserRole;
import com.example.lumiBackendApi.exception.ForbiddenException;
import com.example.lumiBackendApi.exception.ResourceNotFoundException;
import com.example.lumiBackendApi.repository.NotificationRepository;
import com.example.lumiBackendApi.repository.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Creates notifications automatically when report events happen, and serves
 * them to the signed-in user. Kept deliberately simple: one row per recipient,
 * newest first, with a read flag.
 */
@Service
@Transactional
public class NotificationService {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository,
                               ApplicationEventPublisher eventPublisher) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
    }

    // ------------------------------------------------------------ event hooks (called by HazardService)

    /**
     * A citizen submitted a new report -> notify every moderator and admin.
     */
    public void notifyStaffOfNewReport(HazardReport report) {
        List<User> staff = userRepository.findByRoleIn(List.of(UserRole.MODERATOR, UserRole.ADMIN));
        for (User staffUser : staff) {
            create(
                    String.valueOf(staffUser.getId()),
                    NotificationType.REPORT_SUBMITTED,
                    "របាយការណ៍ថ្មី",
                    "«" + report.getTitle() + "» ត្រូវបានដាក់ស្នើ ហើយកំពុងរង់ចាំការត្រួតពិនិត្យ។",
                    report
            );
        }
    }

    /**
     * A staff member changed the status of a report -> notify the reporter.
     */
    public void notifyReporterOfStatusChange(
            HazardReport report,
            ReportStatus oldStatus,
            ReportStatus newStatus,
            String staffMessage
    ) {
        if (oldStatus == newStatus) {
            return;
        }
        notifyRecipientByReporterReference(report, NotificationType.STATUS_CHANGED,
                "ស្ថានភាពបានផ្លាស់ប្តូរ",
                "«" + report.getTitle() + "» ឥឡូវស្ថិតក្នុងស្ថានភាព " + khmerStatus(newStatus) + "។\nសារពីក្រុមការងារ៖ " + staffMessage);
    }

    /**
     * Community votes reached a milestone -> notify the reporter.
     * reached = VERIFIED (>= 3 confirmations) or RESOLVED (>= 3 rejections).
     */
    public void notifyVerificationMilestone(HazardReport report, ReportStatus reached) {
        if (reached == ReportStatus.VERIFIED) {
            notifyRecipientByReporterReference(report, NotificationType.VERIFICATION_MILESTONE,
                    "របាយការណ៍ត្រូវបានផ្ទៀងផ្ទាត់",
                    "សហគមន៍បានបញ្ជាក់ «" + report.getTitle() + "» ចំនួន ៣ ដង ដូច្នេះរបាយការណ៍ត្រូវបានផ្ទៀងផ្ទាត់។");
        } else if (reached == ReportStatus.RESOLVED) {
            notifyRecipientByReporterReference(report, NotificationType.VERIFICATION_MILESTONE,
                    "បញ្ហាត្រូវបានដោះស្រាយ",
                    "សហគមន៍បានបដិសេធ «" + report.getTitle() + "» ចំនួន ៣ ដង ដូច្នេះបញ្ហាត្រូវបានដោះស្រាយ។");
        }
    }

    // ------------------------------------------------------------ read API (used by NotificationController)

    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsFor(String recipientId) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(String recipientId) {
        return notificationRepository.countByRecipientIdAndIsReadFalse(recipientId);
    }

    public void markRead(Long notificationId, String recipientId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Notification not found with ID: " + notificationId));
        if (!notification.getRecipientId().equals(recipientId)) {
            throw new ForbiddenException("You can only read your own notifications");
        }
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    public void markAllRead(String recipientId) {
        for (Notification notification : notificationRepository.findByRecipientIdAndIsReadFalse(recipientId)) {
            notification.setRead(true);
        }
    }

    // ------------------------------------------------------------ helpers

    /**
     * The reporter reference on a report may be the DB user id ("12") or,
     * for older/anonymous entries, a Firebase uid or "anon". Resolve what we can;
     * skip silently when there is no matching account.
     */
    private void notifyRecipientByReporterReference(HazardReport report, NotificationType type,
                                                    String title, String message) {
        String reporterId = report.getReporterId();
        if (reporterId == null || reporterId.isBlank() || "anon".equals(reporterId)) {
            return;
        }

        Long dbId = null;
        try {
            dbId = Long.parseLong(reporterId);
        } catch (NumberFormatException ignored) {
            // not a numeric id -> try firebase uid below
        }

        String recipientId = null;
        if (dbId != null && userRepository.existsById(dbId)) {
            recipientId = reporterId;
        } else {
            recipientId = userRepository.findByFirebaseUid(reporterId)
                    .map(user -> String.valueOf(user.getId()))
                    .orElse(null);
        }

        if (recipientId != null) {
            create(recipientId, type, title, message, report);
        }
    }

    private void create(String recipientId, NotificationType type, String title, String message, HazardReport report) {
        Notification notification = new Notification();
        notification.setRecipientId(recipientId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setReportId(String.valueOf(report.getId()));
        notification.setReportTitle(report.getTitle());
        notification.setRead(false);
        notification.setCreatedAt(Instant.now());
        Notification saved = notificationRepository.save(notification);
        eventPublisher.publishEvent(new NotificationCreatedEvent(
                recipientId,
                saved.getId(),
                type.name(),
                title,
                message,
                saved.getReportId()
        ));
    }

    private String khmerStatus(ReportStatus status) {
        return switch (status) {
            case SUBMITTED -> "ដាក់ស្នើ (SUBMITTED)";
            case UNDER_REVIEW -> "កំពុងត្រួតពិនិត្យ (UNDER_REVIEW)";
            case VERIFIED -> "ផ្ទៀងផ្ទាត់ (VERIFIED)";
            case RESOLVED -> "ដោះស្រាយរួច (RESOLVED)";
            case REJECTED -> "បដិសេធ (REJECTED)";
        };
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getType().name(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getReportId(),
                notification.getReportTitle(),
                notification.isRead(),
                TIME_FORMAT.format(notification.getCreatedAt())
        );
    }
}
