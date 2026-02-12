package com.alienai.aivoiceassistant.Activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.alienai.aivoiceassistant.DallEClient.DalleApi;
import com.alienai.aivoiceassistant.DallEClient.DalleRequestBody;
import com.alienai.aivoiceassistant.DallEClient.DalleResponse;
import com.alienai.aivoiceassistant.R;
import com.alienai.aivoiceassistant.databinding.ActivityAiartGeneratorBinding;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AIArtGeneratorActivity extends AppCompatActivity {

    ActivityAiartGeneratorBinding binding;

    ProgressDialog progressDialog;

    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;
    int credits;


    private static final String baseUrl = "https://api.openai.com";
    private static String API_KEY;
    private static final String dalleModel = "dall-e-3";
    private static final String size = "1024x1024";
    private static final String quality = "standard";

    BitmapDrawable bitmapDrawable;
    Bitmap bitmap;

    FirebaseDatabase firebaseDatabase;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAiartGeneratorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // getting api key from the db
        firebaseDatabase = FirebaseDatabase.getInstance();
        firebaseDatabase.getReference().child("api_key")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            API_KEY = String.valueOf(snapshot.getValue());
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });

        sharedPreferences = getSharedPreferences("voiceAI", MODE_PRIVATE);
        editor = sharedPreferences.edit();
        credits = sharedPreferences.getInt("credits", 0);
        if (credits <= 0) {
            binding.createArtBtn.setText("Buy Credits");
        } else {
            binding.createArtBtn.setText("Create Art");
        }

        binding.remainingCredits.setText("Remaining Credits: " + credits);

        // setting up progress dailog
        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Generating Art");
        progressDialog.setMessage("Please wait...");
        progressDialog.setCancelable(false);

        binding.createArtBtn.setOnClickListener(v -> {
            String userPrompt = binding.myArtsEditText.getText().toString();

            if (binding.createArtBtn.getText().toString().equals("Buy Credits")) {
                Toast.makeText(AIArtGeneratorActivity.this, "You have 0 credits, buy some credits", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(AIArtGeneratorActivity.this, CreditsActivity.class);
                startActivity(intent);
            } else {
                if (userPrompt.equals("")) {
                    binding.myArtsEditText.setError("Please write something");
                } else {
                    progressDialog.show();
                    dalleClient();

                }
            }
        });

        String link = sharedPreferences.getString("link", "");
        String prompt = sharedPreferences.getString("prompt", "");

        if (!link.equals("")) {
            binding.nothingTextView.setVisibility(View.INVISIBLE);
            binding.artConstraint.setVisibility(View.VISIBLE);
            binding.withinHourText.setVisibility(View.VISIBLE);
            binding.downloadImageBtn.setVisibility(View.VISIBLE);

            Picasso.get()
                    .load(link)
                    .placeholder(R.drawable.loader2)
                    .into(binding.artImage);
        } else {
            binding.nothingTextView.setVisibility(View.VISIBLE);
            binding.artConstraint.setVisibility(View.INVISIBLE);
            binding.withinHourText.setVisibility(View.INVISIBLE);
            binding.downloadImageBtn.setVisibility(View.INVISIBLE);
        }

        if (!prompt.equals("")) {
            binding.promptText.setText("Prompt: " + prompt);
        }

        binding.downloadImageBtn.setOnClickListener(v -> {
            ImageView imageView = binding.artImage;
            if (!imageView.getDrawable().getConstantState().equals(Objects.requireNonNull(ContextCompat.getDrawable(this, R.drawable.loader2)).getConstantState())) {
                Toast.makeText(AIArtGeneratorActivity.this, "Downloading Image...", Toast.LENGTH_SHORT).show();
                downloadImage();
            } else {
                Toast.makeText(AIArtGeneratorActivity.this, "Image is not available to download", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void dalleClient() {
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .readTimeout(60, TimeUnit.SECONDS)
                .connectTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(
                        chain -> {
                            Request newRequest = chain.request().newBuilder()
                                    .addHeader("Authorization", "Bearer " + API_KEY)
                                    .build();
                            return chain.proceed(newRequest);
                        })
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();


        DalleRequestBody requestBody = new DalleRequestBody(dalleModel, binding.myArtsEditText.getText().toString(), size, quality);

        DalleApi dalleApi = retrofit.create(DalleApi.class);
        Call<DalleResponse> call = dalleApi.getDlleImageUrl(requestBody);
        call.enqueue(new Callback<DalleResponse>() {
            @SuppressLint("SetTextI18n")
            @Override
            public void onResponse(Call<DalleResponse> call, Response<DalleResponse> response) {
                if (response.isSuccessful()) {
                    //get the response and set it to the textview
                    Toast.makeText(AIArtGeneratorActivity.this, "Art Generated Successfully", Toast.LENGTH_SHORT).show();
                    DalleResponse dalleResponse = response.body();
                    assert dalleResponse != null;
                    String responseUrl = dalleResponse.data.get(0).getUrl();

                    editor.putString("link", responseUrl);
                    editor.apply();

                    Picasso.get()
                            .load(responseUrl)
                            .placeholder(R.drawable.loader2)
                            .into(binding.artImage);

                    String link = sharedPreferences.getString("link", "");

                    if (!link.equals("")) {
                        binding.nothingTextView.setVisibility(View.INVISIBLE);
                        binding.artConstraint.setVisibility(View.VISIBLE);
                        binding.withinHourText.setVisibility(View.VISIBLE);
                        binding.downloadImageBtn.setVisibility(View.VISIBLE);

                        Picasso.get()
                                .load(link)
                                .placeholder(R.drawable.loader2)
                                .into(binding.artImage);
                    } else {
                        binding.nothingTextView.setVisibility(View.VISIBLE);
                        binding.artConstraint.setVisibility(View.INVISIBLE);
                        binding.withinHourText.setVisibility(View.INVISIBLE);
                        binding.downloadImageBtn.setVisibility(View.INVISIBLE);
                    }

                    // decreasing credits by 1
                    credits -= 1;
                    editor.putInt("credits", credits);
                    editor.apply();
                    binding.remainingCredits.setText("Remaining Credits: " + credits);

                    // setting up prompt
                    editor.putString("prompt", binding.myArtsEditText.getText().toString());
                    editor.apply();

                    String prompt = sharedPreferences.getString("prompt", "");

                    if (!prompt.equals("")) {
                        binding.promptText.setText("Prompt: " + prompt);
                    }

                    // now setting the edit text's input text, to empty
                    binding.myArtsEditText.setText("");

                    // now dismissing the alert
                    progressDialog.dismiss();
                } else {
                    progressDialog.dismiss();
                    Toast.makeText(AIArtGeneratorActivity.this, "Some error occurred", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<DalleResponse> call, Throwable t) {
                // Show the error message in the TextView
//                respnseText.setText(t.getMessage());
                Toast.makeText(AIArtGeneratorActivity.this, "Some error occurred, Check your connection", Toast.LENGTH_SHORT).show();
                progressDialog.dismiss();
            }
        });
    }

    private void downloadImage() {

        Thread thread = new Thread() {
            @Override
            public synchronized void start() {
                super.start();

                try {
                    sleep(2000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        };
        thread.start();

        bitmapDrawable = (BitmapDrawable) binding.artImage.getDrawable();
//        bitmapDrawable.getBitmap();
        bitmap = bitmapDrawable.getBitmap();

        FileOutputStream fileOutputStream = null;

        File path = Environment.getExternalStorageDirectory();
        File directory = new File(path.getAbsolutePath() + "/Download");
        directory.mkdir();

        long milliSec = System.currentTimeMillis();
        String fileName = String.format("voice_ai_dalle_3_" + milliSec + ".png");
        File outFile = new File(directory, fileName);

        Toast.makeText(AIArtGeneratorActivity.this, "Image downloaded successfully", Toast.LENGTH_SHORT).show();


        try {
            fileOutputStream = new FileOutputStream(outFile);
            if (bitmap != null) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fileOutputStream);
            }
            fileOutputStream.flush();
            fileOutputStream.close();

            Intent intent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
            intent.setData(Uri.fromFile(outFile));
            sendBroadcast(intent);

        } catch (IOException e) {
            e.getStackTrace();
        }

    }
}