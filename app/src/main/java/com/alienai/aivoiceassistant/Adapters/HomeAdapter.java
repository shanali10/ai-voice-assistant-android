package com.alienai.aivoiceassistant.Adapters;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alienai.aivoiceassistant.Activities.AIArtGeneratorActivity;
import com.alienai.aivoiceassistant.Activities.ChatHistoryActivity;
import com.alienai.aivoiceassistant.Fragments.AutoInputSheetFragment;
import com.alienai.aivoiceassistant.Fragments.ChattingSheetFragment;
import com.alienai.aivoiceassistant.Models.HomeModel;
import com.alienai.aivoiceassistant.R;
import com.alienai.aivoiceassistant.databinding.FragmentHomeBinding;
import com.alienai.aivoiceassistant.databinding.HomeSampleBinding;

import java.util.ArrayList;

public class HomeAdapter extends RecyclerView.Adapter<HomeAdapter.viewHolder> {
    ArrayList<HomeModel> arrayList;
    Context context;

    FragmentManager fragmentManager;

    SharedPreferences sharedPreferences;

    public HomeAdapter(ArrayList<HomeModel> arrayList, Context context, FragmentManager fragmentManager) {
        this.arrayList = arrayList;
        this.context = context;
        this.fragmentManager = fragmentManager;

        sharedPreferences = context.getSharedPreferences("voiceAI", Context.MODE_PRIVATE);
    }

    @NonNull
    @Override
    public viewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.home_sample, parent, false);
        return new viewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull viewHolder holder, int position) {
        HomeModel model = arrayList.get(position);
        holder.binding.mainIcon.setImageResource(model.getMainIcon());
        holder.binding.homeTitle.setText(model.getHomeTitle());
        holder.binding.homeDescription.setText(model.getHomeDescription());

        String inputType = sharedPreferences.getString("inputType", "");

        holder.binding.homeSampleBg.setOnClickListener(v -> {
            switch (position) {
                case 0:
                    if (inputType.equals("manual")) {
                        ChattingSheetFragment chattingSheetFragment = new ChattingSheetFragment();
                        chattingSheetFragment.show(fragmentManager, chattingSheetFragment.getTag());
                    } else {
                        AutoInputSheetFragment autoInputSheetFragment = new AutoInputSheetFragment();
                        autoInputSheetFragment.show(fragmentManager, autoInputSheetFragment.getTag());
                    }
                    break;


//                case 1:
//                    Intent intent = new Intent(context, AIArtGeneratorActivity.class);
//                    context.startActivity(intent);
//                    break;

                case 1:
                    Intent intent2 = new Intent(context, ChatHistoryActivity.class);
                    context.startActivity(intent2);
                    break;

            }
        });
    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

    public static class viewHolder extends RecyclerView.ViewHolder {
        HomeSampleBinding binding;

        public viewHolder(@NonNull View itemView) {
            super(itemView);
            binding = HomeSampleBinding.bind(itemView);
        }
    }
}
