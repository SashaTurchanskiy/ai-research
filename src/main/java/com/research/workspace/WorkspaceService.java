package com.research.workspace;

import com.research.workspace.dto.CreateWorkspaceRequest;
import com.research.workspace.dto.UpdateWorkspaceRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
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

    public List<Workspace> listForOwner(UUID ownerId){
        return workspaceRepository.findAllByOwnerIdAndDeleteAtIsNullOrderByCreatedAtDesc(ownerId);
    }

    public Workspace get(UUID workspaceId, UUID ownerId) throws Exception {
        return workspaceRepository.findByIdAndOwnerIdAndDeleteAtIsNull(workspaceId, ownerId)
                .orElseThrow(()-> new Exception("Workspace not found or you do not have permission to access it."));
    }

    public Workspace update(UUID workspaceId, UUID ownerId, UpdateWorkspaceRequest request) throws Exception {

        Workspace ws = get(workspaceId, ownerId);

        if (request.name() != null && !request.name().equals(ws.getName())){
            if (workspaceRepository.existsByOwnerAndName(ownerId, request.name())){
                throw new Exception("Workspace with the same name already exists for this user.");
            }
            ws.setName(request.name());
        }
        if (request.description() != null){
            ws.setDescription(request.description());
        }
        return workspaceRepository.save(ws);
    }

    public void delete(UUID workspaceId, UUID ownerId) throws Exception {
        Workspace ws = get(workspaceId, ownerId);
        ws.softDelete();
        workspaceRepository.save(ws);
    }

    public void adjustCounters(UUID workspaceId, int docDelta, long bytesDelta) throws Exception {
        Workspace ws = workspaceRepository.findById(
                workspaceId
        ).orElseThrow(
                ()-> new Exception("workspace not exist")
        );

        ws.setDocCount(Math.max(0, ws.getDocCount() + docDelta));
        ws.setBytesUsed(Math.max(0, ws.getBytesUsed() + bytesDelta));

        workspaceRepository.save(ws);
    }

}
