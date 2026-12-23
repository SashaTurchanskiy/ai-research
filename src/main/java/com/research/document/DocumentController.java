package com.research.document;

import com.research.common.ApiResponse;
import com.research.document.dto.DocumentResponse;
import com.research.document.dto.PageResponse;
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

    @PostMapping("/worspace/{workspaceId}/document")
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

    @GetMapping("/worspace/{workspaceId}/document")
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
}
