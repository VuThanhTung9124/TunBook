package com.example.myapplication;

public class Book {
    private int id;
    private String title;
    private String author;
    private String category;   // <-- thêm
    private double price;
    private int favorite;      // <-- 0 = không thích, 1 = thích

    public Book() {}

    public Book(int id, String title, String author, String category, double price, int favorite) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
        this.price = price;
        this.favorite = favorite;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getFavorite() { return favorite; }
    public void setFavorite(int favorite) { this.favorite = favorite; }
}
