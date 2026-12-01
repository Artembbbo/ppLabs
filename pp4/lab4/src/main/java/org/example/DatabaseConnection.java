package org.example;

public class DatabaseConnection {
    private static volatile DatabaseConnection instance;
    private final String filePath;
    private final FileManager fileManager;

    private DatabaseConnection(String filePath) {
        this.filePath = filePath;
        this.fileManager = new FileManager();
    }

    public static DatabaseConnection getInstance(String filePath) {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection(filePath);
                }
            }
        }
        return instance;
    }

    public void loadInitialData(AbstractStorage listStorage, AbstractStorage mapStorage) {
        fileManager.readFromTxt(filePath, listStorage, mapStorage);
    }

    public void saveData(AbstractStorage storage) {
        fileManager.writeToTxt(filePath, storage);
    }

    public String getFilePath() {
        return filePath;
    }
}
