package com.alienai.aivoiceassistant.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.airbnb.lottie.L;
import com.alienai.aivoiceassistant.Adapters.ChattingAdapter;
import com.alienai.aivoiceassistant.ApiKeys.ApiKey;
import com.alienai.aivoiceassistant.ApiKeys.GetChatGptApiKey;
import com.alienai.aivoiceassistant.ChatClient.OpenAiApi;
import com.alienai.aivoiceassistant.ChatClient.OpenAiResponse;
import com.alienai.aivoiceassistant.ChatClient.RequestBody;
import com.alienai.aivoiceassistant.Databases.DBHelper;
import com.alienai.aivoiceassistant.Models.ChattingModel;
import com.alienai.aivoiceassistant.Models.Languages;
import com.alienai.aivoiceassistant.R;
import com.alienai.aivoiceassistant.databinding.ActivityManualVoiceBinding;
import com.facebook.ads.Ad;
import com.facebook.ads.AdError;
import com.facebook.ads.AudienceNetworkAds;
import com.facebook.ads.InterstitialAd;
import com.facebook.ads.InterstitialAdListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.microsoft.cognitiveservices.speech.CancellationDetails;
import com.microsoft.cognitiveservices.speech.CancellationReason;
import com.microsoft.cognitiveservices.speech.ResultReason;
import com.microsoft.cognitiveservices.speech.SpeechConfig;
import com.microsoft.cognitiveservices.speech.SpeechRecognitionResult;
import com.microsoft.cognitiveservices.speech.SpeechRecognizer;
import com.microsoft.cognitiveservices.speech.SpeechSynthesisResult;
import com.microsoft.cognitiveservices.speech.SpeechSynthesizer;
import com.microsoft.cognitiveservices.speech.audio.AudioConfig;
import com.unity3d.ads.IUnityAdsLoadListener;
import com.unity3d.ads.IUnityAdsShowListener;
import com.unity3d.ads.UnityAds;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ManualChatActivity extends AppCompatActivity {

    ActivityManualVoiceBinding binding;

    ArrayList<ChattingModel> arrayList;
    ChattingAdapter adapter;
    DBHelper dbHelper;
    LinearLayoutManager layoutManager;
    MediaPlayer sendAudio;
    MediaPlayer receiveAudio;
    private static final String baseUrl = "https://api.openai.com";
    private static String API_KEY;
    private static final String MODEL_ENGINE = "gpt-3.5-turbo-0125";
    public int tokens;

    SharedPreferences preferences;
    SharedPreferences.Editor editor;

    FirebaseDatabase firebaseDatabase;
    String responseText;

    int RECORD_AUDIO_PERMISSION_REQUEST_CODE = 1;

    // azure speech recognition
    SpeechConfig speechConfig;
    private static final String TAG = "SpeechRecognitionActivity";
    private static final String speechKey = "363ac6c3d54244bbbe913d5f939ff971";
    private static final String speechRegion = "eastus";
    SpeechSynthesizer speechSynthesizer;
    AudioConfig audioConfig;
    AudioConfig audioConfig2;
    SpeechRecognizer speechRecognizer;
    String languageCode;
    // for speech to text
    Future<SpeechRecognitionResult> speechToTextTask;
    SpeechRecognitionResult speechToTextResult;

    //    for text to speech
    Future<SpeechSynthesisResult> textToSpeechTask;
    SpeechSynthesisResult textToSpeechResult;
    String isPremium;

    private AsyncTask<Void, Void, Void> recognitionTask;


    // fb ads
    private InterstitialAd interstitialAd;
    private InterstitialAd interstitialAd2;
    private String fbInterstitialId;

    // progress dialog declaring & initializng for ads
    ProgressDialog progressDialog;


    // initializing variables
    private String unityGameID = "5570288";
    private String unityInterstitial = "Interstitial_Android";
    private String unityInterstitial2 = "Interstitial_Android";

    private Boolean testMode = false;

    String chatName;

    // google text to speech service
    TextToSpeech googleTextToSpeech;
    String utteranceId = "MyUtteranceId";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityManualVoiceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseDatabase = FirebaseDatabase.getInstance();

        // initializing fb ads sdk
        AudienceNetworkAds.initialize(this);
        // initializing unity ads
        UnityAds.initialize(this, unityGameID, testMode);

        firebaseDatabase.getReference().child("fbInterstitialId")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            fbInterstitialId = Objects.requireNonNull(snapshot.getValue()).toString();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });

        // getiing big data
        getData();

        preferences = getSharedPreferences("voiceAI", Context.MODE_PRIVATE);
        editor = preferences.edit();
        languageCode = preferences.getString("language", "");

        speechConfig = SpeechConfig.fromSubscription(speechKey, speechRegion);
        if (languageCode.equals("")) {
            languageCode = "en-US";
            speechConfig.setSpeechRecognitionLanguage(languageCode);
        } else {
            speechConfig.setSpeechRecognitionLanguage(languageCode);
        }

        // calling selected language. which get's the language code and change the textview according to it.
        Languages.selectedLanguage(languageCode, binding.languageText);

        // db name and initializing db object

        // initialization
        chatName = getIntent().getStringExtra("value");
        binding.chatNameTitle.setText(chatName);
        String title = binding.chatNameTitle.getText().toString();
        DBHelper.dbName = title + ".db";

        dbHelper = new DBHelper(this);
        arrayList = dbHelper.getList();

        isPremium = preferences.getString("subscribed", "");

        // setting the tokens accordingly if the user is premium or not
        if (isPremium.equals("1")) {
            tokens = 4000;
            binding.wordsLimitText.setText("Max. 4000 words/response. You are Premium ❤");
        } else {
            tokens = 100;
            binding.wordsLimitText.setText("Max. 100 words/response in free mode (Click to Increase UpTo 4000)");

            // loading ads
            loadFbInterstitial2();
            loadUnityInterstitialAd2();
        }

        if (dbHelper.getList().size() < 1) {
            binding.startChatting.setVisibility(View.VISIBLE);
        } else {
            binding.startChatting.setVisibility(View.INVISIBLE);
        }

        // listening for User's voice
        binding.micIcon.setOnClickListener(v -> {
            // Check if the microphone permission is granted
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                // Permission is granted, execute the code inside the click listener

                binding.swipeUpAnimation.setVisibility(View.GONE);
                binding.micIcon.setVisibility(View.INVISIBLE);
                binding.loadingAnimation.setVisibility(View.VISIBLE);
                binding.loadingAnimation.loop(true);
                binding.listeningText.setText("Listening Your Voice...");
                binding.listeningText.setTextColor(getResources().getColor(R.color.discountColor));
                startSpeechToText();

            } else {
                // Permission is not granted, request the permission from the user
                ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.RECORD_AUDIO}, RECORD_AUDIO_PERMISSION_REQUEST_CODE);
            }
        });


        responseText = "";


        /*
        firebaseDatabase.getReference().child("api_key")
                .setValue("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");
        */
