package com.smartxerox.queue.client;

import com.smartxerox.queue.dto.DocumentMetadata;
import com.smartxerox.document.service.DocumentService;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("queueDocumentClient")
public class DocumentClient {
    private final DocumentService documents;
    public DocumentClient(DocumentService documents) { this.documents = documents; }
    public DocumentMetadata metadata(String documentId) {
        try {
            var d = documents.get(UUID.fromString(documentId));
            return new DocumentMetadata(d.id(), d.originalName(), d.mediaType(), d.fileSize(),
                    d.sha256(), d.pageCount(), d.scanStatus().name());
        } catch (RuntimeException e) {
            throw new QueueExternalServiceException("Document module lookup failed", e);
        }
    }
    public byte[] download(String documentId) {
        try { return documents.download(UUID.fromString(documentId)); }
        catch (RuntimeException e) { throw new QueueExternalServiceException("Document module download failed", e); }
    }
}
