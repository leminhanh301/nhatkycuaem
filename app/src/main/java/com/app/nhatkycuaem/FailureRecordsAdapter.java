package com.app.nhatkycuaem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FailureRecordsAdapter extends RecyclerView.Adapter<FailureRecordsAdapter.ViewHolder> {

    private List<FailureRecord> records = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_failure_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FailureRecord record = records.get(position);
        holder.tvTitle.setText(record.getTitle());
        holder.tvDesc.setText(record.getDescription());
        holder.tvLesson.setText(record.getLesson());
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    public void setRecords(List<FailureRecord> records) {
        this.records = records;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvLesson;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvFailureTitle);
            tvDesc = itemView.findViewById(R.id.tvFailureDesc);
            tvLesson = itemView.findViewById(R.id.tvFailureLesson);
        }
    }
}
