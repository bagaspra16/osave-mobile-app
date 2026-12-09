package com.osave.storeops.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class Product implements Serializable {
    public String id;
    public String name;
    @SerializedName("unit_size")
    public String unitSize;
    public String category;
    public String aisle;
    public long price;
    public int stock;
    @SerializedName("alternative_product_id")
    public String alternativeProductId;
    public String barcode;

    public Product() {}

    public Product(String id, String name, String unitSize, String category, String aisle, long price, int stock, String alternativeProductId) {
        this.id = id;
        this.name = name;
        this.unitSize = unitSize;
        this.category = category;
        this.aisle = aisle;
        this.price = price;
        this.stock = stock;
        this.alternativeProductId = alternativeProductId;
    }

    public Product withBarcode(String barcode) {
        this.barcode = barcode;
        return this;
    }

    public boolean isInStock() {
        return stock > 0;
    }
}
