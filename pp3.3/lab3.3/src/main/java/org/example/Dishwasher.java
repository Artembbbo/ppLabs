package org.example;

import java.util.Date;

public class Dishwasher extends AbstractAppliance {
    private String installationType;
    private int capacitySets;
    private String energyClass;
    private double waterConsumption;

    public Dishwasher() {
        super();
    }

    public Dishwasher(int id, String brand, String model, String installationType,
                      int capacitySets, String energyClass, double waterConsumption,
                      Date releaseDate, double price) {
        super(id, brand, model, releaseDate, price);
        this.installationType = installationType;
        this.capacitySets = capacitySets;
        this.energyClass = energyClass;
        this.waterConsumption = waterConsumption;
    }

    @Override
    public String getCategory() {
        return "Посудомоечная машина";
    }

    public String getInstallationType() { return installationType; }
    public void setInstallationType(String installationType) { this.installationType = installationType; }

    public int getCapacitySets() { return capacitySets; }
    public void setCapacitySets(int capacitySets) { this.capacitySets = capacitySets; }

    public String getEnergyClass() { return energyClass; }
    public void setEnergyClass(String energyClass) { this.energyClass = energyClass; }

    public double getWaterConsumption() { return waterConsumption; }
    public void setWaterConsumption(double waterConsumption) { this.waterConsumption = waterConsumption; }

    public String toFileFormat() {
        return String.format("%d;%s;%s;%s;%d;%s;%.1f;%s;%.2f",
                id, brand, model, installationType, capacitySets,
                energyClass, waterConsumption, getFormattedDate(), price);
    }

    @Override
    public String toString() {
        return String.format("ID: %d | %s %s | Тип: %s | Комплектов: %d | Класс: %s | Вода: %.1f л | Дата: %s | Цена: %.2f руб.",
                id, brand, model, installationType, capacitySets, energyClass, waterConsumption, getFormattedDate(), price);
    }
}
