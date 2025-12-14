package gui;

import model.Subscriber;
import model.PhoneNumber;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class MainFrame extends JFrame {
    private SubscriberTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private TableRowSorter<SubscriberTableModel> sorter;

    public MainFrame() {
        initializeUI();
        loadData();
    }

    private void initializeUI() {
        setTitle("Телефонный справочник");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 1. СОЗДАЕМ МЕНЮ
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        JMenuItem exitItem = new JMenuItem("Выход");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        JMenu viewMenu = new JMenu("Масштаб");
        JMenuItem zoomInItem = new JMenuItem("Увеличить");
        zoomInItem.addActionListener(e -> zoomTable(1.1));
        JMenuItem zoomOutItem = new JMenuItem("Уменьшить");
        zoomOutItem.addActionListener(e -> zoomTable(0.9));
        viewMenu.add(zoomInItem);
        viewMenu.add(zoomOutItem);

        JMenu helpMenu = new JMenu("Помощь");
        JMenuItem aboutItem = new JMenuItem("О программе");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        // 2. ПАНЕЛЬ ПОИСКА
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        searchField = new JTextField(25);
        JButton searchButton = new JButton("Найти");
        JButton clearButton = new JButton("Очистить");

        searchButton.addActionListener(e -> performSearch());
        clearButton.addActionListener(e -> {
            searchField.setText("");
            performSearch();
        });

        // Поиск при нажатии Enter в поле поиска
        searchField.addActionListener(e -> performSearch());

        searchPanel.add(new JLabel("Поиск:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);

        add(searchPanel, BorderLayout.NORTH);

        // 3. ТАБЛИЦА
        tableModel = new SubscriberTableModel();
        table = new JTable(tableModel);

        // ДОБАВЬТЕ КАСТОМНЫЙ РЕНДЕРЕР ДЛЯ СТОЛБЦА С ТЕЛЕФОНАМИ
        table.getColumnModel().getColumn(3).setCellRenderer(new TableCellRenderer() {
            private DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer();

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {

                // Только для столбца с телефонами (индекс 3)
                if (column == 3 && value != null) {
                    // Создаем JTextArea для многострочного текста
                    JTextArea textArea = new JTextArea(value.toString());
                    textArea.setLineWrap(true);
                    textArea.setWrapStyleWord(true);
                    textArea.setFont(table.getFont());

                    // Настраиваем цвета
                    if (isSelected) {
                        textArea.setBackground(table.getSelectionBackground());
                        textArea.setForeground(table.getSelectionForeground());
                    } else {
                        textArea.setBackground(table.getBackground());
                        textArea.setForeground(table.getForeground());
                    }

                    // Добавляем отступы
                    textArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

                    // Автоматически настраиваем высоту строки
                    adjustRowHeight(table, row, textArea);

                    return textArea;
                }

                // Для других столбцов используем стандартный рендерер
                return defaultRenderer.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
            }
        });

        // Настройка сортировщика
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // Настройка внешнего вида таблицы
        table.setRowHeight(40);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(750, 350));

        add(scrollPane, BorderLayout.CENTER);

        // 4. ПАНЕЛЬ КНОПОК
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton addButton = createStyledButton("Добавить", Color.GREEN);
        JButton editButton = createStyledButton("Редактировать", Color.BLUE);
        JButton deleteButton = createStyledButton("Удалить", Color.RED);

        addButton.addActionListener(e -> showAddDialog());
        editButton.addActionListener(e -> showEditDialog());
        deleteButton.addActionListener(e -> deleteSelected());

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Настройка окна
        setSize(800, 600);
        setLocationRelativeTo(null);

        // Горячие клавиши
        setupKeyboardShortcuts();
    }

    // МЕТОД ДЛЯ АВТОМАТИЧЕСКОЙ НАСТРОЙКИ ВЫСОТЫ СТРОКИ
    private void adjustRowHeight(JTable table, int row, JTextArea textArea) {
        FontMetrics fm = textArea.getFontMetrics(textArea.getFont());
        String text = textArea.getText();

        // Подсчитываем количество строк в тексте
        int lineCount = 1;
        if (text.contains("\n")) {
            lineCount = text.split("\n").length;
        }

        // Вычисляем необходимую высоту: высота строки * количество строк + отступы
        int lineHeight = fm.getHeight();
        int neededHeight = Math.max(40, lineHeight * lineCount + 10);

        // Устанавливаем высоту строки
        table.setRowHeight(row, neededHeight);
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setPreferredSize(new Dimension(180, 40));
        return button;
    }

    private void setupKeyboardShortcuts() {
        // Ctrl+N - добавить
        getRootPane().registerKeyboardAction(
                e -> showAddDialog(),
                KeyStroke.getKeyStroke(KeyEvent.VK_N, KeyEvent.CTRL_DOWN_MASK),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        // Delete - удалить
        getRootPane().registerKeyboardAction(
                e -> deleteSelected(),
                KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        // Ctrl+F - фокус на поиск
        getRootPane().registerKeyboardAction(
                e -> searchField.requestFocus(),
                KeyStroke.getKeyStroke(KeyEvent.VK_F, KeyEvent.CTRL_DOWN_MASK),
                javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private void loadData() {
        Subscriber subscriber1 = new Subscriber("Черных", "Юрий", "Константинович");
        subscriber1.addPhoneNumber(new PhoneNumber("+7 (999) 123-45-67", model.PhoneType.MOBILE));
        subscriber1.addPhoneNumber(new PhoneNumber("+7 (495) 456-78-90", model.PhoneType.HOME));
        tableModel.addSubscriber(subscriber1);

        // Второй абонент
        Subscriber subscriber2 = new Subscriber("Габриелян", "Арут", "Нверович");
        subscriber2.addPhoneNumber(new PhoneNumber("+7 (888) 987-65-43", model.PhoneType.MOBILE));
        subscriber2.addPhoneNumber(new PhoneNumber("+7 (499) 111-22-33", model.PhoneType.WORK));
        tableModel.addSubscriber(subscriber2);

        // Третий абонент
        Subscriber subscriber3 = new Subscriber("Петрова", "Екатерина", "Дантесовна");
        subscriber3.addPhoneNumber(new PhoneNumber("+7 (777) 555-44-33", model.PhoneType.MOBILE));
        tableModel.addSubscriber(subscriber3);
    }

    private void performSearch() {
        String query = searchField.getText().trim();

        if (query.isEmpty()) {
            // Если запрос пустой - показываем все строки
            sorter.setRowFilter(null);
        } else {
            try {
                // Создаем регулярное выражение для поиска
                String regex = "(?i)" + query;

                // Используем кастомный фильтр
                RowFilter<SubscriberTableModel, Integer> filter = new RowFilter<SubscriberTableModel, Integer>() {
                    @Override
                    public boolean include(Entry<? extends SubscriberTableModel, ? extends Integer> entry) {
                        // Поиск по стандартным полям таблицы
                        for (int i = 0; i < 3; i++) { // Столбцы 0-2: Фамилия, Имя, Отчество
                            if (entry.getStringValue(i).toLowerCase().contains(query.toLowerCase())) {
                                return true;
                            }
                        }

                        // Для столбца с телефонами (индекс 3) делаем специальную проверку
                        String phoneText = entry.getStringValue(3);
                        if (phoneText != null) {
                            // Ищем в форматированном тексте
                            if (phoneText.toLowerCase().contains(query.toLowerCase())) {
                                return true;
                            }

                            // Ищем в очищенных номерах
                            String cleanPhoneText = phoneText.replaceAll("[^0-9+]", "").toLowerCase();
                            String cleanQuery = query.replaceAll("[^0-9+]", "").toLowerCase();
                            if (!cleanQuery.isEmpty() && cleanPhoneText.contains(cleanQuery)) {
                                return true;
                            }
                        }

                        return false;
                    }
                };

                sorter.setRowFilter(filter);
            } catch (Exception e) {
                // Игнорируем ошибки в регулярных выражениях
            }
        }
    }

    private void showAddDialog() {
        AddEditDialog dialog = new AddEditDialog(this, "Добавить нового абонента");
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            try {
                // Создаем Subscriber с несколькими телефонами
                Subscriber subscriber = new Subscriber(
                        dialog.getLastName(),
                        dialog.getFirstName(),
                        dialog.getMiddleName()
                );

                // Добавляем все телефоны
                for (PhoneNumber phone : dialog.getPhoneNumbers()) {
                    subscriber.addPhoneNumber(phone);
                }

                // Добавляем в таблицу
                tableModel.addSubscriber(subscriber);

                JOptionPane.showMessageDialog(this,
                        "Абонент успешно добавлен!",
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка при добавлении: " + e.getMessage(),
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditDialog() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите запись для редактирования!",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Преобразуем индекс в модели
        int modelRow = table.convertRowIndexToModel(selectedRow);

        // Получаем текущего абонента
        Subscriber currentSubscriber = tableModel.getSubscriber(modelRow);
        if (currentSubscriber == null) return;

        // Получаем текущие телефоны
        java.util.List<PhoneNumber> currentPhones = currentSubscriber.getPhoneNumbers();

        // Создаем диалог с текущими данными
        AddEditDialog dialog = new AddEditDialog(this, "Редактировать абонента",
                currentSubscriber.getLastName(),
                currentSubscriber.getFirstName(),
                currentSubscriber.getMiddleName(),
                currentPhones
        );

        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            try {
                // Создаем обновленного Subscriber
                Subscriber updatedSubscriber = new Subscriber(
                        dialog.getLastName(),
                        dialog.getFirstName(),
                        dialog.getMiddleName()
                );

                // Добавляем все телефоны
                for (PhoneNumber phone : dialog.getPhoneNumbers()) {
                    updatedSubscriber.addPhoneNumber(phone);
                }

                // Обновляем в таблице
                tableModel.updateSubscriber(modelRow, updatedSubscriber);

                JOptionPane.showMessageDialog(this,
                        "Данные успешно обновлены!",
                        "Успех",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this,
                        "Ошибка при обновлении: " + e.getMessage(),
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteSelected() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Выберите запись для удаления!",
                    "Внимание",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Преобразуем индекс в модели
        int modelRow = table.convertRowIndexToModel(selectedRow);

        // Получаем абонента для отображения в сообщении
        Subscriber subscriber = tableModel.getSubscriber(modelRow);
        String name = subscriber.getLastName() + " " + subscriber.getFirstName();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Удалить абонента: " + name + "?",
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            tableModel.removeSubscriber(modelRow);

            JOptionPane.showMessageDialog(this,
                    "Абонент удален!",
                    "Успех",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void zoomTable(double factor) {
        Font currentFont = table.getFont();
        float newSize = currentFont.getSize2D() * (float) factor;

        if (newSize >= 8 && newSize <= 24) {
            Font newFont = currentFont.deriveFont(newSize);
            table.setFont(newFont);
            table.setRowHeight((int) (newSize * 1.5));

            // Также меняем шрифт заголовков
            table.getTableHeader().setFont(newFont.deriveFont(Font.BOLD));
        }
    }

    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
                "Телефонный справочник\n\n" +
                        "Функции:\n" +
                        "• Добавление/редактирование/удаление абонентов\n" +
                        "• Поиск по всем полям\n" +
                        "• Сортировка по клику на заголовок\n" +
                        "• Масштабирование интерфейса\n\n" +
                        "Горячие клавиши:\n" +
                        "Ctrl+N - добавить\n" +
                        "Delete - удалить\n" +
                        "Ctrl+F - поиск",
                "О программе",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

                MainFrame frame = new MainFrame();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Ошибка запуска: " + e.getMessage(),
                        "Ошибка",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}