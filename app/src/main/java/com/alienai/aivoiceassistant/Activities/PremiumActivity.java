package com.alienai.aivoiceassistant.Activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.alienai.aivoiceassistant.databinding.ActivityPremiumBinding;
import com.anjlab.android.iab.v3.BillingProcessor;
import com.anjlab.android.iab.v3.PurchaseInfo;

public class PremiumActivity extends AppCompatActivity implements BillingProcessor.IBillingHandler {

    ActivityPremiumBinding binding;

    BillingProcessor bp;
    PurchaseInfo purchaseInfo;
    PurchaseInfo purchaseInfo2;
    PurchaseInfo purchaseInfo3;
    SharedPreferences preferences;
    SharedPreferences.Editor editor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPremiumBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        // sharepreferences initialization
        preferences = getApplicationContext().getSharedPreferences("voiceAI", Context.MODE_PRIVATE);
        editor = preferences.edit();

        String licenseKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA2g7FWw9BLaYTU4c+N+tg8kL8saJJNl0xjMV8R7QcHOf3F7jPphvsoQHZlPRm2cQebZEzybrEgnSazJd0CHbloXi5l1DBJcjCekIbhPPqwDVrzmInMyIBZdh3yItKLRloDKGBdxBxayQRKTVjv91/dsMyz2ndcRICjIWL0clKLAYb904xsVZGrZW6E5QcFgTZxkGYIaQHKFK/mWK003mxptXboIJfED9B6zZTt76ZkSlBO2lvwhSvoRqZLIr22ePeCVzrd8zR8mQA03QCPguFS5KBNF4qqBrkW0H8o0RxYYEYwoHcCpfgf3T/5igjZ+yjf8J3Gw52VBqPnqS+GWI3vwIDAQAB";
        // initializing bp
        bp = new BillingProcessor(PremiumActivity.this,
                licenseKey,
                this);
        bp.initialize();

        boolean weeklySubscription = bp.isSubscribed("voice_weekly");
        boolean monthlySubscription = bp.isSubscribed("voice_monthly");
        boolean yearlySubscription = bp.isSubscribed("voice_yearly");


        if (weeklySubscription || monthlySubscription || yearlySubscription) {
            editor.putString("subscribed", "1");
            editor.apply();
            Toast.makeText(this, "You are already a Premium User ❤", Toast.LENGTH_SHORT).show();
        } else {
            editor.putString("subscribed", "0");
            editor.apply();
            Toast.makeText(this, "Become a King \uD83D\uDC51 by purchasing any subscription ❤", Toast.LENGTH_LONG).show();
        }

        binding.weeklyBtn.setOnClickListener(v -> {
            bp.subscribe(PremiumActivity.this, "voice_weekly");
        });

        binding.monthlyBtn.setOnClickListener(v -> {
            bp.subscribe(PremiumActivity.this, "voice_monthly");
        });

        binding.yearlyBtn.setOnClickListener(v -> {
            bp.subscribe(PremiumActivity.this, "voice_yearly");
        });

        binding.backArrowPremium.setOnClickListener(v -> onBackPressed());
    }

    @Override
    public void onProductPurchased(@NonNull String productId, @Nullable PurchaseInfo details) {
        Toast.makeText(PremiumActivity.this, "Successfully Subscribed, Enjoy 🥰", Toast.LENGTH_LONG).show();
        editor.putString("subscribed", "1");
        editor.apply();
    }

    @Override
    public void onPurchaseHistoryRestored() {

    }

    @Override
    public void onBillingError(int errorCode, @Nullable Throwable error) {

    }

    @Override
    public void onBillingInitialized() {

        bp.loadOwnedPurchasesFromGoogleAsync(new BillingProcessor.IPurchasesResponseListener() {
            @Override
            public void onPurchasesSuccess() {

            }

            @Override
            public void onPurchasesError() {

            }
        });

        try {
            if (bp.getSubscriptionPurchaseInfo("voice_weekly") != null || bp.getSubscriptionPurchaseInfo("voice_monthly") != null
                    || bp.getSubscriptionPurchaseInfo("voice_yearly") != null) {

                purchaseInfo = bp.getSubscriptionPurchaseInfo("voice_weekly");
                purchaseInfo2 = bp.getSubscriptionPurchaseInfo("voice_monthly");
                purchaseInfo3 = bp.getSubscriptionPurchaseInfo("voice_yearly");

                if (purchaseInfo != null || purchaseInfo2 != null || purchaseInfo3 != null) {
                    if (purchaseInfo.purchaseData.autoRenewing || purchaseInfo2.purchaseData.autoRenewing || purchaseInfo3.purchaseData.autoRenewing) {
                        editor.putString("subscribed", "1");
                        editor.apply();
                    } else {
                        editor.putString("subscribed", "0");
                        editor.apply();
                    }
                } else {
                    editor.putString("subscribed", "0");
                    editor.apply();

                }
            }
        } catch (Exception e) {
            e.getStackTrace();
        }

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(PremiumActivity.this, NavigationDrawerActivity.class);
        startActivity(intent);
        finish();
    }
}