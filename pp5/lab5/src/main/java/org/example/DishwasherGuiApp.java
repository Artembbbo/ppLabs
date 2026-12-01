package org.example;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class DishwasherGuiApp extends JFrame {
    private final AbstractStorage listStorage;
    private final AbstractStorage mapStorage;
    private final XmlManager xmlManager;
    private final JsonManager jsonManager;
    private final DatabaseConnection dbConnection;

    private final String xmlFilePath = "dishwashers.xml";
    private final String xsdFilePath = "dishwashers.xsd";
    private final String jsonFilePath = "dishwashers.json";

    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel statusLabel;

    private JTextField idField, brandField, modelField, capacityField, waterField, priceField;
    private JComboBox<String> typeComboBox;
    private JComboBox<String> energyComboBox;

    public DishwasherGuiApp() {
        this.listStorage = new ListStorage();
        this.mapStorage = new MapStorage();
        this.xmlManager = new XmlManager();
        this.jsonManager = new JsonManager();
        this.dbConnection = DatabaseConnection.getInstance("dishwashers.txt");

        dbConnection.loadInitialData(listStorage, mapStorage);

        initUI();
        refreshTable();
    }

    private void initUI() {
        setTitle("Фабрика посудомоечных машин (Лабораторная работа №6)");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new GridLayout(3, 6, 8, 8));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Добавление новой посудомоечной машины"));

        idField = new JTextField();
        brandField = new JTextField();
        modelField = new JTextField();
        typeComboBox = new JComboBox<>(new String[]{"Встраиваемая", "Отдельностоящая", "Компактная"});
        capacityField = new JTextField();
        energyComboBox = new JComboBox<>(new String[]{"A+++", "A++", "A+", "A", "B"});
        waterField = new JTextField();
        priceField = new JTextField();

        inputPanel.add(new JLabel("ID:"));
        inputPanel.add(idField);
        inputPanel.add(new JLabel("Бренд:"));
        inputPanel.add(brandField);
        inputPanel.add(new JLabel("Модель:"));
        inputPanel.add(modelField);

        inputPanel.add(new JLabel("Тип установки:"));
        inputPanel.add(typeComboBox);
        inputPanel.add(new JLabel("Комплектов:"));
        inputPanel.add(capacityField);
        inputPanel.add(new JLabel("Класс энергии:"));
        inputPanel.add(energyComboBox);

        inputPanel.add(new JLabel("Расход воды (л):"));
        inputPanel.add(waterField);
        inputPanel.add(new JLabel("Цена (руб.):"));
        inputPanel.add(priceField);

        JButton addButton = new JButton("Добавить в список");
        JButton builderButton = new JButton("Собрать через Builder");
        inputPanel.add(addButton);
        inputPanel.add(builderButton);

        add(inputPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Бренд", "Модель", "Тип", "Комплектов", "Класс", "Вода (л)", "Дата", "Цена (руб.)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));

        JButton deleteButton = new JButton("Удалить выбранную");
        JButton saveTxtButton = new JButton("Сохранить в TXT");
        JButton parallelSaveButton = new JButton("Параллельно сохранить JSON + XML (Thread)");
        JButton parallelLoadButton = new JButton("Параллельно загрузить из JSON + XML (Thread)");

        buttonsPanel.add(deleteButton);
        buttonsPanel.add(saveTxtButton);
        buttonsPanel.add(parallelSaveButton);
        buttonsPanel.add(parallelLoadButton);

        statusLabel = new JLabel(" Готово к работе. Загружено записей: " + listStorage.getAllAsList().size());
        statusLabel.setBorder(BorderFactory.createEtchedBorder());

        bottomPanel.add(buttonsPanel, BorderLayout.CENTER);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addDishwasherFromForm());
        builderButton.addActionListener(e -> buildSampleDishwasher());
        deleteButton.addActionListener(e -> deleteSelectedDishwasher());
        saveTxtButton.addActionListener(e -> {
            dbConnection.saveData(listStorage);
            JOptionPane.showMessageDialog(this, "Данные сохранены в dishwashers.txt!", "Успех", JOptionPane.INFORMATION_MESSAGE);
        });
        parallelSaveButton.addActionListener(e -> runParallelSaveThreads());
        parallelLoadButton.addActionListener(e -> runParallelLoadThreads());
    }
    private void addDishwasherFromForm() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String brand = brandField.getText().trim();
            String model = modelField.getText().trim();
            String type = (String) typeComboBox.getSelectedItem();
            int capacity = Integer.parseInt(capacityField.getText().trim());
            String energy = (String) energyComboBox.getSelectedItem();
            double water = Double.parseDouble(waterField.getText().trim().replace(",", "."));
            double price = Double.parseDouble(priceField.getText().trim().replace(",", "."));

            if (brand.isEmpty() || model.isEmpty()) {
                throw new IllegalArgumentException("Заполните бренд и модель!");
            }

            Dishwasher dw = new Dishwasher(id, brand, model, type, capacity, energy, water, new Date(), price);
            listStorage.add(dw);
            mapStorage.add(dw);
            refreshTable();
            clearForm();
            statusLabel.setText(" Добавлена модель: " + brand + " " + model);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка ввода: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void buildSampleDishwasher() {
        int nextId = listStorage.getAllAsList().size() + 100;
        AssemblyDirector director = new AssemblyDirector();
        DishwasherBuilder builder = new StandardDishwasherBuilder();
        director.constructBuiltInFullSizeModel(builder, nextId, "Bosch", "Serie 8 Pro", 84990.0);
        Dishwasher built = builder.getResult();

        listStorage.add(built);
        mapStorage.add(built);
        refreshTable();
        JOptionPane.showMessageDialog(this, "Собрана модель через паттерн Builder:\n" + built, "Конвейер фабрики", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelectedDishwasher() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите строку в таблице для удаления!", "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Удалить машину с ID " + id + "?", "Подтверждение", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            listStorage.remove(id);
            mapStorage.remove(id);
            refreshTable();
            statusLabel.setText(" Удалена запись с ID: " + id);
        }
    }

    private void runParallelSaveThreads() {
        statusLabel.setText(" Запуск потоков параллельной записи в JSON и XML...");

        Thread jsonThread = new Thread(() -> {
            System.out.println("[Поток JSON] Начинаю запись в " + jsonFilePath + " (" + Thread.currentThread().getName() + ")");
            jsonManager.writeToJson(jsonFilePath, listStorage);
            System.out.println("[Поток JSON] Запись завершена.");
        }, "JSON-Writer-Thread");

        Thread xmlThread = new Thread(() -> {
            System.out.println("[Поток XML] Начинаю запись в " + xmlFilePath + " (" + Thread.currentThread().getName() + ")");
            xmlManager.writeToXml(xmlFilePath, listStorage);
            System.out.println("[Поток XML] Запись завершена.");
        }, "XML-Writer-Thread");

        jsonThread.start();
        xmlThread.start();

        new Thread(() -> {
            try {
                jsonThread.join();
                xmlThread.join();
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText(" Параллельное сохранение в JSON и XML успешно завершено!");
                    JOptionPane.showMessageDialog(this,
                            "Оба потока (JSON-Writer-Thread и XML-Writer-Thread) успешно завершили запись!",
                            "Многопоточность", JOptionPane.INFORMATION_MESSAGE);
                });
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    private void runParallelLoadThreads() {
        statusLabel.setText(" Запуск потоков параллельного чтения из JSON и XML...");

        AbstractStorage tempJsonList = new ListStorage();
        AbstractStorage tempJsonMap = new MapStorage();
        AbstractStorage tempXmlList = new ListStorage();
        AbstractStorage tempXmlMap = new MapStorage();

        Thread jsonReadThread = new Thread(() -> {
            System.out.println("[Поток JSON] Чтение из " + jsonFilePath);
            jsonManager.readFromJson(jsonFilePath, tempJsonList, tempJsonMap);
        }, "JSON-Reader-Thread");

        Thread xmlReadThread = new Thread(() -> {
            System.out.println("[Поток XML] Чтение из " + xmlFilePath);
            xmlManager.readFromXml(xmlFilePath, xsdFilePath, tempXmlList, tempXmlMap);
        }, "XML-Reader-Thread");

        jsonReadThread.start();
        xmlReadThread.start();

        new Thread(() -> {
            try {
                jsonReadThread.join();
                xmlReadThread.join();
                SwingUtilities.invokeLater(() -> {
                    listStorage.clear();
                    mapStorage.clear();
                    for (Dishwasher dw : tempJsonList.getAllAsList()) {
                        listStorage.add(dw);
                        mapStorage.add(dw);
                    }
                    refreshTable();
                    statusLabel.setText(" Параллельное чтение завершено (JSON: " + tempJsonList.getAllAsList().size() +
                            " шт., XML: " + tempXmlList.getAllAsList().size() + " шт.)");
                    JOptionPane.showMessageDialog(this,
                            "Параллельное чтение завершено!\nЗагружено из JSON: " + tempJsonList.getAllAsList().size() +
                                    "\nПроверено из XML: " + tempXmlList.getAllAsList().size(),
                            "Многопоточность", JOptionPane.INFORMATION_MESSAGE);
                });
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
        List<Dishwasher> items = listStorage.getAllAsList();
        for (Dishwasher dw : items) {
            tableModel.addRow(new Object[]{
                    dw.getId(),
                    dw.getBrand(),
                    dw.getModel(),
                    dw.getInstallationType(),
                    dw.getCapacitySets(),
                    dw.getEnergyClass(),
                    dw.getWaterConsumption(),
                    sdf.format(dw.getReleaseDate()),
                    dw.getPrice()
            });
        }
    }

    private void clearForm() {
        idField.setText("");
        brandField.setText("");
        modelField.setText("");
        capacityField.setText("");
        waterField.setText("");
        priceField.setText("");
    }
}
