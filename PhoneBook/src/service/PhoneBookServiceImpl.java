package service;

import dao.PhoneBookDAO;
import dao.FilePhoneBookDAO;
import model.Subscriber;
import java.util.List;
import java.util.Collections;

public class PhoneBookServiceImpl implements PhoneBookService {
    private PhoneBookDAO dao;

    public PhoneBookServiceImpl() {
        this.dao = new FilePhoneBookDAO();
    }

    @Override
    public void addSubscriber(Subscriber subscriber) {
        validateSubscriber(subscriber);
        dao.addSubscriber(subscriber);
    }

    @Override
    public void updateSubscriber(Subscriber oldSubscriber, Subscriber newSubscriber) {
        validateSubscriber(newSubscriber);
        dao.updateSubscriber(oldSubscriber, newSubscriber);
    }

    @Override
    public void deleteSubscriber(Subscriber subscriber) {
        dao.deleteSubscriber(subscriber);
    }

    @Override
    public List<Subscriber> getAllSubscribers() {
        List<Subscriber> subscribers = dao.getAllSubscribers();
        Collections.sort(subscribers);
        return subscribers;
    }

    @Override
    public List<Subscriber> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllSubscribers();
        }

        List<Subscriber> result = dao.searchByFullName(query);

        // Добавляем результаты поиска по телефону
        List<Subscriber> phoneResults = dao.searchByPhoneNumber(query);
        for (Subscriber subscriber : phoneResults) {
            if (!result.contains(subscriber)) {
                result.add(subscriber);
            }
        }

        // Сортируем результаты
        Collections.sort(result);
        return result;
    }

    @Override
    public void saveData() {
        dao.saveToFile("phonebook.dat");
    }

    @Override
    public void loadData() {
        dao.loadFromFile("phonebook.dat");
    }

    private void validateSubscriber(Subscriber subscriber) {
        if (subscriber == null) {
            throw new IllegalArgumentException("Абонент не может быть null");
        }
        if (subscriber.getPhoneNumbers().isEmpty()) {
            throw new IllegalArgumentException("Абонент должен иметь хотя бы один телефон");
        }
    }
}