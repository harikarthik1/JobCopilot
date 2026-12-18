package com.resumestudio.application.event;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class InterviewScheduledListener {

    @EventListener
    public void onInterviewScheduled(InterviewScheduledEvent event) {
        // Phase 2 placeholder: trigger AI interview prep guide generation
    }
}
