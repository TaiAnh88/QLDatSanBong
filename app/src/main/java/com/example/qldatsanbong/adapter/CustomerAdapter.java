package com.example.qldatsanbong.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qldatsanbong.R;
import com.example.qldatsanbong.data.entity.Customer;

import java.util.List;

public class CustomerAdapter extends RecyclerView.Adapter<CustomerAdapter.ViewHolder> {

    private final Context context;
    private final List<Customer> customerList;

    public CustomerAdapter(Context context, List<Customer> customerList) {
        this.context = context;
        this.customerList = customerList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_customer, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Customer customer = customerList.get(position);

        holder.txtCustomerName.setText(customer.name);
        holder.txtCustomerPhone.setText(customer.phone);
        holder.txtCustomerEmail.setText(customer.email);

        if (customer.name != null && !customer.name.isEmpty()) {
            holder.txtAvatar.setText(customer.name.substring(0, 1).toUpperCase());
        } else {
            holder.txtAvatar.setText("?");
        }
    }

    @Override
    public int getItemCount() {
        return customerList == null ? 0 : customerList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtAvatar, txtCustomerName, txtCustomerPhone, txtCustomerEmail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtAvatar = itemView.findViewById(R.id.txtAvatar);
            txtCustomerName = itemView.findViewById(R.id.txtCustomerName);
            txtCustomerPhone = itemView.findViewById(R.id.txtCustomerPhone);
            txtCustomerEmail = itemView.findViewById(R.id.txtCustomerEmail);
        }
    }
}