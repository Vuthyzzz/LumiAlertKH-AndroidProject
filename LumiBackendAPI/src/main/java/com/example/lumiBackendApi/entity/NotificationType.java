package com.example.lumiBackendApi.entity;

/**
 * Kind of event that produced a notification.
 */
public enum NotificationType {
    /** A citizen submitted a new report (sent to moderators and admins). */
    REPORT_SUBMITTED,
    /** A staff member changed the status of the recipient's report. */
    STATUS_CHANGED,
    /** Community votes reached a milestone (>= 3 confirmations or rejections). */
    VERIFICATION_MILESTONE
}
