package com.resumestudio.application.service;

import com.resumestudio.application.dto.ApplicationDtos;
import com.resumestudio.application.entity.*;
import com.resumestudio.application.event.InterviewScheduledEvent;
import com.resumestudio.application.repository.ApplicationAuditLogRepository;
import com.resumestudio.application.repository.JobApplicationRepository;
import com.resumestudio.common.exception.BadRequestException;
import com.resumestudio.common.exception.ResourceNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class ApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final ApplicationAuditLogRepository auditLogRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ApplicationService(
            JobApplicationRepository applicationRepository,
            ApplicationAuditLogRepository auditLogRepository,
            ApplicationEventPublisher eventPublisher
    ) {
        this.applicationRepository = applicationRepository;
        this.auditLogRepository = auditLogRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public ApplicationDtos.ApplicationResponse createApplication(UUID userId, ApplicationDtos.CreateApplicationRequest request) {
        JobApplication entity = JobApplication.builder()
                .userId(userId)
                .templateId(request.templateId())
                .companyName(request.companyName().trim())
                .roleTitle(request.roleTitle().trim())
                .location(request.location())
                .applicationChannel(request.applicationChannel())
                .sourceUrl(request.sourceUrl())
                .rawJdText(request.rawJdText())
                .extractedSkills(copyOrEmpty(request.extractedSkills()))
                .matchedSkills(copyOrEmpty(request.matchedSkills()))
                .missingSkills(copyOrEmpty(request.missingSkills()))
                .atsMatchScore(request.atsMatchScore())
                .recruiterName(request.recruiterName())
                .recruiterEmail(request.recruiterEmail())
                .recruiterPhone(request.recruiterPhone())
                .gmailThreadId(request.gmailThreadId())
                .tailoredContentJson(request.tailoredContentJson())
                .outreachDraft(request.outreachDraft())
                .status(ApplicationStatus.DRAFTED)
                .followUpDueAt(request.followUpDueAt())
                .build();

        JobApplication saved = applicationRepository.save(entity);

        auditLogRepository.save(ApplicationAuditLog.builder()
                .applicationId(saved.getId())
                .fromStatus(null)
                .toStatus(ApplicationStatus.DRAFTED)
                .notes("Application created")
                .build());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<ApplicationDtos.ApplicationResponse> listApplications(
            UUID userId,
            ApplicationStatus status,
            ApplicationChannel channel,
            Pageable pageable
    ) {
        return applicationRepository.findFiltered(userId, status, channel, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<ApplicationDtos.ApplicationResponse> lookupApplications(UUID userId, String query) {
        if (query == null || query.isBlank()) {
            throw new BadRequestException("Lookup query 'q' must not be blank");
        }
        return applicationRepository.lookupRecruiterCallCard(userId, query.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ApplicationDtos.ApplicationResponse updateStatus(
            UUID userId,
            UUID applicationId,
            ApplicationDtos.UpdateStatusRequest request
    ) {
        JobApplication app = applicationRepository.findByIdAndUserId(applicationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Job application not found"));

        ApplicationStatus currentStatus = app.getStatus();
        ApplicationStatus targetStatus = request.status();

        if (!currentStatus.canTransitionTo(targetStatus)) {
            throw new IllegalStateException(
                    "Invalid status transition from " + currentStatus + " to " + targetStatus
            );
        }

        app.setStatus(targetStatus);
        if (targetStatus == ApplicationStatus.APPLIED && app.getAppliedAt() == null) {
            app.setAppliedAt(Instant.now());
        }

        JobApplication saved = applicationRepository.save(app);

        auditLogRepository.save(ApplicationAuditLog.builder()
                .applicationId(saved.getId())
                .fromStatus(currentStatus)
                .toStatus(targetStatus)
                .notes(request.notes())
                .build());

        if (targetStatus == ApplicationStatus.INTERVIEW_SCHEDULED) {
            eventPublisher.publishEvent(new InterviewScheduledEvent(
                    saved.getId(),
                    saved.getUserId(),
                    saved.getCompanyName(),
                    saved.getRoleTitle()
            ));
        }

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ApplicationDtos.AuditLogResponse> getAuditLogs(UUID userId, UUID applicationId) {
        applicationRepository.findByIdAndUserId(applicationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Job application not found"));

        return auditLogRepository.findByApplicationIdOrderByChangedAtAsc(applicationId).stream()
                .map(log -> new ApplicationDtos.AuditLogResponse(
                        log.getId(),
                        log.getApplicationId(),
                        log.getFromStatus(),
                        log.getToStatus(),
                        log.getNotes(),
                        log.getChangedAt()
                ))
                .toList();
    }

    private List<String> copyOrEmpty(List<String> items) {
        return items != null ? List.copyOf(items) : Collections.emptyList();
    }

    private ApplicationDtos.ApplicationResponse toResponse(JobApplication a) {
        return new ApplicationDtos.ApplicationResponse(
                a.getId(),
                a.getUserId(),
                a.getTemplateId(),
                a.getCompanyName(),
                a.getRoleTitle(),
                a.getLocation(),
                a.getApplicationChannel(),
                a.getSourceUrl(),
                a.getRawJdText(),
                a.getExtractedSkills(),
                a.getMatchedSkills(),
                a.getMissingSkills(),
                a.getAtsMatchScore(),
                a.getRecruiterName(),
                a.getRecruiterEmail(),
                a.getRecruiterPhone(),
                a.getGmailThreadId(),
                a.getTailoredContentJson(),
                a.getOutreachDraft(),
                a.getDriveFileId(),
                a.getDriveFileUrl(),
                a.getStatus(),
                a.getInterviewPrepGuide(),
                a.getAppliedAt(),
                a.getFollowUpDueAt(),
                a.getCreatedAt(),
                a.getUpdatedAt()
        );
    }
}
