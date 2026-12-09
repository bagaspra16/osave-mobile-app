package com.osave.storeops;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.osave.storeops.data.SupabaseClient;
import com.osave.storeops.model.CartItem;
import com.osave.storeops.model.Order;
import com.osave.storeops.util.CurrencyFormatter;

public class CheckoutQrActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout_qr);

        Order order = (Order) getIntent().getSerializableExtra("ORDER");
        if (order == null) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tvOrderId)).setText("Order #" + order.orderId);
        ((TextView) findViewById(R.id.tvOrderTotal)).setText(CurrencyFormatter.formatRp(order.totalAmount));
        ((TextView) findViewById(R.id.tvFulfillment)).setText(order.fulfillmentType);

        LinearLayout layoutSummaryItems = findViewById(R.id.layoutSummaryItems);
        if (order.items != null) {
            for (CartItem item : order.items) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(0, 4, 0, 4);

                TextView tvLeft = new TextView(this);
                tvLeft.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                String unit = (item.unitSize != null && !item.unitSize.isEmpty()) ? " (" + item.unitSize + ")" : "";
                tvLeft.setText(item.quantity + "x " + item.productName + unit);
                tvLeft.setTextColor(getColor(R.color.charcoal));
                tvLeft.setTextSize(13f);

                TextView tvRight = new TextView(this);
                tvRight.setText(CurrencyFormatter.formatRp(item.getSubtotal()));
                tvRight.setTextColor(getColor(R.color.charcoal));
                tvRight.setTextSize(13f);

                row.addView(tvLeft);
                row.addView(tvRight);
                layoutSummaryItems.addView(row);
            }
        }

        ImageView ivQr = findViewById(R.id.ivQrCode);
        try {
            BarcodeEncoder encoder = new BarcodeEncoder();
            Bitmap bitmap = encoder.encodeBitmap(order.orderId, BarcodeFormat.QR_CODE, 500, 500);
            ivQr.setImageBitmap(bitmap);
        } catch (Exception e) {
            Toast.makeText(this, "QR generation error", Toast.LENGTH_SHORT).show();
        }

        RatingBar ratingBar = findViewById(R.id.ratingBar);
        Button btnFinish = findViewById(R.id.btnFinish);
        btnFinish.setOnClickListener(v -> {
            int rating = Math.round(ratingBar.getRating());
            SupabaseClient.getInstance().updateOrderRating(order.orderId, rating, new SupabaseClient.Callback<Boolean>() {
                @Override
                public void onSuccess(Boolean result) {
                    Toast.makeText(CheckoutQrActivity.this, "Thank you for your feedback!", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(String message) {
                    finish();
                }
            });
        });
    }
}
