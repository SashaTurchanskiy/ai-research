package com.research.workspace;

import org.hibernate.jdbc.Work;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkspaceRepository extends JpaRepository<Workspace, UUID> {

    Optional<Workspace> findByIdAndOwnerIdAndDeleteAtIsNull(
            UUID id, UUID ownerId
    );

    List<Workspace> findAllByOwnerIdAndDeleteAtIsNullOrderByCreatedAtDesc(UUID ownerId);

    long countByOwnerIdAndDeleteAtIsNull(UUID ownerId);

    @Query("select (count(w)>0) from Workspace w "
    + "where w.ownerId =: ownerId and "
    + "lower(w.name) = lower(:name) and"
    + " w.deleteAt is null")
    boolean existsByOwnerAndName(
            @Param("ownerId") UUID owner,
            @Param("name") String name
    );

}
