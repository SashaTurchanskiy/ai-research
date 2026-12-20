package com.research.document;

import com.research.config.StorageProperties;
import com.research.document.storage.B2StorageService;
import com.research.document.storage.StorageKeyFactory;
import com.research.document.storage.StorageService;
import com.research.workspace.Workspace;
import com.research.workspace.WorkspaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentService {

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

    private void assertWithinQuota(Workspace workspace,
                                   Long additionalBytes) throws Exception {

        long limit = limitsProperties.workspaceBytes();

        if (workspace.getBytesUsed() + additionalBytes > limit){
            throw new Exception("This workspace limit is only " + limit);
        }
    }

}
