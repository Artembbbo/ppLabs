package org.example;

import java.util.Date;

public class StandardDishwasherBuilder implements DishwasherBuilder {
    private int id;
    private String brand;
    private String model;
    private String installationType;
    private int capacitySets;
    private String energyClass;
    private double waterConsumption;
    private Date releaseDate;
    private double price;

    public StandardDishwasherBuilder() {
        reset();
    }

    @Override
    public void reset() {
        this.id = 0;
        this.brand = "";
        this.model = "";
        this.installationType = "Отдельностоящая";
        this.capacitySets = 0;
        this.energyClass = "A";
        this.waterConsumption = 0.0;
        this.releaseDate = new Date();
        this.price = 0.0;
    }

    @Override
    public void setBaseInfo(int id, String brand, String model) {
        this.id = id;
        this.brand = brand;
        this.model = model;
    }

    @Override
    public void setInstallationType(String installationType) {
        this.installationType = installationType;
    }

    @Override
    public void setCapacitySets(int capacitySets) {
        this.capacitySets = capacitySets;
    }

    @Override
    public void setEnergyClass(String energyClass) {
        this.energyClass = energyClass;
    }

    @Override
    public void setWaterConsumption(double waterConsumption) {
        this.waterConsumption = waterConsumption;
    }

    @Override
    public void setReleaseDate(Date releaseDate) {
        this.releaseDate = releaseDate;
    }

    @Override
    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public Dishwasher getResult() {
        Dishwasher product = new Dishwasher(
                id, brand, model, installationType,
                capacitySets, energyClass, waterConsumption,
                releaseDate, price
        );
        reset();
        return product;
    }
}
