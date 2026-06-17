package com.example.qldatsanbong.adapter;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qldatsanbong.R;
import com.example.qldatsanbong.data.database.AppDatabase;
import com.example.qldatsanbong.data.entity.Booking;
import com.example.qldatsanbong.data.entity.Customer;
import com.example.qldatsanbong.data.entity.Field;
import java.util.List;

public class BookingHomeAdapter extends RecyclerView.Adapter<BookingHomeAdapter.ViewHolder> {

    private final Context context;
    private final List<Booking> bookingList;
    private final AppDatabase database;

    public BookingHomeAdapter(Context context, List<Booking> bookingList) {
        this.context = context;
        this.bookingList = bookingList;
        this.database = AppDatabase.getInstance(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking_home, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Booking booking = bookingList.get(position);

        // Khớp với ID trong item_booking_home.xml
        holder.txtBookingStartTime.setText(booking.startTime);
        holder.txtBookingEndTime.setText(booking.endTime);
        holder.txtBookingStatus.setText(booking.status);

        new Thread(() -> {
            Field field = database.fieldDao().getFieldById(booking.fieldId);
            Customer customer = database.customerDao().getCustomerById(booking.customerId);

            if (context instanceof Activity) {
                ((Activity) context).runOnUiThread(() -> {
                    if (field != null) holder.txtBookingField.setText(field.name);
                    if (customer != null) holder.txtBookingCustomer.setText(customer.name);
                });
            }
        }).start();
    }

    @Override
    public int getItemCount() { return bookingList.size(); }

    public void updateData(List<Booking> newList) {
        bookingList.clear();
        bookingList.addAll(newList);
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtBookingField, txtBookingStartTime, txtBookingEndTime, txtBookingCustomer, txtBookingStatus;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtBookingField = itemView.findViewById(R.id.txtBookingField);
            txtBookingStartTime = itemView.findViewById(R.id.txtBookingStartTime);
            txtBookingEndTime = itemView.findViewById(R.id.txtBookingEndTime);
            txtBookingCustomer = itemView.findViewById(R.id.txtBookingCustomer);
            txtBookingStatus = itemView.findViewById(R.id.txtBookingStatus);
        }
    }
}