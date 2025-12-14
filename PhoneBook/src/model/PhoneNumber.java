package model;

import util.ValidationUtils;
import java.io.Serializable;

public class PhoneNumber implements Serializable {
    private static final long serialVersionUID = 1L;

    private String number;
    private PhoneType type;

    public PhoneNumber(String number, PhoneType type) {
        setNumber(number); // Используем сеттер с валидацией
        setType(type);
    }

    // Геттеры
    public String getNumber() {
        return number;
    }

    public PhoneType getType() {
        return type;
    }

    // Сеттеры с валидацией
    public void setNumber(String number) {
        if (number == null || number.trim().isEmpty()) {
            throw new IllegalArgumentException("Номер телефона не может быть пустым");
        }

        String trimmedNumber = number.trim();

        // ИСПОЛЬЗУЕМ ValidationUtils для проверки номера телефона
        if (!ValidationUtils.isValidPhoneNumber(trimmedNumber)) {
            throw new IllegalArgumentException(
                    "Неверный формат номера телефона. " +
                            "Номер должен содержать от 5 до 15 цифр. " +
                            "Пример: +7 (999) 123-45-67, 89991234567, или (495) 123-45-67");
        }

        // Форматируем номер для единообразия с помощью ValidationUtils
        this.number = ValidationUtils.formatPhoneNumber(trimmedNumber);
    }

    public void setType(PhoneType type) {
        if (type == null) {
            throw new IllegalArgumentException("Тип телефона не может быть null");
        }
        this.type = type;
    }

    /**
     * Проверяет, соответствует ли номер поисковому запросу
     * (игнорирует форматирование при поиске)
     */
    public boolean matchesSearch(String searchQuery) {
        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            return false;
        }

        // Убираем все нецифровые символы из номера и запроса
        String cleanNumber = number.replaceAll("[^\\d]", "");
        String cleanQuery = searchQuery.replaceAll("[^\\d]", "");

        return cleanNumber.contains(cleanQuery);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        PhoneNumber that = (PhoneNumber) o;

        // Сравниваем только цифры номера (игнорируем форматирование)
        String thisDigits = number.replaceAll("[^\\d]", "");
        String thatDigits = that.number.replaceAll("[^\\d]", "");

        return thisDigits.equals(thatDigits) && type == that.type;
    }

    @Override
    public int hashCode() {
        // Используем только цифры номера для хэширования
        String digits = number.replaceAll("[^\\d]", "");
        return 31 * digits.hashCode() + type.hashCode();
    }

    @Override
    public String toString() {
        return type + ": " + number;
    }
}