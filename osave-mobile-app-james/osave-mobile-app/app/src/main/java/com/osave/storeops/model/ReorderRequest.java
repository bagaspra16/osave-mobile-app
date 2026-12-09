package com.osave.storeops.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class ReorderRequest implements Serializable {
    public String id;
    @SerializedName("product_id")
    public String productId;
    @SerializedName("product_name")
    public String productName;
    public int quantity;
    public String status;

    public ReorderRequest() {}

    public ReorderRequest(String id, String productId, String productName, int quantity, String status) {
        this.id = id;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.status = status;
    }
}
