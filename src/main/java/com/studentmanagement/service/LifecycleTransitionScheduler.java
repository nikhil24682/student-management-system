package com.studentmanagement.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LifecycleTransitionScheduler {

    private final LifecycleTransitionService transitionService;

    public LifecycleTransitionScheduler(LifecycleTransitionService transitionService) {
        this.transitionService = transitionService;
    }

    @Scheduled(fixedDelayString = "${app.lifecycle.scheduler.fixed-delay-ms:60000}")
    public void executeDueTransitions() {
        transitionService.getDueActionIds().forEach(transitionService::executeScheduled);
    }
}
