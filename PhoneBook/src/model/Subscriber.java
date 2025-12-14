package model;

import util.ValidationUtils;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Subscriber implements Serializable, Comparable<Subscriber> {
    private static final long serialVersionUID = 1L;

    private String lastName;
    private String firstName;
    private String middleName;
    private List<PhoneNumber> phoneNumbers;

    public Subscriber(String lastName, String firstName, String middleName) {
        setLastName(lastName);    // Используем сеттер с валидацией
        setFirstName(firstName);  // Используем сеттер с валидацией
        setMiddleName(middleName);// Используем сеттер с валидацией
        this.phoneNumbers = new ArrayList<>();
    }

    // Геттеры
    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public List<PhoneNumber> getPhoneNumbers() {
        return new ArrayList<>(phoneNumbers);
    }

    // Сеттеры с валидацией
    public void setLastName(String lastName) {
        validateName(lastName, "Фамилия");
        this.lastName = lastName.trim();
    }

    public void setFirstName(String firstName) {
        validateName(firstName, "Имя");
        this.firstName = firstName.trim();
    }

    public void setMiddleName(String middleName) {
        // Отчество может быть пустым, но если указано - должно быть валидным
        if (middleName != null && !middleName.trim().isEmpty()) {
            if (!ValidationUtils.isValidName(middleName.trim())) {
                throw new IllegalArgumentException(
                        "Неверный формат отчества. " +
                                "Отчество должно содержать только буквы (русские или латинские) " +
                                "и быть от 2 до 50 символов. " +
                                "Пример: Иванович, Петровна. " +
                                "Можно оставить поле пустым.");
            }
            this.middleName = middleName.trim();
        } else {
            this.middleName = ""; // Пустая строка вместо null
        }
    }

    private void validateName(String name, String fieldName) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " не может быть пустой");
        }

        // ИСПОЛЬЗУЕМ ValidationUtils для проверки имени
        if (!ValidationUtils.isValidName(name.trim())) {
            throw new IllegalArgumentException(
                    "Неверный формат " + fieldName.toLowerCase() + ". " +
                            fieldName + " должна содержать только буквы (русские или латинские) " +
                            "и быть от 2 до 50 символов. " +
                            "Пример для фамилии: Иванов, Петрова-Иванова. " +
                            "Пример для имени: Иван, Мария.");
        }
    }

    // Методы для работы с телефонами
    public void addPhoneNumber(PhoneNumber phoneNumber) {
        if (phoneNumber == null) {
            throw new IllegalArgumentException("Телефонный номер не может быть null");
        }

        // Проверяем, нет ли уже такого номера у абонента
        for (PhoneNumber existingPhone : phoneNumbers) {
            if (existingPhone.equals(phoneNumber)) {
                throw new IllegalArgumentException(
                        "Такой телефонный номер уже существует у этого абонента: " +
                                phoneNumber.getNumber());
            }
        }

        phoneNumbers.add(phoneNumber);
    }

    public void removePhoneNumber(PhoneNumber phoneNumber) {
        phoneNumbers.remove(phoneNumber);
    }

    /**
     * Получает полное имя абонента
     */
    public String getFullName() {
        StringBuilder fullName = new StringBuilder(lastName);

        if (firstName != null && !firstName.isEmpty()) {
            fullName.append(" ").append(firstName);
        }

        if (middleName != null && !middleName.isEmpty()) {
            fullName.append(" ").append(middleName);
        }

        return fullName.toString();
    }

    /**
     * Проверяет, соответствует ли абонент поисковому запросу
     * (поиск по ФИО или телефону)
     */
    public boolean matchesSearch(String searchQuery) {
        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            return false;
        }

        String query = searchQuery.toLowerCase().trim();

        // Поиск по ФИО
        if (getFullName().toLowerCase().contains(query)) {
            return true;
        }

        // Поиск по телефонным номерам
        for (PhoneNumber phone : phoneNumbers) {
            if (phone.matchesSearch(query)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public int compareTo(Subscriber other) {
        // Сначала сравниваем по фамилии
        int lastNameCompare = this.lastName.compareToIgnoreCase(other.lastName);
        if (lastNameCompare != 0) {
            return lastNameCompare;
        }

        // Если фамилии одинаковые, сравниваем по имени
        int firstNameCompare = this.firstName.compareToIgnoreCase(other.firstName);
        if (firstNameCompare != 0) {
            return firstNameCompare;
        }

        // Если и имена одинаковые, сравниваем по отчеству
        return this.middleName.compareToIgnoreCase(other.middleName);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Subscriber that = (Subscriber) o;

        // Два абонента считаются одинаковыми, если совпадают ФИО
        return Objects.equals(lastName, that.lastName) &&
                Objects.equals(firstName, that.firstName) &&
                Objects.equals(middleName, that.middleName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lastName, firstName, middleName);
    }

    @Override
    public String toString() {
        return "Абонент: " + getFullName() +
                ", телефонов: " + phoneNumbers.size() +
                ", номера: " + phoneNumbers;
    }
}