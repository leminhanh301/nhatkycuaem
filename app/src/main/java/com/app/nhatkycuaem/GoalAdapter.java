package com.app.nhatkycuaem;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class GoalAdapter extends RecyclerView.Adapter<GoalAdapter.GoalViewHolder> {

    private List<Goal> goals = new ArrayList<>();
    private final OnGoalClickListener listener;

    public interface OnGoalClickListener {
        void onGoalCheckChanged(Goal goal);
        void onGoalClick(Goal goal);
    }

    public GoalAdapter(OnGoalClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public GoalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_goal, parent, false);
        return new GoalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GoalViewHolder holder, int position) {
        Goal goal = goals.get(position);
        holder.tvTitle.setText(goal.getTitle());
        
        holder.cbStatus.setOnCheckedChangeListener(null);
        holder.cbStatus.setChecked(goal.isCompleted());
        
        // Hiệu ứng hoàn thành trạm dừng trên con đường
        if (goal.isCompleted()) {
            holder.cardMarker.setCardBackgroundColor(Color.parseColor("#4CAF50")); // Xanh lá: Đã vượt qua
            holder.tvMarkerIcon.setText("✅");
            holder.tvTitle.setAlpha(0.6f);
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.cardMarker.setCardBackgroundColor(Color.parseColor("#FFD600")); // Vàng: Đang hướng tới
            holder.tvMarkerIcon.setText("🚩");
            holder.tvTitle.setAlpha(1.0f);
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG));
        }

        // Logic nối các đoạn đường: 
        // - Item đầu tiên ẩn vạch kẻ trên
        // - Item cuối cùng ẩn vạch kẻ dưới
        holder.viewTopLine.setVisibility(position == 0 ? View.INVISIBLE : View.VISIBLE);
        holder.viewBottomLine.setVisibility(position == getItemCount() - 1 ? View.INVISIBLE : View.VISIBLE);

        holder.cbStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
            goal.setCompleted(isChecked);
            listener.onGoalCheckChanged(goal);
            notifyItemChanged(position); 
        });
        
        // Thêm sự kiện click vào card để mở dialog các bước con
        holder.itemView.setOnClickListener(v -> {
            listener.onGoalClick(goal);
        });
    }

    @Override
    public int getItemCount() {
        return goals.size();
    }

    public void setGoals(List<Goal> goals) {
        this.goals = goals;
        notifyDataSetChanged();
    }

    static class GoalViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvMarkerIcon;
        CheckBox cbStatus;
        View viewTopLine, viewBottomLine;
        MaterialCardView cardMarker;

        public GoalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvGoalTitle);
            tvMarkerIcon = itemView.findViewById(R.id.tvMarkerIcon);
            cbStatus = itemView.findViewById(R.id.cbGoalStatus);
            viewTopLine = itemView.findViewById(R.id.viewTopLine);
            viewBottomLine = itemView.findViewById(R.id.viewBottomLine);
            cardMarker = itemView.findViewById(R.id.cardMarker);
        }
    }
}
