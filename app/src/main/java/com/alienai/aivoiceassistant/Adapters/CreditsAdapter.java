package com.alienai.aivoiceassistant.Adapters;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;
import androidx.recyclerview.widget.RecyclerView;

import com.aemerse.iap.DataWrappers;
import com.aemerse.iap.IapConnector;
import com.aemerse.iap.PurchaseServiceListener;
import com.alienai.aivoiceassistant.Models.CreditsModel;
import com.alienai.aivoiceassistant.R;
import com.alienai.aivoiceassistant.databinding.CreditsSampleBinding;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class CreditsAdapter extends RecyclerView.Adapter<CreditsAdapter.viewHolder> {

    ArrayList<CreditsModel> arrayList;
    Context context;

    MutableLiveData<Boolean> isBillingClientConnected = new MutableLiveData<>();
    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;
    int credits;

    public CreditsAdapter(ArrayList<CreditsModel> arrayList, Context context) {
        this.arrayList = arrayList;
        this.context = context;
    }

    @NonNull
    @Override
    public viewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.credits_sample, parent, false);
        return new viewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull viewHolder holder, int position) {
        CreditsModel model = arrayList.get(position);
        holder.binding.creditsNumber.setText(model.getCreditsNumber());
        holder.binding.creditsPrice.setText(model.getCreditsPrice());
        holder.binding.cutPrice.setText(model.getCreditsCutPrice());

        if (model.getCreditsNumber().equals("")) {
            holder.binding.cutView.setVisibility(View.INVISIBLE);
        }

        sharedPreferences = context.getSharedPreferences("voiceAI", Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
        credits = sharedPreferences.getInt("credits", 0);

        isBillingClientConnected.setValue(false);
        List<String> nonConsumablesList = Collections.singletonList("lifetime");
        List<String> consumablesList = Arrays.asList("twenty_five_credits", "fifty_credits", "hundred_credits", "two_fifty_credits",
                "five_hundred_credits", "thousand_credits");
        List<String> subsList = Collections.singletonList("subscription");

        IapConnector iapConnector = new IapConnector(
                context,
                nonConsumablesList,
                consumablesList,
                subsList,
                "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA2g7FWw9BLaYTU4c+N+tg8kL8saJJNl0xjMV8R7QcHOf3F7jPphvsoQHZlPRm2cQebZEzybrEgnSazJd0CHbloXi5l1DBJcjCekIbhPPqwDVrzmInMyIBZdh3yItKLRloDKGBdxBxayQRKTVjv91/dsMyz2ndcRICjIWL0clKLAYb904xsVZGrZW6E5QcFgTZxkGYIaQHKFK/mWK003mxptXboIJfED9B6zZTt76ZkSlBO2lvwhSvoRqZLIr22ePeCVzrd8zR8mQA03QCPguFS5KBNF4qqBrkW0H8o0RxYYEYwoHcCpfgf3T/5igjZ+yjf8J3Gw52VBqPnqS+GWI3vwIDAQAB",
                true
        );

        iapConnector.addBillingClientConnectionListener((status, billingResponseCode) -> {
            Log.d("KSA", "This is the status: " + status + " and response code is: " + billingResponseCode);
            isBillingClientConnected.setValue(status);
        });

        iapConnector.addPurchaseListener(new PurchaseServiceListener() {
            public void onPricesUpdated(@NotNull Map iapKeyPrices) {

            }

            public void onProductPurchased(@NonNull DataWrappers.PurchaseInfo purchaseInfo) {
                switch (purchaseInfo.getSku()) {
                    case "twenty_five_credits":
                        credits += 25;
                        editor.putInt("credits", credits);
                        editor.apply();
                        Toast.makeText(context, "25 credits added to your account", Toast.LENGTH_SHORT).show();

                        break;
                    case "fifty_credits":
                        credits += 50;
                        editor.putInt("credits", credits);
                        editor.apply();
                        Toast.makeText(context, "50 credits added to your account", Toast.LENGTH_SHORT).show();

                        break;
                    case "hundred_credits":
                        credits += 100;
                        editor.putInt("credits", credits);
                        editor.apply();
                        Toast.makeText(context, "100 credits added to your account", Toast.LENGTH_SHORT).show();

                        break;
                    case "two_fifty_credits":
                        credits += 250;
                        editor.putInt("credits", credits);
                        editor.apply();
                        Toast.makeText(context, "250 credits added to your account", Toast.LENGTH_SHORT).show();
                        break;
                    case "five_hundred_credits":
                        credits += 500;
                        editor.putInt("credits", credits);
                        editor.apply();
                        Toast.makeText(context, "500 credits added to your account", Toast.LENGTH_SHORT).show();
                        break;
                    case "thousand_credits":
                        credits += 1000;
                        editor.putInt("credits", credits);
                        editor.apply();
                        Toast.makeText(context, "1000 credits added to your account", Toast.LENGTH_SHORT).show();
                        break;
                }
            }

            public void onProductRestored(@NonNull DataWrappers.PurchaseInfo purchaseInfo) {

            }
        });

        holder.binding.buyBtn.setOnClickListener(v -> {
            switch (position) {
                case 0:
                    iapConnector.purchase((Activity) context, "twenty_five_credits");
                    break;
                case 1:
                    iapConnector.purchase((Activity) context, "fifty_credits");
                    break;

                case 2:
                    iapConnector.purchase((Activity) context, "hundred_credits");
                    break;

                case 3:
                    iapConnector.purchase((Activity) context, "two_fifty_credits");
                    break;

                case 4:
                    iapConnector.purchase((Activity) context, "five_hundred_credits");
                    break;

                case 5:
                    iapConnector.purchase((Activity) context, "thousand_credits");
                    break;
            }
        });
    }

    @Override
    public int getItemCount() {
        return arrayList.size();
    }

    public static class viewHolder extends RecyclerView.ViewHolder {
        CreditsSampleBinding binding;

        public viewHolder(@NonNull View itemView) {
            super(itemView);
            binding = CreditsSampleBinding.bind(itemView);
        }
    }
}
