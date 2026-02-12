package com.alienai.aivoiceassistant.Activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.Menu;
import android.widget.Toast;

import com.alienai.aivoiceassistant.R;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.navigation.NavigationView;

import androidx.annotation.NonNull;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.alienai.aivoiceassistant.databinding.ActivityNavigationDrawerBinding;

public class NavigationDrawerActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityNavigationDrawerBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityNavigationDrawerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Start the VoiceRecognitionService
//        Intent serviceIntent = new Intent(NavigationDrawerActivity.this, VoiceRecognitionService.class);
//        startService(serviceIntent);

        setSupportActionBar(binding.appBarNavigationDrawer.toolbar);

        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.home)
                .setOpenableLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_navigation_drawer);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.share) {
                String appName = "Sora AI - AI Voice Assistant App for Android";
                String data = "Download Now for Free 👇👇\n\n" + appName + "\n" +
                        "https://play.google.com/store/apps/details?id=com.alienai.aivoiceassistant";
                Intent intent1 = new Intent();
                intent1.setAction(Intent.ACTION_SEND);
                intent1.setType("text/plain");
                intent1.putExtra(Intent.EXTRA_TEXT, data);
                startActivity(intent1);
            } else if (id == R.id.rateus || id == R.id.update) {
                String appUrl = "https://play.google.com/store/apps/details?id=com.alienai.aivoiceassistant";
                Uri uri1 = Uri.parse(appUrl);
                Intent intent5 = new Intent(Intent.ACTION_VIEW, uri1);
                startActivity(intent5);
            } else if (id == R.id.privacy_policy) {
                String privacyUrl = "https://alienaiworld.blogspot.com/2024/01/ai-voice-assistant-privacy-policy.html";
                Uri uri1 = Uri.parse(privacyUrl);
                Intent intent5 = new Intent(Intent.ACTION_VIEW, uri1);
                startActivity(intent5);
            } else if (id == R.id.contact) {
                String emailAddress = "contactaliendevelopers@gmail.com";
                String subject = "Sora AI, Voice Assistant - Contact";
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                emailIntent.setData(Uri.parse("mailto:")); // Only email apps should handle this
                emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{emailAddress});
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
                startActivity(emailIntent);
            } else if (id == R.id.premium) {
                Intent intent = new Intent(NavigationDrawerActivity.this, PremiumActivity.class);
                startActivity(intent);
            } else if (id == R.id.settings) {
                Intent intent = new Intent(NavigationDrawerActivity.this, SettingActivities.class);
                startActivity(intent);
            }
//            else if (id == R.id.credits) {
//                Intent intent = new Intent(NavigationDrawerActivity.this, CreditsActivity.class);
//                startActivity(intent);
//            }
            else if (id == R.id.insta) {
                String appUrl = "https://www.instagram.com/shan.ali.mughal.502";
                Uri uri1 = Uri.parse(appUrl);
                Intent intent5 = new Intent(Intent.ACTION_VIEW, uri1);
                startActivity(intent5);
            }
            return true;
        });

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.navigation_drawer, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_navigation_drawer);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            Intent intent = new Intent(NavigationDrawerActivity.this, SettingActivities.class);
            startActivity(intent);
        }
        return super.onOptionsItemSelected(item);
    }
}