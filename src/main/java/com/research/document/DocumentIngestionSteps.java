package com.research.document;

import com.research.ai.chunk.Chunk;
import com.research.ai.chunk.Chunker;
import com.research.ai.chunk.DocumentChunk;
import com.research.ai.chunk.DocumentChunkRepository;
import com.research.document.storage.B2StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentIngestionSteps {

    private final DocumentRepository documentRepository;
    private final B2StorageService b2StorageService;
    private final Chunker chunker;
    private final DocumentChunkRepository documentChunkRepository;

    @Transactional
    public void chunk(UUID documentId) throws Exception {

        Document document = documentRepository.findByIdAndDeleteAtIsNull(
                documentId
        ).orElse(null);
        if (document == null){
            return;
        }

        String text = b2StorageService.getAsString(document.getExtractedkey());

        List<Chunk> chunks = chunker.chunk(text);

        documentChunkRepository.deleteByDocumentId(documentId);
        documentChunkRepository.saveAll(
                chunks.stream()
                        .map(c -> DocumentChunk.from(
                                document.getId(), c
                        )).toList()
        );

        document.setStatus(DocumentStatus.EMBEDDING);
        documentRepository.save(document);

    }
}
