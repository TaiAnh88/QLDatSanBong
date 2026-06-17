package com.example.qldatsanbong.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qldatsanbong.R;
import com.example.qldatsanbong.data.entity.Transaction;

import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private final Context context;
    private final List<Transaction> transactionList;

    public TransactionAdapter(Context context, List<Transaction> transactionList) {
        this.context = context;
        this.transactionList = transactionList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction transaction = transactionList.get(position);

        holder.txtTitle.setText(transaction.title);
        holder.txtDate.setText(transaction.date);

        if ("Thu".equals(transaction.type)) {
            holder.txtAmount.setText("+" + String.format("%,.0f", transaction.amount) + "đ");
            holder.txtAmount.setTextColor(ContextCompat.getColor(context, R.color.green_primary));
        } else {
            holder.txtAmount.setText("-" + String.format("%,.0f", transaction.amount) + "đ");
            holder.txtAmount.setTextColor(ContextCompat.getColor(context, R.color.red));
        }
    }

    @Override
    public int getItemCount() {
        return transactionList == null ? 0 : transactionList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtTitle, txtAmount, txtDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtTransactionTitle);
            txtAmount = itemView.findViewById(R.id.txtTransactionAmount);
            txtDate = itemView.findViewById(R.id.txtTransactionDate);
        }
    }
}