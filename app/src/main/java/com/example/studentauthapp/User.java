package com.example.studentauthapp;
public class User {

    // Основные поля модели
    private String name;
    private String email;
    private String registrationDate;

    //Пустой конструктор (обязателен для Firebase).
    public User() {
    }

    //Конструктор с основными параметрами.
    public User(String name, String email) {
        this.name = name;
        this.email = email;
        // Генерация текущей даты и времени в указанном формате
        this.registrationDate = new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm:ss",
                java.util.Locale.getDefault()).format(new java.util.Date());
    }

    //Полный конструктор со всеми параметрами.
     public User(String name, String email, String registrationDate) {
        this.name = name;
        this.email = email;
        this.registrationDate = registrationDate;
    }
    public String getName() {
        return name;
    }
    public String getEmail() {
        return email;
    }

    public String getRegistrationDate() {
        return registrationDate;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRegistrationDate(String registrationDate) {
        this.registrationDate = registrationDate;
    }
}