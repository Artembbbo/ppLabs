package org.example;

import java.util.Date;

public class AssemblyDirector {
    public void constructCompactModel(DishwasherBuilder builder, int id, String brand, String model, double price) {
        builder.reset();
        builder.setBaseInfo(id, brand, model);
        builder.setInstallationType("Компактная");
        builder.setCapacitySets(6);
        builder.setEnergyClass("A+");
        builder.setWaterConsumption(6.5);
        builder.setReleaseDate(new Date());
        builder.setPrice(price);
    }

    public void constructBuiltInFullSizeModel(DishwasherBuilder builder, int id, String brand, String model, double price) {
        builder.reset();
        builder.setBaseInfo(id, brand, model);
        builder.setInstallationType("Встраиваемая");
        builder.setCapacitySets(14);
        builder.setEnergyClass("A+++");
        builder.setWaterConsumption(9.5);
        builder.setReleaseDate(new Date());
        builder.setPrice(price);
    }
}
