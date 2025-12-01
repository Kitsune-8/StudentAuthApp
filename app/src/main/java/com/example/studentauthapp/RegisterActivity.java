package com.example.studentauthapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Активность для регистрации нового пользователя.
 * Предоставляет форму сбора данных и создание учетной записи в Firebase.
 * Сохраняет данные пользователя как в Authentication, так и в Realtime Database.
 */
public class RegisterActivity extends AppCompatActivity {

    // Поля ввода для данных регистрации
    private TextInputEditText etName, etEmail, etPassword;
    private Button btnRegister;
    private ProgressBar progressBar;
    private TextView tvLogin;

    // Firebase компоненты
    private FirebaseAuth mAuth;        // Для создания учетной записи
    private DatabaseReference mDatabase; // Для сохранения дополнительных данных

    /**
     * Инициализация активности при создании.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();          // Инициализация аутентификации
        mDatabase = FirebaseDatabase.getInstance().getReference(); // Инициализация базы данных

        initViews();           // Настройка UI элементов
        setupClickListeners(); // Настройка обработчиков нажатий
    }

    /**
     * Инициализация всех UI элементов из макета.
     */
    private void initViews() {
        etName = findViewById(R.id.etName);           // Поле для имени
        etEmail = findViewById(R.id.etEmail);         // Поле для email
        etPassword = findViewById(R.id.etPassword);   // Поле для пароля
        btnRegister = findViewById(R.id.btnRegister); // Кнопка регистрации
        progressBar = findViewById(R.id.progressBar); // Индикатор загрузки
        tvLogin = findViewById(R.id.tvLogin);         // Ссылка на вход
    }

    /**
     * Настройка обработчиков нажатий для интерактивных элементов.
     */
    private void setupClickListeners() {
        btnRegister.setOnClickListener(v -> attemptRegistration()); // Обработчик регистрации
        tvLogin.setOnClickListener(v -> navigateToLogin());         // Обработчик перехода ко входу
    }

    //Попытка регистрации нового пользователя.
    private void attemptRegistration() {
        // Получение и очистка введенных данных
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Валидация имени
        if (name.isEmpty()) {
            etName.setError("Введите имя");
            etName.requestFocus();
            return;
        }

        // Валидация email
        if (email.isEmpty()) {
            etEmail.setError("Введите email");
            etEmail.requestFocus();
            return;
        }

        // Валидация пароля
        if (password.isEmpty()) {
            etPassword.setError("Введите пароль");
            etPassword.requestFocus();
            return;
        }

        // Проверка минимальной длины пароля
        if (password.length() < 6) {
            etPassword.setError("Пароль должен содержать минимум 6 символов");
            etPassword.requestFocus();
            return;
        }

        showProgress(true); // Показать индикатор загрузки

        // Создание пользователя
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = mAuth.getCurrentUser();
                        // Сохранение дополнительных данных в базу
                        saveUserToDatabase(firebaseUser.getUid(), name, email);
                    } else {
                        showProgress(false);
                        // Обработка ошибок создания пользователя
                        showMessage("Ошибка регистрации: " + task.getException().getMessage());
                    }
                });
    }

    /**
     * Сохранение данных пользователя в Firebase Realtime Database.
     * Создает структуру с основной информацией о пользователе.
     * @param userId уникальный идентификатор созданного пользователя
     * @param name имя пользователя
     * @param email электронная почта пользователя
     */
    private void saveUserToDatabase(String userId, String name, String email) {
        // Создание структуры данных для хранения
        Map<String, Object> user = new HashMap<>();
        user.put("name", name); // Имя пользователя
        user.put("email", email); // Email пользователя
        // Форматирование текущей даты для записи
        user.put("registrationDate", new SimpleDateFormat("dd-MM-yyyy HH:mm:ss",
                Locale.getDefault()).format(new Date()));

        // Сохранение данных в базу
        mDatabase.child("users").child(userId).setValue(user)
                .addOnCompleteListener(task -> {
                    showProgress(false); // Скрыть индикатор загрузки

                    if (task.isSuccessful()) {
                        showMessage("Регистрация успешна!"); // Уведомление об успехе
                        navigateToMain(); // Переход на главный экран
                    } else {
                        // Обработка ошибок сохранения данных
                        showMessage("Ошибка сохранения данных: " +
                                task.getException().getMessage());
                    }
                });
    }

    //Переход на экран входа в систему.
    private void navigateToLogin() {
        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
        startActivity(intent);
        finish(); // Завершение текущей активности
    }

    //Переход на главный экран после успешной регистрации.
    private void navigateToMain() {
        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
        // Очистка стека активностей
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish(); // Завершение текущей активности
    }

    //Управление видимостью индикатора загрузки.
    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!show); // Блокировка кнопки во время загрузки
    }

    //Отображение всплывающего сообщения пользователю.
    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}