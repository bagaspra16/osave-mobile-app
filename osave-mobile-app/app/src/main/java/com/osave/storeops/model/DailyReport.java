package com.osave.storeops.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class DailyReport implements Serializable {
    public String id;
    @SerializedName("staff_name")
    public String staffName;
    public String date;
    public String shift;
    @SerializedName("estimated_revenue")
    public long estimatedRevenue;
    public String notes;
    @SerializedName("sop_checked")
    public boolean sopChecked;

    public DailyReport() {}

    public DailyReport(String id, String staffName, String date, String shift, long estimatedRevenue, String notes, boolean sopChecked) {
        this.id = id;
        this.staffName = staffName;
        this.date = date;
        this.shift = shift;
        this.estimatedRevenue = estimatedRevenue;
        this.notes = notes;
        this.sopChecked = sopChecked;
    }
}
