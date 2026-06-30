package com.mlops.api.resource;

import com.mlops.api.data.DataStore;
import com.mlops.api.exception.LinkedWorkspaceNotFoundException;
import com.mlops.api.exception.ResourceNotFoundException;
import com.mlops.api.model.MLWorkspace;
import com.mlops.api.model.MachineLearningModel;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

// Handles everything under /api/v1/models
@Path("/models")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ModelResource {

    private final DataStore store = DataStore.getInstance();

    // GET /api/v1/models
    // GET /api/v1/models?status=DEPLOYED   <- optional filter
    //
    // @QueryParam grabs the "status" bit from the URL for us automatically.
    // If it's not given, status will just be null and we return everything.
    @GET
    public Response getModels(@QueryParam("status") String status) {
        Collection<MachineLearningModel> all = store.getModels().values();

        if (status != null && !status.isBlank()) {
            List<MachineLearningModel> filtered = all.stream()
                    .filter(m -> status.equalsIgnoreCase(m.getStatus()))
                    .collect(Collectors.toList());
            return Response.ok(filtered).build();
        }

        return Response.ok(all).build();
    }

    // POST /api/v1/models -> register a new model
    //
    // Two important checks/rules here:
    // 1. The workspaceId given by the client must actually exist - otherwise
    //    we'd be linking a model to a workspace that isn't real.
    // 2. We generate the model's id ourselves (UUID) instead of trusting
    //    whatever id the client sends - this stops a client from picking an
    //    id that clashes with (or overwrites) another model.
    @POST
    public Response createModel(MachineLearningModel model) {
        MLWorkspace ws = store.getWorkspaces().get(model.getWorkspaceId());
        if (ws == null) {
            throw new LinkedWorkspaceNotFoundException(
                    "Cannot register model: workspace '" + model.getWorkspaceId() + "' does not exist.");
        }

        String id = "MOD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        model.setId(id);
        if (model.getStatus() == null || model.getStatus().isBlank()) {
            model.setStatus("TRAINING"); // sensible default if the client doesn't set one
        }

        store.getModels().put(id, model);
        store.getMetrics().put(id, new ArrayList<>()); // give it an empty metric history to start with
        ws.getModelIds().add(id); // link this model back to its workspace

        return Response.status(Response.Status.CREATED).entity(model).build();
    }

    // GET /api/v1/models/{modelId} -> get one specific model
    @GET
    @Path("/{modelId}")
    public Response getModel(@PathParam("modelId") String modelId) {
        MachineLearningModel model = store.getModels().get(modelId);
        if (model == null) {
            throw new ResourceNotFoundException("Model with id '" + modelId + "' was not found.");
        }
        return Response.ok(model).build();
    }

    // This is the "sub-resource locator" - probably the trickiest bit of the whole project.
    //
    // Instead of writing all the metric-related endpoints directly in this
    // class, we hand off anything under /models/{modelId}/metrics/... to a
    // brand new EvaluationMetricResource object. JAX-RS sees this method has
    // no @GET/@POST/etc. on it (just @Path), so it knows this is a "locator"
    // - it just figures out WHICH object should handle the rest of the
    // request, and then that object's own @GET/@POST methods take over from
    // there.
    @Path("/{modelId}/metrics")
    public EvaluationMetricResource getMetricsSubResource(@PathParam("modelId") String modelId) {
        MachineLearningModel model = store.getModels().get(modelId);
        if (model == null) {
            throw new ResourceNotFoundException("Model with id '" + modelId + "' was not found.");
        }
        // pass the modelId in so the sub-resource knows which model's metrics to work with
        return new EvaluationMetricResource(modelId);
    }
}
