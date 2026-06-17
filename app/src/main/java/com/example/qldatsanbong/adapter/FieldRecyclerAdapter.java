package com.example.qldatsanbong.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qldatsanbong.R;
import com.example.qldatsanbong.data.entity.Field;
import com.example.qldatsanbong.ui.EditFieldActivity;

import java.util.List;
import java.util.Locale;

public class FieldRecyclerAdapter extends RecyclerView.Adapter<FieldRecyclerAdapter.FieldViewHolder> {

    private final Context context;
    private final List<Field> fieldList;

    public FieldRecyclerAdapter(Context context, List<Field> fieldList) {
        this.context = context;
        this.fieldList = fieldList;
    }

    @NonNull
    @Override
    public FieldViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_field, parent, false);
        return new FieldViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FieldViewHolder holder, int position) {
        Field field = fieldList.get(position);

        holder.txtFieldName.setText(field.name);
        holder.txtFieldType.setText(field.type);
        holder.txtPrice.setText(String.format(Locale.US, "%,.0fđ/giờ", field.pricePerHour));

        // Kiểm tra trạng thái sân
        if (field.status != null && !field.status.isEmpty()) {
            holder.txtStatus.setText("● " + field.status);
        } else {
            holder.txtStatus.setText("● Đang hoạt động");
        }

        // Xử lý sự kiện khi bấm vào nút Sửa
        holder.btnEditField.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditFieldActivity.class);
            intent.putExtra("fieldId", field.id);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return fieldList == null ? 0 : fieldList.size();
    }

    public static class FieldViewHolder extends RecyclerView.ViewHolder {
        ImageView imgField;
        TextView txtFieldName, txtFieldType, txtPrice, txtStatus;
        View btnEditField; // ĐỔI THÀNH View ĐỂ KHÔNG BỊ LỖI ÉP KIỂU (ClassCastException)

        public FieldViewHolder(@NonNull View itemView) {
            super(itemView);
            imgField = itemView.findViewById(R.id.imgField);
            txtFieldName = itemView.findViewById(R.id.txtFieldName);
            txtFieldType = itemView.findViewById(R.id.txtFieldType);
            txtPrice = itemView.findViewById(R.id.txtPrice);
            txtStatus = itemView.findViewById(R.id.txtStatus);
            btnEditField = itemView.findViewById(R.id.btnEditField);
        }
    }
}
