package org.example;

public class Main {
    public static void main(String[] args) {
        String txtFilePath = "dishwashers.txt";
        String xmlFilePath = "dishwashers.xml";
        String xsdFilePath = "dishwashers.xsd";
        String jsonFilePath = "dishwashers.json";

        AbstractStorage listStorage = new ListStorage();
        AbstractStorage mapStorage = new MapStorage();

        DatabaseConnection dbConnection = DatabaseConnection.getInstance(txtFilePath);
        dbConnection.loadInitialData(listStorage, mapStorage);

        FileManager fileManager = new FileManager();
        XmlManager xmlManager = new XmlManager();
        JsonManager jsonManager = new JsonManager();
        CryptoManager cryptoManager = new CryptoManager();
        ArchiveManager archiveManager = new ArchiveManager();

        ConsoleMenu menu = new ConsoleMenu(
                listStorage, mapStorage,
                fileManager, xmlManager, jsonManager,
                cryptoManager, archiveManager,
                txtFilePath, xmlFilePath, xsdFilePath, jsonFilePath
        );
        menu.start();
    }
}
