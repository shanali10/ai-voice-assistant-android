package com.alienai.aivoiceassistant.Fragments;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.alienai.aivoiceassistant.Adapters.HomeAdapter;
import com.alienai.aivoiceassistant.Models.HomeModel;
import com.alienai.aivoiceassistant.R;
import com.alienai.aivoiceassistant.databinding.FragmentHomeBinding;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Objects;

public class HomeFragment extends Fragment {

    FragmentHomeBinding binding;
    ArrayList<HomeModel> arrayList;
    HomeAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentHomeBinding.inflate(getLayoutInflater(), container, false);

        arrayList = new ArrayList<>();
        arrayList.add(new HomeModel(R.drawable.start_chatting, "Start Conversation with Voice AI",
                "Click Here to Start Conversation"));

//        arrayList.add(new HomeModel(R.drawable.dalle_ai_art_generator, "Introducing AI Art Generator (DALL:E-3)",
//                "Create Amazing & Creative Art by using DALL:E-3"));

        arrayList.add(new HomeModel(R.drawable.chats_history, "Your Chat History",
                "Watch and Manage Your Chat History"));

        adapter = new HomeAdapter(arrayList, requireContext(), requireActivity().getSupportFragmentManager());
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        binding.homeRecycler.setAdapter(adapter);
        binding.homeRecycler.setLayoutManager(layoutManager);

        return binding.getRoot();
    }

}