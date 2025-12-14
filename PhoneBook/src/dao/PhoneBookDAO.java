package dao;

import model.Subscriber;
import java.util.List;

public interface PhoneBookDAO {
    void addSubscriber(Subscriber subscriber);
    void updateSubscriber(Subscriber oldSubscriber, Subscriber newSubscriber);
    void deleteSubscriber(Subscriber subscriber);
    List<Subscriber> getAllSubscribers();
    List<Subscriber> searchByFullName(String query);
    List<Subscriber> searchByPhoneNumber(String query);
    void saveToFile(String filename);
    void loadFromFile(String filename);
}