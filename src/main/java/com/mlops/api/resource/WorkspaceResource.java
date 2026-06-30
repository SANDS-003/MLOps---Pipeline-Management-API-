package com.mlops.api.resource;

import com.mlops.api.data.DataStore;
import com.mlops.api.exception.ResourceNotFoundException;
import com.mlops.api.exception.WorkspaceNotEmptyException;
import com.mlops.api.model.MLWorkspace;

import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.CacheControl;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

// Handles everything under /api/v1/workspaces
@Path("/workspaces")
@Produces(MediaType.APPLICATION_JSON)   // by default, every method here returns JSON
@Consumes(MediaType.APPLICATION_JSON)   // and every method here expects JSON in the request body
public class WorkspaceResource {

    // We just grab the one shared DataStore instance instead of creating our own data
    private final DataStore store = DataStore.getInstance();

    // GET /api/v1/workspaces -> return every workspace we have
    //
    // We also attach a Cache-Control header here (max 30 seconds) since the
    // list of workspaces doesn't change every second - this lets the client
    // (or a proxy/cache in between) skip re-downloading it for a little
    // while, saving bandwidth/processing. This answers the Part 2.1 question.
    //
    // Side note: JAX-RS automatically gives us a matching HEAD endpoint for
    // free just because we have this GET method - that's what the Part 2.2
    // question (HEAD vs GET) is about.
    @GET
    public Response getAllWorkspaces() {
        Collection<MLWorkspace> all = store.getWorkspaces().values();

        CacheControl cacheControl = new CacheControl();
        cacheControl.setMaxAge(30);
        cacheControl.setPrivate(false);

        return Response.ok(all).cacheControl(cacheControl).build();
    }

    // POST /api/v1/workspaces -> create a new workspace
    @POST
    public Response createWorkspace(MLWorkspace workspace) {
        // if the client didn't give us an id (or left it blank), make one up ourselves
        String id = (workspace.getId() == null || workspace.getId().isBlank())
                ? "WS-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                : workspace.getId();

        workspace.setId(id);
        if (workspace.getModelIds() == null) {
            workspace.setModelIds(new ArrayList<>());
        }

        store.getWorkspaces().put(id, workspace);
        // 201 Created is the "correct" status code for a successful POST that made a new resource
        return Response.status(Response.Status.CREATED).entity(workspace).build();
    }

    // GET /api/v1/workspaces/{workspaceId} -> get one specific workspace
    @GET
    @Path("/{workspaceId}")
    public Response getWorkspace(@PathParam("workspaceId") String workspaceId) {
        MLWorkspace ws = store.getWorkspaces().get(workspaceId);
        if (ws == null) {
            // throwing here is fine - ResourceNotFoundExceptionMapper will catch this
            // and turn it into a nice 404 JSON response automatically
            throw new ResourceNotFoundException("Workspace with id '" + workspaceId + "' was not found.");
        }
        return Response.ok(ws).build();
    }

    // DELETE /api/v1/workspaces/{workspaceId} -> remove a workspace
    //
    // Business rule from the spec: you CAN'T delete a workspace that still
    // has models in it, otherwise those models would be left pointing at a
    // workspace that no longer exists ("orphaned" models). So we check the
    // modelIds list first.
    @DELETE
    @Path("/{workspaceId}")
    public Response deleteWorkspace(@PathParam("workspaceId") String workspaceId) {
        MLWorkspace ws = store.getWorkspaces().get(workspaceId);
        if (ws == null) {
            throw new ResourceNotFoundException("Workspace with id '" + workspaceId + "' was not found.");
        }

        if (ws.getModelIds() != null && !ws.getModelIds().isEmpty()) {
            throw new WorkspaceNotEmptyException(
                    "Workspace '" + workspaceId + "' cannot be deleted because it still has "
                            + ws.getModelIds().size() + " model(s) assigned to it.");
        }

        store.getWorkspaces().remove(workspaceId);
        // 204 No Content = "it worked, but there's nothing to send back"
        return Response.noContent().build();
    }
}
