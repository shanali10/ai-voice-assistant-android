package com.alienai.aivoiceassistant.Adapters;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.alienai.aivoiceassistant.Activities.AutoChatActivity;
import com.alienai.aivoiceassistant.Activities.ChatHistoryActivity;
import com.alienai.aivoiceassistant.Databases.DBHelper;
import com.alienai.aivoiceassistant.Fragments.ChattingSheetFragment;
import com.alienai.aivoiceassistant.Models.ChattingModel;
import com.alienai.aivoiceassistant.Models.Languages;
import com.alienai.aivoiceassistant.R;
import com.alienai.aivoiceassistant.databinding.ChattingSampleBinding;
import com.microsoft.cognitiveservices.speech.ResultReason;
import com.microsoft.cognitiveservices.speech.SpeechConfig;
import com.microsoft.cognitiveservices.speech.SpeechRecognizer;
import com.microsoft.cognitiveservices.speech.SpeechSynthesisResult;
import com.microsoft.cognitiveservices.speech.SpeechSynthesizer;
import com.microsoft.cognitiveservices.speech.audio.AudioConfig;

import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class ChattingAdapter extends RecyclerView.Adapter<ChattingAdapter.viewHolder> {

    ArrayList<ChattingModel> arrayList;
    Context context;
    TextToSpeech textToSpeech;
    Activity activity;


    SpeechConfig speechConfig;
    private static final String TAG = "SpeechRecognitionActivity";
    private static final String speechKey = "363ac6c3d54244bbbe913d5f939ff971";
    private static final String speechRegion = "eastus";
    SpeechSynthesizer speechSynthesizer;
    String languageCode;

    //    for text to speech
    Future<SpeechSynthesisResult> textToSpeechTask;
    SpeechSynthesisResult textToSpeechResult;

    SharedPreferences preferences;
    SharedPreferences.Editor editor;

    public ChattingAdapter(ArrayList<ChattingModel> arrayList, Context context, Activity activity) {
        this.arrayList = arrayList;
        this.context = context;
        this.activity = activity;

    }

    @NonNull
    @Override
    public viewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.chatting_sample, parent, false);
        return new viewHolder(view);
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onBindViewHolder(@NonNull viewHolder holder, @SuppressLint("RecyclerView") int position) {
        ChattingModel chattingModel = arrayList.get(position);
        holder.binding.userInputQstnText.setText(chattingModel.getUserInputQstnText());
        holder.binding.aiResponseText.setText(chattingModel.getAiResponseText());

        // initializing the speech config of azure speech recognition api

        preferences = context.getSharedPreferences("voiceAI", Context.MODE_PRIVATE);
        editor = preferences.edit();
        languageCode = preferences.getString("language", "");

        speechConfig = SpeechConfig.fromSubscription(speechKey, speechRegion);
        if (languageCode.equals("")) {
            languageCode = "en-US";
            speechConfig.setSpeechRecognitionLanguage(languageCode);
        } else {
            speechConfig.setSpeechRecognitionLanguage(languageCode);
        }

        String responseText = holder.binding.aiResponseText.getText().toString();

        if (responseText.equals("")) {
            holder.binding.loadingDotsAnimation.setVisibility(View.VISIBLE);
        } else {
            holder.binding.loadingDotsAnimation.setVisibility(View.GONE);
        }

        // user prompt images
        holder.binding.userPromptCopy.setVisibility(View.VISIBLE);
        holder.binding.userPromptShare.setVisibility(View.VISIBLE);
        holder.binding.userPromptSpeak.setVisibility(View.VISIBLE);

        // response images
        holder.binding.copyResponse.setVisibility(View.VISIBLE);
        holder.binding.shareResponse.setVisibility(View.VISIBLE);
        holder.binding.speakResponse.setVisibility(View.VISIBLE);
        holder.binding.deleteIcon.setVisibility(View.VISIBLE);

//        if (activity instanceof AutoChatActivity) {
//            holder.binding.userPromptSpeak.setVisibility(View.INVISIBLE);
//            holder.binding.speakResponse.setVisibility(View.INVISIBLE);
//        }
        // clicking on user prompt images
        holder.binding.userPromptCopy.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) holder.itemView.getContext().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("text", chattingModel.getUserInputQstnText());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(holder.itemView.getContext(), "Copied to clipboard", Toast.LENGTH_SHORT).show();

        });

        holder.binding.userPromptShare.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setAction(Intent.ACTION_SEND);
            intent.putExtra(Intent.EXTRA_TEXT, chattingModel.getUserInputQstnText());
            intent.setType("text/plain");
            holder.itemView.getContext().startActivity(Intent.createChooser(intent, "Share text via"));
        });

        holder.binding.userPromptSpeak.setOnClickListener(v -> {
//            Thread thread = new Thread() {
//                @Override
//                public void run() {
//                    super.run();
//                    try {
//                        activity.runOnUiThread(() -> {
//                            Toast.makeText(context, "playing audio", Toast.LENGTH_SHORT).show();
//                            holder.binding.userPromptStop.setVisibility(View.VISIBLE);
//                        });
//                        textToSpeech(chattingModel.getUserInputQstnText(), holder.binding.userPromptStop);
//                    } catch (Exception e) {
//                        e.getStackTrace();
//                    }
//                }
//            };
//            thread.start();
            holder.binding.userPromptStop.setVisibility(View.VISIBLE);

            textToSpeech = new TextToSpeech(activity, i -> {
                if (i == TextToSpeech.SUCCESS) {
                    speakMethod(chattingModel.getUserInputQstnText());
                    Toast.makeText(context, "playing audio", Toast.LENGTH_SHORT).show();
                }

            });


        });

        holder.binding.userPromptStop.setOnClickListener(v -> {
            holder.binding.userPromptSpeak.setVisibility(View.VISIBLE);
            holder.binding.userPromptStop.setVisibility(View.INVISIBLE);
            textToSpeech.stop();
            Toast.makeText(context, "audio stopped", Toast.LENGTH_SHORT).show();

//            activity.runOnUiThread(() -> {
//                Toast.makeText(context, "audio stopped", Toast.LENGTH_SHORT).show();
//                holder.binding.userPromptStop.setVisibility(View.INVISIBLE);
//            });
//
//            if (speechSynthesizer != null) {
//
//                try {
//                    textToSpeechTask.cancel(true);
//                    speechSynthesizer.StopSpeakingAsync().get();
//                } catch (ExecutionException | InterruptedException e) {
//                    throw new RuntimeException(e);
//                }
//            }
        });

        // clicking on ai response images
        holder.binding.copyResponse.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) holder.itemView.getContext().getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("text", chattingModel.getAiResponseText());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(holder.itemView.getContext(), "Copied to clipboard", Toast.LENGTH_SHORT).show();
        });

        holder.binding.shareResponse.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setAction(Intent.ACTION_SEND);
            intent.putExtra(Intent.EXTRA_TEXT, chattingModel.getAiResponseText());
            intent.setType("text/plain");
            holder.itemView.getContext().startActivity(Intent.createChooser(intent, "Share text via"));
        });


        holder.binding.speakResponse.setOnClickListener(v -> {
//            Thread thread = new Thread() {
//                @Override
//                public void run() {
//                    super.run();
//                    try {
//                        activity.runOnUiThread(() -> {
//                            Toast.makeText(context, "playing audio", Toast.LENGTH_SHORT).show();
//                            holder.binding.pauseResponse.setVisibility(View.VISIBLE);
//                        });
//                        textToSpeech(chattingModel.getAiResponseText(), holder.binding.pauseResponse);
//                    } catch (Exception e) {
//                        e.getStackTrace();
//                    }
//                }
//            };
//            thread.start();
            holder.binding.pauseResponse.setVisibility(View.VISIBLE);
            textToSpeech = new TextToSpeech(activity, i -> {
                if (i == TextToSpeech.SUCCESS) {
                    speakMethod(chattingModel.getAiResponseText());
                    Toast.makeText(context, "playing audio", Toast.LENGTH_SHORT).show();
                }

            });
        });

        holder.binding.pauseResponse.setOnClickListener(v -> {
            holder.binding.speakResponse.setVisibility(View.VISIBLE);
            holder.binding.pauseResponse.setVisibility(View.INVISIBLE);
            textToSpeech.stop();
            Toast.makeText(context, "audio stopped", Toast.LENGTH_SHORT).show();

//            activity.runOnUiThread(() -> {
//                Toast.makeText(context, "audio stopped", Toast.LENGTH_SHORT).show();
//                holder.binding.pauseResponse.setVisibility(View.INVISIBLE);
//            });
//
//            if (speechSynthesizer != null) {
//
//                try {
//                    textToSpeechTask.cancel(true);
//                    speechSynthesizer.StopSpeakingAsync().get();
//                } catch (ExecutionException | InterruptedException e) {
//                    throw new RuntimeException(e);
//                }
//            }
        });

        // deleting chat's message
        holder.binding.deleteIcon.setOnClickListener(v -> {

            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Delete Confirmation");
            builder.setMessage("Are you sure you want to delete this message?");

            builder.setPositiveButton("Yes", (dialog, which) -> {
                try {
                    try (DBHelper dbHelper = new DBHelper(context)) {
                        if (dbHelper.deleteChat(chattingModel.getChattingNumber()) > 0) {
                            Toast.makeText(context, "Chat's Message Deleted", Toast.LENGTH_SHORT).show();
                            arrayList.remove(position);
                            notifyDataSetChanged();
                        } else {
                            Toast.makeText(context, "Some error occurred", Toast.LENGTH_SHORT).show();
                        }
                    }

                } catch (Exception e) {
                    e.getStackTrace();
                }
            });

            builder.setNegativeButton("No", (dialog, which) -> {
                // User clicked "No" button, do something here
                // ...
                dialog.dismiss();
            });

            builder.create().show();

        });

    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

    public static class viewHolder extends RecyclerView.ViewHolder {

        ChattingSampleBinding binding;

        public viewHolder(@NonNull View itemView) {
            super(itemView);

            binding = ChattingSampleBinding.bind(itemView);
        }
    }

    private void speakMethod(String message) {
        textToSpeech.setLanguage(Locale.US);
        textToSpeech.speak(message, TextToSpeech.QUEUE_FLUSH, null);
    }

    @SuppressLint("SetTextI18n")
    private void textToSpeech(String text, ImageView pauseIcon) {
        speechConfig.setSpeechSynthesisLanguage(languageCode);
        AudioConfig audioConfig = AudioConfig.fromDefaultSpeakerOutput();
        speechSynthesizer = new SpeechSynthesizer(speechConfig, audioConfig);

        try {
            textToSpeechTask = speechSynthesizer.SpeakTextAsync(text);
            textToSpeechResult = textToSpeechTask.get();

            if (textToSpeechResult.getReason() == ResultReason.SynthesizingAudioCompleted) {
                Log.d(TAG, "Speech synthesis succeeded.");
                try {
                    activity.runOnUiThread(() -> pauseIcon.setVisibility(View.INVISIBLE));
                } catch (Exception e) {
                    e.getStackTrace();
                }
            } else {
                Log.e(TAG, "Speech synthesis failed. Reason: " + textToSpeechResult.getReason());
                try {
                    activity.runOnUiThread(() -> pauseIcon.setVisibility(View.INVISIBLE));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.getStackTrace();
        }
    }
}
