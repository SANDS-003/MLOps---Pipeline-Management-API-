package com.mlops.api.model;

import java.util.ArrayList;
import java.util.List;

// This is just a plain Java object (POJO) that represents one ML Workspace.
// Jackson (the JSON library) uses the getters/setters below to automatically
// convert this object to/from JSON - that's why we don't write any JSON code
// ourselves anywhere in this project.
public class MLWorkspace {

    private String id;              // e.g. "WSVISION-01"
    private String teamName;        // e.g. "Computer Vision Lab"
    private int storageQuotaGb;     // how much storage (in GB) this team is allowed
    private List<String> modelIds = new ArrayList<>(); // list of model IDs that belong to this workspace

    // Empty constructor - Jackson needs this to build the object before filling in the fields
    public MLWorkspace() {
    }

    // Convenience constructor used when we create sample/seed data
    public MLWorkspace(String id, String teamName, int storageQuotaGb) {
        this.id = id;
        this.teamName = teamName;
        this.storageQuotaGb = storageQuotaGb;
        this.modelIds = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public int getStorageQuotaGb() {
        return storageQuotaGb;
    }

    public void setStorageQuotaGb(int storageQuotaGb) {
        this.storageQuotaGb = storageQuotaGb;
    }

    public List<String> getModelIds() {
        return modelIds;
    }

    public void setModelIds(List<String> modelIds) {
        this.modelIds = modelIds;
    }
}
