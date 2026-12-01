package org.example;

import java.io.*;
import java.util.List;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class ArchiveManager {

    public boolean createZipArchive(List<String> filePaths, String zipFilePath) {
        try (FileOutputStream fos = new FileOutputStream(zipFilePath);
             ZipOutputStream zos = new ZipOutputStream(fos)) {

            int addedCount = 0;
            for (String path : filePaths) {
                File fileToZip = new File(path);
                if (!fileToZip.exists()) {
                    System.out.println("Пропуск (файл не найден): " + path);
                    continue;
                }
                try (FileInputStream fis = new FileInputStream(fileToZip)) {
                    ZipEntry zipEntry = new ZipEntry(fileToZip.getName());
                    zos.putNextEntry(zipEntry);

                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = fis.read(buffer)) >= 0) {
                        zos.write(buffer, 0, length);
                    }
                    zos.closeEntry();
                    addedCount++;
                }
            }
            System.out.println("ZIP-архив создан: " + zipFilePath + " (файлов внутри: " + addedCount + ")");
            return addedCount > 0;
        } catch (IOException e) {
            System.err.println("Ошибка при создании ZIP-архива: " + e.getMessage());
            return false;
        }
    }

    public boolean createJarArchive(List<String> filePaths, String jarFilePath) {
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        manifest.getMainAttributes().put(new Attributes.Name("Created-By"), "DishwasherFactoryApp");

        try (FileOutputStream fos = new FileOutputStream(jarFilePath);
             JarOutputStream jos = new JarOutputStream(fos, manifest)) {

            int addedCount = 0;
            for (String path : filePaths) {
                File fileToJar = new File(path);
                if (!fileToJar.exists()) {
                    System.out.println("Пропуск (файл не найден): " + path);
                    continue;
                }
                try (FileInputStream fis = new FileInputStream(fileToJar)) {
                    JarEntry jarEntry = new JarEntry(fileToJar.getName());
                    jos.putNextEntry(jarEntry);

                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = fis.read(buffer)) >= 0) {
                        jos.write(buffer, 0, length);
                    }
                    jos.closeEntry();
                    addedCount++;
                }
            }
            System.out.println("JAR-архив создан: " + jarFilePath + " (файлов внутри: " + addedCount + ")");
            return addedCount > 0;
        } catch (IOException e) {
            System.err.println("Ошибка при создании JAR-архива: " + e.getMessage());
            return false;
        }
    }

    public boolean extractZipArchive(String zipFilePath, String destDirPath) {
        File zipFile = new File(zipFilePath);
        if (!zipFile.exists()) {
            System.out.println("Архив не найден: " + zipFilePath);
            return false;
        }

        File destDir = new File(destDirPath);
        if (!destDir.exists()) {
            destDir.mkdirs();
        }

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                File newFile = new File(destDir, entry.getName());
                if (!newFile.getCanonicalPath().startsWith(destDir.getCanonicalPath() + File.separator)) {
                    throw new IOException("Некорректный путь внутри архива: " + entry.getName());
                }
                try (FileOutputStream fos = new FileOutputStream(newFile)) {
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        fos.write(buffer, 0, len);
                    }
                }
                zis.closeEntry();
            }
            System.out.println("Архив успешно распакован в папку: " + destDirPath);
            return true;
        } catch (IOException e) {
            System.err.println("Ошибка при распаковке архива: " + e.getMessage());
            return false;
        }
    }
}
