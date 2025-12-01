package com.example.studentauthapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * Главная активность приложения после успешной аутентификации.
 * Отображает информацию о пользователе и предоставляет возможность выхода из системы.
 */
public class MainActivity extends AppCompatActivity {

    // UI элементы для отображения данных пользователя
    private TextView tvUserName, tvUserEmail, tvRegistrationDate;
    private Button btnLogout;
    private ProgressBar progressBar;

    // Firebase компоненты
    private FirebaseAuth mAuth;        // Для управления аутентификацией
    private DatabaseReference mDatabase; // Для работы с базой данных

    /**
     * Инициализация активности при создании.
     * Настраивает Firebase, инициализирует UI элементы и проверяет аутентификацию пользователя.
     *
     * @param savedInstanceState сохраненное состояние активности
     */
   @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Получение экземпляров Firebase компонентов
        mAuth = FirebaseAuth.getInstance();          // Инициализация Firebase Authentication
        mDatabase = FirebaseDatabase.getInstance().getReference(); // Инициализация базы данных

        initViews();              // Инициализация UI элементов
        setupClickListeners();    // Настройка обработчиков нажатий
        checkAuthentication();    // Проверка состояния аутентификации
    }

    /**
     * Инициализация всех UI элементов из макета.
     * Привязывает переменные к соответствующим элементам в layout-файле.
     */
    private void initViews() {
        tvUserName = findViewById(R.id.tvUserName);           // Текст для отображения имени
        tvUserEmail = findViewById(R.id.tvUserEmail);         // Текст для отображения email
        tvRegistrationDate = findViewById(R.id.tvRegistrationDate); // Текст для даты регистрации
        btnLogout = findViewById(R.id.btnLogout);             // Кнопка выхода из системы
        progressBar = findViewById(R.id.progressBar);         // Индикатор загрузки
    }

    /**
     * Настройка обработчиков нажатий для интерактивных элементов.
     * Определяет действия при взаимодействии пользователя с UI.
     */
    private void setupClickListeners() {
        // Обработчик нажатия на кнопку выхода
        btnLogout.setOnClickListener(v -> logoutUser());
    }

    /**
     * Проверка состояния аутентификации пользователя.
     * Если пользователь не аутентифицирован, происходит переход на экран входа.
     * Если аутентифицирован - загружаются его данные.
     */
    private void checkAuthentication() {
        FirebaseUser currentUser = mAuth.getCurrentUser(); // Получение текущего пользователя

        if (currentUser == null) {
            navigateToLogin(); // Переход на экран входа при отсутствии аутентификации
        } else {
            loadUserData(currentUser.getUid()); // Загрузка данных пользователя по его ID
        }
    }

    /**
     * Загрузка данных пользователя из Firebase Realtime Database.
     * Использует ValueEventListener для получения данных в реальном времени.
     *
     * @param userId уникальный идентификатор пользователя из Firebase Authentication
     */
    private void loadUserData(String userId) {
        showProgress(true); // Показать индикатор загрузки

        // Создание слушателя для получения данных из базы
        mDatabase.child("users").child(userId).addValueEventListener(new ValueEventListener() {
            /**
             * Вызывается при изменении данных в указанном узле базы данных.
             * Обрабатывает полученные данные и отображает информацию о пользователе.
             * @param dataSnapshot снимок данных из базы
             */
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                showProgress(false); // Скрыть индикатор загрузки

                if (dataSnapshot.exists()) {
                    // Извлечение данных из DataSnapshot
                    String name = getStringValue(dataSnapshot, "name");
                    String email = getStringValue(dataSnapshot, "email");
                    String registrationDate = getStringValue(dataSnapshot, "registrationDate");

                    // Проверка полноты полученных данных
                    if (name != null && !name.isEmpty() && email != null && !email.isEmpty()) {
                        displayUserInfo(name, email, registrationDate); // Отображение данных
                    } else {
                        createUserDataFromAuth(userId); // Создание данных при их неполноте
                    }
                } else {
                    createUserDataFromAuth(userId); // Создание данных при их отсутствии
                }
            }

            /**
             * Вызывается при отмене операции чтения из базы данных.
             * Обрабатывает ошибки подключения или недостатка прав доступа.
             * @param databaseError объект ошибки базы данных
             */
            @Override
            public void onCancelled(DatabaseError databaseError) {
                showProgress(false); // Скрыть индикатор загрузки
                showMessage("Ошибка загрузки данных"); // Показать сообщение об ошибке
                // Создание данных на основе информации из Authentication
                createUserDataFromAuth(mAuth.getCurrentUser().getUid());
            }
        });
    }

    /**
     * Извлечение строкового значения из DataSnapshot по указанному ключу.
     * Вспомогательный метод для безопасного получения данных.
     *
     * @param dataSnapshot снимок данных из базы
     * @param key ключ для извлечения значения
     * @id739365412 (@return) строковое значение или null при отсутствии
     */
    private String getStringValue(DataSnapshot dataSnapshot, String key) {
        if (dataSnapshot.hasChild(key)) {
            Object value = dataSnapshot.child(key).getValue();
            return value != null ? value.toString() : null;
        }
        return null;
    }
    /**
     * Создание данных пользователя на основе информации из Firebase Authentication.
     * Используется при отсутствии данных в Realtime Database.
     *
     * @param userId уникальный идентификатор пользователя
     */
    private void createUserDataFromAuth(String userId) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String email = currentUser.getEmail();           // Email из Authentication
            String name = currentUser.getDisplayName();      // Имя из профиля

            // Генерация имени при его отсутствии в профиле
            if (name == null || name.isEmpty()) {
                name = email != null ? email.split("@")[0] : "Пользователь";
            }

            String registrationDate = "Сегодня"; // Установка текущей даты

            displayUserInfo(name, email, registrationDate); // Отображение данных
            saveUserToDatabase(userId, name, email, registrationDate); // Сохранение в базу
        }
    }

    /**
     * Сохранение данных пользователя в Firebase Realtime Database.
     * Создает структуру данных для последующего использования.
     * @param userId уникальный идентификатор пользователя
     * @param name имя пользователя
     * @param email электронная почта пользователя
     * @param registrationDate дата регистрации
     */
    private void saveUserToDatabase(String userId, String name, String email, String registrationDate) {
        // Сохранение данных в иерархической структуре базы
        mDatabase.child("users").child(userId).child("name").setValue(name);
        mDatabase.child("users").child(userId).child("email").setValue(email);
        mDatabase.child("users").child(userId).child("registrationDate").setValue(registrationDate);
    }
    /**
     * Отображение информации о пользователе в UI.
     * Выполняется в основном потоке для безопасного обновления интерфейса.
     *
     * @param name имя пользователя
     * @param email электронная почта пользователя
     * @param registrationDate дата регистрации
     */
    private void displayUserInfo(String name, String email, String registrationDate) {
        runOnUiThread(() -> {
            tvUserName.setText("Имя: " + (name != null ? name : "Не указано"));
            tvUserEmail.setText("Email: " + (email != null ? email : "Не указано"));
            tvRegistrationDate.setText("Дата регистрации: " +
                    (registrationDate != null ? registrationDate : "Не указана"));
        });
    }

    /**
     * Выход пользователя из системы.
     * Выполняет очистку сессии Firebase и переход на экран входа.
     */
    private void logoutUser() {
        mAuth.signOut(); // Завершение сессии Firebase Authentication
        showMessage("Вы вышли из системы"); // Уведомление пользователя

        // Создание Intent для перехода на экран входа
        Intent intent = new Intent(this, LoginActivity.class);
        // Очистка стека активностей для предотвращения возврата
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent); // Запуск активности входа
        finish(); // Завершение текущей активности
    }

    /**
     * Переход на экран входа в систему.
     * Используется при отсутствии аутентификации.
     */
    private void navigateToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish(); // Завершение текущей активности
    }

    /**
     * Управление видимостью индикатора загрузки.
     *
     * @param show true - показать индикатор, false - скрыть
     */
    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnLogout.setEnabled(!show); // Блокировка кнопки выхода во время загрузки
    }

    /**
     * Отображение всплывающего сообщения пользователю.
     *
     * @param message текст сообщения для отображения
     */
    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}