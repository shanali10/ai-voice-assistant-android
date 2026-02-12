package com.alienai.aivoiceassistant.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.alienai.aivoiceassistant.Models.FAQsModel;
import com.alienai.aivoiceassistant.R;
import com.alienai.aivoiceassistant.databinding.FaqsSampleBinding;

import java.util.ArrayList;

public class FAQsAdapter extends RecyclerView.Adapter<FAQsAdapter.viewHolder>{

    ArrayList<FAQsModel> arrayList;
    Context context;

    public FAQsAdapter(ArrayList<FAQsModel> arrayList, Context context) {
        this.arrayList = arrayList;
        this.context = context;
    }

    @NonNull
    @Override
    public viewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.faqs_sample, parent, false);
        return new viewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull viewHolder holder, int position) {
        FAQsModel model = arrayList.get(position);
        holder.binding.faqTitle.setText(model.getTitle());
        holder.binding.faqDescription.setText(model.getDescription());

        holder.binding.upArrow.setVisibility(View.INVISIBLE);
        holder.binding.faqDescription.setVisibility(View.GONE);

        holder.binding.downArrow.setOnClickListener(v ->{
            holder.binding.upArrow.setVisibility(View.VISIBLE);
            holder.binding.faqDescription.setVisibility(View.VISIBLE);

            holder.binding.downArrow.setVisibility(View.INVISIBLE);
        });

        holder.binding.faqTitle.setOnClickListener(v ->{
            holder.binding.upArrow.setVisibility(View.VISIBLE);
            holder.binding.faqDescription.setVisibility(View.VISIBLE);

            holder.binding.downArrow.setVisibility(View.INVISIBLE);
        });

        holder.binding.upArrow.setOnClickListener(v ->{
            holder.binding.upArrow.setVisibility(View.INVISIBLE);
            holder.binding.faqDescription.setVisibility(View.GONE);

            holder.binding.downArrow.setVisibility(View.VISIBLE);
        });

        holder.binding.faqDescription.setOnClickListener(v ->{
            holder.binding.upArrow.setVisibility(View.INVISIBLE);
            holder.binding.faqDescription.setVisibility(View.GONE);

            holder.binding.downArrow.setVisibility(View.VISIBLE);
        });

    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

    public static class viewHolder extends RecyclerView.ViewHolder {
        FaqsSampleBinding binding;
        public viewHolder(@NonNull View itemView) {
            super(itemView);
            binding = FaqsSampleBinding.bind(itemView);
        }
    }
}
