package com.harborline.carelink.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface AuditEventRepository extends JpaRepository<AuditEvent, UUID> {

    @Query("""
            select e from AuditEvent e
            where (:actor is null or e.actorSub = :actor)
              and (:resourceType is null or e.resourceType = :resourceType)
              and (:resourceId is null or e.resourceId = :resourceId)
              and e.occurredAt >= coalesce(:fromTs, e.occurredAt)
              and e.occurredAt <= coalesce(:toTs, e.occurredAt)
            """)
    Page<AuditEvent> search(
            @Param("actor") String actor,
            @Param("resourceType") String resourceType,
            @Param("resourceId") String resourceId,
            @Param("fromTs") Instant fromTs,
            @Param("toTs") Instant toTs,
            Pageable pageable);
}
