package com.example.qldatsanbong.adapter;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qldatsanbong.R;
import com.example.qldatsanbong.data.database.AppDatabase;
import com.example.qldatsanbong.data.entity.Booking;
import com.example.qldatsanbong.data.entity.Customer;
import com.example.qldatsanbong.data.entity.Field;
import com.example.qldatsanbong.data.entity.Transaction;
import com.example.qldatsanbong.ui.BookingDetailActivity;

import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.ViewHolder> {
    private final Context context;
    private List<Booking> bookingList;
    private final AppDatabase database;
    private OnBookingStatusChangedListener listener;

    public interface OnBookingStatusChangedListener {
        void onStatusChanged();
    }

    public BookingAdapter(Context context, List<Booking> bookingList) {
        this.context = context;
        this.bookingList = bookingList;
        this.database = AppDatabase.getInstance(context);
    }

    public void setOnBookingStatusChangedListener(OnBookingStatusChangedListener listener) {
        this.listener = listener;
    }

    public void setBookingList(List<Booking> bookingList) {
        this.bookingList = bookingList;
        notifyDataSetChanged();
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Booking booking = bookingList.get(position);

        // 1. Hiển thị thông tin cơ bản
        holder.txtBookingTime.setText(booking.date + " | " + booking.startTime + " - " + booking.endTime);
        holder.txtBookingStatus.setText(booking.status);
        holder.txtBookingPrice.setText(String.format("%,.0fđ", booking.totalPrice));

        // 2. Tải tên Sân và Khách hàng từ Database (Xử lý đa luồng)
        new Thread(() -> {
            Field field = database.fieldDao().getFieldById(booking.fieldId);
            Customer customer = database.customerDao().getCustomerById(booking.customerId);
            if (context instanceof Activity) {
                ((Activity) context).runOnUiThread(() -> {
                    if (field != null) holder.txtBookingField.setText(field.name);
                    else holder.txtBookingField.setText("Sân #" + booking.fieldId);

                    if (customer != null) holder.txtBookingCustomer.setText(customer.name);
                    else holder.txtBookingCustomer.setText("Khách #" + booking.customerId);
                });
            }
        }).start();

        // 3. LOGIC HIỂN THỊ NÚT BẤM (Xác nhận/Hủy)
        holder.layoutActionButtons.setVisibility(View.VISIBLE);
        if ("Đã xác nhận".equals(booking.status)) {
            holder.btnConfirmBooking.setVisibility(View.GONE); // Đã xác nhận thì ẩn nút Xác nhận
            holder.btnCancelBooking.setVisibility(View.VISIBLE); // Vẫn cho phép Hủy
        } else if ("Đã hủy".equals(booking.status)) {
            holder.layoutActionButtons.setVisibility(View.GONE); // Đã hủy thì ẩn tất cả nút hành động
        } else {
            // Trường hợp "Chờ xác nhận" hoặc các trạng thái khác
            holder.btnConfirmBooking.setVisibility(View.VISIBLE);
            holder.btnCancelBooking.setVisibility(View.VISIBLE);
        }

        // 4. XỬ LÝ SỰ KIỆN

        // A. Xem chi tiết khi bấm vào thẻ lịch đặt
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, BookingDetailActivity.class);
            intent.putExtra("bookingId", booking.id);
            context.startActivity(intent);
        });

        // B. Nút Xác nhận (Đổi trạng thái + Tạo giao dịch doanh thu)
        holder.btnConfirmBooking.setOnClickListener(v -> {
            new Thread(() -> {
                // Cập nhật trạng thái lịch
                database.bookingDao().updateStatus(booking.id, "Đã xác nhận");

                // Tạo giao dịch thực tế để tính vào Doanh thu ở trang chủ
                Transaction trans = new Transaction(
                        "Tiền sân: " + holder.txtBookingField.getText().toString(),
                        booking.totalPrice,
                        "Thu",
                        "Tiền sân",
                        booking.date,
                        "Xác nhận từ danh sách"
                );
                database.transactionDao().insert(trans);

                if (context instanceof Activity) {
                    ((Activity) context).runOnUiThread(() -> {
                        Toast.makeText(context, "Đã xác nhận & Ghi nhận doanh thu", Toast.LENGTH_SHORT).show();
                        if (listener != null) listener.onStatusChanged();
                    });
                }
            }).start();
        });

        // C. Nút Hủy lịch
        holder.btnCancelBooking.setOnClickListener(v -> {
            new Thread(() -> {
                database.bookingDao().updateStatus(booking.id, "Đã hủy");
                if (context instanceof Activity) {
                    ((Activity) context).runOnUiThread(() -> {
                        Toast.makeText(context, "Đã hủy lịch đặt", Toast.LENGTH_SHORT).show();
                        if (listener != null) listener.onStatusChanged();
                    });
                }
            }).start();
        });

        // D. Nút Xóa (Có hộp thoại xác nhận)
        holder.btnDeleteBooking.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn có chắc chắn muốn xóa lịch đặt này không? Dữ liệu sẽ mất vĩnh viễn.")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        new Thread(() -> {
                            database.bookingDao().delete(booking);
                            if (context instanceof Activity) {
                                ((Activity) context).runOnUiThread(() -> {
                                    Toast.makeText(context, "Đã xóa thành công", Toast.LENGTH_SHORT).show();
                                    if (listener != null) listener.onStatusChanged();
                                });
                            }
                        }).start();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public int getItemCount() {
        return bookingList == null ? 0 : bookingList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtBookingField, txtBookingTime, txtBookingCustomer, txtBookingStatus, txtBookingPrice;
        Button btnConfirmBooking, btnCancelBooking;
        ImageButton btnDeleteBooking;
        LinearLayout layoutActionButtons;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtBookingField = itemView.findViewById(R.id.txtBookingField);
            txtBookingTime = itemView.findViewById(R.id.txtBookingTime);
            txtBookingCustomer = itemView.findViewById(R.id.txtBookingCustomer);
            txtBookingStatus = itemView.findViewById(R.id.txtBookingStatus);
            txtBookingPrice = itemView.findViewById(R.id.txtBookingPrice);
            btnConfirmBooking = itemView.findViewById(R.id.btnConfirmBooking);
            btnCancelBooking = itemView.findViewById(R.id.btnCancelBooking);
            btnDeleteBooking = itemView.findViewById(R.id.btnDeleteBooking);
            layoutActionButtons = itemView.findViewById(R.id.layoutActionButtons);
        }
    }
}