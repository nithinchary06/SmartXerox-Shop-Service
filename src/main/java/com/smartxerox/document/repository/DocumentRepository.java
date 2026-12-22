package com.smartxerox.document.repository;

import com.smartxerox.document.entity.DocumentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import java.time.Instant;
import java.util.List;

public interface DocumentRepository extends JpaRepository<DocumentRecord, UUID> {
    @org.springframework.data.jpa.repository.Query("select d.id from DocumentRecord d where d.createdAt < :cutoff")
    List<UUID> findIdsCreatedBefore(@org.springframework.data.repository.query.Param("cutoff") Instant cutoff);
}
