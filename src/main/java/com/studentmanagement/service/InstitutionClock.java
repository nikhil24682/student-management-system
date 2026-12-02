package com.studentmanagement.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.zone.ZoneRules;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.studentmanagement.exception.LifecycleConflictException;

@Component
public class InstitutionClock {

    private final ZoneId institutionZone;
    private final Clock clock;

    public InstitutionClock(
            @Value("${app.institution.time-zone:UTC}") String institutionTimeZone) {
        this.institutionZone = ZoneId.of(institutionTimeZone);
        this.clock = Clock.systemUTC();
    }

    public LocalDateTime nowUtc() {
        return LocalDateTime.ofInstant(Instant.now(clock), ZoneOffset.UTC);
    }

    public LocalDateTime nowAtInstitution() {
        return LocalDateTime.ofInstant(Instant.now(clock), institutionZone);
    }

    public LocalDate todayAtInstitution() {
        return LocalDate.now(clock.withZone(institutionZone));
    }

    public LocalDateTime toUtc(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            throw new LifecycleConflictException("An effective date and time is required.");
        }
        ZoneRules rules = institutionZone.getRules();
        List<ZoneOffset> offsets = rules.getValidOffsets(localDateTime);
        if (offsets.size() != 1) {
            throw new LifecycleConflictException(
                    "Choose a valid, unambiguous time in the institution time zone.");
        }
        return LocalDateTime.ofInstant(localDateTime.toInstant(offsets.get(0)), ZoneOffset.UTC);
    }

    public LocalDateTime fromUtc(LocalDateTime utcDateTime) {
        return LocalDateTime.ofInstant(utcDateTime.toInstant(ZoneOffset.UTC), institutionZone);
    }

    public boolean isFuture(LocalDateTime utcDateTime) {
        return utcDateTime.isAfter(nowUtc());
    }

    public ZoneId getInstitutionZone() {
        return institutionZone;
    }
}
