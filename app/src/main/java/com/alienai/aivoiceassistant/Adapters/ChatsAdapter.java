package com.alienai.aivoiceassistant.Adapters;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.alienai.aivoiceassistant.Activities.AutoChatActivity;
import com.alienai.aivoiceassistant.Activities.ManualChatActivity;
import com.alienai.aivoiceassistant.Fragments.ChattingSheetFragment;
import com.alienai.aivoiceassistant.Models.ChatsModel;
import com.alienai.aivoiceassistant.R;

import com.alienai.aivoiceassistant.databinding.ChatsSampleBinding;

import java.util.ArrayList;
import java.util.List;

public class ChatsAdapter extends RecyclerView.Adapter<ChatsAdapter.ViewHolder> {

    ArrayList<ChatsModel> arrayList;
    List<String> list;

    public ChatsAdapter(List<String> list) {
        this.list = list;
    }

    Context context;

    public ChatsAdapter(ArrayList<ChatsModel> arrayList, Context context) {
        this.arrayList = arrayList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.chats_sample, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
//        ChatsModel model = arrayList.get(position);
        String value = list.get(position);
        holder.binding.chatName.setText(value);

        SharedPreferences sharedPreferences = holder.itemView.getContext().getSharedPreferences("chatsPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        SharedPreferences voiceAIPreference = holder.itemView.getContext().getSharedPreferences("voiceAI", Context.MODE_PRIVATE);
        String inputType = voiceAIPreference.getString("inputType", "");

        holder.binding.deleteChat.setOnClickListener(v -> {
            list.remove(position);
            notifyItemRemoved(position);
            int newPosition = position + 1;
            editor.remove("Unions-aii" + newPosition);
//            editor.clear();
            editor.apply();
//            int counter = sharedPreferences.getInt("counter", position);
//            editor.remove(counter+"");
//            editor.apply();

            Toast.makeText(holder.itemView.getContext(), value + " chat is deleted " + position, Toast.LENGTH_SHORT).show();
        });

        holder.binding.chatsBg.setOnClickListener(v -> {
            if (inputType.equals("manual")) {
                Intent intent = new Intent(holder.itemView.getContext(), ManualChatActivity.class);
                intent.putExtra("value", value);
                holder.itemView.getContext().startActivity(intent);
            } else {
                Intent intent = new Intent(holder.itemView.getContext(), AutoChatActivity.class);
                intent.putExtra("value", value);
                holder.itemView.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        ChatsSampleBinding binding;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            binding = ChatsSampleBinding.bind(itemView);
        }
    }
}
