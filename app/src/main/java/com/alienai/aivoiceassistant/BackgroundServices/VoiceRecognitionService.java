package com.alienai.aivoiceassistant.BackgroundServices;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.alienai.aivoiceassistant.Activities.NavigationDrawerActivity;
import com.alienai.aivoiceassistant.R;

import java.util.ArrayList;
import java.util.Locale;

public class VoiceRecognitionService extends Service {

    private static final String TAG = "VoiceRecognitionService";
    private static final int NOTIFICATION_ID = 113;
    private static final String channelId = "wake_word";

    private SpeechRecognizer speechRecognizer;
    private TextToSpeech textToSpeech;

    @SuppressLint("ForegroundServiceType")
    @Override
    public void onCreate() {
        super.onCreate();
//        startForeground(NOTIFICATION_ID, createNotification());

        initializeSpeechRecognizer();
        initializeTextToSpeech();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (speechRecognizer != null) {
            startSpeechRecognition();
        }

        return START_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        if (speechRecognizer != null) {
            speechRecognizer.cancel();
        }
        if (textToSpeech != null) {
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }

    private void initializeSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
            speechRecognizer.setRecognitionListener(new RecognitionListener() {
                @Override
                public void onReadyForSpeech(Bundle params) {}

                @Override
                public void onBeginningOfSpeech() {}

                @Override
                public void onRmsChanged(float rmsdB) {}

                @Override
                public void onBufferReceived(byte[] buffer) {}

                @Override
                public void onEndOfSpeech() {}

                @Override
                public void onError(int error) {}

                @Override
                public void onResults(Bundle results) {
                    ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (matches != null && !matches.isEmpty()) {
                        handleRecognitionResult(matches.get(0));
                    }
                    startSpeechRecognition(); // Continue listening
                }

                @Override
                public void onPartialResults(Bundle partialResults) {}

                @Override
                public void onEvent(int eventType, Bundle params) {}
            });
        } else {
            Log.e(TAG, "Speech recognition is not available on this device.");
        }
    }

    private void initializeTextToSpeech() {
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = textToSpeech.setLanguage(Locale.US);
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.e(TAG, "TextToSpeech: Language not supported.");
                }
            } else {
                Log.e(TAG, "TextToSpeech initialization failed.");
            }
        });
    }

    private void startSpeechRecognition() {
        if (speechRecognizer != null) {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.US.toString());
            intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);

            speechRecognizer.startListening(intent);
        }
    }

    private void handleRecognitionResult(String result) {
        Log.d(TAG, "Speech Recognized: " + result);

        // Add your logic here to check for the specific phrase, e.g., "Hey GPT"
        if (result.toLowerCase().contains("hey gpt")) {
            // Open ChattingSheetFragment or perform any desired action
            speakText("Hello, how can I assist you?");
        }
    }

    private void speakText(String text) {
        if (textToSpeech != null) {
            textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

//    private Notification createNotification() {
//        Intent notificationIntent = new Intent(this, NavigationDrawerActivity.class);
//        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, 0);
//
//        return new NotificationCompat.Builder(this, channelId)
//                .setSmallIcon(R.drawable.ai_voice_assistant_logo_playstore)
//                .setContentTitle("Voice Recognition Service")
//                .setContentText("Listening for 'Hey GPT'")
//                .setContentIntent(pendingIntent)
//                .setPriority(NotificationCompat.PRIORITY_LOW) // Set notification priority
//                .build();
//    }

}
