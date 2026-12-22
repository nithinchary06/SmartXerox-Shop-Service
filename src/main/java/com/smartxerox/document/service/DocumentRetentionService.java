package com.smartxerox.document.service;

import com.smartxerox.document.repository.DocumentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Component
public class DocumentRetentionService {
    private static final Logger log = LoggerFactory.getLogger(DocumentRetentionService.class);

    private final DocumentRepository documents;
    private final DocumentService documentService;
    private final long retentionHours;

    public DocumentRetentionService(DocumentRepository documents, DocumentService documentService,
            @Value("${smartxerox.document.retention-hours:24}") long retentionHours) {
        if (retentionHours < 1) throw new IllegalArgumentException("Document retention must be at least one hour");
        this.documents = documents;
        this.documentService = documentService;
        this.retentionHours = retentionHours;
    }

    @Scheduled(fixedDelayString = "${smartxerox.document.retention-scan-ms:3600000}")
    public void deleteExpiredDocuments() {
        Instant cutoff = Instant.now().minus(retentionHours, ChronoUnit.HOURS);
        for (UUID id : documents.findIdsCreatedBefore(cutoff)) {
            try {
                documentService.delete(id);
                log.info("Deleted expired document {}", id);
            } catch (RuntimeException e) {
                log.error("Could not delete expired document {}; it will be retried on the next retention run", id, e);
            }
        }
    }
}
