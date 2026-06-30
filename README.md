# MLOps Pipeline Management API

A JAX-RS (Jersey) RESTful web service built for the *5COSC022W Client-Server Architectures* coursework (Referral/Deferral 2025/26). It manages ML Workspaces, the Models inside them, and a history of Evaluation Metrics for each model.

Everything is built with plain JAX-RS - no Spring Boot, and no database (just in-memory `HashMap`/`ArrayList` storage), as required by the spec.

---

## 1. Overview of My API Design

I split the API into three resources, all sitting under `/api/v1`:

| Resource | Path | What it does |
|---|---|---|
| Discovery | `GET /api/v1` | Just returns some basic info about the API |
| Workspaces | `/api/v1/workspaces` | Create/list/get/delete workspaces |
| Models | `/api/v1/models` | Create/list/get models, with filtering |
| Evaluation Metrics | `/api/v1/models/{modelId}/metrics` | A nested sub-resource for each model's metric history |

A few design decisions worth explaining:

- `ApiApplication` is where I set up `@ApplicationPath("/api/v1")` and tell Jersey which packages to scan for resources/exception mappers/filters, and I register Jackson there too so it handles all the JSON conversion for me.
- `DataStore` is a singleton that just wraps a few `ConcurrentHashMap`s - since we're not allowed a real database, this is my "fake database" that lives only in memory while the server is running.
- The trickiest part was the **sub-resource locator** in `ModelResource` - instead of cramming all the metric endpoints into the same class as the model endpoints, I made a separate `EvaluationMetricResource` class and `ModelResource` just hands off requests to it once it's confirmed the model exists.
- I made 4 custom exceptions + 5 exception mappers (409, 422, 403, 404, and a catch-all 500) so the API never just crashes and shows a Java stack trace to whoever's calling it.
- `LoggingFilter` prints a line to the console for every request coming in and every response going out, so you can actually see what's happening while testing.

---

## 2. How to Build and Run This

### What you need first
- JDK 11 or newer
- Apache Maven
- Postman (for testing, not required to just run it)

### Steps

1. **Clone the repo**
   ```bash
   git clone <your-repo-url>
   cd mlops-pipeline-api
   ```

2. **Build it with Maven** - this downloads all the Jersey/Grizzly/Jackson dependencies and packages everything into one runnable JAR file using the shade plugin:
   ```bash
   mvn clean package
   ```
   The JAR ends up at `target/mlops-pipeline-api.jar`.

3. **Run the server**
   ```bash
   java -jar target/mlops-pipeline-api.jar
   ```
   You should see something like this in the terminal:
   ```
   ==================================================
    MLOps Pipeline Management API started.
    Discovery endpoint: http://localhost:8080/api/v1
    Workspaces:          http://localhost:8080/api/v1/workspaces
    Models:              http://localhost:8080/api/v1/models
    Press ENTER to stop the server...
   ==================================================
   ```

4. **Stop the server** whenever you're done by pressing `ENTER` in that terminal.

You can also just open the project as a Maven project in NetBeans/IntelliJ and run `Main.java` directly - there's no need for a separate Tomcat or app server since Grizzly runs embedded inside the program itself.

The server comes pre-loaded with two sample workspaces and two sample models, so you can start testing in Postman right away without POSTing anything first.

---

## 3. Sample curl Commands

```bash
# 1. Discovery endpoint - basic API info
curl -X GET http://localhost:8080/api/v1

# 2. List all workspaces
curl -X GET http://localhost:8080/api/v1/workspaces

# 3. Create a new workspace
curl -X POST http://localhost:8080/api/v1/workspaces \
  -H "Content-Type: application/json" \
  -d '{"teamName": "Reinforcement Learning Group", "storageQuotaGb": 300}'

# 4. Register a new model under an existing workspace
curl -X POST http://localhost:8080/api/v1/models \
  -H "Content-Type: application/json" \
  -d '{"framework": "PyTorch", "status": "TRAINING", "latestAccuracy": 0.0, "workspaceId": "WSVISION-01"}'

# 5. Try to register a model with a workspaceId that doesn't exist -> 422
curl -i -X POST http://localhost:8080/api/v1/models \
  -H "Content-Type: application/json" \
  -d '{"framework": "Scikit-Learn", "status": "TRAINING", "workspaceId": "WS-DOES-NOT-EXIST"}'

# 6. Filter models by status
curl -X GET "http://localhost:8080/api/v1/models?status=DEPLOYED"

# 7. Add a new evaluation metric (this also updates the model's latestAccuracy)
curl -X POST http://localhost:8080/api/v1/models/MOD-8832/metrics \
  -H "Content-Type: application/json" \
  -d '{"accuracyScore": 0.965}'

# 8. Try to add a metric to a DEPRECATED model -> 403 Forbidden
curl -i -X POST http://localhost:8080/api/v1/models/MOD-9911/metrics \
  -H "Content-Type: application/json" \
  -d '{"accuracyScore": 0.5}'

# 9. Try to delete a workspace that still has models in it -> 409 Conflict
curl -i -X DELETE http://localhost:8080/api/v1/workspaces/WSVISION-01

# 10. Delete a workspace that's actually empty -> 204 No Content
curl -i -X DELETE http://localhost:8080/api/v1/workspaces/WSNLP-02
```

---

## 4. Report - Answers to the Questions

### Part 1.1 - What does a MessageBodyWriter/JSON provider actually do?
When a resource method just returns a normal Java object (like an `MLWorkspace`), JAX-RS doesn't automatically know how to turn that into JSON text by itself - something has to do the actual conversion. That's the job of a `MessageBodyWriter`. In this project Jackson is plugged in (via `JacksonFeature`) to do this for us: it looks at the object's getters and basically builds the matching JSON from them, and does the same thing in reverse (using setters) for incoming JSON in request bodies via a `MessageBodyReader`. Because of this, I never had to write any manual JSON-building code anywhere - I just return plain Java objects from my methods and Jersey/Jackson handle the conversion automatically.

