package com.alienai.aivoiceassistant.Fragments;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.alienai.aivoiceassistant.Adapters.ChatsAdapter;
import com.alienai.aivoiceassistant.databinding.FragmentChatsBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public class ChatsFragment extends Fragment {

    FragmentChatsBinding binding;
    private AtomicInteger counter;
    SharedPreferences preferences;
    String key = "Sora"; // Unions
    List<String> values;
    ChatsAdapter chatsAdapter;

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentChatsBinding.inflate(inflater, container, false);

        preferences = requireContext().getSharedPreferences("chatsPrefs", Context.MODE_PRIVATE);
        counter = new AtomicInteger(preferences.getInt("counter", 0));
        values = new ArrayList<>();
        SharedPreferences.Editor editor2 = preferences.edit();

        chatsAdapter = new ChatsAdapter(values);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());

        SharedPreferences subsPreference = requireContext().getSharedPreferences("voiceAI", Context.MODE_PRIVATE);
        String value = subsPreference.getString("subscribed", "");


        //Retrieve values from shared preferences

        for (int i = 0; i <= counter.get(); i++) {
            String pref = preferences.getString(key + i, null);
            if (pref != null) {
                values.add(0, pref);
                chatsAdapter.notifyDataSetChanged();

            }
        }

        if (values.size() >= 1){
            editor2.putString("size", "1");
            editor2.apply();
        }

        binding.chatsRecycler.setAdapter(chatsAdapter);
        binding.chatsRecycler.setLayoutManager(layoutManager);

        binding.addImg.setOnClickListener(v -> {
            binding.chatNameEditText.setVisibility(View.VISIBLE);
            binding.createChatBtn.setVisibility(View.VISIBLE);

            ObjectAnimator animation = ObjectAnimator.ofFloat(binding.chatNameEditText, "translationX", 0f, 60f);
            animation.setDuration(1000);
            animation.start();

            ObjectAnimator animation1 = ObjectAnimator.ofFloat(binding.createChatBtn, "translationX", 0f, 60f);
            animation1.setDuration(1000);
            animation1.start();

            binding.chatFileImg.setVisibility(View.INVISIBLE);
            binding.createNewChat.setVisibility(View.INVISIBLE);
            binding.addImg.setVisibility(View.INVISIBLE);

        });

        binding.createChatBtn.setOnClickListener(v -> {
            if (binding.chatNameEditText.getText().toString().equals("")) {
                binding.chatNameEditText.setError("please write chat name");
            } else {
                if (values.size() >= 5) {
                    if (!value.equals("1")) {
                        Toast.makeText(getContext(), "You can only create 5 chats in free mode\nGo Pro for unlimited chats", Toast.LENGTH_SHORT).show();
                    } else {
                        String chatName = binding.chatNameEditText.getText().toString();

                        SharedPreferences.Editor editor = preferences.edit();


                        int currentCounter = counter.incrementAndGet();
                        editor.putString(key + currentCounter, chatName);
                        editor.apply();
                        editor.putInt("counter", currentCounter);
                        editor.apply();
                        values.add(preferences.getString(key + currentCounter, ""));
                        chatsAdapter.notifyItemInserted(values.size() - 1);
//                    chatsAdapter.notifyDataSetChanged();
                        binding.chatNameEditText.setText("");

                        Toast.makeText(getContext(), "Chat created", Toast.LENGTH_LONG).show();

                        binding.chatNameEditText.setVisibility(View.INVISIBLE);
                        binding.createChatBtn.setVisibility(View.INVISIBLE);

                        binding.createNewText2.setVisibility(View.VISIBLE);
                        binding.addImg2.setVisibility(View.VISIBLE);

                        binding.chatsRecycler.scrollToPosition(values.size() - 1);

                        editor2.putString("size", "1");
                        editor2.apply();


                    }
                } else {
                    String chatName = binding.chatNameEditText.getText().toString();
//                        if (chatName.equals(preferences.getString(key+i, null))){
//                            Toast.makeText(getContext(), chatName + " already exist\n Use different name",
//                                    Toast.LENGTH_SHORT).show();
//                        }

                    SharedPreferences.Editor editor = preferences.edit();

                    int currentCounter = counter.incrementAndGet();
                    editor.putString(key + currentCounter, chatName);
                    editor.apply();
                    editor.putInt("counter", currentCounter);
                    editor.apply();
                    values.add(preferences.getString(key + currentCounter, ""));
                    chatsAdapter.notifyItemInserted(values.size() - 1);
//                    chatsAdapter.notifyDataSetChanged();
                    binding.chatNameEditText.setText("");

                    Toast.makeText(getContext(), "Chat created", Toast.LENGTH_LONG).show();

                    binding.chatNameEditText.setVisibility(View.INVISIBLE);
                    binding.createChatBtn.setVisibility(View.INVISIBLE);

                    binding.createNewText2.setVisibility(View.VISIBLE);
                    binding.addImg2.setVisibility(View.VISIBLE);

                    binding.chatsRecycler.scrollToPosition(values.size() - 1);

                    editor2.putString("size", "1");
                    editor2.apply();
                }

            }
        });

        binding.addImg2.setOnClickListener(v -> {
            binding.chatNameEditText.setVisibility(View.VISIBLE);
            binding.createChatBtn.setVisibility(View.VISIBLE);

            binding.createNewText2.setVisibility(View.INVISIBLE);
            binding.addImg2.setVisibility(View.INVISIBLE);

            ObjectAnimator animation = ObjectAnimator.ofFloat(binding.chatNameEditText, "translationX", 0f, 60f);
            animation.setDuration(1000);
            animation.start();

            ObjectAnimator animation1 = ObjectAnimator.ofFloat(binding.createChatBtn, "translationX", 0f, 60f);
            animation1.setDuration(1000);
            animation1.start();
        });

        if (values.size() < 1) {
            binding.chatFileImg.setVisibility(View.VISIBLE);
            binding.createNewChat.setVisibility(View.VISIBLE);
            binding.addImg.setVisibility(View.VISIBLE);
        } else {
            binding.chatFileImg.setVisibility(View.INVISIBLE);
            binding.createNewChat.setVisibility(View.INVISIBLE);
            binding.addImg.setVisibility(View.INVISIBLE);

            binding.createNewText2.setVisibility(View.VISIBLE);
            binding.addImg2.setVisibility(View.VISIBLE);
        }

        return binding.getRoot();
    }
}