package util;

/**
 * Утилиты для проверки данных телефонного справочника
 */
public class ValidationUtils {

    /**
     * Проверяет, является ли строка допустимым именем/фамилией
     * @param name имя для проверки
     * @return true если имя корректно
     */
    public static boolean isValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        String trimmedName = name.trim();
        // Разрешены буквы, пробелы, дефисы и точки
        return trimmedName.matches("[A-Za-zА-Яа-яЁё\\s\\-\\.]+")
                && trimmedName.length() >= 2
                && trimmedName.length() <= 50;
    }

    /**
     * Проверяет, является ли строка допустимым номером телефона
     * @param phone номер телефона для проверки
     * @return true если номер корректный
     */
    public static boolean isValidPhoneNumber(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        // Убираем все нецифровые символы
        String digits = phone.replaceAll("[^\\d]", "");
        // Проверяем длину номера
        return digits.length() >= 5 && digits.length() <= 15;
    }

    /**
     * Форматирует номер телефона для единообразия
     * @param phone исходный номер
     * @return отформатированный номер
     */
    public static String formatPhoneNumber(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return "";
        }

        // Убираем все нецифровые символы
        String digits = phone.replaceAll("[^\\d]", "");

        // Обрабатываем российские номера
        if (digits.length() == 11) {
            // Номер начинается с 7 или 8 (российский код)
            if (digits.startsWith("7") || digits.startsWith("8")) {
                // Формат для России: +7 (XXX) XXX-XX-XX
                return String.format("+7 (%s) %s-%s-%s",
                        digits.substring(1, 4),
                        digits.substring(4, 7),
                        digits.substring(7, 9),
                        digits.substring(9, 11));
            } else {
                // 11 цифр, но не российский номер - возвращаем как есть
                return formatGenericNumber(digits);
            }
        } else if (digits.length() == 10) {
            // Формат без кода страны (городской номер)
            return String.format("(%s) %s-%s-%s",
                    digits.substring(0, 3),
                    digits.substring(3, 6),
                    digits.substring(6, 8),
                    digits.substring(8, 10));
        } else if (digits.length() == 12 && digits.startsWith("7")) {
            // Международный формат: +7XXXXXXXXXX (12 цифр с кодом страны)
            return String.format("+%s (%s) %s-%s-%s",
                    digits.substring(0, 1),
                    digits.substring(1, 4),
                    digits.substring(4, 7),
                    digits.substring(7, 9),
                    digits.substring(9, 11));
        } else {
            // Если формат не распознан, форматируем как универсальный номер
            return formatGenericNumber(digits);
        }
    }

    /**
     * Форматирует номер произвольной длины
     * @param digits только цифры номера
     * @return отформатированный номер
     */
    private static String formatGenericNumber(String digits) {
        if (digits.length() <= 3) {
            return digits;
        } else if (digits.length() <= 6) {
            return String.format("(%s) %s",
                    digits.substring(0, 3),
                    digits.substring(3));
        } else if (digits.length() <= 8) {
            return String.format("(%s) %s-%s",
                    digits.substring(0, 3),
                    digits.substring(3, 6),
                    digits.substring(6));
        } else if (digits.length() <= 10) {
            return String.format("(%s) %s-%s-%s",
                    digits.substring(0, 3),
                    digits.substring(3, 6),
                    digits.substring(6, 8),
                    digits.substring(8));
        } else {
            // Для длинных номеров добавляем дефисы через каждые 3 цифры
            StringBuilder formatted = new StringBuilder();
            formatted.append("+");

            int start = 0;
            if (digits.startsWith("7") || digits.startsWith("8")) {
                // Российский номер
                formatted.append(digits.charAt(0)).append(" (");
                start = 1;
            }

            for (int i = start; i < digits.length(); i++) {
                formatted.append(digits.charAt(i));
                int remaining = digits.length() - i - 1;
                if (remaining > 0 && (remaining % 3 == 0 || (i == 3 && start == 1))) {
                    formatted.append(") ");
                } else if (remaining > 0 && remaining % 3 == 0) {
                    formatted.append("-");
                }
            }

            return formatted.toString();
        }
    }

    /**
     * Тестирование форматирования
     */
    public static void main(String[] args) {
        // Тестовые номера
        String[] testNumbers = {
                "89114662053",
                "+79114662053",
                "79114662053",
                "9114662053",
                "8-911-466-20-53",
                "+7-911-466-20-53",
                "8(911)4662053",
                "7 911 466 20 53"
        };

        System.out.println("Тестирование форматирования номеров:");
        System.out.println("=====================================");
        for (String number : testNumbers) {
            String formatted = formatPhoneNumber(number);
            String clean = number.replaceAll("[^\\d]", "");
            System.out.printf("%-20s -> %-20s (чистый: %s)%n",
                    number, formatted, clean);
        }
    }
}