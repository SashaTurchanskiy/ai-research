package com.research.document;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface DocumentRepository extends JpaRepository<Document, UUID> {

    Optional<Document> findByIdAndWorkspace_OwnerIdAndDeleteAtIsNull(
            UUID id, UUID ownerId
    );

    Optional<Document> findByIdAndDeleteAtIsNull(UUID id);

    Optional<Document> findByWorkspace_IdAndChecksumSha256AndDeleteAtIsNull(
            UUID workspaceId, String checksum
    );

    Optional<Document> findByIdAndWorkspace_IdAndDeleteAtIsNull(
            UUID id, UUID workspaceId
    );

    @Query("""
            select d from Document d
            where d.workspace.id = :workspaceId and d.deleteAt is null
            and (:status is null or d.status = :status)
            and (:sourceType is null or d.sourceType = :sourceType)
            and lower(d.displayName) like lower(concat("%",:q, "%"))
            """)
    Page<Document> search(
            @Param("workspaceId") UUID workspaceId,
            @Param("status") DocumentStatus status,
            @Param("sourceType") SourceType sourceType,
            @Param("q") String q,
            Pageable pageable
    );


}
