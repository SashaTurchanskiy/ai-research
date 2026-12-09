package com.research.workspace;

import com.research.workspace.dto.CreateWorkspaceRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkspaceService {

    private final WorkspaceRepository workspaceRepository;

    public Workspace create(UUID ownerId, CreateWorkspaceRequest request) throws Exception {

        //check user have workspace with same name

        if (workspaceRepository.existsByOwnerAndName(ownerId, request.name())){
            throw new Exception("Workspace with the same name already exists for this user.");
        }

        Workspace workspace = Workspace.create(
                ownerId,
                request.name(),
                request.description()
        );

        return workspaceRepository.save(workspace);
    }
}
