package com.osave.storeops.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class CartItem implements Serializable {
    @SerializedName("product_id")
    public String productId;
    @SerializedName("product_name")
    public String productName;
    @SerializedName("unit_size")
    public String unitSize;
    public String aisle;
    public int quantity;
    public long price;

    public CartItem() {}

    public CartItem(String productId, String productName, String unitSize, String aisle, int quantity, long price) {
        this.productId = productId;
        this.productName = productName;
        this.unitSize = unitSize;
        this.aisle = aisle;
        this.quantity = quantity;
        this.price = price;
    }

    public long getSubtotal() {
        return price * quantity;
    }
}
