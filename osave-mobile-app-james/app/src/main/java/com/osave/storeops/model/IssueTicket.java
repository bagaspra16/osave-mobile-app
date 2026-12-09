package com.osave.storeops.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class IssueTicket implements Serializable {
    public String id;
    @SerializedName("reporter_name")
    public String reporterName;
    @SerializedName("reporter_role")
    public String reporterRole;
    @SerializedName("issue_type")
    public String issueType;
    public String description;
    public String timestamp;

    public IssueTicket() {}

    public IssueTicket(String id, String reporterName, String reporterRole, String issueType, String description, String timestamp) {
        this.id = id;
        this.reporterName = reporterName;
        this.reporterRole = reporterRole;
        this.issueType = issueType;
        this.description = description;
        this.timestamp = timestamp;
    }
}