### Part 1.2 - What does "stateless" mean and why does it help with scaling?
Stateless basically means the server doesn't remember anything about a specific client between requests - every request has to contain everything the server needs (IDs, data, etc.), instead of relying on the server having "remembered" something from the client's last request. This is useful for scaling because if the server isn't storing any client-specific session info, it doesn't matter WHICH server instance handles a given request - any of them behind a load balancer can answer it just as well, since none of them is holding onto special memory of that one client. If servers did keep session state, you'd be stuck always routing a client back to the same server, which makes adding more servers a lot more complicated.

### Part 2.1 - How do Cache-Control headers help here?
I added a `Cache-Control` header (with `max-age=30`) on `GET /api/v1/workspaces`, which tells the client (or anything caching in between, like a browser or proxy) that it's fine to reuse this response for up to 30 seconds instead of asking the server again straight away. Since the workspace list doesn't change every single second, this cuts down on repeated requests hitting the server for data that probably hasn't changed, which means less processing work for the server and a faster response for the client (since it might not even need to make a network request at all).

### Part 2.2 - HEAD vs GET for checking if something exists
If a client just wants to check "does this workspace exist?" without downloading the whole JSON body, they should use **HEAD** instead of GET. HEAD gives back exactly the same status code and headers as the matching GET would, but with no response body at all. JAX-RS actually creates a HEAD version of any `@GET` method automatically, so `HEAD /api/v1/workspaces/{id}` already works in this project without me writing any extra code for it - it'll return 200 if the workspace exists or 404 if it doesn't, just without wasting bandwidth sending the actual JSON data.

### Part 3.1 - Why should the server generate the model's id, not the client?
If I let the client choose the id, two problems can happen. First, a security one - someone could deliberately pick an id that already belongs to another model and potentially overwrite it, or just guess IDs to snoop around the system. Second, a data integrity one - if two different clients happened to pick the same id at the same time, one record would just silently overwrite the other and we'd lose data without even noticing. By generating the id myself with `UUID.randomUUID()`, I guarantee it's always unique and the server stays the single source of truth for identity, rather than trusting whatever the client happens to send.

### Part 3.2 - Why does a search like `?framework=Scikit Learn & Tools` need encoding?
URLs have certain reserved characters that mean something special - spaces aren't even technically allowed in a URL, and `&` is used to separate one query parameter from the next. So if you put `?framework=Scikit Learn & Tools` straight into a URL, the server would think `& Tools` is the start of a brand new parameter rather than part of the framework name, and the space would just break things. The fix is to percent-encode those characters, so it'd become something like `?framework=Scikit%20Learn%20%26%20Tools`. This makes sure the special characters are treated as literal data in the value, not as part of the URL's own structure.

### Part 4.1 - Class-level vs method-level @Produces
I put `@Produces(MediaType.APPLICATION_JSON)` on the `EvaluationMetricResource` class itself rather than on each method individually. This means both my `GET` and `POST` methods automatically return JSON by default, without me repeating the annotation twice. If I ever needed one specific method to return something different (say, plain text just for that one endpoint), I could add `@Produces` directly to that method, and it would simply override the class-level setting just for that method - everything else in the class would keep using the class-level default.

### Part 5.2 - Why is a bad workspaceId a 4xx error and not a 5xx error?
The difference between 4xx and 5xx really comes down to whose fault the problem is. 4xx means the client sent something wrong or invalid, but the server itself worked completely fine and correctly figured out the problem. 5xx means the server itself broke or did something unexpected. When a client POSTs a model with a workspaceId that doesn't exist, the server isn't broken at all - it correctly checked the database (well, the DataStore) and correctly found that the workspace isn't there. That's the client's mistake, not the server's, so it has to be a 4xx (I used 422 Unprocessable Entity). Returning a 500 here would be misleading, since it would suggest something crashed on the server side when really everything worked exactly as intended.

### Part 5.4 - How does JAX-RS pick which ExceptionMapper to use?
JAX-RS always tries to find the **most specific** mapper available for whatever exception was actually thrown. So if a `LinkedWorkspaceNotFoundException` is thrown, and I have a mapper registered specifically for `LinkedWorkspaceNotFoundException`, that one gets used - even though I also have a more general `ExceptionMapper<Throwable>` registered as my catch-all. The `Throwable` mapper only ever gets used when nothing more specific matches, basically as a last-resort safety net for exceptions I didn't think to handle individually (like an accidental `NullPointerException`).

### Part 5.5 - Useful info I can grab from the filter context objects
Two things I found genuinely useful while building `LoggingFilter`: the **request headers** (via `requestContext.getHeaders()`), which can show things like `Content-Type`, `Authorization`, or any custom headers a client sent - handy for figuring out if a bug is actually a client-side mistake; and the **request URI/query parameters** (via `requestContext.getUriInfo()`), which tells you exactly what URL and parameters were used, so if something goes wrong you can see exactly what was being requested. I also log the final response status code in this project, which is great for spotting patterns at a glance, like noticing a sudden run of 500s in the console while testing.

---

## 5. Tech Stack Used

- **JAX-RS implementation:** Jersey 2.41
- **Server:** Embedded Grizzly (`jersey-container-grizzly2-http`) - no external app server needed
- **JSON:** Jackson (`jersey-media-json-jackson`)
- **Build tool:** Maven, packaged into one runnable JAR with `maven-shade-plugin`
- **Storage:** In-memory only (`ConcurrentHashMap`) - no database used, as required by the spec
