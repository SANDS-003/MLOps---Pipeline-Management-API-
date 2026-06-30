package com.mlops.api;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;

import java.io.IOException;
import java.net.URI;

// This is where the program actually starts when you run "java -jar ...".
//
// We're using Grizzly here, which is a lightweight HTTP server that we can
// just start directly from our own Java code - no need to install Tomcat or
// any separate application server. We just point it at our ApiApplication
// class and it takes care of routing every request to the right resource
// method for us.
public class Main {

    public static final String BASE_URI = "http://localhost:8080/";

    public static HttpServer startServer() {
        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), new ApiApplication());
    }

    public static void main(String[] args) throws IOException {
        final HttpServer server = startServer();

        System.out.println("==================================================");
        System.out.println(" MLOps Pipeline Management API started.");
        System.out.println(" Discovery endpoint: " + BASE_URI + "api/v1");
        System.out.println(" Workspaces:          " + BASE_URI + "api/v1/workspaces");
        System.out.println(" Models:              " + BASE_URI + "api/v1/models");
        System.out.println(" Press ENTER to stop the server...");
        System.out.println("==================================================");

        // keeps the program alive until you press Enter in the terminal - otherwise
        // main() would finish immediately and the server would shut down right away
        System.in.read();
        server.shutdownNow();
    }
}
