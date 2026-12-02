package com.studentmanagement.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.studentmanagement.entity.LifecycleTransitionActionEvent;

public interface LifecycleTransitionActionEventRepository
        extends JpaRepository<LifecycleTransitionActionEvent, Long> {
}
