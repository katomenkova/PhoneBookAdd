package gui;

import model.PhoneNumber;
import model.Subscriber;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class SubscriberTableModel extends AbstractTableModel {
    private List<Subscriber> subscribers = new ArrayList<>();
    private String[] columnNames = {"Фамилия", "Имя", "Отчество", "Телефоны"};

    // Добавление нового абонента
    public void addSubscriber(Subscriber subscriber) {
        subscribers.add(subscriber);
        fireTableRowsInserted(subscribers.size() - 1, subscribers.size() - 1);
    }

    // Добавление нового абонента (упрощенный метод)
    public void addSubscriber(String lastName, String firstName,
                              String middleName, List<PhoneNumber> phoneNumbers) {
        Subscriber subscriber = new Subscriber(lastName, firstName, middleName);
        for (PhoneNumber phone : phoneNumbers) {
            subscriber.addPhoneNumber(phone);
        }
        addSubscriber(subscriber);
    }

    // Обновление существующего абонента
    public void updateSubscriber(int rowIndex, Subscriber newSubscriber) {
        if (rowIndex >= 0 && rowIndex < subscribers.size()) {
            subscribers.set(rowIndex, newSubscriber);
            fireTableRowsUpdated(rowIndex, rowIndex);
        }
    }

    // Обновление существующего абонента (упрощенный метод)
    public void updateSubscriber(int rowIndex, String lastName, String firstName,
                                 String middleName, List<PhoneNumber> phoneNumbers) {
        if (rowIndex >= 0 && rowIndex < subscribers.size()) {
            Subscriber subscriber = new Subscriber(lastName, firstName, middleName);
            for (PhoneNumber phone : phoneNumbers) {
                subscriber.addPhoneNumber(phone);
            }
            updateSubscriber(rowIndex, subscriber);
        }
    }

    // Удаление абонента
    public void removeSubscriber(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < subscribers.size()) {
            subscribers.remove(rowIndex);
            fireTableRowsDeleted(rowIndex, rowIndex);
        }
    }

    // Получение абонента по индексу
    public Subscriber getSubscriber(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < subscribers.size()) {
            return subscribers.get(rowIndex);
        }
        return null;
    }

    // Получение данных абонента в виде массива
    public Object[] getSubscriberData(int rowIndex) {
        if (rowIndex >= 0 && rowIndex < subscribers.size()) {
            Subscriber subscriber = subscribers.get(rowIndex);
            return new Object[]{
                    subscriber.getLastName(),
                    subscriber.getFirstName(),
                    subscriber.getMiddleName(),
                    formatPhoneNumbers(subscriber)
            };
        }
        return null;
    }

    // Форматирование телефонов для отображения
    private String formatPhoneNumbers(Subscriber subscriber) {
        StringBuilder sb = new StringBuilder();
        List<PhoneNumber> phones = subscriber.getPhoneNumbers();

        for (PhoneNumber phone : phones) {
            sb.append("• ")
                    .append(phone.getType())
                    .append(": ")
                    .append(phone.getNumber())
                    .append("\n"); // ИСПОЛЬЗУЕМ \n вместо <br>
        }
        return sb.toString();
    }

    @Override
    public int getRowCount() {
        return subscribers.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex >= 0 && rowIndex < subscribers.size()) {
            Subscriber subscriber = subscribers.get(rowIndex);

            switch (columnIndex) {
                case 0: return subscriber.getLastName();
                case 1: return subscriber.getFirstName();
                case 2: return subscriber.getMiddleName();
                case 3: return formatPhoneNumbers(subscriber);
                default: return null;
            }
        }
        return null;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }
}