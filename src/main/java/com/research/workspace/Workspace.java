package com.research.workspace;


import com.research.common.SoftDeletableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
public class Workspace extends SoftDeletableEntity {

    @Column(nullable = false)
    private UUID ownerId;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private int docCount = 0;

    @Column(nullable = false)
    private int chatCount = 0;

    @Column(nullable = false)
    private long bytesUsed = 0;

    private static Workspace create(UUID ownerId,
                                    String name,
                                    String description){

        Workspace ws = new Workspace();
        ws.setOwnerId(ownerId);
        ws.setName(name);
        ws.setDescription(description);
        return ws;
    }
}