//        firebaseDatabase.getReference().child("api_key").addValueEventListener(new ValueEventListener() {
//            @Override
//            public void onDataChange(@NonNull DataSnapshot snapshot) {
//                if (snapshot.exists()) {
//                    API_KEY = String.valueOf(snapshot.getValue());
//                }
//            }
//
//            @Override
//            public void onCancelled(@NonNull DatabaseError error) {
//
//            }
//        });


        // media player
        sendAudio = MediaPlayer.create(this, R.raw.send_sound);
        receiveAudio = MediaPlayer.create(this, R.raw.receive_sound);

        binding.mainConstraint.setVisibility(View.VISIBLE);
        binding.swipeUpAnimation.setVisibility(View.GONE);
        binding.rateAnimation.setVisibility(View.GONE);
        binding.rateUsBtn.setVisibility(View.GONE);

        binding.becomePremiumBtn.setVisibility(View.GONE);
        binding.adAnimation.setVisibility(View.GONE);
        binding.watchAdBtn.setVisibility(View.GONE);
        binding.orText.setVisibility(View.GONE);

        binding.wordsLimitText.setVisibility(View.VISIBLE);
        binding.wordsLimitView.setVisibility(View.VISIBLE);

        int dbSize = preferences.getInt("dbSize", 0);
        String isRated = preferences.getString("isRated", "");

        if (dbHelper.getList().size() == 3 && !isRated.equals("1")) {
            startingRateUs();
        }

