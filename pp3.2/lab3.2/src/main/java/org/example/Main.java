package org.example;

public class Main {
     static void main() {
        String txtFilePath = "dishwashers.txt";
        String xmlFilePath = "dishwashers.xml";
        String xsdFilePath = "dishwashers.xsd";
        String jsonFilePath = "dishwashers.json";

        AbstractStorage listStorage = new ListStorage();
        AbstractStorage mapStorage = new MapStorage();
        FileManager fileManager = new FileManager();
        XmlManager xmlManager = new XmlManager();
        JsonManager jsonManager = new JsonManager();

        ConsoleMenu menu = new ConsoleMenu(
                listStorage, mapStorage,
                fileManager, xmlManager, jsonManager,
                txtFilePath, xmlFilePath, xsdFilePath, jsonFilePath
        );
        menu.start();
    }
}