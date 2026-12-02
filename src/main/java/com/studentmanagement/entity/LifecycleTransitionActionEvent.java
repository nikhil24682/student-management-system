package com.studentmanagement.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Immutable
@Table(name = "lifecycle_transition_action_events")
public class LifecycleTransitionActionEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transition_action_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_lifecycle_action_event_action"))
    private LifecycleTransitionAction transitionAction;

    @Column(name = "event_type", nullable = false, length = 30)
    private String eventType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_user_id",
            foreignKey = @ForeignKey(name = "fk_lifecycle_action_event_actor"))
    private User actor;

    @Column(name = "event_at_utc", nullable = false, insertable = false, updatable = false)
    private LocalDateTime eventAtUtc;

    @Column(name = "old_effective_at_utc")
    private LocalDateTime oldEffectiveAtUtc;

    @Column(name = "new_effective_at_utc")
    private LocalDateTime newEffectiveAtUtc;

    @Column(columnDefinition = "TEXT")
    private String details;

    protected LifecycleTransitionActionEvent() {
    }

    public LifecycleTransitionActionEvent(LifecycleTransitionAction transitionAction,
                                          String eventType, User actor,
                                          LocalDateTime oldEffectiveAtUtc,
                                          LocalDateTime newEffectiveAtUtc, String details) {
        this.transitionAction = transitionAction;
        this.eventType = eventType;
        this.actor = actor;
        this.oldEffectiveAtUtc = oldEffectiveAtUtc;
        this.newEffectiveAtUtc = newEffectiveAtUtc;
        this.details = details;
    }

    public Long getId() {
        return id;
    }

    public String getEventType() {
        return eventType;
    }

    public User getActor() {
        return actor;
    }

    public LocalDateTime getEventAtUtc() {
        return eventAtUtc;
    }

    public String getDetails() {
        return details;
    }
}
