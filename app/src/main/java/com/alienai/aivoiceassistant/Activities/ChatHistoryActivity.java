package com.alienai.aivoiceassistant.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;

import com.alienai.aivoiceassistant.Adapters.ChattingAdapter;
import com.alienai.aivoiceassistant.Databases.DBHelper;
import com.alienai.aivoiceassistant.Models.ChattingModel;
import com.alienai.aivoiceassistant.R;
import com.alienai.aivoiceassistant.databinding.ActivityChatHistoryBinding;
import com.facebook.ads.Ad;
import com.facebook.ads.AdError;
import com.facebook.ads.AdSize;
import com.facebook.ads.AdView;
import com.facebook.ads.AudienceNetworkAds;
import com.facebook.ads.InterstitialAd;
import com.facebook.ads.InterstitialAdListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.unity3d.ads.IUnityAdsLoadListener;
import com.unity3d.ads.IUnityAdsShowListener;
import com.unity3d.ads.UnityAds;

import java.util.ArrayList;
import java.util.Objects;

public class ChatHistoryActivity extends AppCompatActivity {

    ActivityChatHistoryBinding binding;

    ArrayList<ChattingModel> arrayList;
    ChattingAdapter adapter;
    DBHelper dbHelper;
    LinearLayoutManager layoutManager;

    private AdView adView;

    // fb ads
    InterstitialAd interstitialAd;

    SharedPreferences sharedPreferences;
    String isPro;

    FirebaseDatabase firebaseDatabase;

    // initializing variables
    private String unityGameID = "5570288";
    private String unityInterstitial = "Interstitial_Android";

    private Boolean testMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChatHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        firebaseDatabase = FirebaseDatabase.getInstance();
        // initializing fb ads
        AudienceNetworkAds.initialize(this);
        // initializing unity ads
        UnityAds.initialize(this, unityGameID, testMode);

        DBHelper.dbName = "Voice AI.db";

        dbHelper = new DBHelper(this);
        arrayList = dbHelper.getList();

        adapter = new ChattingAdapter(arrayList, this, ChatHistoryActivity.this);
        layoutManager = new LinearLayoutManager(ChatHistoryActivity.this);
        layoutManager.setStackFromEnd(true);
        binding.chatHistoryRecycler.setAdapter(adapter);
        binding.chatHistoryRecycler.setLayoutManager(layoutManager);

        if (arrayList.isEmpty()) {
            binding.noHistoryFoundText.setVisibility(View.VISIBLE);
        } else {
            binding.noHistoryFoundText.setVisibility(View.INVISIBLE);
        }

        binding.backArrow.setOnClickListener(v -> {
            onBackPressed();
        });

        // iniliazing shared preferences
        sharedPreferences = getSharedPreferences("voiceAI", MODE_PRIVATE);
        isPro = sharedPreferences.getString("subscribed", "");

        if (!isPro.equals("1")) {
            facebookBannerAd();
            firebaseDatabase.getReference().child("adsPlatform")
                    .addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                if (Objects.requireNonNull(snapshot.getValue()).toString().equals("fb")) {
                                    loadFbInterstitialAd();
                                } else {
                                    loadUnityInterstitialAd();
                                }
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {

                        }
                    });

        }
    }

    private void facebookBannerAd() {
        adView = new AdView(this, "1052948665811122_1052965115809477", AdSize.BANNER_HEIGHT_50);
        LinearLayout adContainer = (LinearLayout) findViewById(R.id.banner_container);
        adContainer.addView(adView);
        adView.loadAd();
    }


    private void loadFbInterstitialAd() {
        interstitialAd = new InterstitialAd(ChatHistoryActivity.this, "1052948665811122_1052965185809470");
        // Create listeners for the Interstitial Ad
        InterstitialAdListener interstitialAdListener = new InterstitialAdListener() {

            @Override
            public void onError(Ad ad, AdError adError) {
                loadFbInterstitialAd();
            }

            @Override
            public void onAdLoaded(Ad ad) {
            }

            @Override
            public void onAdClicked(Ad ad) {

            }

            @Override
            public void onLoggingImpression(Ad ad) {

            }

            @Override
            public void onInterstitialDisplayed(Ad ad) {

            }

            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onInterstitialDismissed(Ad ad) {

            }
        };

        interstitialAd.loadAd(
                interstitialAd.buildLoadAdConfig()
                        .withAdListener(interstitialAdListener)
                        .build());
    }

    private void showFbInterstitalAd() {
        if (interstitialAd != null) {
            if (interstitialAd.isAdLoaded()) {
                interstitialAd.show();
            }
        }
    }

    private void loadUnityInterstitialAd() {
        UnityAds.load(unityInterstitial, new IUnityAdsLoadListener() {
            @Override
            public void onUnityAdsAdLoaded(String s) {
            }

            @Override
            public void onUnityAdsFailedToLoad(String s, UnityAds.UnityAdsLoadError unityAdsLoadError, String s1) {
                loadUnityInterstitialAd();
            }
        });
    }

    private void showUnityInterstitial() {
        UnityAds.show(this, unityInterstitial);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        showFbInterstitalAd();
        showUnityInterstitial();
        finish();
    }
}