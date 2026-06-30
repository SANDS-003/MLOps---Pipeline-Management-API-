package com.mlops.api.model;

// Another simple POJO - this one represents a single ML model that has been
// deployed inside a workspace (e.g. a trained TensorFlow model).
public class MachineLearningModel {

    private String id;                 // e.g. "MOD-8832" - the server makes this up, not the client
    private String framework;          // e.g. "TensorFlow", "PyTorch", "Scikit-Learn"
    private String status;             // one of: "TRAINING", "DEPLOYED", "DEPRECATED"
    private double latestAccuracy;     // the most recent accuracy score we've recorded for this model
    private String workspaceId;        // which workspace this model belongs to

    public MachineLearningModel() {
    }

    public MachineLearningModel(String id, String framework, String status,
                                 double latestAccuracy, String workspaceId) {
        this.id = id;
        this.framework = framework;
        this.status = status;
        this.latestAccuracy = latestAccuracy;
        this.workspaceId = workspaceId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFramework() {
        return framework;
    }

    public void setFramework(String framework) {
        this.framework = framework;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getLatestAccuracy() {
        return latestAccuracy;
    }

    public void setLatestAccuracy(double latestAccuracy) {
        this.latestAccuracy = latestAccuracy;
    }

    public String getWorkspaceId() {
        return workspaceId;
    }

    public void setWorkspaceId(String workspaceId) {
        this.workspaceId = workspaceId;
    }
}
