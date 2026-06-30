package com.mlops.api.resource;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.LinkedHashMap;
import java.util.Map;

// This is the "root" endpoint - GET /api/v1 - just a simple landing page in
// JSON form that tells you what the API is and where to find the main
// resources. Kind of like an index page for the API.
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class DiscoveryResource {

    @GET
    public Map<String, Object> discover() {
        // Using LinkedHashMap instead of a normal HashMap just so the JSON
        // fields come out in the same order every time (easier to read/demo).
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("apiName", "MLOps Pipeline Management API");
        body.put("version", "v1");
        body.put("status", "operational");

        Map<String, String> contact = new LinkedHashMap<>();
        contact.put("maintainer", "Lead Backend Architect");
        contact.put("email", "mlops-admin@airesearchlab.example.com");
        body.put("administrativeContact", contact);

        Map<String, String> resources = new LinkedHashMap<>();
        resources.put("workspaces", "/api/v1/workspaces");
        resources.put("models", "/api/v1/models");
        body.put("resources", resources);

        return body;
    }
}
