package com.research.document;

import com.research.common.ApiResponse;
import com.research.document.dto.DocumentContentResponse;
import com.research.document.dto.DocumentResponse;
import com.research.document.dto.PageResponse;
import com.research.document.storage.PresignedUrl;
import com.research.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping("/workspace/{workspaceId}/document")
    public ApiResponse<DocumentResponse> upload(
            @CurrentUser UUID userId,
            @PathVariable UUID workspaceId,
            @RequestPart("file")MultipartFile file,
            @RequestParam(required = false) String displayName
    ) throws Exception {
        Document doc = documentService.upload(
                workspaceId, userId, file, displayName
        );

        return ApiResponse.ok(
                DocumentResponse.from(doc)
        );
    }

    @GetMapping("/workspace/{workspaceId}/document")
    public ApiResponse<PageResponse<DocumentResponse>> list(
            @CurrentUser UUID userId,
            @PathVariable UUID workspaceId,
            @RequestParam(required = false) DocumentStatus status,
            @RequestParam(required = false) SourceType sourceType,
            @RequestParam(required = false) String q,
            Pageable pageable
    ) throws Exception {

        var page = documentService.search(
                workspaceId, userId, status, sourceType, q, pageable
        ).map(DocumentResponse::from);

        return ApiResponse.ok(
                PageResponse.of(page)
        );
    }

    @GetMapping("/workspace/documents/{docId}")
    public ApiResponse<DocumentResponse> get(
            @CurrentUser UUID userId,
            @PathVariable UUID docId
    ) throws Exception {

        Document doc = documentService.get(userId, docId);
        return ApiResponse.ok(
                DocumentResponse.from(doc)
        );
    }

    @GetMapping("/workspace/documents/{docId}/download")
    public ApiResponse<PresignedUrl> download(
            @CurrentUser UUID userId,
            @PathVariable UUID docId
    ) throws Exception {

        PresignedUrl doc = documentService.presignDownload(userId, docId);
        return ApiResponse.ok(doc);
    }

    @GetMapping("/api/documents/{docId}/content")
    public ApiResponse<DocumentContentResponse> content(
            @CurrentUser UUID userId, @PathVariable UUID docId,
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "20000") int limit) throws Exception {
        return ApiResponse.ok(documentService.getContent(docId, userId, offset, limit));
    }

    @PostMapping("/api/documents/{docId}/retry")
    public ApiResponse<DocumentResponse> retry(
            @CurrentUser UUID userId, @PathVariable UUID docId) throws Exception {
        return ApiResponse.ok(DocumentResponse.from(documentService.retry(userId, docId)));
    }

    @DeleteMapping("/api/documents/{docId}")
    public ApiResponse<Void> delete(
            @CurrentUser UUID userId,
            @PathVariable UUID docId) throws Exception {

        documentService.delete(userId, docId);
        return ApiResponse.ok(null);
    }
}
