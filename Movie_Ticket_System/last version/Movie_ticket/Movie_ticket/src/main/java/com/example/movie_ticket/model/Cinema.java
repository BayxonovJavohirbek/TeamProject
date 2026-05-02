package com.example.movie_ticket.model;

public class Cinema {
    private int id;
    private String name;
    private String cityName; // Соответствует колонке 'city' в вашей таблице

    // Конструктор для создания (когда только имя)
    public Cinema(int id, String name) {
        this.name = name;
        this.id = id;
    }
    // Конструктор для работы с БД
    public Cinema(int id, String name, String cityName) {
        this.id = id;
        this.name = name;
        this.cityName = cityName;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCityName() { return cityName; }
    public void setCityName(String cityName) { this.cityName = cityName; }

    @Override
    public String toString() {
        return name; // Чтобы в выпадающем списке было название, а не адрес объекта
    }
}