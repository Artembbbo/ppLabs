package org.example;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.Scanner;

public class ConsoleMenu {
    private final AbstractStorage listStorage;
    private final AbstractStorage mapStorage;
    private final FileManager fileManager;
    private final XmlManager xmlManager;
    private final JsonManager jsonManager;
    private final String txtFilePath;
    private final String xmlFilePath;
    private final String xsdFilePath;
    private final String jsonFilePath;
    private final Scanner scanner;

    public ConsoleMenu(AbstractStorage listStorage, AbstractStorage mapStorage,
                       FileManager fileManager, XmlManager xmlManager, JsonManager jsonManager,
                       String txtFilePath, String xmlFilePath, String xsdFilePath, String jsonFilePath) {
        this.listStorage = listStorage;
        this.mapStorage = mapStorage;
        this.fileManager = fileManager;
        this.xmlManager = xmlManager;
        this.jsonManager = jsonManager;
        this.txtFilePath = txtFilePath;
        this.xmlFilePath = xmlFilePath;
        this.xsdFilePath = xsdFilePath;
        this.jsonFilePath = jsonFilePath;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        fileManager.readFromTxt(txtFilePath, listStorage, mapStorage);

        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> {
                    System.out.println("\n--- Содержимое List (через Iterator) ---");
                    listStorage.printAllUsingIterator();
                }
                case "2" -> {
                    System.out.println("\n--- Содержимое Map (через Iterator, отсортировано по ID) ---");
                    mapStorage.printAllUsingIterator();
                }
                case "3" -> addNewDishwasher();
                case "4" -> updateDishwasher();
                case "5" -> deleteDishwasher();
                case "6" -> sortMenu();
                case "7" -> fileManager.readFromTxt(txtFilePath, listStorage, mapStorage);
                case "8" -> fileManager.writeToTxt(txtFilePath, listStorage);
                case "9" -> xmlManager.writeToXml(xmlFilePath, listStorage);
                case "10" -> xmlManager.readFromXml(xmlFilePath, xsdFilePath, listStorage, mapStorage);
                case "11" -> jsonManager.writeToJson(jsonFilePath, listStorage);
                case "12" -> jsonManager.readFromJson(jsonFilePath, listStorage, mapStorage);
                case "0" -> {
                    System.out.println("Выход из программы...");
                    return;
                }
                default -> System.out.println("Неверный пункт меню. Попробуйте снова.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== ФАБРИКА ПОСУДОМОЕЧНЫХ МАШИН ===");
        System.out.println("1. Показать все модели (List)");
        System.out.println("2. Показать все модели (Map)");
        System.out.println("3. Добавить новую посудомоечную машину");
        System.out.println("4. Редактировать посудомоечную машину по ID");
        System.out.println("5. Удалить посудомоечную машину по ID");
        System.out.println("6. Сортировка данных (Comparator / Lambda)");
        System.out.println("7. Загрузить данные из TXT файла");
        System.out.println("8. Сохранить данные в TXT файл");
        System.out.println("9. Сохранить данные в XML файл");
        System.out.println("10. Загрузить данные из XML файла (с проверкой XSD)");
        System.out.println("11. Сохранить данные в JSON файл");
        System.out.println("12. Загрузить данные из JSON файла");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    private void addNewDishwasher() {
        System.out.println("\n--- Добавление новой записи ---");
        int id = readInt("Введите ID (целое положительное число): ", 1, Integer.MAX_VALUE);
        if (listStorage.getById(id) != null) {
            System.out.println("Ошибка: Посудомоечная машина с таким ID уже существует!");
            return;
        }
        Dishwasher dw = readDishwasherFields(id);
        listStorage.add(dw);
        mapStorage.add(dw);
        fileManager.writeToTxt(txtFilePath, listStorage);
        System.out.println("Запись успешно добавлена в List, Map и файл.");
    }

    private void updateDishwasher() {
        System.out.println("\n--- Редактирование записи ---");
        int id = readInt("Введите ID модели для редактирования: ", 1, Integer.MAX_VALUE);
        if (listStorage.getById(id) == null) {
            System.out.println("Объект с ID " + id + " не найден.");
            return;
        }
        Dishwasher updated = readDishwasherFields(id);
        listStorage.update(id, updated);
        mapStorage.update(id, updated);
        fileManager.writeToTxt(txtFilePath, listStorage);
        System.out.println("Запись успешно обновлена в List, Map и файл.");
    }

    private void deleteDishwasher() {
        System.out.println("\n--- Удаление записи ---");
        int id = readInt("Введите ID модели для удаления: ", 1, Integer.MAX_VALUE);
        boolean removedList = listStorage.remove(id);
        boolean removedMap = mapStorage.remove(id);

        if (removedList && removedMap) {
            fileManager.writeToTxt(txtFilePath, listStorage);
            System.out.println("Запись с ID " + id + " удалена из List, Map и файла.");
        } else {
            System.out.println("Запись с ID " + id + " не найдена.");
        }
    }

    private void sortMenu() {
        System.out.println("\n--- Выберите поле для сортировки ---");
        System.out.println("1. По цене (по возрастанию)");
        System.out.println("2. По цене (по убыванию)");
        System.out.println("3. По бренду (по алфавиту)");
        System.out.println("4. По вместимости комплектов (по убыванию)");
        System.out.println("5. По дате выпуска (сначала новые)");
        System.out.print("Ваш выбор: ");

        String choice = scanner.nextLine().trim();
        Comparator<Dishwasher> comparator = switch (choice) {
            case "1" -> Comparator.comparingDouble(Dishwasher::getPrice);
            case "2" -> (d1, d2) -> Double.compare(d2.getPrice(), d1.getPrice());
            case "3" -> Comparator.comparing(Dishwasher::getBrand, String.CASE_INSENSITIVE_ORDER);
            case "4" -> (d1, d2) -> Integer.compare(d2.getCapacitySets(), d1.getCapacitySets());
            case "5" -> (d1, d2) -> d2.getReleaseDate().compareTo(d1.getReleaseDate());
            default -> null;
        };

        if (comparator == null) {
            System.out.println("Неверный выбор сортировки.");
            return;
        }

        listStorage.sort(comparator);
        System.out.println("\nРезультат сортировки (List):");
        listStorage.printAllUsingIterator();
    }

    private Dishwasher readDishwasherFields(int id) {
        String brand = readNonEmptyString("Введите бренд (например, Bosch): ");
        String model = readNonEmptyString("Введите модель (например, SMV4HVX31E): ");
        String type = readNonEmptyString("Введите тип установки (Встраиваемая/Отдельностоящая): ");
        int capacity = readInt("Введите вместимость (кол-во комплектов, 1-25): ", 1, 25);
        String energyClass = readEnergyClass("Введите класс энергопотребления (A, A+, A++, A+++, B): ");
        double water = readDouble("Введите расход воды за цикл (л): ", 1.0, 50.0);
        Date date = readDate("Введите дату выпуска (дд.ММ.гггг): ");
        double price = readDouble("Введите цену (руб.): ", 0.0, 10_000_000.0);

        return new Dishwasher(id, brand, model, type, capacity, energyClass, water, date, price);
    }

    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty() && !input.contains(";")) return input;
            System.out.println("Ошибка: Поле не должно быть пустым или содержать символ ';'.");
        }
    }

    private String readEnergyClass(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.matches("^[A-G]\\+*$")) return input;
            System.out.println("Ошибка: Допустимы значения A, A+, A++, A+++, B, C...");
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val >= min && val <= max) return val;
                System.out.println("Ошибка: Число должно быть в диапазоне от " + min + " до " + max);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: Введите корректное целое число.");
            }
        }
    }

    private double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            try {
                double val = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
                if (val >= min && val <= max) return val;
                System.out.println("Ошибка: Число должно быть в диапазоне от " + min + " до " + max);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: Введите корректное дробное число.");
            }
        }
    }

    private Date readDate(String prompt) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
        sdf.setLenient(false);
        while (true) {
            System.out.print(prompt);
            try {
                return sdf.parse(scanner.nextLine().trim());
            } catch (ParseException e) {
                System.out.println("Ошибка: Введите дату строго в формате дд.ММ.гггг (например, 15.05.2025).");
            }
        }
    }
}