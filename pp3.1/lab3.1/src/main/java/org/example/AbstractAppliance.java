package org.example;

import java.text.SimpleDateFormat;
import java.util.Date;

public abstract class AbstractAppliance {
    protected int id;
    protected String brand;
    protected String model;
    protected Date releaseDate;
    protected double price;

    public AbstractAppliance() {}

    public AbstractAppliance(int id, String brand, String model, Date releaseDate, double price) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.releaseDate = releaseDate;
        this.price = price;
    }

    public abstract String getCategory();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Date getReleaseDate() { return releaseDate; }
    public void setReleaseDate(Date releaseDate) { this.releaseDate = releaseDate; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    protected String getFormattedDate() {
        if (releaseDate == null) return "N/A";
        return new SimpleDateFormat("dd.MM.yyyy").format(releaseDate);
    }
}
