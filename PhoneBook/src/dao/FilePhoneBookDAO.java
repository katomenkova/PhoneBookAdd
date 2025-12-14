package dao;

import model.Subscriber;
import util.FileUtils;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FilePhoneBookDAO implements PhoneBookDAO {
    private List<Subscriber> subscribers;
    private static final String DEFAULT_FILENAME = "phonebook.dat";

    public FilePhoneBookDAO() {
        subscribers = new ArrayList<>();
        loadFromFile(DEFAULT_FILENAME);
    }

    @Override
    public void addSubscriber(Subscriber subscriber) {
        if (subscriber == null) {
            throw new IllegalArgumentException("Абонент не может быть null");
        }
        subscribers.add(subscriber);
        saveToFile(DEFAULT_FILENAME);
    }

    @Override
    public void updateSubscriber(Subscriber oldSubscriber, Subscriber newSubscriber) {
        int index = subscribers.indexOf(oldSubscriber);
        if (index != -1) {
            subscribers.set(index, newSubscriber);
            saveToFile(DEFAULT_FILENAME);
        }
    }

    @Override
    public void deleteSubscriber(Subscriber subscriber) {
        subscribers.remove(subscriber);
        saveToFile(DEFAULT_FILENAME);
    }

    @Override
    public List<Subscriber> getAllSubscribers() {
        return new ArrayList<>(subscribers);
    }

    @Override
    public List<Subscriber> searchByFullName(String query) {
        List<Subscriber> result = new ArrayList<>();
        String searchQuery = query.toLowerCase();

        for (Subscriber subscriber : subscribers) {
            if (subscriber.getFullName().toLowerCase().contains(searchQuery)) {
                result.add(subscriber);
            }
        }
        return result;
    }

    @Override
    public List<Subscriber> searchByPhoneNumber(String query) {
        List<Subscriber> result = new ArrayList<>();
        String searchQuery = query.toLowerCase();

        for (Subscriber subscriber : subscribers) {
            for (model.PhoneNumber phone : subscriber.getPhoneNumbers()) {
                if (phone.getNumber().toLowerCase().contains(searchQuery)) {
                    result.add(subscriber);
                    break;
                }
            }
        }
        return result;
    }

    @Override
    public void saveToFile(String filename) {
        try {
            try {
                FileUtils.createBackup(filename);
                System.out.println("Создана резервная копия файла: " + filename);
            } catch (IOException e) {
                System.err.println("Не удалось создать резервную копию: " + e.getMessage());
            }

            if (!FileUtils.isFileAccessible(filename)) {
                throw new IOException("Нет доступа к файлу для записи: " + filename);
            }

            try (ObjectOutputStream oos = new ObjectOutputStream(
                    new FileOutputStream(filename))) {
                oos.writeObject(subscribers);
                System.out.println("Данные сохранены в файл: " + filename +
                        " (" + FileUtils.getReadableFileSize(filename) + ")");
            }

            String directory = new File(filename).getParent();
            if (directory == null) directory = ".";
            FileUtils.cleanOldBackups(directory, 5);

        } catch (IOException e) {
            System.err.println("Ошибка сохранения данных: " + e.getMessage());
            throw new RuntimeException("Ошибка сохранения данных в файл: " + filename, e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void loadFromFile(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            System.out.println("Файл данных не существует: " + filename +
                    ". Будет создан новый.");
            return;
        }

        if (!file.canRead()) {
            System.err.println("Нет прав на чтение файла: " + filename);
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(filename))) {
            subscribers = (List<Subscriber>) ois.readObject();
            System.out.println("Данные загружены из файла: " + filename +
                    " (" + subscribers.size() + " записей, " +
                    FileUtils.getReadableFileSize(filename) + ")");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка загрузки данных: " + e.getMessage());
            subscribers = new ArrayList<>();
        }
    }
}