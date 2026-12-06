package com.steamclone.model;

public class Game {
    private int id;
    private String title;
    private String description;
    private double price;
    private int discount;
    private String imageUrl;
    private String developer;
    private String releaseDate;
    private int categoryId;
    private String categoryName;
    private int positiveReviews;
    private int totalReviews;

    public Game() {}

    public double getFinalPrice() {
        if (discount <= 0) return price;
        return Math.round((price * (100 - discount) / 100.0) * 100.0) / 100.0;
    }

    public String getRatingLabel() {
        if (totalReviews == 0) return "Chưa có đánh giá";
        double ratio = (double) positiveReviews / totalReviews;
        if (ratio >= 0.8) return "Cực kỳ tích cực (" + positiveReviews + ")";
        if (ratio >= 0.5) return "Rất tích cực (" + positiveReviews + ")";
        return "Trái chiều (" + positiveReviews + "/" + totalReviews + ")";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getDiscount() { return discount; }
    public void setDiscount(int discount) { this.discount = discount; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getDeveloper() { return developer; }
    public void setDeveloper(String developer) { this.developer = developer; }
    public String getReleaseDate() { return releaseDate; }
    public void setReleaseDate(String releaseDate) { this.releaseDate = releaseDate; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public int getPositiveReviews() { return positiveReviews; }
    public void setPositiveReviews(int positiveReviews) { this.positiveReviews = positiveReviews; }
    public int getTotalReviews() { return totalReviews; }
    public void setTotalReviews(int totalReviews) { this.totalReviews = totalReviews; }
}