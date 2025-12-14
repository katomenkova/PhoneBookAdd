package service;

import model.Subscriber;
import java.util.List;

public interface PhoneBookService {
    void addSubscriber(Subscriber subscriber);
    void updateSubscriber(Subscriber oldSubscriber, Subscriber newSubscriber);
    void deleteSubscriber(Subscriber subscriber);
    List<Subscriber> getAllSubscribers();
    List<Subscriber> search(String query);
    void saveData();
    void loadData();
}