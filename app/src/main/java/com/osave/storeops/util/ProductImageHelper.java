package com.osave.storeops.util;

import android.content.Context;
import com.osave.storeops.R;
import java.util.Locale;

public class ProductImageHelper {

    public static final String[] PRESET_LABELS = {
            "Auto (Match Product Name)",
            "White Rice",
            "Cooking Oil",
            "Instant Noodles",
            "Eggs",
            "Granulated Sugar",
            "Mineral Water",
            "Sweetened Tea",
            "Potato Chips",
            "Marie Biscuits",
            "Dishwashing Liquid",
            "Laundry Detergent",
            "Floor Cleaner",
            "Bath Soap",
            "Toothpaste",
            "Default Basket"
    };

    public static final String[] PRESET_KEYS = {
            "auto",
            "white_rice",
            "cooking_oil",
            "instant_noodles",
            "eggs",
            "sugar",
            "mineral_water",
            "sweetened_tea",
            "potato_chips",
            "marie_biscuits",
            "dishwashing_liquid",
            "laundry_detergent",
            "floor_cleaner",
            "bath_soap",
            "toothpaste",
            "default"
    };

    public static int getProductImageRes(Context context, String productId, String productName) {
        if (context != null && productId != null && !productId.isEmpty()) {
            String preset = new SessionManager(context).getProductImagePreset(productId);
            if (preset != null && !preset.isEmpty()) {
                return getPresetRes(preset);
            }
        }
        return matchByNameOrId(productId, productName);
    }

    public static int getPresetRes(String presetKey) {
        if (presetKey == null) return R.drawable.img_product_default;
        switch (presetKey) {
            case "white_rice": return R.drawable.img_white_rice;
            case "cooking_oil": return R.drawable.img_cooking_oil;
            case "instant_noodles": return R.drawable.img_instant_noodles;
            case "eggs": return R.drawable.img_eggs;
            case "sugar": return R.drawable.img_sugar;
            case "mineral_water": return R.drawable.img_mineral_water;
            case "sweetened_tea": return R.drawable.img_sweetened_tea;
            case "potato_chips": return R.drawable.img_potato_chips;
            case "marie_biscuits": return R.drawable.img_marie_biscuits;
            case "dishwashing_liquid": return R.drawable.img_dishwashing_liquid;
            case "laundry_detergent": return R.drawable.img_laundry_detergent;
            case "floor_cleaner": return R.drawable.img_floor_cleaner;
            case "bath_soap": return R.drawable.img_bath_soap;
            case "toothpaste": return R.drawable.img_toothpaste;
            default: return R.drawable.img_product_default;
        }
    }

    private static int matchByNameOrId(String productId, String productName) {
        String text = ((productName != null ? productName : "") + " "
                + (productId != null ? productId : "")).toLowerCase(Locale.ROOT);

        if (text.contains("rice") || text.contains("beras") || text.contains("prod_01")) {
            return R.drawable.img_white_rice;
        }
        if (text.contains("oil") || text.contains("minyak") || text.contains("prod_02")) {
            return R.drawable.img_cooking_oil;
        }
        if (text.contains("noodle") || text.contains("mie") || text.contains("prod_03")) {
            return R.drawable.img_instant_noodles;
        }
        if (text.contains("egg") || text.contains("telur") || text.contains("prod_04") || text.contains("prod_05")) {
            return R.drawable.img_eggs;
        }
        if (text.contains("sugar") || text.contains("gula") || text.contains("prod_06")) {
            return R.drawable.img_sugar;
        }
        if (text.contains("water") || text.contains("air") || text.contains("prod_07")) {
            return R.drawable.img_mineral_water;
        }
        if (text.contains("tea") || text.contains("teh") || text.contains("prod_08")) {
            return R.drawable.img_sweetened_tea;
        }
        if (text.contains("chip") || text.contains("keripik") || text.contains("prod_09")) {
            return R.drawable.img_potato_chips;
        }
        if (text.contains("biscuit") || text.contains("marie") || text.contains("biskuit") || text.contains("prod_10")) {
            return R.drawable.img_marie_biscuits;
        }
        if (text.contains("dish") || text.contains("cuci piring") || text.contains("prod_11")) {
            return R.drawable.img_dishwashing_liquid;
        }
        if (text.contains("detergent") || text.contains("laundry") || text.contains("deterjen") || text.contains("prod_12")) {
            return R.drawable.img_laundry_detergent;
        }
        if (text.contains("floor") || text.contains("lantai") || text.contains("prod_13")) {
            return R.drawable.img_floor_cleaner;
        }
        if (text.contains("soap") || text.contains("sabun") || text.contains("prod_14")) {
            return R.drawable.img_bath_soap;
        }
        if (text.contains("toothpaste") || text.contains("pasta gigi") || text.contains("odol") || text.contains("prod_15")) {
            return R.drawable.img_toothpaste;
        }
        return R.drawable.img_product_default;
    }
}
