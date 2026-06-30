package com.example.habit_tacker.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.habit_tacker.model.Habit;
import com.example.habit_tacker.repository.HabitRepository;
import java.util.List;

public class HabitViewModel extends AndroidViewModel {
    private final HabitRepository repository;

    public HabitViewModel(@NonNull Application application) {
        super(application);
        repository = new HabitRepository(application);
    }

    public LiveData<List<Habit>> getAllHabits(int userId) {
        return repository.getAllHabits(userId);
    }

    public void insert(Habit habit) {
        repository.insert(habit);
    }

    public void update(Habit habit) {
        repository.update(habit);
    }

    public void delete(Habit habit) {
        repository.delete(habit);
    }
}