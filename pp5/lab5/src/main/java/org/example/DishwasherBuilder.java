package org.example;

import java.util.Date;

public interface DishwasherBuilder {
    void reset();
    void setBaseInfo(int id, String brand, String model);
    void setInstallationType(String installationType);
    void setCapacitySets(int capacitySets);
    void setEnergyClass(String energyClass);
    void setWaterConsumption(double waterConsumption);
    void setReleaseDate(Date releaseDate);
    void setPrice(double price);
    Dishwasher getResult();
}
