package org.example;

public class Main {
     static void main() {
        String filePath = "dishwashers.txt";

        AbstractStorage listStorage = new ListStorage();
        AbstractStorage mapStorage = new MapStorage();
        FileManager fileManager = new FileManager();

        ConsoleMenu menu = new ConsoleMenu(listStorage, mapStorage, fileManager, filePath);
        menu.start();
    }
}