//        if (dbSize >= 5 && !isPremium.equals("1")) {
//            becomePremium();
//        }

        adapter = new ChattingAdapter(arrayList, this, ManualChatActivity.this);
        layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        binding.chattingRecycler.setAdapter(adapter);
        binding.chattingRecycler.setLayoutManager(layoutManager);

        binding.rateUsBtn.setOnClickListener(v -> {
            String link = "https://play.google.com/store/apps/details?id=com.alienai.aivoiceassistant";
            Uri uri = Uri.parse(link);
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);
//
            binding.rateAnimation.setVisibility(View.INVISIBLE);
            binding.rateUsBtn.setVisibility(View.INVISIBLE);

            binding.chattingRecycler.setVisibility(View.VISIBLE);
            binding.listeningText.setVisibility(View.VISIBLE);
            binding.loadingAnimation.setVisibility(View.INVISIBLE);

            binding.micIcon.setVisibility(View.VISIBLE);

            editor.putString("isRated", "1");
            editor.apply();
        });

        binding.listeningText.setOnClickListener(v -> {
            if (binding.listeningText.getText().toString().equals("Stop Listening Response...")) {
//                speechSynthesizer.StopSpeakingAsync();
                googleTextToSpeech.stop();
                // updationg the ui accordingly and some other things
                newStartingUI();
            }

            if (dbHelper.getList().size() == 3) {
                rateAnim();
            }
//            if (dbHelper.getList().size() >= 5) {
//                becomePremium();
//            }

        });

        binding.languageText.setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingActivities.class);
            startActivity(intent);

            try {
                speechRecognizer.stopContinuousRecognitionAsync();
                speechSynthesizer.StopSpeakingAsync();
            } catch (Exception e) {
                e.getStackTrace();
            }
        });

        binding.inputTypeText.setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingActivities.class);
            startActivity(intent);

            try {
                speechRecognizer.stopContinuousRecognitionAsync();
//                speechRecognizer.stopKeywordRecognitionAsync();
                speechSynthesizer.StopSpeakingAsync();
            } catch (Exception e) {
                e.getStackTrace();
            }
        });

        binding.goProBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, PremiumActivity.class);
            startActivity(intent);
        });

        binding.backArrow.setOnClickListener(v -> {
            Intent intent = new Intent(ManualChatActivity.this, NavigationDrawerActivity.class);
            startActivity(intent);
            finish();
            cancelingVoiceServices();

            firebaseDatabase.getReference().child("adsPlatform")
                    .addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                if (Objects.requireNonNull(snapshot.getValue()).toString().equals("fb")) {
                                    showFbInterstitalAd2();
                                } else {
                                    showUnityInterstitial2();
                                }
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {

                        }
                    });
        });

        binding.becomePremiumBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ManualChatActivity.this, PremiumActivity.class);
            startActivity(intent);
        });

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading Ad...");
        progressDialog.setCancelable(false);

        binding.watchAdBtn.setOnClickListener(v -> {
            progressDialog.show();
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
        });

        binding.wordsLimitText.setOnClickListener(v -> {
            Intent intent = new Intent(this, PremiumActivity.class);
            startActivity(intent);
        });

        binding.wordsLimitView.setOnClickListener(v -> {
            Intent intent = new Intent(this, PremiumActivity.class);
            startActivity(intent);
        });

    }

    private void newStartingUI() {
        ManualChatActivity.this.runOnUiThread(() -> {
            binding.listeningText.setText("How can I help you?");
            binding.micIcon.setVisibility(View.VISIBLE);
            binding.micIcon.setEnabled(true);
            binding.loadingAnimation.setVisibility(View.INVISIBLE);
            binding.loadingAnimation.loop(true);
            binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));

            rateAnim();

            int myDbSize = dbHelper.getList().size();
            editor.putInt("dbSize", myDbSize);
            editor.apply();

            fbIntersttialAdOrStartChat();
        });
    }

    @SuppressLint("NotifyDataSetChanged")
    private void shanAiClient(String lastMessage, String currentMessage) {
        String getLastUserInput = preferences.getString(chatName, "");

        // Check if the last user input is not empty
        if (!getLastUserInput.isEmpty()) {
            // Include only the last 100 characters of the last user input
            if (isPremium.equals("1")) {
                if (getLastUserInput.length() > 1000) {
                    getLastUserInput = getLastUserInput.substring(getLastUserInput.length() - 1000);
                }
            } else {
                if (getLastUserInput.length() > 500) {
                    getLastUserInput = getLastUserInput.substring(getLastUserInput.length() - 500);
                }
            }
            // Modify the message to include the context from previous conversation
            lastMessage = getLastUserInput + " " + lastMessage;
        }

        OkHttpClient okHttpClient = new OkHttpClient.Builder().readTimeout(60, TimeUnit.SECONDS).connectTimeout(60, TimeUnit.SECONDS).addInterceptor(chain -> {
            Request newRequest = chain.request().newBuilder().addHeader("Authorization", "Bearer " + API_KEY).build();
            return chain.proceed(newRequest);
        }).build();

        Retrofit retrofit = new Retrofit.Builder().baseUrl(baseUrl).client(okHttpClient).addConverterFactory(GsonConverterFactory.create()).build();

        List<RequestBody.Message> messages = new ArrayList<>();
        messages.add(new RequestBody.Message("user", lastMessage + "\nNote: Please answer only this below question in detail!" +
                "\"" + currentMessage + "\""));
        RequestBody requestBody = new RequestBody(MODEL_ENGINE, 0.5f, tokens, messages);

        arrayList.add(new ChattingModel(currentMessage + "  ✔", responseText));

        ManualChatActivity.this.runOnUiThread(() -> {
            sendAudio.start();
            binding.mainConstraint.setVisibility(View.VISIBLE);
//            binding.swipeUpAnimation.setVisibility(View.VISIBLE);
//            binding.rateAnimation.setVisibility(View.VISIBLE);
//            binding.rateUsBtn.setVisibility(View.VISIBLE);
            binding.wordsLimitText.setVisibility(View.VISIBLE);
            binding.startChatting.setVisibility(View.INVISIBLE);
            adapter.notifyDataSetChanged();
            binding.chattingRecycler.scrollToPosition(arrayList.size() - 1);

            if (isPremium.equals("1")) {
                binding.wordsLimitView.setVisibility(View.INVISIBLE);
            } else {
                binding.wordsLimitView.setVisibility(View.VISIBLE);
            }
        });

        OpenAiApi openAiApi = retrofit.create(OpenAiApi.class);

        Call<OpenAiResponse> call = openAiApi.completeText(requestBody);
        call.enqueue(new Callback<OpenAiResponse>() {
            @Override
            public void onResponse(@NonNull Call<OpenAiResponse> call, @NonNull Response<OpenAiResponse> response) {

                if (response.isSuccessful()) {

                    arrayList.remove(arrayList.size() - 1);

                    OpenAiResponse openAiResponse = response.body();
                    assert openAiResponse != null;

                    String aiResponse = openAiResponse.choices.get(0).getMessage().getContent().replaceFirst("\n\n", "");

                    boolean isInserted = dbHelper.inserValues(currentMessage, aiResponse);

                    // saving the new input in the shared preferences
                    String getLastUserInput = preferences.getString(chatName, "");
                    editor.putString(chatName, getLastUserInput + "\nQ. " + currentMessage + "\nAns. " + aiResponse);
                    editor.apply();

                    if (isInserted) {
                        receiveAudio.start();
                    } else {
                        Toast.makeText(ManualChatActivity.this, "Some Error Occurred", Toast.LENGTH_SHORT).show();
                    }

                    ManualChatActivity.this.runOnUiThread(() -> {
                        arrayList = dbHelper.getList();
//                        arrayList.add(new ChattingModel(currentMessage, aiResponse));
                        adapter = new ChattingAdapter(arrayList, ManualChatActivity.this, ManualChatActivity.this);
                        layoutManager = new LinearLayoutManager(ManualChatActivity.this);
                        binding.chattingRecycler.setAdapter(adapter);
                        binding.chattingRecycler.setLayoutManager(layoutManager);
                    });

                    new Handler(Looper.getMainLooper()).post(() -> {
                        adapter.notifyDataSetChanged();
                        binding.chattingRecycler.scrollToPosition(arrayList.size() - 1);
                    });

                    try {
                        new Handler(Looper.getMainLooper()).postDelayed(() -> {
                            Thread thread = new Thread() {
                                @Override
                                public void run() {
                                    super.run();
                                    Looper.prepare();
                                    try {
                                        ManualChatActivity.this.runOnUiThread(() -> {
                                            binding.listeningText.setEnabled(true);
                                            binding.listeningText.setText("Stop Listening Response...");
                                            binding.listeningText.setTextColor(getResources().getColor(R.color.purple_200));
                                        });

                                        googleTextToSpeech = new TextToSpeech(ManualChatActivity.this, status -> {
                                            if (status == TextToSpeech.SUCCESS) {
                                                googleTextToSpeech.setLanguage(Locale.US);
                                                googleTextToSpeech.speak(aiResponse, TextToSpeech.QUEUE_FLUSH, null, utteranceId);
                                                googleTextToSpeech.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                                                    @Override
                                                    public void onStart(String utteranceId) {
                                                        // Speech synthesis started
                                                        // for now nothing to do here...
                                                    }

                                                    @Override
                                                    public void onDone(String utteranceId) {
                                                        // Speech synthesis completed
                                                        newStartingUI();
                                                    }

                                                    @Override
                                                    public void onError(String utteranceId) {
                                                        // Speech synthesis encountered an error
                                                        newStartingUI();
                                                        Toast.makeText(ManualChatActivity.this, "Some error occurred while speaking", Toast.LENGTH_SHORT).show();
                                                    }
                                                });
                                            } else {
                                                // TextToSpeech initialization failed
                                                Toast.makeText(ManualChatActivity.this, "TextToSpeech initialization failed", Toast.LENGTH_SHORT).show();
                                            }
                                        });


                                    } catch (IndexOutOfBoundsException e) {
                                        Log.d("Text to Speech Error: ", Objects.requireNonNull(e.getMessage()));
                                    }
                                }
                            };
                            thread.start();
                        }, 50);
                    } catch (Exception e) {
                        e.getStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(Call<OpenAiResponse> call, Throwable t) {
                // Show the error message in the TextView
                Toast.makeText(ManualChatActivity.this, "Please check your internet connection", Toast.LENGTH_SHORT).show();

            }
        });
    }

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == RECORD_AUDIO_PERMISSION_REQUEST_CODE) {
            // Check if the permission is granted
            Toast.makeText(ManualChatActivity.this, "Permission Granted", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(ManualChatActivity.this, "Microphone Permission is Required", Toast.LENGTH_SHORT).show();
        }
    }

    private void rateAnim() {
        String isRated = preferences.getString("isRated", "");
        if (dbHelper.getList().size() == 3) {
            if (!isRated.equals("1")) {
                binding.rateAnimation.setVisibility(View.VISIBLE);
                binding.rateUsBtn.setVisibility(View.VISIBLE);

                binding.chattingRecycler.setVisibility(View.INVISIBLE);
                binding.listeningText.setVisibility(View.INVISIBLE);
                binding.loadingAnimation.setVisibility(View.INVISIBLE);

                binding.micIcon.setVisibility(View.INVISIBLE);
            }
        }
    }

    private void startingRateUs() {
        String isRated = preferences.getString("isRated", "");
        if (!isRated.equals("1")) {
            binding.rateAnimation.setVisibility(View.VISIBLE);
            binding.rateUsBtn.setVisibility(View.VISIBLE);

            binding.chattingRecycler.setVisibility(View.INVISIBLE);
            binding.loadingAnimation.setVisibility(View.INVISIBLE);

            binding.micIcon.setVisibility(View.VISIBLE);
            binding.micIcon.setEnabled(false);
            binding.listeningText.setVisibility(View.VISIBLE);
            binding.listeningText.setText("Please Give Us 5 ⭐ to Grow!");
            binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));
        }
    }

    private void becomePremium() {
        String subscribed = preferences.getString("subscribed", "");
        if (!subscribed.equals("1")) {
            binding.rateAnimation.setVisibility(View.INVISIBLE);
            binding.rateUsBtn.setVisibility(View.INVISIBLE);

            binding.chattingRecycler.setVisibility(View.INVISIBLE);
            binding.loadingAnimation.setVisibility(View.INVISIBLE);
            binding.becomePremiumBtn.setVisibility(View.VISIBLE);

            binding.micIcon.setVisibility(View.VISIBLE);
            binding.micIcon.setEnabled(false);
            binding.listeningText.setVisibility(View.VISIBLE);
            binding.listeningText.setText("Become Premium User ❤");
        }
    }

    @SuppressLint("SetTextI18n")
    // Inside your recognizeFromMicrophone method
    private void recognizeFromMicrophone() throws InterruptedException, ExecutionException {

        Log.d(TAG, "Speak into your microphone.");

        audioConfig = AudioConfig.fromDefaultMicrophoneInput();
        speechRecognizer = new SpeechRecognizer(speechConfig, audioConfig);

        speechToTextTask = speechRecognizer.recognizeOnceAsync();
        speechToTextResult = speechToTextTask.get();

        new Handler(Looper.getMainLooper()).post(() -> {
            if (speechToTextResult.getReason() == ResultReason.RecognizedSpeech) {
                Log.d(TAG, "RECOGNIZED: Text=" + speechToTextResult.getText());
                try {
                    ManualChatActivity.this.runOnUiThread(() -> {
                        binding.listeningText.setText("Getting AI Response...");
                        binding.loadingAnimation.loop(true);
                        binding.loadingAnimation.setVisibility(View.INVISIBLE);
                        binding.micIcon.setVisibility(View.VISIBLE);
                        binding.micIcon.setEnabled(false);
                        binding.swipeUpAnimation.setVisibility(View.INVISIBLE);
                        binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));

                    });
                    shanAiClient(speechToTextResult.getText(), speechToTextResult.getText());

                } catch (Exception e) {
                    e.getStackTrace();
                }

            } else if (speechToTextResult.getReason() == ResultReason.NoMatch) {
                Log.d(TAG, "NOMATCH: Speech could not be recognized.");
                try {
                    ManualChatActivity.this.runOnUiThread(() -> {
                        binding.listeningText.setText("How can I help you?");
                        binding.micIcon.setVisibility(View.VISIBLE);
                        binding.loadingAnimation.setVisibility(View.INVISIBLE);
                        binding.loadingAnimation.loop(true);
                        binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));
                        rateAnim();
                        Toast.makeText(ManualChatActivity.this, "Couldn't recognize your voice, try again", Toast.LENGTH_SHORT).show();
                    });
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }


            } else if (speechToTextResult.getReason() == ResultReason.Canceled) {
                CancellationDetails cancellation = CancellationDetails.fromResult(speechToTextResult);
                Log.d(TAG, "CANCELED: Reason=" + cancellation.getReason());
                try {
                    ManualChatActivity.this.runOnUiThread(() -> {
                        binding.listeningText.setText("How can I help you?");
                        binding.micIcon.setVisibility(View.VISIBLE);
                        binding.loadingAnimation.setVisibility(View.INVISIBLE);
                        binding.loadingAnimation.loop(true);
                        binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));
                        rateAnim();

                        Toast.makeText(ManualChatActivity.this, "Some Error Occurred, Check Your Connection & Try Again", Toast.LENGTH_LONG).show();

                    });
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }


                if (cancellation.getReason() == CancellationReason.Error) {
                    Log.e(TAG, "CANCELED: ErrorCode=" + cancellation.getErrorCode());
                    Log.e(TAG, "CANCELED: ErrorDetails=" + cancellation.getErrorDetails());
                    Log.e(TAG, "CANCELED: Did you set the speech resource key and region values?");

                    try {
                        ManualChatActivity.this.runOnUiThread(() -> {
                            binding.listeningText.setText("How can I help you?");
                            binding.micIcon.setVisibility(View.VISIBLE);
                            binding.loadingAnimation.setVisibility(View.INVISIBLE);
                            binding.loadingAnimation.loop(true);
                            binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));
                            rateAnim();

                            Toast.makeText(ManualChatActivity.this, "Some Error Occurred, Check Your Connection & Try Again", Toast.LENGTH_LONG).show();
                        });
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });
    }

    @SuppressLint("SetTextI18n")
    private void textToSpeech(String text) {
        speechConfig.setSpeechSynthesisLanguage(languageCode);
        audioConfig2 = AudioConfig.fromDefaultSpeakerOutput();
        speechSynthesizer = new SpeechSynthesizer(speechConfig, audioConfig2);

        try {
            textToSpeechTask = speechSynthesizer.SpeakTextAsync(text);
            textToSpeechResult = textToSpeechTask.get();

            if (textToSpeechResult.getReason() == ResultReason.SynthesizingAudioCompleted) {
                Log.d(TAG, "Speech synthesis succeeded.");
                ManualChatActivity.this.runOnUiThread(() -> {
                    binding.listeningText.setText("How can I help you?");
                    binding.micIcon.setVisibility(View.VISIBLE);
                    binding.micIcon.setEnabled(true);
                    binding.loadingAnimation.setVisibility(View.INVISIBLE);
                    binding.loadingAnimation.loop(true);
                    binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));

                    rateAnim();

                    int dbSize = dbHelper.getList().size();
                    editor.putInt("dbSize", dbSize);
                    editor.apply();

                    fbIntersttialAdOrStartChat();
                });

            } else {
                Log.e(TAG, "Speech synthesis failed. Reason: " + textToSpeechResult.getReason());
                ManualChatActivity.this.runOnUiThread(() -> {
                    binding.listeningText.setText("How can I help you?");
                    binding.micIcon.setVisibility(View.VISIBLE);
                    binding.micIcon.setEnabled(true);
                    binding.loadingAnimation.setVisibility(View.INVISIBLE);
                    binding.loadingAnimation.loop(true);
                    binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));

                    rateAnim();

                    int dbSize = dbHelper.getList().size();
                    editor.putInt("dbSize", dbSize);
                    editor.apply();

                    fbIntersttialAdOrStartChat();

                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startSpeechToText() {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try {
                Thread thread = new Thread() {
                    @Override
                    public void run() {
                        super.run();
                        try {
                            Looper.prepare();
                            if (recognitionTask != null) {
                                recognitionTask.cancel(true);
                            }
                            recognizeFromMicrophoneAsync();
                        } catch (Exception e) {
                            e.getStackTrace();
                        }
                    }
                };
                thread.start();
            } catch (Exception e) {
                e.getStackTrace();
            }
        }, 10);
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onResume() {
        super.onResume();
        try {
            adapter.notifyDataSetChanged();
            preferences = getSharedPreferences("voiceAI", Context.MODE_PRIVATE);
            editor = preferences.edit();
            languageCode = preferences.getString("language", "");

            speechConfig = SpeechConfig.fromSubscription(speechKey, speechRegion);
            if (languageCode.equals("")) {
                languageCode = "en-US";
                speechConfig.setSpeechRecognitionLanguage(languageCode);
            } else {
                speechConfig.setSpeechRecognitionLanguage(languageCode);
            }
            Languages.selectedLanguage(languageCode, binding.languageText);

            int dbSize = preferences.getInt("dbSize", 0);
            String isRated = preferences.getString("isRated", "");

            if (dbSize == 3 && (!isRated.equals("1"))) {
                binding.micIcon.setVisibility(View.VISIBLE);
                binding.micIcon.setEnabled(false);
                binding.listeningText.setVisibility(View.VISIBLE);
                binding.listeningText.setText("Please Give Us 5 ⭐ to Grow!");
                binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));
                startingRateUs();
        } else if (dbSize < 5) {
                binding.listeningText.setText("How can I help you?");
                binding.loadingAnimation.setVisibility(View.INVISIBLE);
                binding.loadingAnimation.loop(true);
                binding.micIcon.setVisibility(View.VISIBLE);
                binding.micIcon.setEnabled(true);
                binding.listeningText.setVisibility(View.VISIBLE);
                binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));
            } else {
                fbIntersttialAdOrStartChat();
            }
        } catch (Exception e) {
            e.getStackTrace();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        cancelingVoiceServices();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        cancelingVoiceServices();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        firebaseDatabase.getReference().child("adsPlatform")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            if (Objects.requireNonNull(snapshot.getValue()).toString().equals("fb")) {
                                showFbInterstitalAd2();
                            } else {
                                showUnityInterstitial2();
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
        finish();

    }

    private void cancelingVoiceServices() {
        // Use Handler to post UI-related operations to the main thread
        try {
            if (googleTextToSpeech != null) {
                googleTextToSpeech.stop();
                googleTextToSpeech.shutdown();
            }
            if (recognitionTask != null) {
                recognitionTask.cancel(true);
            }
            if (speechRecognizer != null) {
                speechToTextTask.cancel(true);
                speechRecognizer.stopContinuousRecognitionAsync().get();
            }
            if (speechSynthesizer != null) {
                textToSpeechTask.cancel(true);
                speechSynthesizer.StopSpeakingAsync().get();
            }
        } catch (ExecutionException | InterruptedException e) {
            e.printStackTrace(); // Handle the exception appropriately
        }
    }

    @SuppressLint("StaticFieldLeak")
    private void recognizeFromMicrophoneAsync() {
        recognitionTask = new AsyncTask<Void, Void, Void>() {
            @Override
            protected Void doInBackground(Void... voids) {
                try {
                    recognizeFromMicrophone();
                } catch (InterruptedException | ExecutionException e) {
                    e.printStackTrace();
                }
                return null;
            }
        };
        recognitionTask.execute();
    }

    // showing ads
    private void fbIntersttialAdOrStartChat() {
        SharedPreferences pref = ManualChatActivity.this.getApplicationContext().getSharedPreferences("voiceAI", Context.MODE_PRIVATE);
        String value = pref.getString("subscribed", "");
        String isRated = pref.getString("isRated", "");
        int dbSize = pref.getInt("dbSize", 0);

        if (dbHelper.getList().size() == 3 && !isRated.equals("1")) {
            binding.micIcon.setVisibility(View.VISIBLE);
            binding.micIcon.setEnabled(false);
            binding.listeningText.setVisibility(View.VISIBLE);
            binding.listeningText.setText("Please Give Us 5 ⭐ to Grow!");
            binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));
            startingRateUs();
        } else if (dbSize < 5) {
            binding.listeningText.setText("How can I help you?");
            binding.loadingAnimation.setVisibility(View.INVISIBLE);
            binding.loadingAnimation.loop(true);
            binding.micIcon.setVisibility(View.VISIBLE);
            binding.micIcon.setEnabled(true);
            binding.listeningText.setVisibility(View.VISIBLE);
            binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));
        } else if (!value.equals("1")) {
            if (arrayList.size() >= 4 && arrayList.size() % 3 == 0) {
                binding.rateAnimation.setVisibility(View.INVISIBLE);
                binding.rateUsBtn.setVisibility(View.INVISIBLE);
                binding.chattingRecycler.setVisibility(View.INVISIBLE);
                binding.loadingAnimation.setVisibility(View.INVISIBLE);
                binding.micIcon.setVisibility(View.VISIBLE);
                binding.micIcon.setEnabled(false);
                binding.becomePremiumBtn.setVisibility(View.VISIBLE);
                binding.adAnimation.setVisibility(View.VISIBLE);
                binding.watchAdBtn.setVisibility(View.VISIBLE);
                binding.orText.setVisibility(View.VISIBLE);

                binding.listeningText.setVisibility(View.VISIBLE);
                binding.listeningText.setText("Become Premium User ❤");

            } else {
                binding.listeningText.setText("How can I help you?");
                binding.loadingAnimation.setVisibility(View.INVISIBLE);
                binding.loadingAnimation.loop(true);
                binding.micIcon.setVisibility(View.VISIBLE);
                binding.micIcon.setEnabled(true);
                binding.listeningText.setVisibility(View.VISIBLE);
                binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));
            }
        } else {
            binding.listeningText.setText("How can I help you?");
            binding.loadingAnimation.setVisibility(View.INVISIBLE);
            binding.loadingAnimation.loop(true);
            binding.micIcon.setVisibility(View.VISIBLE);
            binding.micIcon.setEnabled(true);
            binding.listeningText.setVisibility(View.VISIBLE);
            binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));
        }
    }

    private void loadFbInterstitialAd() {
        interstitialAd = new InterstitialAd(ManualChatActivity.this, fbInterstitialId);
        // Create listeners for the Interstitial Ad
        InterstitialAdListener interstitialAdListener = new InterstitialAdListener() {

            @Override
            public void onError(Ad ad, AdError adError) {
                loadFbInterstitialAd();
            }

            @Override
            public void onAdLoaded(Ad ad) {
                progressDialog.dismiss();
                showFbInterstitalAd();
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
                new Handler(Looper.getMainLooper()).postDelayed(() -> {

                    binding.listeningText.setText("How can I help you?");
                    binding.loadingAnimation.setVisibility(View.INVISIBLE);
                    binding.loadingAnimation.loop(true);
                    binding.micIcon.setVisibility(View.VISIBLE);
                    binding.micIcon.setEnabled(true);
                    binding.listeningText.setVisibility(View.VISIBLE);
                    binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));

                    binding.becomePremiumBtn.setVisibility(View.INVISIBLE);
                    binding.adAnimation.setVisibility(View.INVISIBLE);
                    binding.watchAdBtn.setVisibility(View.INVISIBLE);
                    binding.orText.setVisibility(View.INVISIBLE);

                    binding.rateAnimation.setVisibility(View.INVISIBLE);
                    binding.rateUsBtn.setVisibility(View.INVISIBLE);
                    binding.chattingRecycler.setVisibility(View.VISIBLE);

                }, 500);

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

    private void getData() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://cryptopredicts.live:3000")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        GetChatGptApiKey chatGptApiKey = retrofit.create(GetChatGptApiKey.class);
        Call<ApiKey> call = chatGptApiKey.getKey();

        call.enqueue(new Callback<ApiKey>() {
            @Override
            public void onResponse(@NonNull Call<ApiKey> call, @NonNull Response<ApiKey> response) {
                if (response.isSuccessful()) {
                    assert response.body() != null;
                    API_KEY = response.body().getKey();
                }

            }

            @Override
            public void onFailure(@NonNull Call<ApiKey> call, @NonNull Throwable t) {
                Log.d("keyError", t.getMessage());
            }
        });
    }

    private void loadUnityInterstitialAd() {
        UnityAds.load(unityInterstitial, new IUnityAdsLoadListener() {
            @Override
            public void onUnityAdsAdLoaded(String s) {
                progressDialog.dismiss();
                showUnityInterstitial();
            }

            @Override
            public void onUnityAdsFailedToLoad(String s, UnityAds.UnityAdsLoadError unityAdsLoadError, String s1) {

                loadUnityInterstitialAd();
            }
        });
    }

    private void showUnityInterstitial() {
        UnityAds.show(ManualChatActivity.this, unityInterstitial, new IUnityAdsShowListener() {
            @Override
            public void onUnityAdsShowFailure(String s, UnityAds.UnityAdsShowError unityAdsShowError, String s1) {

            }

            @Override
            public void onUnityAdsShowStart(String s) {
                loadUnityInterstitialAd();
            }

            @Override
            public void onUnityAdsShowClick(String s) {

            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onUnityAdsShowComplete(String s, UnityAds.UnityAdsShowCompletionState unityAdsShowCompletionState) {
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    binding.listeningText.setText("How can I help you?");
                    binding.loadingAnimation.setVisibility(View.INVISIBLE);
                    binding.loadingAnimation.loop(true);
                    binding.micIcon.setVisibility(View.VISIBLE);
                    binding.micIcon.setEnabled(true);
                    binding.listeningText.setVisibility(View.VISIBLE);
                    binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));

                    binding.becomePremiumBtn.setVisibility(View.INVISIBLE);
                    binding.adAnimation.setVisibility(View.INVISIBLE);
                    binding.watchAdBtn.setVisibility(View.INVISIBLE);
                    binding.orText.setVisibility(View.INVISIBLE);

                    binding.rateAnimation.setVisibility(View.INVISIBLE);
                    binding.rateUsBtn.setVisibility(View.INVISIBLE);
                    binding.chattingRecycler.setVisibility(View.VISIBLE);

                }, 500);
            }
        });
    }

    private void loadFbInterstitial2() {
        interstitialAd2 = new InterstitialAd(ManualChatActivity.this, fbInterstitialId);
        // Create listeners for the Interstitial Ad
        InterstitialAdListener interstitialAdListener = new InterstitialAdListener() {

            @Override
            public void onError(Ad ad, AdError adError) {
                loadFbInterstitial2();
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
                Intent intent = new Intent(ManualChatActivity.this, PremiumActivity.class);
                startActivity(intent);
                finish();

            }
        };

        interstitialAd2.loadAd(interstitialAd2.buildLoadAdConfig().withAdListener(interstitialAdListener).build());
    }

    private void showFbInterstitalAd2() {
        if (interstitialAd2 != null) {
            if (interstitialAd2.isAdLoaded()) {
                interstitialAd2.show();
            }
        }
    }

    private void loadUnityInterstitialAd2() {
        UnityAds.load(unityInterstitial2, new IUnityAdsLoadListener() {
            @Override
            public void onUnityAdsAdLoaded(String s) {
            }

            @Override
            public void onUnityAdsFailedToLoad(String s, UnityAds.UnityAdsLoadError unityAdsLoadError, String s1) {
                loadUnityInterstitialAd2();
            }
        });
    }

    private void showUnityInterstitial2() {
        UnityAds.show(ManualChatActivity.this, unityInterstitial2, new IUnityAdsShowListener() {
            @Override
            public void onUnityAdsShowFailure(String s, UnityAds.UnityAdsShowError unityAdsShowError, String s1) {

            }

            @Override
            public void onUnityAdsShowStart(String s) {
                loadUnityInterstitialAd2();
            }

            @Override
            public void onUnityAdsShowClick(String s) {

            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onUnityAdsShowComplete(String s, UnityAds.UnityAdsShowCompletionState unityAdsShowCompletionState) {
                Intent intent = new Intent(ManualChatActivity.this, PremiumActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}
