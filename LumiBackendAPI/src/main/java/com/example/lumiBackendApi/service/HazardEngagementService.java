package com.example.lumiBackendApi.service;

import com.example.lumiBackendApi.dto.CreateHazardCommentRequest;
import com.example.lumiBackendApi.dto.HazardCommentResponse;
import com.example.lumiBackendApi.dto.HazardEngagementResponse;
import com.example.lumiBackendApi.entity.HazardComment;
import com.example.lumiBackendApi.entity.HazardLike;
import com.example.lumiBackendApi.entity.HazardReport;
import com.example.lumiBackendApi.entity.User;
import com.example.lumiBackendApi.exception.ResourceNotFoundException;
import com.example.lumiBackendApi.repository.HazardCommentRepository;
import com.example.lumiBackendApi.repository.HazardLikeRepository;
import com.example.lumiBackendApi.repository.HazardReportRepository;
import com.example.lumiBackendApi.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class HazardEngagementService {

    private final HazardCommentRepository commentRepository;
    private final HazardLikeRepository likeRepository;
    private final HazardReportRepository reportRepository;
    private final UserRepository userRepository;

    public HazardEngagementService(
            HazardCommentRepository commentRepository,
            HazardLikeRepository likeRepository,
            HazardReportRepository reportRepository,
            UserRepository userRepository
    ) {
        this.commentRepository = commentRepository;
        this.likeRepository = likeRepository;
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public HazardEngagementResponse getEngagement(Long reportId, Long userId) {
        requireReport(reportId);
        return engagementResponse(reportId, userId);
    }

    public HazardEngagementResponse like(Long reportId, Long userId) {
        HazardReport report = requireReport(reportId);
        User user = requireUser(userId);
        if (!likeRepository.existsByReport_IdAndUser_Id(reportId, userId)) {
            HazardLike like = new HazardLike();
            like.setReport(report);
            like.setUser(user);
            like.setCreatedAt(Instant.now());
            likeRepository.save(like);
        }
        return engagementResponse(reportId, userId);
    }

    public HazardEngagementResponse unlike(Long reportId, Long userId) {
        requireReport(reportId);
        likeRepository.findByReport_IdAndUser_Id(reportId, userId)
                .ifPresent(likeRepository::delete);
        return engagementResponse(reportId, userId);
    }

    @Transactional(readOnly = true)
    public List<HazardCommentResponse> getComments(Long reportId) {
        requireReport(reportId);
        return commentRepository.findByReport_IdOrderByCreatedAtAscIdAsc(reportId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public HazardCommentResponse addComment(
            Long reportId,
            Long userId,
            CreateHazardCommentRequest request
    ) {
        HazardComment comment = new HazardComment();
        comment.setReport(requireReport(reportId));
        comment.setUser(requireUser(userId));
        comment.setContent(request.content().trim());
        comment.setCreatedAt(Instant.now());
        return toResponse(commentRepository.save(comment));
    }

    private HazardEngagementResponse engagementResponse(Long reportId, Long userId) {
        return new HazardEngagementResponse(
                likeRepository.countByReport_Id(reportId),
                likeRepository.existsByReport_IdAndUser_Id(reportId, userId),
                commentRepository.countByReport_Id(reportId)
        );
    }

    private HazardReport requireReport(Long reportId) {
        return reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Hazard report not found"));
    }

    private User requireUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private HazardCommentResponse toResponse(HazardComment comment) {
        return new HazardCommentResponse(
                comment.getId(),
                comment.getUser().getName(),
                comment.getContent(),
                comment.getCreatedAt().toString()
        );
    }
}
