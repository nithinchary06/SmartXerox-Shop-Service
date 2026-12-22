package com.smartxerox.document.service;

import com.smartxerox.document.repository.DocumentRepository;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import static org.mockito.Mockito.*;

class DocumentRetentionServiceTest {
    @Test
    void deletesDocumentsReturnedByExpiryQuery() {
        DocumentRepository repository = mock(DocumentRepository.class);
        DocumentService service = mock(DocumentService.class);
        UUID expiredId = UUID.randomUUID();
        when(repository.findIdsCreatedBefore(any(Instant.class))).thenReturn(List.of(expiredId));

        DocumentRetentionService retention = new DocumentRetentionService(repository, service, 24);
        retention.deleteExpiredDocuments();

        verify(repository).findIdsCreatedBefore(any(Instant.class));
        verify(service).delete(expiredId);
    }

    @Test
    void continuesWhenOneDocumentCannotBeDeleted() {
        DocumentRepository repository = mock(DocumentRepository.class);
        DocumentService service = mock(DocumentService.class);
        UUID first = UUID.randomUUID(), second = UUID.randomUUID();
        when(repository.findIdsCreatedBefore(any(Instant.class))).thenReturn(List.of(first, second));
        doThrow(new IllegalStateException("storage unavailable")).when(service).delete(first);

        new DocumentRetentionService(repository, service, 24).deleteExpiredDocuments();

        verify(service).delete(first);
        verify(service).delete(second);
    }
}
