package com.alienai.aivoiceassistant.Fragments;

import android.Manifest;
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
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.alienai.aivoiceassistant.Activities.NavigationDrawerActivity;
import com.alienai.aivoiceassistant.Activities.PremiumActivity;
import com.alienai.aivoiceassistant.Activities.SettingActivities;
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
import com.alienai.aivoiceassistant.databinding.FragmentAutoInputSheetBinding;
import com.facebook.ads.Ad;
import com.facebook.ads.AdError;
import com.facebook.ads.AudienceNetworkAds;
import com.facebook.ads.InterstitialAd;
import com.facebook.ads.InterstitialAdListener;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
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

public class AutoInputSheetFragment extends BottomSheetDialogFragment {

    FragmentAutoInputSheetBinding binding;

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
    String value;

    // for speech to text
    Future<SpeechRecognitionResult> speechToTextTask;
    SpeechRecognitionResult speechToTextResult;

    //    for text to speech
    Future<SpeechSynthesisResult> textToSpeechTask;
    SpeechSynthesisResult textToSpeechResult;

    // for async task
    private AsyncTask<Void, Void, Void> recognitionTask;

    // fb ads
    private InterstitialAd interstitialAd;

    // progress dialog declaring & initializng for ads
    ProgressDialog progressDialog;


    // initializing variables
    private String unityGameID = "5570288";
    private String unityInterstitial = "Interstitial_Android";

    private Boolean testMode = false;

    @SuppressLint("SetTextI18n")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentAutoInputSheetBinding.inflate(inflater, container, false);
        firebaseDatabase = FirebaseDatabase.getInstance();

        // initializing fb ads sdk
        AudienceNetworkAds.initialize(requireContext());
        // initializing unity ads
        UnityAds.initialize(requireContext(), unityGameID, testMode);

//         setting the ads platform type on the firebase db
//        firebaseDatabase.getReference().child("adsPlatform").setValue("unity").addOnSuccessListener(unused -> {
//            Toast.makeText(requireContext(), "db updated...", Toast.LENGTH_SHORT).show();
//        });

        // getiing big data
        getData();

        preferences = requireContext().getSharedPreferences("voiceAI", Context.MODE_PRIVATE);
        editor = preferences.edit();
        languageCode = preferences.getString("language", "");

        // saving the new input in the shared preferences
        editor.putString("lastUserInput", "");
        editor.apply();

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
        DBHelper.dbName = "Voice AI.db";

        dbHelper = new DBHelper(getContext());
//        arrayList = dbHelper.getList();
        arrayList = new ArrayList<>();

//        SharedPreferences subsPreference = requireContext().getSharedPreferences("voiceAI", Context.MODE_PRIVATE);
        value = preferences.getString("subscribed", "");

        responseText = "";


        // setting the tokens accordingly if the user is premium or not
        if (value.equals("1")) {
            tokens = 4000;
            binding.wordsLimitText.setText("Max. 4000 words/response. You are Premium ❤");
        } else {
            tokens = 100;
            binding.wordsLimitText.setText("Max. 100 words/response in free mode (Click to Increase UpTo 4000)");
        }

        /*
        firebaseDatabase.getReference().child("api_key")
                .setValue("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");
        */
//        firebaseDatabase.getReference().child("api_key")
//                .addValueEventListener(new ValueEventListener() {
//                    @Override
//                    public void onDataChange(@NonNull DataSnapshot snapshot) {
//                        if (snapshot.exists()) {
//                            String key = snapshot.getValue() + "";
//                            API_KEY = key;
//                        }
//                    }
//
//                    @Override
//                    public void onCancelled(@NonNull DatabaseError error) {
//
//                    }
//                });

        // media player
        sendAudio = MediaPlayer.create(getContext(), R.raw.send_sound);
        receiveAudio = MediaPlayer.create(getContext(), R.raw.receive_sound);

        binding.mainConstraint.setVisibility(View.GONE);
        binding.swipeUpAnimation.setVisibility(View.GONE);
        binding.rateAnimation.setVisibility(View.GONE);
        binding.rateUsBtn.setVisibility(View.GONE);

//        binding.premiumIcon.setVisibility(View.GONE);
        binding.becomePremiumBtn.setVisibility(View.GONE);
        binding.adAnimation.setVisibility(View.GONE);
        binding.watchAdBtn.setVisibility(View.GONE);
        binding.orText.setVisibility(View.GONE);

