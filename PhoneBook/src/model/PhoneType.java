package model;

public enum PhoneType {
    MOBILE("Сотовый"),
    HOME("Домашний"),
    WORK("Рабочий"),
    FAX("Факс"),
    OTHER("Другой");

    private final String displayName;

    PhoneType(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}