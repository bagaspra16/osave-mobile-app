package com.osave.storeops.util;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.osave.storeops.model.CartItem;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class SessionManager {
    private static final String PREF_NAME = "osave_session";
    private static final String KEY_LOGGED_IN = "is_logged_in";
    private static final String KEY_UID = "uid";
    private static final String KEY_NAME = "name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROLE = "role";
    private static final String KEY_BRANCH = "branch";
    private static final String KEY_CART = "shopping_cart";

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(String uid, String name, String email, String role, String branch) {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_UID, uid)
                .putString(KEY_NAME, name)
                .putString(KEY_EMAIL, email)
                .putString(KEY_ROLE, role)
                .putString(KEY_BRANCH, branch)
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    public String getUid() { return prefs.getString(KEY_UID, "guest"); }
    public String getName() { return prefs.getString(KEY_NAME, "Customer"); }
    public String getEmail() { return prefs.getString(KEY_EMAIL, ""); }
    public String getRole() { return prefs.getString(KEY_ROLE, "customer"); }
    public String getBranch() { return prefs.getString(KEY_BRANCH, "O!Save Melati - Bandung"); }

    public void logout() {
        prefs.edit().clear().apply();
    }

    public List<CartItem> getCart() {
        String json = prefs.getString(KEY_CART, null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<CartItem>>() {}.getType();
        List<CartItem> list = gson.fromJson(json, type);
        return list != null ? list : new ArrayList<>();
    }

    public void saveCart(List<CartItem> cart) {
        prefs.edit().putString(KEY_CART, gson.toJson(cart)).apply();
    }

    public void addToCart(CartItem newItem) {
        List<CartItem> cart = getCart();
        boolean found = false;
        for (CartItem item : cart) {
            if (item.productId.equals(newItem.productId)) {
                item.quantity += newItem.quantity;
                found = true;
                break;
            }
        }
        if (!found) {
            cart.add(newItem);
        }
        saveCart(cart);
    }

    public boolean addToCartWithStockCheck(CartItem newItem, int availableStock) {
        if (availableStock <= 0) {
            return false;
        }
        List<CartItem> cart = getCart();
        for (CartItem item : cart) {
            if (item.productId.equals(newItem.productId)) {
                if (item.quantity + newItem.quantity > availableStock) {
                    return false;
                }
                item.quantity += newItem.quantity;
                saveCart(cart);
                return true;
            }
        }
        if (newItem.quantity > availableStock) {
            return false;
        }
        cart.add(newItem);
        saveCart(cart);
        return true;
    }

    public void clearCart() {
        prefs.edit().remove(KEY_CART).apply();
    }

    public void saveProductImagePreset(String productId, String presetKey) {
        if (productId == null || productId.isEmpty()) return;
        if (presetKey == null || presetKey.isEmpty() || "auto".equals(presetKey)) {
            prefs.edit().remove("img_preset_" + productId).apply();
        } else {
            prefs.edit().putString("img_preset_" + productId, presetKey).apply();
        }
    }

    public String getProductImagePreset(String productId) {
        if (productId == null || productId.isEmpty()) return null;
        return prefs.getString("img_preset_" + productId, null);
    }
}