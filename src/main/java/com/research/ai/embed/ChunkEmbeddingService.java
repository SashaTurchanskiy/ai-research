package com.research.ai.embed;


import com.research.ai.chunk.DocumentChunk;
import com.research.config.EmbeddingProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;

import java.util.*;


@Service
@RequiredArgsConstructor
public class ChunkEmbeddingService {

    private final VectorStore vectorStore;
    private final EmbeddingProperties embeddingProperties;

    public void embedDocument(
            UUID documentId,
            UUID workspaceId,
            List<DocumentChunk> chunks
    ){

        deleteDocument(documentId);

        if (chunks.isEmpty())return;

        int batchSize = Math.max(embeddingProperties.batchSize(), 1);

        for (int from = 0; from < chunks.size(); from += batchSize){
            int to = Math.min(from+batchSize, chunks.size());

            List<Document> batch = toDocument(documentId, workspaceId, chunks.subList(from, to));

            vectorStore.add(batch);
        }

    }

    public void deleteDocument(UUID documentId){
        Filter.Expression byDocument = new FilterExpressionBuilder()
                .eq(ChunkVectorMetadata.DOCUMENT_ID, documentId.toString())
                .build();

        vectorStore.delete(byDocument);

    }

    private List<Document> toDocument(
            UUID documentId,
            UUID workspaceId,
            List<DocumentChunk> chunks
    ){
        List<Document> documents = new ArrayList<>(chunks.size());

        for (DocumentChunk chunk: chunks){
            Map<String, Object> metadata = new HashMap<>();

            metadata.put(ChunkVectorMetadata.DOCUMENT_ID, documentId.toString());
            metadata.put(ChunkVectorMetadata.WORKSPACE_ID, workspaceId);
            metadata.put(ChunkVectorMetadata.CHUNK_INDEX, chunk.getChunkIndex());
            metadata.put(ChunkVectorMetadata.CHAR_START, chunk.getCharStart());
            metadata.put(ChunkVectorMetadata.CHAR_END, chunk.getCharEnd());

            if (chunk.getPageNumber() != null){
                metadata.put(ChunkVectorMetadata.PAGE_NUMBER, chunk.getPageNumber());
            }

            Document document = Document.builder()
                    .id(ChunkVectorMetadata.vectorId(documentId, chunk.getChunkIndex()))
                    .text(chunk.getContent())
                    .metadata(metadata)
                    .build();

            documents.add(document);
        }
      return documents;
    }
}
