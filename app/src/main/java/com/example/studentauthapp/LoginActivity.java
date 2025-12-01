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

/**
 * Активность для входа пользователя в систему.
 * Предоставляет форму аутентификации с валидацией вводимых данных.
 * Использует Firebase Authentication для проверки учетных данных.
 */
public class LoginActivity extends AppCompatActivity {

    // Поля ввода для учетных данных
    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private ProgressBar progressBar;
    private TextView tvRegister;

    private FirebaseAuth mAuth; // Компонент аутентификации Firebase

    /**
     * Инициализация активности при создании.
     * Настраивает Firebase и UI элементы для входа.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance(); // Инициализация Firebase Authentication

        initViews();           // Настройка UI элементов
        setupClickListeners(); // Настройка обработчиков нажатий
    }

    /**
     * Инициализация всех UI элементов из макета.
     */
    private void initViews() {
        etEmail = findViewById(R.id.etEmail);         // Поле для ввода email
        etPassword = findViewById(R.id.etPassword);   // Поле для ввода пароля
        btnLogin = findViewById(R.id.btnLogin);       // Кнопка входа
        progressBar = findViewById(R.id.progressBar); // Индикатор загрузки
        tvRegister = findViewById(R.id.tvRegister);   // Ссылка на регистрацию
    }

    /**
     * Настройка обработчиков нажатий для интерактивных элементов.
     */
    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> attemptLogin());      // Обработчик входа
        tvRegister.setOnClickListener(v -> navigateToRegister()); // Обработчик перехода к регистрации
    }

    /**
     * Попытка входа пользователя в систему.
     * Выполняет валидацию введенных данных и аутентификацию через Firebase.
     */
    private void attemptLogin() {
        // Получение и очистка введенных данных
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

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

        // Аутентификация через Firebase
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    showProgress(false); // Скрыть индикатор загрузки

                    if (task.isSuccessful()) {
                        showMessage("Добро пожаловать!"); // Успешный вход
                        navigateToMain(); // Переход на главный экран
                    } else {
                        // Обработка ошибок аутентификации
                        showMessage("Ошибка входа: " + task.getException().getMessage());
                    }
                });
    }

    /**
     * Переход на экран регистрации нового пользователя.
     */
    private void navigateToRegister() {
        Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
        startActivity(intent);
    }

    /**
     * Переход на главный экран после успешной аутентификации.
     * Очищает стек активностей для предотвращения возврата на экран входа.
     */
    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        // Очистка стека активностей
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish(); // Завершение текущей активности
    }

    /**
     * Управление видимостью индикатора загрузки.
     */
    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!show); // Блокировка кнопки во время загрузки
    }

    /**
     * Отображение всплывающего сообщения пользователю.
     */
    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}