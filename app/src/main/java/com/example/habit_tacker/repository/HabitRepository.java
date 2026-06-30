package com.example.habit_tacker.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.habit_tacker.db.AppDatabase;
import com.example.habit_tacker.db.HabitDao;
import com.example.habit_tacker.model.Habit;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HabitRepository {
    private final HabitDao habitDao;
    private final ExecutorService executorService;

    public HabitRepository(Application application) {
        AppDatabase db = AppDatabase.getInstance(application);
        habitDao = db.habitDao();
        executorService = Executors.newFixedThreadPool(2);
    }

    public LiveData<List<Habit>> getAllHabits(int userId) {
        return habitDao.getAllHabits(userId);
    }

    public void insert(Habit habit) {
        executorService.execute(() -> habitDao.insert(habit));
    }

    public void update(Habit habit) {
        executorService.execute(() -> habitDao.update(habit));
    }

    public void delete(Habit habit) {
        executorService.execute(() -> habitDao.delete(habit));
    }
}