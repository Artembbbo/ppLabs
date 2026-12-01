package org.example;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DishwasherProjectTest {

    private ListStorage listStorage;
    private MapStorage mapStorage;
    private FileManager fileManager;
    private JsonManager jsonManager;
    private CryptoManager cryptoManager;
    private ArchiveManager archiveManager;
    private Date sampleDate;

    @BeforeEach
    void setUp() throws Exception {
        listStorage = new ListStorage();
        mapStorage = new MapStorage();
        fileManager = new FileManager();
        jsonManager = new JsonManager();
        cryptoManager = new CryptoManager();
        archiveManager = new ArchiveManager();
        sampleDate = new SimpleDateFormat("dd.MM.yyyy").parse("15.05.2025");
    }

    @AfterEach
    void tearDown() {
        deleteRecursively(new File("test_dishwashers.txt"));
        deleteRecursively(new File("test_dishwashers.txt.enc"));
        deleteRecursively(new File("test_decrypted.txt"));
        deleteRecursively(new File("test_dishwashers.json"));
        deleteRecursively(new File("test_archive.zip"));
        deleteRecursively(new File("test_archive.jar"));
        deleteRecursively(new File("test_extracted_dir"));
    }

    private void deleteRecursively(File file) {
        if (!file.exists()) return;
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        file.delete();
    }

    // --- 1. Тесты хранилищ ListStorage и MapStorage (Пункты 3, 8, 9) ---

    @Test
    void testListStorageAddUpdateRemove() {
        Dishwasher dw1 = new Dishwasher(1, "Bosch", "SMV4", "Встраиваемая", 12, "A++", 9.5, sampleDate, 1500.0);
        listStorage.add(dw1);
        assertEquals(1, listStorage.getAllAsList().size());
        assertEquals("Bosch", listStorage.getById(1).getBrand());

        Dishwasher updated = new Dishwasher(1, "Bosch", "SMV6", "Встраиваемая", 14, "A+++", 8.5, sampleDate, 2100.0);
        assertTrue(listStorage.update(1, updated));
        assertEquals("SMV6", listStorage.getById(1).getModel());

        assertTrue(listStorage.remove(1));
        assertNull(listStorage.getById(1));
    }

    @Test
    void testMapStorageAddAndDuplicatePrevention() {
        Dishwasher dw1 = new Dishwasher(10, "LG", "DFB425", "Отдельностоящая", 14, "A+++", 9.0, sampleDate, 2200.0);
        Dishwasher duplicate = new Dishwasher(10, "Samsung", "DW60", "Отдельностоящая", 12, "A+", 10.0, sampleDate, 1800.0);

        mapStorage.add(dw1);
        mapStorage.add(duplicate);

        assertEquals(1, mapStorage.getAllAsList().size());
        assertEquals("LG", mapStorage.getById(10).getBrand());
    }

    // --- 2. Тесты сортировки (Пункт 11) ---

    @Test
    void testSortingWithComparatorAndLambda() {
        listStorage.add(new Dishwasher(1, "Samsung", "DW60", "Отдельностоящая", 12, "A+", 10.5, sampleDate, 1900.0));
        listStorage.add(new Dishwasher(2, "Bosch", "SMV2", "Встраиваемая", 10, "A", 11.0, sampleDate, 1200.0));
        listStorage.add(new Dishwasher(3, "Miele", "G5000", "Встраиваемая", 14, "A+++", 8.9, sampleDate, 3500.0));

        listStorage.sort(Comparator.comparingDouble(Dishwasher::getPrice));
        List<Dishwasher> sorted = listStorage.getAllAsList();

        assertEquals("Bosch", sorted.get(0).getBrand());
        assertEquals("Samsung", sorted.get(1).getBrand());
        assertEquals("Miele", sorted.get(2).getBrand());
    }

    // --- 3. Тесты работы с TXT и валидации (Пункты 4, 7) ---

    @Test
    void testFileManagerWriteAndRead() {
        listStorage.add(new Dishwasher(1, "Electrolux", "EES47320L", "Встраиваемая", 13, "A+++", 9.9, sampleDate, 1750.0));
        fileManager.writeToTxt("test_dishwashers.txt", listStorage);

        ListStorage loadedList = new ListStorage();
        MapStorage loadedMap = new MapStorage();
        fileManager.readFromTxt("test_dishwashers.txt", loadedList, loadedMap);

        assertEquals(1, loadedList.getAllAsList().size());
        assertEquals(1, loadedMap.getAllAsList().size());
        assertEquals("Electrolux", loadedList.getById(1).getBrand());
    }

    @Test
    void testFileManagerSkipsInvalidLines() throws Exception {
        String content = "1;Bosch;SMV4;Встраиваемая;12;A++;9.5;15.05.2025;1500.00\n" +
                "2;BrokenLine;NotEnoughFields\n" +
                "-5;BadId;Model;Тип;12;A++;9.5;15.05.2025;1000.00\n";
        Files.writeString(new File("test_dishwashers.txt").toPath(), content, StandardCharsets.UTF_8);

        fileManager.readFromTxt("test_dishwashers.txt", listStorage, mapStorage);
        assertEquals(1, listStorage.getAllAsList().size());
        assertNotNull(listStorage.getById(1));
    }

    // --- 4. Тесты JSON (Пункт 13) ---

    @Test
    void testJsonWriteAndRead() {
        listStorage.add(new Dishwasher(5, "Siemens", "SN63HX60CE", "Встраиваемая", 14, "A++", 9.5, sampleDate, 2400.0));
        jsonManager.writeToJson("test_dishwashers.json", listStorage);

        ListStorage targetList = new ListStorage();
        MapStorage targetMap = new MapStorage();
        jsonManager.readFromJson("test_dishwashers.json", targetList, targetMap);

        assertEquals(1, targetList.getAllAsList().size());
        assertEquals("Siemens", targetMap.getById(5).getBrand());
    }

    // --- 5. Тесты шифрования и MD5 (Пункт 14) ---

    @Test
    void testMd5HashingAndVerification() {
        String hash = cryptoManager.hashPasswordMd5("myPassword2026");
        assertEquals(32, hash.length());
        assertTrue(cryptoManager.verifyPasswordMd5("myPassword2026", hash));
        assertFalse(cryptoManager.verifyPasswordMd5("wrongPassword", hash));
    }

    @Test
    void testAesTextEncryptionAndDecryption() {
        String secretText = "1;Bosch;SMV4;Встраиваемая;12;A++;9.5;15.05.2025;1500.00";
        String key = "superSecretKey";

        String encrypted = cryptoManager.encryptText(secretText, key);
        assertNotEquals(secretText, encrypted);

        String decrypted = cryptoManager.decryptText(encrypted, key);
        assertEquals(secretText, decrypted);
    }

    @Test
    void testAesDecryptionWithWrongKeyThrowsException() {
        String encrypted = cryptoManager.encryptText("Секретные данные", "rightKey");
        assertThrows(RuntimeException.class, () -> cryptoManager.decryptText(encrypted, "wrongKey"));
    }

    @Test
    void testAesFileEncryptionAndDecryption() throws Exception {
        Files.writeString(new File("test_dishwashers.txt").toPath(), "Данные для шифрования файла", StandardCharsets.UTF_8);

        assertTrue(cryptoManager.encryptFile("test_dishwashers.txt", "test_dishwashers.txt.enc", "fileKey123"));
        assertTrue(new File("test_dishwashers.txt.enc").exists());

        assertTrue(cryptoManager.decryptFile("test_dishwashers.txt.enc", "test_decrypted.txt", "fileKey123"));
        String restored = Files.readString(new File("test_decrypted.txt").toPath(), StandardCharsets.UTF_8);
        assertEquals("Данные для шифрования файла", restored);
    }

    // --- 6. Тесты архивации ZIP и JAR (Пункт 15) ---

    @Test
    void testCreateAndExtractZipArchive() throws Exception {
        Files.writeString(new File("test_dishwashers.txt").toPath(), "ZIP test content", StandardCharsets.UTF_8);

        boolean created = archiveManager.createZipArchive(List.of("test_dishwashers.txt"), "test_archive.zip");
        assertTrue(created);
        assertTrue(new File("test_archive.zip").exists());

        boolean extracted = archiveManager.extractZipArchive("test_archive.zip", "test_extracted_dir");
        assertTrue(extracted);

        File extractedFile = new File("test_extracted_dir/test_dishwashers.txt");
        assertTrue(extractedFile.exists());
        assertEquals("ZIP test content", Files.readString(extractedFile.toPath(), StandardCharsets.UTF_8));
    }

    @Test
    void testCreateJarArchive() throws Exception {
        Files.writeString(new File("test_dishwashers.txt").toPath(), "JAR test content", StandardCharsets.UTF_8);

        boolean created = archiveManager.createJarArchive(List.of("test_dishwashers.txt"), "test_archive.jar");
        assertTrue(created);
        File jarFile = new File("test_archive.jar");
        assertTrue(jarFile.exists());
        assertTrue(jarFile.length() > 0);
    }
}
