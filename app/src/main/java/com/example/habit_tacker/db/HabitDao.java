package com.example.habit_tacker.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.habit_tacker.model.Habit;
import java.util.List;

@Dao
public interface HabitDao {
    @Insert
    void insert(Habit habit);

    @Update
    void update(Habit habit);

    @Delete
    void delete(Habit habit);

    @Query("SELECT * FROM habits WHERE userId = :userId ORDER BY id DESC")
    LiveData<List<Habit>> getAllHabits(int userId);

    @Query("SELECT * FROM habits WHERE userId = :userId AND type = :type")
    LiveData<List<Habit>> getHabitsByType(int userId, String type);
}