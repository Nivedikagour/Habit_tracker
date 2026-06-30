package com.example.habit_tacker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.habit_tacker.databinding.ActivityLoginBinding;
import com.example.habit_tacker.db.AppDatabase;
import com.example.habit_tacker.model.User;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if user is already logged in
        SharedPreferences sharedPref = getSharedPreferences("HabitTrackerPrefs", Context.MODE_PRIVATE);
        if (sharedPref.getInt("user_id", -1) != -1) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnLogin.setOnClickListener(v -> {
            String username = binding.etUsername.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Executors.newSingleThreadExecutor().execute(() -> {
                AppDatabase db = AppDatabase.getInstance(this);
                User user = db.userDao().findByUsername(username);

                if (user == null) {
                    // Sign up new user
                    user = new User(username, password);
                    db.userDao().insert(user);
                    user = db.userDao().findByUsername(username); // get generated ID
                }

                if (user.getPassword().equals(password)) {
                    // Login Success
                    SharedPreferences.Editor editor = sharedPref.edit();
                    editor.putInt("user_id", user.getId());
                    editor.putString("user_name", user.getUsername());
                    editor.apply();

                    runOnUiThread(() -> {
                        startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
                        finish();
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(this, "Incorrect password", Toast.LENGTH_SHORT).show());
                }
            });
        });
    }
}