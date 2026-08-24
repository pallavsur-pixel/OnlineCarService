package com.carservice.patterns.observer;

import com.carservice.model.AuditLog;
import com.carservice.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Observer Pattern - Concrete Observer 3.
 *
 * Reacts to every status change by persisting an {@link AuditLog} record.
 * This creates a tamper-evident trail of all status transitions for a
 * service request — oldStatus, newStatus, and timestamp are all captured.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuditLogObserver implements ServiceRequestObserver {

    private final AuditLogRepository auditLogRepository;

    @Override
    public void update(ServiceRequestEvent event) {
        AuditLog log = AuditLog.builder()
                .serviceRequest(event.getServiceRequest())
                .oldStatus(event.getOldStatus().name())
                .newStatus(event.getNewStatus().name())
                .build();

        auditLogRepository.save(log);

        AuditLogObserver.log.debug("AuditLogObserver: logged status change {} → {} for request #{}",
                event.getOldStatus(), event.getNewStatus(), event.getServiceRequest().getId());
    }
}
