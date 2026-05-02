package com.example.movie_ticket.model;


import java.util.ArrayList;
import java.util.List;
import com.example.movie_ticket.model.Cinema;

public class City {
    private int id;
    private String name;
    private List<Cinema> cinemas;

    // Конструктор для создания нового города (без ID, когда добавляем в БД)
    public City(String name) {
        this.name = name;
        this.cinemas = new ArrayList<>();
    }

    // Конструктор для получения из БД (с ID)
    public City(int id, String name) {
        this.id = id;
        this.name = name;
        this.cinemas = new ArrayList<>();
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<Cinema> getCinemas() { return cinemas; }
    public void addCinema(Cinema cinema) { this.cinemas.add(cinema); }

    @Override
    public String toString() {
        return name; // Нужно для корректного отображения в ComboBox
    }
}