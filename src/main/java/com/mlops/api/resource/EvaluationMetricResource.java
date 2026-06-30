package com.mlops.api.resource;

import com.mlops.api.data.DataStore;
import com.mlops.api.exception.ModelDeprecatedException;
import com.mlops.api.exception.ResourceNotFoundException;
import com.mlops.api.model.EvaluationMetric;
import com.mlops.api.model.MachineLearningModel;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.UUID;

// This class is NOT registered directly with Jersey - you can't reach it on
// its own. It only ever gets created by ModelResource's sub-resource locator
// method above, which is why it has a constructor that takes a modelId
// instead of using @PathParam directly in its methods.
//
// @Produces is put at the CLASS level here (instead of repeating it on both
// @GET and @POST) so every method in this class returns JSON by default. If
// one single method needed to return something different, you could put
// @Produces on just that method and it would override the class-level one.
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EvaluationMetricResource {

    private final DataStore store = DataStore.getInstance();
    private final String modelId; // which model this sub-resource is working with

    public EvaluationMetricResource(String modelId) {
        this.modelId = modelId;
    }

    // GET /api/v1/models/{modelId}/metrics -> get the full metric history for this model
    @GET
    public Response getMetricsHistory() {
        List<EvaluationMetric> history = store.getMetrics().get(modelId);
        if (history == null) {
            throw new ResourceNotFoundException("Model with id '" + modelId + "' was not found.");
        }
        return Response.ok(history).build();
    }

    // POST /api/v1/models/{modelId}/metrics -> add a new metric entry
    //
    // Two things happen here:
    // 1. If the model is DEPRECATED, we block the request (403) - a retired
    //    model shouldn't be getting new test results.
    // 2. If it's allowed, we save the new metric AND update the model's
    //    latestAccuracy field to match - this is the "side effect" the
    //    spec asks for, so the model always shows its most recent score.
    @POST
    public Response addMetric(EvaluationMetric metric) {
        MachineLearningModel model = store.getModels().get(modelId);
        if (model == null) {
            throw new ResourceNotFoundException("Model with id '" + modelId + "' was not found.");
        }

        if ("DEPRECATED".equalsIgnoreCase(model.getStatus())) {
            throw new ModelDeprecatedException(
                    "Model '" + modelId + "' is DEPRECATED and can no longer accept new evaluation metrics.");
        }

        metric.setId(UUID.randomUUID().toString());
        if (metric.getTimestamp() == 0L) {
            metric.setTimestamp(System.currentTimeMillis()); // auto-fill timestamp if the client didn't give one
        }

        store.getMetrics().get(modelId).add(metric);

        // keep the parent model's latestAccuracy in sync with this new metric
        model.setLatestAccuracy(metric.getAccuracyScore());

        return Response.status(Response.Status.CREATED).entity(metric).build();
    }
}
