package com.resumestudio.application.event;

import java.util.UUID;

public record InterviewScheduledEvent(
        UUID applicationId,
        UUID userId,
        String companyName,
        String roleTitle
) {
}
