package com.resumestudio.application.service;

import com.resumestudio.application.dto.ApplicationDtos;
import com.resumestudio.application.entity.ApplicationAuditLog;
import com.resumestudio.application.entity.ApplicationChannel;
import com.resumestudio.application.entity.ApplicationStatus;
import com.resumestudio.application.entity.JobApplication;
import com.resumestudio.application.event.InterviewScheduledEvent;
import com.resumestudio.application.repository.ApplicationAuditLogRepository;
import com.resumestudio.application.repository.JobApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private JobApplicationRepository applicationRepository;

    @Mock
    private ApplicationAuditLogRepository auditLogRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private ApplicationService service;

    @BeforeEach
    void setUp() {
        service = new ApplicationService(applicationRepository, auditLogRepository, eventPublisher);
    }

    @Test
    void updateStatus_validTransitionToApplied_updatesStatusSetsAppliedAtAndLogsAudit() {
        UUID userId = UUID.randomUUID();
        UUID appId = UUID.randomUUID();
        JobApplication app = JobApplication.builder()
                .id(appId)
                .userId(userId)
                .companyName("Stripe")
                .roleTitle("Backend Engineer")
                .applicationChannel(ApplicationChannel.PORTAL)
                .status(ApplicationStatus.DRAFTED)
                .build();

        when(applicationRepository.findByIdAndUserId(appId, userId)).thenReturn(Optional.of(app));
        when(applicationRepository.save(any(JobApplication.class))).thenAnswer(inv -> inv.getArgument(0));
        when(auditLogRepository.save(any(ApplicationAuditLog.class))).thenAnswer(inv -> inv.getArgument(0));

        ApplicationDtos.ApplicationResponse response = service.updateStatus(
                userId,
                appId,
                new ApplicationDtos.UpdateStatusRequest(ApplicationStatus.APPLIED, "Submitted via careers portal")
        );

        assertEquals(ApplicationStatus.APPLIED, response.status());
        assertNotNull(response.appliedAt());

        ArgumentCaptor<ApplicationAuditLog> logCaptor = ArgumentCaptor.forClass(ApplicationAuditLog.class);
        verify(auditLogRepository).save(logCaptor.capture());
        assertEquals(ApplicationStatus.DRAFTED, logCaptor.getValue().getFromStatus());
        assertEquals(ApplicationStatus.APPLIED, logCaptor.getValue().getToStatus());
        assertEquals("Submitted via careers portal", logCaptor.getValue().getNotes());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void updateStatus_validTransitionToInterviewScheduled_publishesEventAndLogsAudit() {
        UUID userId = UUID.randomUUID();
        UUID appId = UUID.randomUUID();
        JobApplication app = JobApplication.builder()
                .id(appId)
                .userId(userId)
                .companyName("Google")
                .roleTitle("Staff Software Engineer")
                .applicationChannel(ApplicationChannel.EMAIL)
                .status(ApplicationStatus.SCREENING)
                .build();

        when(applicationRepository.findByIdAndUserId(appId, userId)).thenReturn(Optional.of(app));
        when(applicationRepository.save(any(JobApplication.class))).thenAnswer(inv -> inv.getArgument(0));
        when(auditLogRepository.save(any(ApplicationAuditLog.class))).thenAnswer(inv -> inv.getArgument(0));

        ApplicationDtos.ApplicationResponse response = service.updateStatus(
                userId,
                appId,
                new ApplicationDtos.UpdateStatusRequest(ApplicationStatus.INTERVIEW_SCHEDULED, "Technical loop scheduled")
        );

        assertEquals(ApplicationStatus.INTERVIEW_SCHEDULED, response.status());
        verify(auditLogRepository).save(any(ApplicationAuditLog.class));

        ArgumentCaptor<InterviewScheduledEvent> eventCaptor = ArgumentCaptor.forClass(InterviewScheduledEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertEquals(appId, eventCaptor.getValue().applicationId());
        assertEquals(userId, eventCaptor.getValue().userId());
        assertEquals("Google", eventCaptor.getValue().companyName());
    }

    @Test
    void updateStatus_invalidTransition_throwsIllegalStateExceptionAndDoesNotSave() {
        UUID userId = UUID.randomUUID();
        UUID appId = UUID.randomUUID();
        JobApplication app = JobApplication.builder()
                .id(appId)
                .userId(userId)
                .companyName("Netflix")
                .roleTitle("Senior Engineer")
                .applicationChannel(ApplicationChannel.WHATSAPP)
                .status(ApplicationStatus.DRAFTED)
                .build();

        when(applicationRepository.findByIdAndUserId(appId, userId)).thenReturn(Optional.of(app));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.updateStatus(
                        userId,
                        appId,
                        new ApplicationDtos.UpdateStatusRequest(ApplicationStatus.OFFER, "Skipping steps")
                )
        );

        assertTrue(ex.getMessage().contains("DRAFTED"));
        assertTrue(ex.getMessage().contains("OFFER"));
        verify(applicationRepository, never()).save(any());
        verifyNoInteractions(auditLogRepository);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void updateStatus_fromTerminalRejectedState_throwsIllegalStateException() {
        UUID userId = UUID.randomUUID();
        UUID appId = UUID.randomUUID();
        JobApplication app = JobApplication.builder()
                .id(appId)
                .userId(userId)
                .companyName("Meta")
                .roleTitle("SWE")
                .applicationChannel(ApplicationChannel.PORTAL)
                .status(ApplicationStatus.REJECTED)
                .build();

        when(applicationRepository.findByIdAndUserId(appId, userId)).thenReturn(Optional.of(app));

        assertThrows(
                IllegalStateException.class,
                () -> service.updateStatus(
                        userId,
                        appId,
                        new ApplicationDtos.UpdateStatusRequest(ApplicationStatus.APPLIED, "Re-applying")
                )
        );

        verify(applicationRepository, never()).save(any());
        verifyNoInteractions(auditLogRepository);
    }
}
