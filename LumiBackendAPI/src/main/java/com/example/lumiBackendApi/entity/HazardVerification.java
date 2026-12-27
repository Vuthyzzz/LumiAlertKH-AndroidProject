package com.example.lumiBackendApi.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(
        name = "hazard_verifications",
        uniqueConstraints = @UniqueConstraint(columnNames = {"report_id", "user_id"})
)
public class HazardVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false)
    private HazardReport report;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "still_present", nullable = false)
    private boolean stillPresent;

    @Column(length = 1000)
    private String comment;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public void setReport(HazardReport report) { this.report = report; }
    public void setUser(User user) { this.user = user; }
    public void setStillPresent(boolean stillPresent) { this.stillPresent = stillPresent; }
    public void setComment(String comment) { this.comment = comment; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