        binding.wordsLimitText.setVisibility(View.INVISIBLE);
        binding.wordsLimitView.setVisibility(View.INVISIBLE);

        adapter = new ChattingAdapter(arrayList, getContext(), getActivity());
        layoutManager = new LinearLayoutManager(getContext());
//        layoutManager.setStackFromEnd(false);
        binding.chattingRecycler.setAdapter(adapter);
        binding.chattingRecycler.setLayoutManager(layoutManager);

        binding.rateUsBtn.setOnClickListener(v -> {
            String link = "https://play.google.com/store/apps/details?id=com.alienai.aivoiceassistant";
            Uri uri = Uri.parse(link);
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            startActivity(intent);

            binding.rateAnimation.setVisibility(View.INVISIBLE);
            binding.rateUsBtn.setVisibility(View.INVISIBLE);

            binding.chattingRecycler.setVisibility(View.VISIBLE);
            binding.listeningText.setVisibility(View.VISIBLE);
            binding.loadingAnimation.setVisibility(View.VISIBLE);

            binding.micIcon.setVisibility(View.INVISIBLE);
            binding.secondLoadingAnimation.setVisibility(View.INVISIBLE);
            binding.listeningText.setText("Listening Your Voice...");

            editor.putString("isRated", "1");
            editor.apply();

        });

        binding.listeningText.setOnClickListener(v -> {
            if (binding.listeningText.getText().toString().equals("Stop Listening Response...")) {
                speechSynthesizer.StopSpeakingAsync();

                binding.listeningText.setText("Listening Your Voice...");
                binding.micIcon.setVisibility(View.INVISIBLE);
                binding.micIcon.setEnabled(true);
                binding.loadingAnimation.setVisibility(View.VISIBLE);
                binding.loadingAnimation.loop(true);
                binding.listeningText.setTextColor(getResources().getColor(R.color.discountColor));
            }

        });

