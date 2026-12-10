package com.research.workspace;

import com.research.common.ApiResponse;
import com.research.security.CurrentUser;
import com.research.workspace.dto.CreateWorkspaceRequest;
import com.research.workspace.dto.UpdateWorkspaceRequest;
import com.research.workspace.dto.WorkspaceResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceService workspaceService;

    @PatchMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<WorkspaceResponse> create(
            @CurrentUser UUID userId,
            @Valid @RequestBody CreateWorkspaceRequest request
            ) throws Exception {
        Workspace workspace = workspaceService.create(userId, request);

        return ApiResponse.ok(WorkspaceResponse.from(workspace));
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse <List<WorkspaceResponse>> list(
            @CurrentUser UUID userId){

        List<Workspace> workspace = workspaceService.listForOwner(userId);

        List<WorkspaceResponse> responses = workspace.stream()
                .map(WorkspaceResponse::from)
                .toList();

        return ApiResponse.ok(responses);
    }

    @GetMapping("/{wsId}")
    public ApiResponse<WorkspaceResponse> get(
            @CurrentUser UUID userId,
            @PathVariable UUID wsId) throws Exception {

        Workspace workspace = workspaceService.get(
                wsId, userId
        );

        return ApiResponse.ok(WorkspaceResponse.from(workspace));
    }

    @PatchMapping("/{wsId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<WorkspaceResponse> create(
            @CurrentUser UUID userId,
            @Valid @RequestBody UpdateWorkspaceRequest request,
            @PathVariable UUID wsId
    ) throws Exception {
        Workspace workspace = workspaceService.update(userId, wsId, request);

        return ApiResponse.ok(WorkspaceResponse.from(workspace));
    }

    @DeleteMapping("/{wsId}")
    public ApiResponse<Void> delete(
            @CurrentUser UUID userId,
            @PathVariable UUID wsId) throws Exception {

        workspaceService.delete(wsId, userId);
        return ApiResponse.ok(null);
    }
}
