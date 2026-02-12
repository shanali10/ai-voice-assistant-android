package com.alienai.aivoiceassistant.Activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import com.alienai.aivoiceassistant.Adapters.CreditsAdapter;
import com.alienai.aivoiceassistant.Models.CreditsModel;
import com.alienai.aivoiceassistant.R;
import com.alienai.aivoiceassistant.databinding.ActivityCreditsBinding;

import java.util.ArrayList;

public class CreditsActivity extends AppCompatActivity {

    ActivityCreditsBinding binding;

    SharedPreferences sharedPreferences;
    int credits;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreditsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ArrayList<CreditsModel> arrayList = new ArrayList<>();
        arrayList.add(new CreditsModel("25 Credits", "$2.99", "$5.99"));
        arrayList.add(new CreditsModel("50 Credits", "$4.99", "$11.99"));
        arrayList.add(new CreditsModel("100 Credits", "$9.99", "$23.99"));
        arrayList.add(new CreditsModel("250 Credits", "$24.99", "$59.99"));
        arrayList.add(new CreditsModel("500 Credits", "$49.99", "$119.99"));
        arrayList.add(new CreditsModel("1000 Credits", "$99.99", "$239.99"));

        CreditsAdapter adapter = new CreditsAdapter(arrayList, CreditsActivity.this);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);

        binding.creditsRecycler.setAdapter(adapter);
        binding.creditsRecycler.setLayoutManager(layoutManager);

        binding.backArrow.setOnClickListener(v -> onBackPressed());

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(CreditsActivity.this, AIArtGeneratorActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onStart() {
        super.onStart();
        sharedPreferences = getApplicationContext().getSharedPreferences("items", MODE_PRIVATE);
        credits = sharedPreferences.getInt("credits", 0);

    }
}