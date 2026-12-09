package com.osave.storeops.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class Order implements Serializable {
    @SerializedName("order_id")
    public String orderId;
    @SerializedName("customer_id")
    public String customerId;
    @SerializedName("customer_name")
    public String customerName;
    @SerializedName("fulfillment_type")
    public String fulfillmentType;
    public List<CartItem> items;
    @SerializedName("total_amount")
    public long totalAmount;
    public String status;
    @SerializedName("visit_rating")
    public int visitRating;
    @SerializedName("created_at")
    public String createdAt;

    public Order() {}
}
