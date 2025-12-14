package gui;

import model.PhoneNumber;
import model.PhoneType;
import util.ValidationUtils;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class AddEditDialog extends JDialog {
    private boolean confirmed = false;

    // Поля для ФИО
    private JTextField lastNameField;
    private JTextField firstNameField;
    private JTextField middleNameField;

    // Поля для телефонов
    private DefaultListModel<PhoneNumber> phoneListModel;
    private JList<PhoneNumber> phoneList;
    private JComboBox<PhoneType> phoneTypeCombo;
    private JTextField phoneNumberField;

    // Конструктор для добавления (без данных)
    public AddEditDialog(JFrame parent, String title) {
        this(parent, title, null, null, null, new ArrayList<>());
    }

    // Конструктор для редактирования (с данными)
    public AddEditDialog(JFrame parent, String title,
                         String lastName, String firstName,
                         String middleName, List<PhoneNumber> phoneNumbers) {
        super(parent, title, true);
        initializeUI();

        // Если переданы данные - заполняем поля (для редактирования)
        if (lastName != null) {
            lastNameField.setText(lastName);
            firstNameField.setText(firstName);
            middleNameField.setText(middleName != null ? middleName : "");

            // Заполняем список телефонов
            if (phoneNumbers != null) {
                for (PhoneNumber phone : phoneNumbers) {
                    phoneListModel.addElement(phone);
                }
            }
        }
    }

    private void initializeUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Фамилия
        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("Фамилия*:"), gbc);

        gbc.gridx = 1;
        lastNameField = new JTextField(20);
        add(lastNameField, gbc);

        // Имя
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Имя*:"), gbc);

        gbc.gridx = 1;
        firstNameField = new JTextField(20);
        add(firstNameField, gbc);

        // Отчество
        gbc.gridx = 0; gbc.gridy = 2;
        add(new JLabel("Отчество:"), gbc);

        gbc.gridx = 1;
        middleNameField = new JTextField(20);
        add(middleNameField, gbc);

        // ПАНЕЛЬ ДЛЯ ТЕЛЕФОНОВ
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;

        JPanel phonePanel = new JPanel(new BorderLayout(5, 5));
        phonePanel.setBorder(BorderFactory.createTitledBorder("Телефоны (можно добавить несколько)"));

        // Модель и список телефонов
        phoneListModel = new DefaultListModel<>();
        phoneList = new JList<>(phoneListModel);
        phoneList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane phoneScrollPane = new JScrollPane(phoneList);
        phoneScrollPane.setPreferredSize(new Dimension(300, 100));

        // Панель для добавления нового телефона
        JPanel addPhonePanel = new JPanel(new GridLayout(2, 2, 5, 5));

        phoneTypeCombo = new JComboBox<>(PhoneType.values());
        phoneNumberField = new JTextField();

        addPhonePanel.add(new JLabel("Тип:"));
        addPhonePanel.add(phoneTypeCombo);
        addPhonePanel.add(new JLabel("Номер*:"));
        addPhonePanel.add(phoneNumberField);

        // Кнопки для управления телефонами
        JPanel phoneButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JButton addPhoneButton = new JButton("Добавить телефон");
        JButton removePhoneButton = new JButton("Удалить телефон");

        addPhoneButton.addActionListener(e -> addPhone());
        removePhoneButton.addActionListener(e -> removePhone());

        phoneButtonPanel.add(addPhoneButton);
        phoneButtonPanel.add(removePhoneButton);

        // Собираем панель телефонов
        phonePanel.add(phoneScrollPane, BorderLayout.CENTER);
        phonePanel.add(addPhonePanel, BorderLayout.NORTH);
        phonePanel.add(phoneButtonPanel, BorderLayout.SOUTH);

        add(phonePanel, gbc);

        // КНОПКИ ОК/ОТМЕНА
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;

        JPanel buttonPanel = new JPanel();
        JButton okButton = new JButton("OK");
        JButton cancelButton = new JButton("Отмена");

        okButton.addActionListener(e -> confirm());
        cancelButton.addActionListener(e -> cancel());

        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, gbc);

        // Горячие клавиши
        phoneNumberField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    addPhone();
                }
            }
        });

        pack();
        setLocationRelativeTo(getParent());
        setResizable(false);
    }

    private void addPhone() {
        String number = phoneNumberField.getText().trim();
        PhoneType type = (PhoneType) phoneTypeCombo.getSelectedItem();

        if (number.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Введите номер телефона",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Валидация номера
        if (!ValidationUtils.isValidPhoneNumber(number)) {
            JOptionPane.showMessageDialog(this,
                    "Неверный формат номера телефона.\n" +
                            "Номер должен содержать от 5 до 15 цифр.\n" +
                            "Пример: +7 (999) 123-45-67 или 89991234567",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            PhoneNumber phoneNumber = new PhoneNumber(number, type);
            phoneListModel.addElement(phoneNumber);
            phoneNumberField.setText("");
            phoneNumberField.requestFocus();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removePhone() {
        int selectedIndex = phoneList.getSelectedIndex();
        if (selectedIndex != -1) {
            phoneListModel.remove(selectedIndex);
        }
    }

    private void confirm() {
        // Проверяем, что обязательные поля заполнены
        if (lastNameField.getText().trim().isEmpty() ||
                firstNameField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Заполните обязательные поля (*)!",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Проверяем, что добавлен хотя бы один телефон
        if (phoneListModel.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Добавьте хотя бы один телефон!",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        confirmed = true;
        dispose();
    }

    private void cancel() {
        confirmed = false;
        dispose();
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    // Геттеры для получения введенных данных
    public String getLastName() {
        return lastNameField.getText().trim();
    }

    public String getFirstName() {
        return firstNameField.getText().trim();
    }

    public String getMiddleName() {
        return middleNameField.getText().trim();
    }

    // Получение списка телефонов
    public List<PhoneNumber> getPhoneNumbers() {
        List<PhoneNumber> phones = new ArrayList<>();
        for (int i = 0; i < phoneListModel.getSize(); i++) {
            phones.add(phoneListModel.getElementAt(i));
        }
        return phones;
    }
}