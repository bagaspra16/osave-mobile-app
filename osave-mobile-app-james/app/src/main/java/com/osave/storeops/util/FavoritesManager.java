package com.osave.storeops.util;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores each customer's favorite product IDs in SharedPreferences.
 *
 * Kept in its own preferences file (not "osave_session") so favorites survive
 * logout, which clears the session. Lists are keyed per user ID, so two
 * customers sharing one phone do not see each other's favorites.
 * Most recently favorited product comes first.
 */
public class FavoritesManager {
    private static final String PREF_NAME = "osave_favorites";
    private static final String KEY_PREFIX = "fav_";

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();
    private final String key;

    public FavoritesManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        key = KEY_PREFIX + new SessionManager(context).getUid();
    }

    public List<String> getIds() {
        String json = prefs.getString(key, null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<List<String>>() {}.getType();
        List<String> ids = gson.fromJson(json, type);
        return ids != null ? ids : new ArrayList<>();
    }

    public boolean isFavorite(String productId) {
        return productId != null && getIds().contains(productId);
    }

    /** Adds or removes the product. Returns true if it is a favorite after the call. */
    public boolean toggle(String productId) {
        if (productId == null) return false;
        List<String> ids = getIds();
        boolean nowFavorite;
        if (ids.remove(productId)) {
            nowFavorite = false;
        } else {
            ids.add(0, productId);
            nowFavorite = true;
        }
        prefs.edit().putString(key, gson.toJson(ids)).apply();
        return nowFavorite;
    }
}
