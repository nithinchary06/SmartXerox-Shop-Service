package com.smartxerox.order.client;

import com.smartxerox.order.dto.DocumentMetadata;
import com.smartxerox.document.service.DocumentService;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DocumentClient {
    private final DocumentService documents;
    public DocumentClient(DocumentService documents) { this.documents = documents; }
    public DocumentMetadata getMetadata(UUID documentId) {
        try {
            var d = documents.get(documentId);
            return new DocumentMetadata(d.id(), d.originalName(), d.mediaType(), d.fileSize(),
                    d.sha256(), d.pageCount(), d.scanStatus().name(), d.createdAt());
        } catch (RuntimeException e) {
            throw new ExternalServiceException("Document module lookup failed", e);
        }
    }
}
