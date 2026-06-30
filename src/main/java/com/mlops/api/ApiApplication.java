package com.mlops.api;

import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

import javax.ws.rs.ApplicationPath;

// This class is basically the "settings page" for our whole API.
//
// @ApplicationPath("/api/v1") means every URL in this project starts with
// /api/v1 (so the discovery endpoint ends up at /api/v1, workspaces at
// /api/v1/workspaces, and so on).
//
// We extend ResourceConfig (which is Jersey's version of a JAX-RS
// Application) and in the constructor we tell it which packages to scan -
// it then automatically finds and registers every @Path resource,
// @Provider exception mapper, and filter inside those packages for us, so
// we don't have to list every single class by hand.
//
// JacksonFeature is what actually plugs Jackson in as our JSON library -
// without this line, Jersey wouldn't know how to turn our Java objects into
// JSON (this answers the Part 1.1 question about MessageBodyWriter).
@ApplicationPath("/api/v1")
public class ApiApplication extends ResourceConfig {

    public ApiApplication() {
        packages(
                "com.mlops.api.resource",
                "com.mlops.api.mapper",
                "com.mlops.api.filter"
        );
        register(JacksonFeature.class);
    }
}
