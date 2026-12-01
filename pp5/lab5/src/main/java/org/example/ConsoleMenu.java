package org.example;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Scanner;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;


public class ConsoleMenu {
    private final AbstractStorage listStorage;
    private final AbstractStorage mapStorage;
    private final FileManager fileManager;
    private final XmlManager xmlManager;
    private final JsonManager jsonManager;
    private final CryptoManager cryptoManager;
    private final ArchiveManager archiveManager;

    private final String txtFilePath;
    private final String xmlFilePath;
    private final String xsdFilePath;
    private final String jsonFilePath;
    private final Scanner scanner;

    private String adminPasswordMd5Hash;
    private static final String PASSWORD_FILE = "password.md5";
    public ConsoleMenu(AbstractStorage listStorage, AbstractStorage mapStorage,
                       FileManager fileManager, XmlManager xmlManager, JsonManager jsonManager,
                       CryptoManager cryptoManager, ArchiveManager archiveManager,
                       String txtFilePath, String xmlFilePath, String xsdFilePath, String jsonFilePath) {
        this.listStorage = listStorage;
        this.mapStorage = mapStorage;
        this.fileManager = fileManager;
        this.xmlManager = xmlManager;
        this.jsonManager = jsonManager;
        this.cryptoManager = cryptoManager;
        this.archiveManager = archiveManager;
        this.txtFilePath = txtFilePath;
        this.xmlFilePath = xmlFilePath;
        this.xsdFilePath = xsdFilePath;
        this.jsonFilePath = jsonFilePath;
        this.scanner = new Scanner(System.in);
        this.adminPasswordMd5Hash = null;
    }

