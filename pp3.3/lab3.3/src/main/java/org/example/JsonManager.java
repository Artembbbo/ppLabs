package org.example;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class JsonManager {
    private final Gson gson;

    public JsonManager() {
        this.gson = new GsonBuilder()
                .setDateFormat("dd.MM.yyyy")
                .setPrettyPrinting()
                .create();
    }

    public void writeToJson(String jsonFilePath, AbstractStorage storage) {
        List<Dishwasher> items = storage.getAllAsList();
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(jsonFilePath), StandardCharsets.UTF_8)) {
            gson.toJson(items, writer);
            System.out.println("Данные успешно сохранены в JSON файл: " + jsonFilePath);
        } catch (IOException e) {
            System.err.println("Ошибка при записи в JSON: " + e.getMessage());
        }
    }

    public void readFromJson(String jsonFilePath, AbstractStorage listStorage, AbstractStorage mapStorage) {
        File file = new File(jsonFilePath);
        if (!file.exists()) {
            System.out.println("Файл " + jsonFilePath + " не найден. Сначала сохраните данные в JSON.");
            return;
        }

        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            Type listType = new TypeToken<List<Dishwasher>>() {}.getType();
            List<Dishwasher> items = gson.fromJson(reader, listType);

            if (items != null) {
                listStorage.clear();
                mapStorage.clear();
                for (Dishwasher dw : items) {
                    listStorage.add(dw);
                    mapStorage.add(dw);
                }
                System.out.println("Данные успешно загружены из JSON файла: " + jsonFilePath);
            }
        } catch (Exception e) {
            System.err.println("Ошибка при чтении JSON файла: " + e.getMessage());
        }
    }
}
