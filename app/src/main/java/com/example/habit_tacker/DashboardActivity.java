package com.example.habit_tacker;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import com.example.habit_tacker.api.QuoteApi;
import com.example.habit_tacker.api.QuoteResponse;
import com.example.habit_tacker.databinding.ActivityDashboardBinding;
import com.example.habit_tacker.databinding.DialogAddHabitBinding;
import com.example.habit_tacker.model.Habit;
import com.example.habit_tacker.receiver.ReminderReceiver;
import com.example.habit_tacker.viewmodel.HabitViewModel;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class DashboardActivity extends AppCompatActivity {

    private ActivityDashboardBinding binding;
    private HabitViewModel viewModel;
    private int userId;
    private String selectedTime = "08:00";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SharedPreferences sharedPref = getSharedPreferences("HabitTrackerPrefs", Context.MODE_PRIVATE);
        userId = sharedPref.getInt("user_id", -1);

        if (userId == -1) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        viewModel = new ViewModelProvider(this).get(HabitViewModel.class);

        checkNotificationPermission();
        setupUI();
        fetchQuote();
        observeHabits();

        binding.swipeRefresh.setOnRefreshListener(() -> {
            fetchQuote();
            binding.swipeRefresh.setRefreshing(false);
        });

        binding.fabAddHabit.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            showAddHabitDialog(true);
        });

        binding.btnQuickAddGood.setOnClickListener(v -> showAddHabitDialog(true));
        binding.btnQuickAddBad.setOnClickListener(v -> showAddHabitDialog(false));

        binding.btnViewAnalytics.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, TableAnalyticsActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        binding.switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            AppCompatDelegate.setDefaultNightMode(isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        binding.btnLogout.setOnClickListener(v -> {
            SharedPreferences.Editor editor = sharedPref.edit();
            editor.clear();
            editor.apply();
            startActivity(new Intent(DashboardActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityResultLauncher<String> requestPermissionLauncher =
                        registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                            if (!isGranted) Toast.makeText(this, "Notifications disabled", Toast.LENGTH_SHORT).show();
                        });
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void setupUI() {
        SharedPreferences sharedPref = getSharedPreferences("HabitTrackerPrefs", Context.MODE_PRIVATE);
        String userName = sharedPref.getString("user_name", "User");
        binding.tvGreeting.setText("Good Morning, " + userName);

        String currentDate = new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(new Date());
        binding.tvDate.setText(currentDate);
        binding.switchDarkMode.setChecked(AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES);
    }

    private void fetchQuote() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.quotable.io/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        QuoteApi quoteApi = retrofit.create(QuoteApi.class);
        quoteApi.getRandomQuote().enqueue(new Callback<QuoteResponse>() {
            @Override
            public void onResponse(Call<QuoteResponse> call, Response<QuoteResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    binding.tvQuote.setText("\"" + response.body().getContent() + "\"");
                    binding.tvAuthor.setText("- " + response.body().getAuthor());
                }
            }
            @Override
            public void onFailure(Call<QuoteResponse> call, Throwable t) {
                binding.tvQuote.setText("Discipline is the bridge between goals and accomplishment.");
            }
        });
    }

    private void observeHabits() {
        viewModel.getAllHabits(userId).observe(this, habits -> {
            updateAnalytics(habits);
            updateStreak(habits);
        });
    }

    private void updateAnalytics(List<Habit> habits) {
        int gC = 0, gS = 0, bC = 0, bS = 0;
        for (Habit h : habits) {
            if ("Good".equals(h.getType())) { gC++; if (h.getStreak() > 0) gS++; }
            else { bC++; if (h.getStreak() > 0) bS++; }
        }
        int gp = gC == 0 ? 0 : (gS * 100 / gC);
        int bp = bC == 0 ? 0 : (bS * 100 / bC);
        binding.progressGood.setProgress(gp, true);
        binding.tvGoodScore.setText(gp + "%");
        binding.progressBad.setProgress(bp, true);
        binding.tvBadScore.setText(bp + "%");
        binding.linearProgressGood.setProgress(gp, true);
        binding.linearProgressBad.setProgress(bp, true);
        binding.tvImprovement.setText("Discipline score improved by " + (gp - (bp / 2)) + "% this week.");
    }

    private void updateStreak(List<Habit> habits) {
        int max = 0;
        for (Habit h : habits) if (h.getStreak() > max) max = h.getStreak();
        binding.tvStreak.setText("🔥 " + max + " Day Streak Maintained");
    }

    private void showAddHabitDialog(boolean isGoodDefault) {
        DialogAddHabitBinding d = DialogAddHabitBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new AlertDialog.Builder(this, R.style.Theme_HabitTracker).setView(d.getRoot()).create();
        if (isGoodDefault) d.btnGood.setChecked(true); else d.btnBad.setChecked(true);

        selectedTime = "08:00"; // Default

        d.btnPickTime.setOnClickListener(v -> {
            Calendar mcurrentTime = Calendar.getInstance();
            int hour = mcurrentTime.get(Calendar.HOUR_OF_DAY);
            int minute = mcurrentTime.get(Calendar.MINUTE);
            TimePickerDialog mTimePicker;
            mTimePicker = new TimePickerDialog(DashboardActivity.this, (timePicker, selectedHour, selectedMinute) -> {
                selectedTime = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute);
                String amPm = selectedHour < 12 ? "AM" : "PM";
                int displayHour = selectedHour > 12 ? selectedHour - 12 : (selectedHour == 0 ? 12 : selectedHour);
                d.tvReminderTime.setText("Reminder: " + String.format(Locale.getDefault(), "%02d:%02d %s", displayHour, selectedMinute, amPm));
            }, hour, minute, false);
            mTimePicker.setTitle("Select Reminder Time");
            mTimePicker.show();
        });

        d.btnSaveHabit.setOnClickListener(v -> {
            String name = d.etHabitName.getText().toString().trim();
            if (name.isEmpty()) return;
            String type = d.btnGood.isChecked() ? "Good" : "Bad";
            Habit h = new Habit(userId, name, type, "Daily", selectedTime, d.cbMorning.isChecked(), d.cbNight.isChecked(), d.etNotes.getText().toString());
            String target = d.etTargetValue.getText().toString();
            if (!target.isEmpty()) h.setTargetValue(Float.parseFloat(target));
            viewModel.insert(h);
            scheduleReminder(h);
            dialog.dismiss();
        });
        dialog.show();
    }

    private void scheduleReminder(Habit h) {
        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent i = new Intent(this, ReminderReceiver.class);
        i.putExtra("habit_name", h.getName());
        PendingIntent pi = PendingIntent.getBroadcast(this, (int)System.currentTimeMillis(), i, PendingIntent.FLAG_IMMUTABLE);
        
        String[] timeParts = h.getReminderTime().split(":");
        int hour = Integer.parseInt(timeParts[0]);
        int minute = Integer.parseInt(timeParts[1]);

        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, hour);
        c.set(Calendar.MINUTE, minute);
        c.set(Calendar.SECOND, 0);

        if (c.before(Calendar.getInstance())) {
            c.add(Calendar.DATE, 1);
        }

        if (am != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (am.canScheduleExactAlarms()) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, c.getTimeInMillis(), pi);
                } else {
                    am.setInexactRepeating(AlarmManager.RTC_WAKEUP, c.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pi);
                }
            } else {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, c.getTimeInMillis(), pi);
            }
        }
    }
}