    public void start() {
        if (!authenticateOrInitPassword()) {
            return;
        }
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
                case "13" -> passwordMd5Menu();
                case "14" -> encryptDataFile();
                case "15" -> decryptDataFile();
                case "16" -> createArchivesMenu();
                case "17" -> extractZipMenu();
                case "0" -> {
                    System.out.println("Выход из программы...");
                    return;
                }
                default -> System.out.println("Неверный пункт меню. Попробуйте снова.");
            }
        }
    }
    private boolean authenticateOrInitPassword() {
        File passFile = new File(PASSWORD_FILE);
        try {
            if (passFile.exists()) {
                this.adminPasswordMd5Hash = Files.readString(passFile.toPath(), StandardCharsets.UTF_8).trim();
                System.out.println("=== АВТОРИЗАЦИЯ В СИСТЕМЕ ===");
                for (int attempt = 1; attempt <= 3; attempt++) {
                    System.out.print("Введите пароль (попытка " + attempt + " из 3): ");
                    String input = scanner.nextLine();
                    if (cryptoManager.verifyPasswordMd5(input, adminPasswordMd5Hash)) {
                        System.out.println("Доступ разрешен!");
                        return true;
                    }
                    System.out.println("Неверный пароль!");
                }
                System.out.println("Превышено количество попыток. Выход из программы.");
                return false;
            } else {
                System.out.println("=== ПЕРВОНАЧАЛЬНАЯ НАСТРОЙКА БЕЗОПАСНОСТИ ===");
                while (true) {
                    System.out.print("Придумайте и введите пароль для системы: ");
                    String initialPass = scanner.nextLine();
                    if (!initialPass.isBlank()) {
                        this.adminPasswordMd5Hash = cryptoManager.hashPasswordMd5(initialPass);
                        savePasswordHashToFile(this.adminPasswordMd5Hash);
                        System.out.println("Пароль установлен и сохранен в файл " + PASSWORD_FILE);
                        System.out.println("MD5-хеш: " + adminPasswordMd5Hash);
                        return true;
                    }
                    System.out.println("Пароль не может быть пустым. Попробуйте снова.");
                }
            }
        } catch (Exception e) {
            System.err.println("Ошибка при работе с файлом пароля: " + e.getMessage());
            return false;
        }
    }

    private void savePasswordHashToFile(String hash) {
        try {
            Files.writeString(new File(PASSWORD_FILE).toPath(), hash, StandardCharsets.UTF_8);
        } catch (Exception e) {
            System.err.println("Не удалось сохранить хеш пароля в файл: " + e.getMessage());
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
        System.out.println("--- Безопасность и Архивация ---");
        System.out.println("13. Работа с паролем (MD5 хеширование и проверка)");
        System.out.println("14. Зашифровать файл данных (AES с ключом)");
        System.out.println("15. Расшифровать файл данных (AES с ключом)");
        System.out.println("16. Заархивировать файлы данных (ZIP и JAR)");
        System.out.println("17. Распаковать ZIP-архив");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    private void passwordMd5Menu() {
        System.out.println("\n--- MD5 Хеширование пароля ---");
        System.out.println("Текущий MD5-хеш пароля в системе: " + adminPasswordMd5Hash);
        System.out.println("1. Проверить пароль");
        System.out.println("2. Установить новый пароль и пересчитать MD5");
        System.out.print("Выберите действие: ");
        String subChoice = scanner.nextLine().trim();

        if ("1".equals(subChoice)) {
            System.out.print("Введите пароль для проверки: ");
            String input = scanner.nextLine();
            System.out.println("Введенный MD5: " + cryptoManager.hashPasswordMd5(input));
            if (cryptoManager.verifyPasswordMd5(input, adminPasswordMd5Hash)) {
                System.out.println("Доступ разрешен! Пароль верный.");
            } else {
                System.out.println("Ошибка: Неверный пароль.");
            }
        } else if ("2".equals(subChoice)) {
            System.out.print("Введите новый пароль: ");
            String newPass = scanner.nextLine();
            if (newPass.isBlank()) {
                System.out.println("Пароль не может быть пустым.");
                return;
            }
            adminPasswordMd5Hash = cryptoManager.hashPasswordMd5(newPass);
            savePasswordHashToFile(adminPasswordMd5Hash); // <-- Добавь эту строку (строка ~176)
            System.out.println("Пароль обновлен и сохранен в " + PASSWORD_FILE + ". Новый MD5-хеш: " + adminPasswordMd5Hash);
        }
    }

    private void encryptDataFile() {
        System.out.println("\n--- Шифрование файла (AES) ---");
        String source = chooseDataFile();
        if (source == null) return;

        System.out.print("Введите секретный ключ шифрования: ");
        String key = scanner.nextLine();
        if (key.isEmpty()) {
            System.out.println("Ключ не может быть пустым.");
            return;
        }
        String encryptedPath = source + ".enc";
        cryptoManager.encryptFile(source, encryptedPath, key);
    }

    private void decryptDataFile() {
        System.out.println("\n--- Расшифровка файла (AES) ---");
        String source = chooseDataFile();
        if (source == null) return;

        String encryptedPath = source + ".enc";
        System.out.print("Введите секретный ключ для расшифровки: ");
        String key = scanner.nextLine();

        String decryptedPath = "decrypted_" + source;
        cryptoManager.decryptFile(encryptedPath, decryptedPath, key);
    }

    private String chooseDataFile() {
        System.out.println("Выберите файл:");
        System.out.println("1. " + txtFilePath);
        System.out.println("2. " + xmlFilePath);
        System.out.println("3. " + jsonFilePath);
        System.out.print("Ваш выбор: ");
        return switch (scanner.nextLine().trim()) {
            case "1" -> txtFilePath;
            case "2" -> xmlFilePath;
            case "3" -> jsonFilePath;
            default -> {
                System.out.println("Неверный выбор файла.");
                yield null;
            }
        };
    }

    private void createArchivesMenu() {
        System.out.println("\n--- Архивация файлов проекта ---");
        List<String> filesToArchive = List.of(txtFilePath, xmlFilePath, xsdFilePath, jsonFilePath);
        archiveManager.createZipArchive(filesToArchive, "dishwashers_backup.zip");
        archiveManager.createJarArchive(filesToArchive, "dishwashers_backup.jar");
    }

    private void extractZipMenu() {
        System.out.println("\n--- Распаковка ZIP-архива ---");
        archiveManager.extractZipArchive("dishwashers_backup.zip", "extracted_backup");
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