package com.example.movie_ticket.model;


public class Product {

    private int id;
    private String name;
    private double price;
    private String imagePath;
    private int quantity; // Переименовал stock в quantity для порядка

    public Product(int id, String name, double price, String imagePath, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.imagePath = imagePath;
        this.quantity = quantity; // Теперь данные реально записываются
    }

    public int getId() {
        return id;
    }
    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public String getImagePath() {
        return imagePath;
    }

    public int getQuantity() {
        return quantity;
    }
}