        binding.languageText.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), SettingActivities.class);
            startActivity(intent);
        });

        binding.inputTypeText.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), SettingActivities.class);
            startActivity(intent);
        });

        binding.becomePremiumBtn.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), PremiumActivity.class);
            startActivity(intent);
        });

        progressDialog = new ProgressDialog(getContext());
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
            Intent intent = new Intent(getContext(), PremiumActivity.class);
            startActivity(intent);
        });

        binding.wordsLimitView.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), PremiumActivity.class);
            startActivity(intent);
        });

        // listening for user's voice input
        try {
            // Check if the microphone permission is granted
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                // calling isElegibleToChat funciton to check is user eligible to chat or not whether he is pro or not
                isEligibleToChat();
            } else {
                ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.RECORD_AUDIO}, RECORD_AUDIO_PERMISSION_REQUEST_CODE);
            }

        } catch (Exception e) {
            e.getStackTrace();
        }

        return binding.getRoot();
    }

    @SuppressLint("NotifyDataSetChanged")
    private void shanAiClient(String lastMessage, String currentMessage) {
        String getLastUserInput = preferences.getString("lastUserInput", "");

        // Check if the last user input is not empty
        if (!getLastUserInput.isEmpty()) {
            // Include only the last 100 characters of the last user input
            if (getLastUserInput.length() > 100) {
                getLastUserInput = getLastUserInput.substring(getLastUserInput.length() - 100);
            }
            // Modify the message to include the context from previous conversation
            lastMessage = getLastUserInput + " " + lastMessage;
        }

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

        List<RequestBody.Message> messages = new ArrayList<>();
        messages.add(new RequestBody.Message("user", lastMessage + "\nNote: Please answer only this below question in detail!" +
                "\"" + currentMessage + "\""));
        RequestBody requestBody = new RequestBody(MODEL_ENGINE, 0.5f, tokens, messages);

        arrayList.add(new ChattingModel(currentMessage + "  ✔", responseText));

        requireActivity().runOnUiThread(() -> {
            sendAudio.start();
            binding.mainConstraint.setVisibility(View.VISIBLE);
            binding.chattingRecycler.setVisibility(View.VISIBLE);
            binding.wordsLimitText.setVisibility(View.VISIBLE);

            adapter.notifyDataSetChanged();
            binding.chattingRecycler.scrollToPosition(arrayList.size() - 1);

            if (value.equals("1")) {
                binding.wordsLimitView.setVisibility(View.INVISIBLE);
            } else {
                binding.wordsLimitView.setVisibility(View.VISIBLE);
            }
        });

        OpenAiApi openAiApi = retrofit.create(OpenAiApi.class);
        Call<OpenAiResponse> call = openAiApi.completeText(requestBody);


        String finalLastMessage = lastMessage;
        call.enqueue(new Callback<OpenAiResponse>() {
            @Override
            public void onResponse(@NonNull Call<OpenAiResponse> call, @NonNull Response<OpenAiResponse> response) {

                if (response.isSuccessful()) {

                    arrayList.remove(arrayList.size() - 1);
                    binding.swipeUpAnimation.setVisibility(View.INVISIBLE);

                    OpenAiResponse openAiResponse = response.body();
                    assert openAiResponse != null;
                    String aiResponse = openAiResponse.choices.get(0).getMessage().getContent().replaceFirst("\n\n", "");

                    boolean isInserted = dbHelper.inserValues(
                            currentMessage,
                            aiResponse);


                    // saving the new input in the shared preferences
                    editor.putString("lastUserInput", finalLastMessage);
                    editor.apply();

                    if (isInserted) {
                        receiveAudio.start();
                    } else {
                        Toast.makeText(getContext(), "Some Error Occurred", Toast.LENGTH_SHORT).show();
                    }

                    requireActivity().runOnUiThread(() -> {
//                        arrayList = dbHelper.getList();
                        arrayList.add(new ChattingModel(currentMessage, aiResponse));
                        adapter = new ChattingAdapter(arrayList, getContext(), getActivity());
                        layoutManager = new LinearLayoutManager(getContext());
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
                                        requireActivity().runOnUiThread(() -> {
                                            binding.listeningText.setEnabled(true);
                                            binding.listeningText.setText("Stop Listening Response...");
                                            binding.listeningText.setTextColor(getResources().getColor(R.color.purple_200));
                                        });
                                        textToSpeech(openAiResponse.choices.get(0).getMessage().getContent());
                                    } catch (IndexOutOfBoundsException e) {
                                        Log.d("Text to Speech Error: ", Objects.requireNonNull(e.getMessage()));
                                    }
                                }
                            };
                            thread.start();
                        }, 100);
                    } catch (Exception e) {
                        e.getStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(Call<OpenAiResponse> call, Throwable t) {
                // Show the error message in the TextView
                Toast.makeText(getContext(), "Please check your internet connection", Toast.LENGTH_SHORT).show();

            }
        });
    }

    private void rateAnim() {
        String isRated = preferences.getString("isRated", "");
        if (arrayList.size() == 3 || dbHelper.getList().size() == 3) {
            if (!isRated.equals("1")) {
                binding.rateAnimation.setVisibility(View.VISIBLE);
                binding.rateUsBtn.setVisibility(View.VISIBLE);

                binding.chattingRecycler.setVisibility(View.INVISIBLE);
                binding.listeningText.setVisibility(View.INVISIBLE);
                binding.loadingAnimation.setVisibility(View.INVISIBLE);

                binding.micIcon.setVisibility(View.INVISIBLE);
                binding.secondLoadingAnimation.setVisibility(View.VISIBLE);
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private void startingRateUs() {
        String isRated = preferences.getString("isRated", "");
        if (!isRated.equals("1")) {
            binding.rateAnimation.setVisibility(View.VISIBLE);
            binding.rateUsBtn.setVisibility(View.VISIBLE);

            binding.chattingRecycler.setVisibility(View.INVISIBLE);
            binding.listeningText.setVisibility(View.VISIBLE);
            binding.loadingAnimation.setVisibility(View.INVISIBLE);

            binding.micIcon.setVisibility(View.INVISIBLE);
            binding.secondLoadingAnimation.setVisibility(View.VISIBLE);

            binding.listeningText.setText("Please Give Us 5 ⭐ to Grow!");
            binding.listeningText.setTextColor(requireContext().getColor(R.color.discountColor));
        }
    }

    private void becomePremium() {
        String subscribed = preferences.getString("subscribed", "");

        if (!subscribed.equals("1")) {
            binding.rateAnimation.setVisibility(View.INVISIBLE);
            binding.rateUsBtn.setVisibility(View.INVISIBLE);

            binding.chattingRecycler.setVisibility(View.INVISIBLE);
            binding.loadingAnimation.setVisibility(View.INVISIBLE);

            binding.micIcon.setVisibility(View.INVISIBLE);

//            binding.premiumIcon.setVisibility(View.VISIBLE);
            binding.becomePremiumBtn.setVisibility(View.VISIBLE);

            binding.listeningText.setVisibility(View.VISIBLE);
            binding.secondLoadingAnimation.setVisibility(View.VISIBLE);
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
                    requireActivity().runOnUiThread(() -> {
                        binding.listeningText.setText("Getting AI Response...");
                        binding.loadingAnimation.loop(true);
                        binding.loadingAnimation.setVisibility(View.INVISIBLE);
                        binding.secondLoadingAnimation.setVisibility(View.VISIBLE);
//                        binding.micIcon.setVisibility(View.INVISIBLE);
//                        binding.micIcon.setEnabled(false);
//                        binding.swipeUpAnimation.setVisibility(View.INVISIBLE);
                        binding.listeningText.setTextColor(getResources().getColor(R.color.tintColor));
                    });

                    shanAiClient(speechToTextResult.getText(), speechToTextResult.getText());

                } catch (Exception e) {
                    e.getStackTrace();
                }

            } else if (speechToTextResult.getReason() == ResultReason.NoMatch) {
                Log.d(TAG, "NOMATCH: Speech could not be recognized.");
                try {
                    requireActivity().runOnUiThread(() -> {
                        binding.listeningText.setText("Listening Your Voice...");
//                        binding.micIcon.setVisibility(View.VISIBLE);
                        binding.loadingAnimation.setVisibility(View.VISIBLE);
                        binding.loadingAnimation.loop(true);
                        binding.listeningText.setTextColor(getResources().getColor(R.color.discountColor));
                        rateAnim();

                        Thread thread = new Thread() {
                            @Override
                            public void run() {
                                super.run();
                                try {
                                    startSpeechToText();
                                } catch (Exception e) {
                                    e.getStackTrace();
                                }
                            }
                        };
                        thread.start();

                    });

                } catch (Exception e) {
                    throw new RuntimeException(e);
                }


            } else if (speechToTextResult.getReason() == ResultReason.Canceled) {
                CancellationDetails cancellation = CancellationDetails.fromResult(speechToTextResult);
                Log.d(TAG, "CANCELED: Reason=" + cancellation.getReason());
                try {
                    requireActivity().runOnUiThread(() -> {
                        binding.listeningText.setText("Listening Your Voice...");
//                        binding.micIcon.setVisibility(View.VISIBLE);
                        binding.loadingAnimation.setVisibility(View.VISIBLE);
                        binding.loadingAnimation.loop(true);
                        binding.listeningText.setTextColor(getResources().getColor(R.color.discountColor));
                        rateAnim();

                        Thread thread = new Thread() {
                            @Override
                            public void run() {
                                super.run();
                                try {
                                    startSpeechToText();
                                } catch (Exception e) {
                                    e.getStackTrace();
                                }
                            }
                        };
                        thread.start();
                    });


                } catch (Exception e) {
                    throw new RuntimeException(e);
                }


                if (cancellation.getReason() == CancellationReason.Error) {
                    Log.e(TAG, "CANCELED: ErrorCode=" + cancellation.getErrorCode());
                    Log.e(TAG, "CANCELED: ErrorDetails=" + cancellation.getErrorDetails());
                    Log.e(TAG, "CANCELED: Did you set the speech resource key and region values?");

                    try {
                        requireActivity().runOnUiThread(() -> {
                            binding.listeningText.setText("Listening Your Voice...");
//                        binding.micIcon.setVisibility(View.VISIBLE);
                            binding.loadingAnimation.setVisibility(View.VISIBLE);
                            binding.loadingAnimation.loop(true);
                            binding.listeningText.setTextColor(getResources().getColor(R.color.discountColor));
                            rateAnim();

                            Thread thread = new Thread() {
                                @Override
                                public void run() {
                                    super.run();
                                    try {
                                        startSpeechToText();
                                    } catch (Exception e) {
                                        e.getStackTrace();
                                    }
                                }
                            };
                            thread.start();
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
                try {
                    requireActivity().runOnUiThread(() -> {
                        binding.listeningText.setText("Listening Your Voice...");
                        binding.micIcon.setVisibility(View.INVISIBLE);
                        binding.micIcon.setEnabled(true);
                        binding.loadingAnimation.setVisibility(View.VISIBLE);
                        binding.loadingAnimation.loop(true);
                        binding.listeningText.setTextColor(getResources().getColor(R.color.discountColor));
                        binding.secondLoadingAnimation.setVisibility(View.INVISIBLE);

                        int dbSize = dbHelper.getList().size();
                        editor.putInt("dbSize", dbSize);
                        editor.apply();

                        fbIntersttialAdOrStartChat();
                    });

                } catch (Exception e) {
                    e.getStackTrace();
                }

            } else {
                Log.e(TAG, "Speech synthesis failed. Reason: " + textToSpeechResult.getReason());
                try {
                    requireActivity().runOnUiThread(() -> {
                        binding.listeningText.setText("Listening Your Voice...");
                        binding.micIcon.setVisibility(View.INVISIBLE);
                        binding.micIcon.setEnabled(true);
                        binding.loadingAnimation.setVisibility(View.VISIBLE);
                        binding.loadingAnimation.loop(true);
                        binding.secondLoadingAnimation.setVisibility(View.INVISIBLE);
                        binding.listeningText.setTextColor(getResources().getColor(R.color.discountColor));

                        int dbSize = dbHelper.getList().size();
                        editor.putInt("dbSize", dbSize);
                        editor.apply();

                        fbIntersttialAdOrStartChat();
                    });

                } catch (Exception e) {
                    e.getStackTrace();
                }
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

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == RECORD_AUDIO_PERMISSION_REQUEST_CODE) {
            // Check if the permission is granted
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startSpeechToText();
            } else {
                Toast.makeText(requireContext(), "Microphone permission is required to use this feature", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onResume() {
        super.onResume();
        try {
            if (isAdded()) {
                preferences = requireContext().getSharedPreferences("voiceAI", Context.MODE_PRIVATE);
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

                String isRated = preferences.getString("isRated", "");
                int dbSize = preferences.getInt("dbSize", 0);

                // checking for ad or if user is premium it should start conversation
                if (dbHelper.getList().size() == 3 && !isRated.equals("1")) {
                    startingRateUs();
                } else if (dbSize < 5) {
                    binding.listeningText.setVisibility(View.VISIBLE);
                    binding.loadingAnimation.setVisibility(View.VISIBLE);
                    binding.secondLoadingAnimation.setVisibility(View.INVISIBLE);
                    startSpeechToText();
                } else {
                    fbIntersttialAdOrStartChat();
                }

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

    //
    @Override
    public void onDestroy() {
        super.onDestroy();
        cancelingVoiceServices();
    }

    @Override
    public void onCancel(@NonNull DialogInterface dialog) {
        super.onCancel(dialog);
        cancelingVoiceServices();
    }

    private void cancelingVoiceServices() {
        // Use Handler to post UI-related operations to the main thread
        if (isAdded()) {
            try {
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
    }

    // chekcing if user is able to start conversation or not
    private void isEligibleToChat() {
        String isRated = preferences.getString("isRated", "");
        int dbSize = preferences.getInt("dbSize", 0);
        if (dbHelper.getList().size() == 3 && !isRated.equals("1")) {
            startingRateUs();
        } else {
            if (dbSize < 5) {
                binding.listeningText.setVisibility(View.VISIBLE);
                binding.loadingAnimation.setVisibility(View.VISIBLE);
                binding.secondLoadingAnimation.setVisibility(View.INVISIBLE);
                startSpeechToText();
            } else {
                fbIntersttialAdOrStartChat();
            }
        }
    }

    // Method to start recognition asynchronously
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
        SharedPreferences subsPreference = requireContext().getApplicationContext().getSharedPreferences("voiceAI", Context.MODE_PRIVATE);
        String value = subsPreference.getString("subscribed", "");
        String isRated = preferences.getString("isRated", "");
        int dbSize = preferences.getInt("dbSize", 0);

        if (dbHelper.getList().size() == 3 && !isRated.equals("1")) {
            binding.listeningText.setVisibility(View.VISIBLE);
            startingRateUs();
        } else if (dbSize < 5) {
            binding.listeningText.setVisibility(View.VISIBLE);
            binding.loadingAnimation.setVisibility(View.VISIBLE);
            binding.secondLoadingAnimation.setVisibility(View.INVISIBLE);
            startSpeechToText();
        } else if (!value.equals("1")) {
            if (arrayList.size() == 2 || arrayList.size() == 5 || arrayList.size() == 8 || arrayList.size() == 11 || arrayList.size() == 14 ||
                    arrayList.size() == 17 ||
                    arrayList.size() == 20 ||
                    arrayList.size() == 23 || arrayList.size() == 26 || arrayList.size() == 29 || arrayList.size() == 32 || arrayList.size() == 35 ||
                    arrayList.size() == 38 ||
                    arrayList.size() == 41 || arrayList.size() == 44 || arrayList.size() == 47 || arrayList.size() == 50 || arrayList.size() == 53 ||
                    arrayList.size() == 56 ||
                    arrayList.size() == 59 || arrayList.size() == 62 || arrayList.size() == 65 || arrayList.size() == 68 || arrayList.size() == 71 ||
                    arrayList.size() == 74 ||
                    arrayList.size() == 77 || arrayList.size() == 80 || arrayList.size() == 83 || arrayList.size() == 86 || arrayList.size() == 89 ||
                    arrayList.size() == 92 ||
                    arrayList.size() == 95 || arrayList.size() == 98 || arrayList.size() == 101 || arrayList.size() == 104 || arrayList.size() == 107 ||
                    arrayList.size() == 110 ||
                    arrayList.size() == 113 || arrayList.size() == 116 || arrayList.size() == 119 || arrayList.size() == 122 || arrayList.size() == 125 ||
                    arrayList.size() == 128 ||
                    arrayList.size() == 131 || arrayList.size() == 134 || arrayList.size() == 137 || arrayList.size() == 140 || arrayList.size() == 143 ||
                    arrayList.size() == 146 ||
                    arrayList.size() == 149 || arrayList.size() == 152 || arrayList.size() == 155 || arrayList.size() == 158 || arrayList.size() == 161 ||
                    arrayList.size() == 164 ||
                    arrayList.size() == 167 || arrayList.size() == 170 || arrayList.size() == 173 || arrayList.size() == 176 || arrayList.size() == 179 ||
                    arrayList.size() == 182 ||
                    arrayList.size() == 185 || arrayList.size() == 188 || arrayList.size() == 191 || arrayList.size() == 192 || arrayList.size() == 195 ||
                    arrayList.size() == 198 ||
                    arrayList.size() == 201 || arrayList.size() == 204 || arrayList.size() == 207 || arrayList.size() == 210 || arrayList.size() == 213 ||
                    arrayList.size() == 216 ||
                    arrayList.size() == 219 || arrayList.size() == 222 || arrayList.size() == 225 || arrayList.size() == 228 || arrayList.size() == 231 ||
                    arrayList.size() == 234 ||
                    arrayList.size() == 237 || arrayList.size() == 240 || arrayList.size() == 243 || arrayList.size() == 246 || arrayList.size() == 249 ||
                    arrayList.size() == 252 ||
                    arrayList.size() == 255 || arrayList.size() == 258 || arrayList.size() == 261 || arrayList.size() == 264 || arrayList.size() == 267 ||
                    arrayList.size() == 270 ||
                    arrayList.size() == 273 || arrayList.size() == 276 || arrayList.size() == 279 || arrayList.size() == 282 || arrayList.size() == 285 ||
                    arrayList.size() == 288 ||
                    arrayList.size() == 291 || arrayList.size() == 294 || arrayList.size() == 297 || arrayList.size() == 300 || arrayList.size() == 303 ||
                    arrayList.size() == 306 ||
                    arrayList.size() == 309 || arrayList.size() == 312 || arrayList.size() == 315 || arrayList.size() == 318 || arrayList.size() == 321 ||
                    arrayList.size() == 324 ||
                    arrayList.size() == 327 || arrayList.size() == 330 || arrayList.size() == 333 || arrayList.size() == 337 || arrayList.size() == 340 ||
                    arrayList.size() == 343 ||
                    arrayList.size() == 346 || arrayList.size() == 347 || arrayList.size() == 350 || arrayList.size() == 353 || arrayList.size() == 356 ||
                    arrayList.size() == 359 ||
                    arrayList.size() == 362 || arrayList.size() == 365 || arrayList.size() == 368 || arrayList.size() == 371 || arrayList.size() == 374 ||
                    arrayList.size() == 377 ||
                    arrayList.size() == 381 || arrayList.size() == 384 || arrayList.size() == 387 || arrayList.size() == 390 || arrayList.size() == 393 ||
                    arrayList.size() == 396 ||
                    arrayList.size() == 399 || arrayList.size() == 402 || arrayList.size() == 405 || arrayList.size() == 408 || arrayList.size() == 411 ||
                    arrayList.size() == 414 ||
                    arrayList.size() == 417 || arrayList.size() == 420 || arrayList.size() == 423 || arrayList.size() == 426 || arrayList.size() == 429 ||
                    arrayList.size() == 432 || arrayList.size() == 435 || arrayList.size() == 438 || arrayList.size() == 441 || arrayList.size() == 444 ||
                    arrayList.size() == 447 || arrayList.size() == 450) {

                binding.rateAnimation.setVisibility(View.INVISIBLE);
                binding.rateUsBtn.setVisibility(View.INVISIBLE);
                binding.chattingRecycler.setVisibility(View.INVISIBLE);
                binding.loadingAnimation.setVisibility(View.INVISIBLE);
                binding.micIcon.setVisibility(View.INVISIBLE);
                binding.becomePremiumBtn.setVisibility(View.VISIBLE);
                binding.adAnimation.setVisibility(View.VISIBLE);
                binding.watchAdBtn.setVisibility(View.VISIBLE);
                binding.orText.setVisibility(View.VISIBLE);

                binding.listeningText.setVisibility(View.VISIBLE);
                binding.secondLoadingAnimation.setVisibility(View.VISIBLE);
                binding.listeningText.setText("Become Premium User ❤");

            } else {
                Thread thread = new Thread() {
                    @Override
                    public void run() {
                        super.run();
                        try {
                            startSpeechToText();
                        } catch (Exception e) {
                            e.getStackTrace();
                        }
                    }
                };
                thread.start();
            }
        } else {
            Thread thread = new Thread() {
                @Override
                public void run() {
                    super.run();
                    try {
                        startSpeechToText();
                    } catch (Exception e) {
                        e.getStackTrace();
                    }
                }
            };
            thread.start();
        }
    }

    // add this to show test ads IMG_16_9_APP_INSTALL#
    private void loadFbInterstitialAd() {
        interstitialAd = new InterstitialAd(requireContext(), "1052948665811122_1052965185809470");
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
                    binding.rateAnimation.setVisibility(View.INVISIBLE);
                    binding.rateUsBtn.setVisibility(View.INVISIBLE);

                    binding.chattingRecycler.setVisibility(View.VISIBLE);
                    binding.listeningText.setVisibility(View.VISIBLE);
                    binding.loadingAnimation.setVisibility(View.VISIBLE);

                    binding.micIcon.setVisibility(View.INVISIBLE);
                    binding.secondLoadingAnimation.setVisibility(View.INVISIBLE);

                    binding.becomePremiumBtn.setVisibility(View.INVISIBLE);
                    binding.adAnimation.setVisibility(View.INVISIBLE);
                    binding.watchAdBtn.setVisibility(View.INVISIBLE);
                    binding.orText.setVisibility(View.INVISIBLE);

                    binding.listeningText.setText("Listening Your Voice...");
                    binding.listeningText.setTextColor(getResources().getColor(R.color.discountColor));

                    if (speechRecognizer != null) {
                        startSpeechToText();
                    }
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

    // unity ads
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
        UnityAds.show(requireActivity(), unityInterstitial, new IUnityAdsShowListener() {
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
                    binding.rateAnimation.setVisibility(View.INVISIBLE);
                    binding.rateUsBtn.setVisibility(View.INVISIBLE);

                    binding.chattingRecycler.setVisibility(View.VISIBLE);
                    binding.listeningText.setVisibility(View.VISIBLE);
                    binding.loadingAnimation.setVisibility(View.VISIBLE);

                    binding.micIcon.setVisibility(View.INVISIBLE);
                    binding.secondLoadingAnimation.setVisibility(View.INVISIBLE);

                    binding.becomePremiumBtn.setVisibility(View.INVISIBLE);
                    binding.adAnimation.setVisibility(View.INVISIBLE);
                    binding.watchAdBtn.setVisibility(View.INVISIBLE);
                    binding.orText.setVisibility(View.INVISIBLE);

                    binding.listeningText.setText("Listening Your Voice...");
                    binding.listeningText.setTextColor(getResources().getColor(R.color.discountColor));

                    if (speechRecognizer != null) {
                        startSpeechToText();
                    }
                }, 500);
            }
        });
    }

}
