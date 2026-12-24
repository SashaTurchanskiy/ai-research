package com.research.document;

import com.research.config.StorageProperties;
import com.research.document.dto.DocumentContentResponse;
import com.research.document.dto.DocumentResponse;
import com.research.document.storage.B2StorageService;
import com.research.document.storage.PresignedUrl;
import com.research.document.storage.StorageKeyFactory;
import com.research.document.storage.StorageService;
import com.research.workspace.Workspace;
import com.research.workspace.WorkspaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private static final Duration DOWNLOAD_TTL = Duration.ofMinutes(10);

    private final WorkspaceService workspaceService;
    private final DocumentValidator documentValidator;
    private final LimitsProperties limitsProperties;
    private final DocumentRepository documentRepository;
    private final StorageProperties storageProperties;
    private final StorageKeyFactory storageKeyFactory;
    private final B2StorageService b2StorageService;


    public Document upload(UUID workspaceId,
                           UUID ownerId,
                           MultipartFile file,
                           String displayNameOverride) throws Exception {

        Workspace workspace = workspaceService.get(workspaceId, ownerId);

        DocumentValidator.ValidatedUpload validate =
                documentValidator.validate(file);

        assertWithinQuota(workspace, validate.sizeBytes());

        Document existing = documentRepository
                .findByWorkspace_IdAndChecksumSha256AndDeleteAtIsNull(
                        workspaceId, validate.checksumSha256()
                ).orElse(null);

        if (existing != null) {
            return existing;
        }

        String displayName =
                displayNameOverride != null && !displayNameOverride.isBlank()
                        ? displayNameOverride : file.getOriginalFilename();

        Document doc = Document.create(
                workspace,
                ownerId,
                displayName,
                file.getOriginalFilename(),
                validate.sourceType(),
                validate.mimeType(),
                validate.sizeBytes(),
                validate.checksumSha256(),
                storageProperties.bucket(),
                "pending"
        );

        doc = documentRepository.save(doc);

        String storageKey = storageKeyFactory.originalKey(
                workspaceId, doc.getId(), file.getOriginalFilename()
        );

        doc.setStorageKey(storageKey);

        String contentType = file.getContentType() != null
                ? file.getContentType() : validate.mimeType();

        try {
            b2StorageService.put(
                    storageKey,
                    file.getInputStream(),
                    file.getSize(),
                    contentType
            );
        } catch (IOException e) {
            doc.markFailed("STORAGE_WRITE_FAILED",
                    "Could not upload file please try again");

            documentRepository.save(doc);

            throw new UncheckedIOException(e);
        }

        doc.setStatus(DocumentStatus.UPLOADED);
        documentRepository.save(doc);

        workspaceService.adjustCounters(
                workspaceId,
                1,
                validate.sizeBytes()
        );

        //todo: document ingetion
        return doc;

    }

    public Document get(UUID documentId, UUID ownerId) throws Exception {
        return documentRepository.findByIdAndWorkspace_OwnerIdAndDeleteAtIsNull(
                documentId, ownerId
        ).orElseThrow(
                ()-> new Exception("Document not found")
        );
    }

    public Page<Document> search(UUID workspaceId,
                                         UUID ownerId,
                                         DocumentStatus status,
                                         SourceType sourceType,
                                         String q, Pageable pageable) throws Exception {

        workspaceService.get(workspaceId, ownerId);
        String normalizedQ = q == null ? "" : q;
        return documentRepository.search(
                workspaceId,
                status,
                sourceType,
                normalizedQ,
                pageable
        );
    }

    public PresignedUrl presignDownload(
            UUID documentId,
            UUID userId
    ) throws Exception {
        Document doc = get(documentId, userId);
        return b2StorageService.presignGet(doc.getStorageKey(), DOWNLOAD_TTL);
    }

    public DocumentContentResponse getContent(
            UUID documentId,
            UUID ownerId,
            int offset,
            int limit
    ) throws Exception {

        Document doc = get(documentId, ownerId);
        if (doc.getStatus() != DocumentStatus.READY
        || doc.getExtractedkey() == null){
            throw new Exception("This document hasn`t finished processing yet");
        }

        String full = b2StorageService.getAsString(doc.getExtractedkey());

        int from = Math.clamp(offset, 0, full.length());
        int to = Math.min(from+Math.max(limit, 0), full.length());

        String content = full.substring(from, to);

        return new DocumentContentResponse(
                content, from, to-from, full.length()
        );
    }

    public Document retry(
            UUID documentId,
            UUID ownerId
    ) throws Exception {

        Document doc = get(documentId, ownerId);

        if (doc.getStatus() != DocumentStatus.FAILED){
            throw new Exception("Only a failed document can be retry");
        }

        doc.setStatus(DocumentStatus.UPLOADED);
        doc.setErrorCode(null);
        doc.setErrorMessage(null);

        documentRepository.save(doc);
        //todo: ingetion step

        return doc;
    }

    public void delete(
            UUID documentId,
            UUID ownerId
    ) throws Exception {

        Document doc = get(documentId, ownerId);
        doc.softDelete();
        documentRepository.save(doc);

        //todo: delete chat related to this docs
        //todo: delete document chunk
        workspaceService.adjustCounters(
                doc.getWorkspace().getId(),
                -1,
                - doc.getSizeBytes()
        );
        //todo delete vectors
    }

    private void assertWithinQuota(Workspace workspace,
                                   Long additionalBytes) throws Exception {

        long limit = limitsProperties.workspaceBytes();

        if (workspace.getBytesUsed() + additionalBytes > limit){
            throw new Exception("This workspace limit is only " + limit);
        }
    }

}
