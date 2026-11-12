package org.example;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class FileManager {
    private static final String DATE_PATTERN = "dd.MM.yyyy";
    private static final String LOG_FILE = "errors.log";

    public void readFromTxt(String filePath, AbstractStorage listStorage, AbstractStorage mapStorage) {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("Файл " + filePath + " не найден. Создайте его или добавьте записи вручную.");
            return;
        }

        listStorage.clear();
        mapStorage.clear();

        SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
        sdf.setLenient(false);

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) continue;

                try {
                    Dishwasher dw = parseAndValidateLine(line, sdf);
                    listStorage.add(dw);
                    mapStorage.add(dw);
                } catch (Exception e) {
                    logError(lineNumber, line, e.getMessage());
                }
            }
            System.out.println("Чтение файла завершено.");
        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода при чтении файла: " + e.getMessage());
        }
    }

    private Dishwasher parseAndValidateLine(String line, SimpleDateFormat sdf) throws Exception {
        String[] parts = line.split(";");
        if (parts.length != 9) {
            throw new IllegalArgumentException("Неверное количество полей (ожидалось 9, получено " + parts.length + ")");
        }

        int id = Integer.parseInt(parts[0].trim());
        if (id <= 0) throw new IllegalArgumentException("ID должен быть положительным числом");

        String brand = parts[1].trim();
        String model = parts[2].trim();
        String type = parts[3].trim();
        if (brand.isEmpty() || model.isEmpty() || type.isEmpty()) {
            throw new IllegalArgumentException("Бренд, модель и тип не могут быть пустыми");
        }

        int capacity = Integer.parseInt(parts[4].trim());
        if (capacity <= 0 || capacity > 25) {
            throw new IllegalArgumentException("Некорректная вместимость комплектов: " + capacity);
        }

        String energyClass = parts[5].trim();
        if (!energyClass.matches("^[A-G]\\+*$")) {
            throw new IllegalArgumentException("Некорректный класс энергоэффективности: " + energyClass);
        }

        double water = Double.parseDouble(parts[6].trim().replace(",", "."));
        if (water <= 0) throw new IllegalArgumentException("Расход воды должен быть > 0");

        Date releaseDate;
        try {
            releaseDate = sdf.parse(parts[7].trim());
        } catch (ParseException e) {
            throw new IllegalArgumentException("Неверный формат даты (ожидается дд.ММ.гггг): " + parts[7]);
        }

        double price = Double.parseDouble(parts[8].trim().replace(",", "."));
        if (price < 0) throw new IllegalArgumentException("Цена не может быть отрицательной");

        return new Dishwasher(id, brand, model, type, capacity, energyClass, water, releaseDate, price);
    }

    public void writeToTxt(String filePath, AbstractStorage storage) {
        List<Dishwasher> items = storage.getAllAsList();
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
            for (Dishwasher dw : items) {
                writer.write(dw.toFileFormat());
                writer.newLine();
            }
            System.out.println("Данные успешно сохранены в файл " + filePath);
        } catch (IOException e) {
            System.err.println("Ошибка при записи в файл: " + e.getMessage());
        }
    }

    private void logError(int lineNumber, String badLine, String reason) {
        String errorMsg = String.format("[ОШИБКА] Строка %d | Причина: %s | Данные: \"%s\"",
                lineNumber, reason, badLine);
        System.err.println(errorMsg);

        try (BufferedWriter logWriter = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(LOG_FILE, true), StandardCharsets.UTF_8))) {
            logWriter.write(new Date() + " -> " + errorMsg);
            logWriter.newLine();
        } catch (IOException e) {
            System.err.println("Не удалось записать ошибку в лог-файл: " + e.getMessage());
        }
    }
}
