package com.example.habit_tacker;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.habit_tacker.adapter.HabitAdapter;
import com.example.habit_tacker.databinding.ActivityTableAnalyticsBinding;
import com.example.habit_tacker.model.Habit;
import com.example.habit_tacker.viewmodel.HabitViewModel;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import java.util.ArrayList;
import java.util.List;

public class TableAnalyticsActivity extends AppCompatActivity {

    private ActivityTableAnalyticsBinding binding;
    private HabitViewModel viewModel;
    private HabitAdapter goodAdapter;
    private HabitAdapter badAdapter;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTableAnalyticsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Get actual logged-in user ID
        SharedPreferences sharedPref = getSharedPreferences("HabitTrackerPrefs", Context.MODE_PRIVATE);
        userId = sharedPref.getInt("user_id", -1);

        viewModel = new ViewModelProvider(this).get(HabitViewModel.class);

        setupToolbar();
        setupRecyclerViews();
        setupCharts();
        observeHabits();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Habit Analytics");
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerViews() {
        goodAdapter = new HabitAdapter();
        binding.rvGoodHabits.setLayoutManager(new LinearLayoutManager(this));
        binding.rvGoodHabits.setAdapter(goodAdapter);

        badAdapter = new HabitAdapter();
        binding.rvBadHabits.setLayoutManager(new LinearLayoutManager(this));
        binding.rvBadHabits.setAdapter(badAdapter);

        HabitAdapter.OnHabitClickListener listener = habit -> {
            habit.setStreak(habit.getStreak() + 1);
            viewModel.update(habit);
            binding.getRoot().performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        };

        goodAdapter.setOnHabitClickListener(listener);
        badAdapter.setOnHabitClickListener(listener);
    }

    private void setupCharts() {
        setupBarChart();
        setupLineChart();
    }

    private void setupBarChart() {
        List<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0, 4));
        entries.add(new BarEntry(1, 7));
        entries.add(new BarEntry(2, 5));
        entries.add(new BarEntry(3, 8));
        entries.add(new BarEntry(4, 6));
        entries.add(new BarEntry(5, 9));
        entries.add(new BarEntry(6, 7));

        BarDataSet dataSet = new BarDataSet(entries, "Weekly Discipline");
        dataSet.setColor(Color.parseColor("#00BCD4"));
        dataSet.setValueTextColor(Color.parseColor("#0D1B2A"));
        dataSet.setValueTextSize(10f);

        BarData barData = new BarData(dataSet);
        binding.barChart.setData(barData);

        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        XAxis xAxis = binding.barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(days));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(Color.parseColor("#0D1B2A"));

        binding.barChart.getAxisLeft().setTextColor(Color.parseColor("#0D1B2A"));
        binding.barChart.getAxisLeft().setDrawGridLines(false);
        binding.barChart.getAxisRight().setEnabled(false);
        binding.barChart.getDescription().setEnabled(false);
        binding.barChart.getLegend().setTextColor(Color.parseColor("#0D1B2A"));
        binding.barChart.animateY(1200);
        binding.barChart.invalidate();
    }

    private void setupLineChart() {
        List<Entry> goodEntries = new ArrayList<>();
        goodEntries.add(new Entry(0, 50));
        goodEntries.add(new Entry(1, 65));
        goodEntries.add(new Entry(2, 60));
        goodEntries.add(new Entry(3, 80));
        goodEntries.add(new Entry(4, 85));
        
        List<Entry> badEntries = new ArrayList<>();
        badEntries.add(new Entry(0, 30));
        badEntries.add(new Entry(1, 20));
        badEntries.add(new Entry(2, 25));
        badEntries.add(new Entry(3, 10));
        badEntries.add(new Entry(4, 5));

        LineDataSet goodSet = new LineDataSet(goodEntries, "Good Habits");
        goodSet.setColor(Color.parseColor("#4CAF50"));
        goodSet.setCircleColor(Color.parseColor("#4CAF50"));
        goodSet.setLineWidth(3f);
        goodSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineDataSet badSet = new LineDataSet(badEntries, "Bad Habits");
        badSet.setColor(Color.parseColor("#F44336"));
        badSet.setCircleColor(Color.parseColor("#F44336"));
        badSet.setLineWidth(3f);
        badSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);

        LineData lineData = new LineData(goodSet, badSet);
        binding.lineChart.setData(lineData);
        
        XAxis xAxis = binding.lineChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(Color.parseColor("#0D1B2A"));

        binding.lineChart.getAxisLeft().setDrawGridLines(false);
        binding.lineChart.getAxisRight().setEnabled(false);
        binding.lineChart.getDescription().setEnabled(false);
        binding.lineChart.getLegend().setTextColor(Color.parseColor("#0D1B2A"));
        binding.lineChart.animateX(1500);
        binding.lineChart.invalidate();
    }

    private void observeHabits() {
        viewModel.getAllHabits(userId).observe(this, habits -> {
            if (habits == null || habits.isEmpty()) {
                binding.emptyState.setVisibility(View.VISIBLE);
                binding.rvGoodHabits.setVisibility(View.GONE);
                binding.rvBadHabits.setVisibility(View.GONE);
                binding.tvGoodHeader.setVisibility(View.GONE);
                binding.tvBadHeader.setVisibility(View.GONE);
            } else {
                binding.emptyState.setVisibility(View.GONE);
                
                List<Habit> goodHabits = new ArrayList<>();
                List<Habit> badHabits = new ArrayList<>();
                for (Habit h : habits) {
                    if ("Good".equals(h.getType())) goodHabits.add(h);
                    else badHabits.add(h);
                }

                if (goodHabits.isEmpty()) {
                    binding.rvGoodHabits.setVisibility(View.GONE);
                    binding.tvGoodHeader.setVisibility(View.GONE);
                } else {
                    binding.rvGoodHabits.setVisibility(View.VISIBLE);
                    binding.tvGoodHeader.setVisibility(View.VISIBLE);
                    goodAdapter.setHabits(goodHabits);
                }

                if (badHabits.isEmpty()) {
                    binding.rvBadHabits.setVisibility(View.GONE);
                    binding.tvBadHeader.setVisibility(View.GONE);
                } else {
                    binding.rvBadHabits.setVisibility(View.VISIBLE);
                    binding.tvBadHeader.setVisibility(View.VISIBLE);
                    badAdapter.setHabits(badHabits);
                }
            }
        });
    }
}