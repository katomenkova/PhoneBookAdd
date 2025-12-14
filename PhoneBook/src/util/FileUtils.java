package util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Утилиты для работы с файлами телефонного справочника
 */
public class FileUtils {

    /**
     * Создает резервную копию файла перед его изменением
     * @param filePath путь к файлу для резервного копирования
     * @throws IOException если не удалось создать копию
     */
    public static void createBackup(String filePath) throws IOException {
        if (filePath == null || !new File(filePath).exists()) {
            return; // Файл не существует, резервная копия не нужна
        }

        // Создаем имя для резервной копии с временной меткой
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        String timestamp = LocalDateTime.now().format(formatter);

        // Исходное имя файла без расширения
        String baseName = filePath;
        if (filePath.contains(".")) {
            baseName = filePath.substring(0, filePath.lastIndexOf('.'));
        }

        // Расширение файла
        String extension = "";
        if (filePath.contains(".")) {
            extension = filePath.substring(filePath.lastIndexOf('.'));
        }

        String backupFilePath = baseName + "_backup_" + timestamp + extension;

        // Копируем файл
        Path source = Paths.get(filePath);
        Path backup = Paths.get(backupFilePath);
        Files.copy(source, backup, StandardCopyOption.REPLACE_EXISTING);

        System.out.println("Создана резервная копия: " + backupFilePath);
    }

    /**
     * Проверяет, доступен ли файл для чтения и записи
     * @param filePath путь к файлу
     * @return true если файл доступен
     */
    public static boolean isFileAccessible(String filePath) {
        File file = new File(filePath);

        if (file.exists()) {
            // Файл существует - проверяем права
            return file.canRead() && file.canWrite();
        } else {
            // Файл не существует - проверяем, можно ли создать
            File parentDir = file.getParentFile();
            if (parentDir == null) {
                parentDir = new File("."); // Текущая директория
            }
            return parentDir.canWrite();
        }
    }

    /**
     * Получает размер файла в читаемом формате
     * @param filePath путь к файлу
     * @return строковое представление размера
     */
    public static String getReadableFileSize(String filePath) {
        File file = new File(filePath);

        if (!file.exists()) {
            return "Файл не существует";
        }

        long bytes = file.length();

        if (bytes < 1024) {
            return bytes + " Б";
        } else if (bytes < 1024 * 1024) {
            return String.format("%.1f КБ", bytes / 1024.0);
        } else {
            return String.format("%.1f МБ", bytes / (1024.0 * 1024.0));
        }
    }

    /**
     * Удаляет старые резервные копии, оставляя только N последних
     * @param directoryPath путь к директории с резервными копиями
     * @param maxBackups сколько копий оставить
     */
    public static void cleanOldBackups(String directoryPath, int maxBackups) {
        File directory = new File(directoryPath);
        if (!directory.exists() || !directory.isDirectory()) {
            return;
        }

        // Получаем все файлы, отсортированные по дате изменения
        File[] backupFiles = directory.listFiles((dir, name) ->
                name.contains("_backup_") && name.endsWith(".dat"));

        if (backupFiles == null || backupFiles.length <= maxBackups) {
            return;
        }

        // Сортируем по дате последнего изменения (старые первыми)
        java.util.Arrays.sort(backupFiles, (f1, f2) ->
                Long.compare(f1.lastModified(), f2.lastModified()));

        // Удаляем самые старые файлы
        for (int i = 0; i < backupFiles.length - maxBackups; i++) {
            if (backupFiles[i].delete()) {
                System.out.println("Удалена старая резервная копия: " + backupFiles[i].getName());
            }
        }
    }
}