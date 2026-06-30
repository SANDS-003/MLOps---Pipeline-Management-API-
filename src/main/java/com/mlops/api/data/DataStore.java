package com.mlops.api.data;

import com.mlops.api.model.EvaluationMetric;
import com.mlops.api.model.MLWorkspace;
import com.mlops.api.model.MachineLearningModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// The coursework says we're NOT allowed to use a real database (no SQL etc.),
// only basic data structures like HashMap/ArrayList. So this class is our
// "fake database" - it just stores everything in memory while the server is
// running. As soon as you stop the server, all the data is gone. That's fine
// for this assignment.
//
// We make this a "singleton" (only one instance ever exists) so that every
// resource class (WorkspaceResource, ModelResource, etc.) is always reading
// and writing to the SAME data, instead of each having its own separate copy.
public class DataStore {

    private static final DataStore INSTANCE = new DataStore();

    // We use ConcurrentHashMap instead of a normal HashMap because the
    // embedded server can handle multiple requests at the same time on
    // different threads, and ConcurrentHashMap is safe to use that way.
    private final Map<String, MLWorkspace> workspaces = new ConcurrentHashMap<>();
    private final Map<String, MachineLearningModel> models = new ConcurrentHashMap<>();
    private final Map<String, List<EvaluationMetric>> metrics = new ConcurrentHashMap<>();

    // private constructor so nobody can do "new DataStore()" from outside -
    // you always have to go through getInstance()
    private DataStore() {
        seedData();
    }

    public static DataStore getInstance() {
        return INSTANCE;
    }

    // Just adds a couple of example workspaces/models when the server starts,
    // so there's something to test straight away in Postman without first
    // having to POST a bunch of data manually.
    private void seedData() {
        MLWorkspace ws1 = new MLWorkspace("WSVISION-01", "Computer Vision Lab", 500);
        MLWorkspace ws2 = new MLWorkspace("WSNLP-02", "Natural Language Processing Team", 250);
        workspaces.put(ws1.getId(), ws1);
        workspaces.put(ws2.getId(), ws2);

        MachineLearningModel mod1 = new MachineLearningModel("MOD-8832", "TensorFlow", "DEPLOYED", 0.94, "WSVISION-01");
        MachineLearningModel mod2 = new MachineLearningModel("MOD-9911", "PyTorch", "DEPRECATED", 0.81, "WSVISION-01");
        models.put(mod1.getId(), mod1);
        models.put(mod2.getId(), mod2);

        // link the two models to ws1 so we can test the "can't delete a non-empty workspace" rule
        ws1.getModelIds().add(mod1.getId());
        ws1.getModelIds().add(mod2.getId());

        metrics.put(mod1.getId(), new ArrayList<>());
        metrics.put(mod2.getId(), new ArrayList<>());
    }

    public Map<String, MLWorkspace> getWorkspaces() {
        return workspaces;
    }

    public Map<String, MachineLearningModel> getModels() {
        return models;
    }

    public Map<String, List<EvaluationMetric>> getMetrics() {
        return metrics;
    }
}
