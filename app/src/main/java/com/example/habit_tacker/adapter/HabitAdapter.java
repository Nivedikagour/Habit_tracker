package com.example.habit_tacker.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.example.habit_tacker.R;
import com.example.habit_tacker.databinding.ItemHabitBinding;
import com.example.habit_tacker.model.Habit;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.HabitViewHolder> {

    private List<Habit> habits = new ArrayList<>();
    private OnHabitClickListener listener;

    public interface OnHabitClickListener {
        void onHabitCheckChanged(Habit habit);
    }

    public void setOnHabitClickListener(OnHabitClickListener listener) {
        this.listener = listener;
    }

    public void setHabits(List<Habit> habits) {
        this.habits = habits;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HabitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHabitBinding binding = ItemHabitBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new HabitViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HabitViewHolder holder, int position) {
        Habit habit = habits.get(position);
        holder.binding.tvHabitName.setText(habit.getName());
        holder.binding.tvHabitType.setText(habit.getType() + " Habit");
        holder.binding.tvStreakCount.setText("🔥 " + habit.getStreak());

        // Visual separation
        if ("Good".equals(habit.getType())) {
            holder.binding.tvHabitType.setTextColor(holder.itemView.getContext().getColor(R.color.score_green));
            holder.binding.habitIndicator.setBackgroundColor(holder.itemView.getContext().getColor(R.color.score_green));
            holder.binding.numericProgress.setIndicatorColor(holder.itemView.getContext().getColor(R.color.score_green));
        } else {
            holder.binding.tvHabitType.setTextColor(holder.itemView.getContext().getColor(R.color.score_red));
            holder.binding.habitIndicator.setBackgroundColor(holder.itemView.getContext().getColor(R.color.score_red));
            holder.binding.numericProgress.setIndicatorColor(holder.itemView.getContext().getColor(R.color.score_red));
        }

        // Show creation date on long click or click
        holder.itemView.setOnClickListener(v -> {
            showDetailDialog(holder.itemView.getContext(), habit);
        });

        // Handle numeric tracking vs checkbox tracking
        if (habit.getTargetValue() > 0) {
            holder.binding.layoutCheckboxTracking.setVisibility(View.GONE);
            holder.binding.layoutNumericTracking.setVisibility(View.VISIBLE);
            
            holder.binding.tvNumericValue.setText((int)habit.getCurrentValue() + "/" + (int)habit.getTargetValue());
            int progress = (int) ((habit.getCurrentValue() / habit.getTargetValue()) * 100);
            holder.binding.numericProgress.setProgress(progress, true);
        } else {
            holder.binding.layoutCheckboxTracking.setVisibility(View.VISIBLE);
            holder.binding.layoutNumericTracking.setVisibility(View.GONE);
            
            holder.binding.cbMorning.setVisibility(habit.isMorning() ? View.VISIBLE : View.GONE);
            holder.binding.cbNight.setVisibility(habit.isNight() ? View.VISIBLE : View.GONE);
            
            holder.binding.cbMorning.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (buttonView.isPressed() && listener != null) {
                    listener.onHabitCheckChanged(habit);
                }
            });
            holder.binding.cbNight.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (buttonView.isPressed() && listener != null) {
                    listener.onHabitCheckChanged(habit);
                }
            });
        }
    }

    private void showDetailDialog(android.content.Context context, Habit habit) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
        String dateString = sdf.format(new Date(habit.getCreatedAt()));

        new AlertDialog.Builder(context, R.style.Theme_HabitTracker)
                .setTitle(habit.getName())
                .setMessage("Type: " + habit.getType() + " Habit\n" +
                           "Added on: " + dateString + "\n\n" +
                           "Notes: " + (habit.getNotes().isEmpty() ? "No notes" : habit.getNotes()))
                .setPositiveButton("Close", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return habits.size();
    }

    static class HabitViewHolder extends RecyclerView.ViewHolder {
        ItemHabitBinding binding;
        public HabitViewHolder(ItemHabitBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}