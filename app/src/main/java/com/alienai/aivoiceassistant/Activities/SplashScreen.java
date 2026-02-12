package com.alienai.aivoiceassistant.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.alienai.aivoiceassistant.R;
import com.anjlab.android.iab.v3.BillingProcessor;
import com.anjlab.android.iab.v3.PurchaseInfo;

@SuppressLint("CustomSplashScreen")
public class SplashScreen extends AppCompatActivity implements BillingProcessor.IBillingHandler {

    int RECORD_AUDIO_PERMISSION_REQUEST_CODE = 1;
    BillingProcessor bp;
    PurchaseInfo purchaseInfo;
    PurchaseInfo purchaseInfo2;
    PurchaseInfo purchaseInfo3;
    SharedPreferences preferences;
    SharedPreferences.Editor editor;

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);
        // Hide the status bar
        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_FULLSCREEN;
        decorView.setSystemUiVisibility(uiOptions);

        // below code is to check whether the user is premium or not.
        preferences = getApplicationContext().getSharedPreferences("voiceAI", Context.MODE_PRIVATE);
        editor = preferences.edit();

        String licenseKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA2g7FWw9BLaYTU4c+N+tg8kL8saJJNl0xjMV8R7QcHOf3F7jPphvsoQHZlPRm2cQebZEzybrEgnSazJd0CHbloXi5l1DBJcjCekIbhPPqwDVrzmInMyIBZdh3yItKLRloDKGBdxBxayQRKTVjv91/dsMyz2ndcRICjIWL0clKLAYb904xsVZGrZW6E5QcFgTZxkGYIaQHKFK/mWK003mxptXboIJfED9B6zZTt76ZkSlBO2lvwhSvoRqZLIr22ePeCVzrd8zR8mQA03QCPguFS5KBNF4qqBrkW0H8o0RxYYEYwoHcCpfgf3T/5igjZ+yjf8J3Gw52VBqPnqS+GWI3vwIDAQAB";
        // initializing bp

        bp = new BillingProcessor(SplashScreen.this,
                licenseKey,
                this);
        bp.initialize();

        boolean weeklySubscription = bp.isSubscribed("voice_weekly");
        boolean monthlySubscription = bp.isSubscribed("voice_monthly");
        boolean yearlySubscription = bp.isSubscribed("voice_yearly");

        if (weeklySubscription || monthlySubscription || yearlySubscription) {
            editor.putString("subscribed", "1");
            editor.apply();
        } else {
            editor.putString("subscribed", "0");
            editor.apply();
        }

        // asking for audio permission
        if (!(ContextCompat.checkSelfPermission(SplashScreen.this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)) {
            // Permission is granted, execute the code inside the click listener
            ActivityCompat.requestPermissions(SplashScreen.this, new String[]{Manifest.permission.RECORD_AUDIO}, RECORD_AUDIO_PERMISSION_REQUEST_CODE);
        } else {
            Thread thread = new Thread() {
                @Override
                public void run() {
                    super.run();

                    try {
                        sleep(3000);
                    } catch (Exception e) {
                        e.getStackTrace();
                    } finally {
                        Intent intent = new Intent(SplashScreen.this, NavigationDrawerActivity.class);
                        startActivity(intent);
                        finish();
                    }
                }
            };

            thread.start();
        }

        // asking for permission for scheduling the alarm
//        if (!(ContextCompat.checkSelfPermission(SplashScreen.this, Manifest.permission.SCHEDULE_EXACT_ALARM) == PackageManager.PERMISSION_GRANTED)) {
//            ActivityCompat.requestPermissions(SplashScreen.this, new String[]{Manifest.permission.SCHEDULE_EXACT_ALARM}, scheduleExactAlarmPermissionCode);
//        }

    }

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == RECORD_AUDIO_PERMISSION_REQUEST_CODE) {
            // Check if the permission is granted
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                Thread thread = new Thread() {
                    @Override
                    public void run() {
                        super.run();

                        try {
                            sleep(3000);
                        } catch (Exception e) {
                            e.getStackTrace();
                        } finally {
                            Intent intent = new Intent(SplashScreen.this, NavigationDrawerActivity.class);
                            startActivity(intent);
                            finish();
                        }
                    }
                };
                thread.start();
            }
        } else {
            Toast.makeText(SplashScreen.this, "Microphone permission is required", Toast.LENGTH_SHORT).show();
        }
    }

    // Billing Processor methods overriding.


    @Override
    public void onProductPurchased(@NonNull String productId, @Nullable PurchaseInfo details) {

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
}