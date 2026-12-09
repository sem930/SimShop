package view;

import model.SimSale;
import model.SimShopModel;
import presenter.SimShopListener;
import presenter.SimShopPresenter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

public class SimShopFrame extends JFrame implements SimShopView {
    private final JTextField fullNameField = new JTextField(15);
    private final JTextField seriesField = new JTextField(10);
    private final JTextField numberField = new JTextField(10);
    private final JTextField codeField = new JTextField(10);
    private final JTextField phoneField = new JTextField(15);
    private final JTextField dateField = new JTextField(10);
    private final JComboBox<String> tariffBox = new JComboBox<>(new String[]{
            "Старт", "Оптимум", "Безлим", "Премиум"
    });
    private final JButton addButton = new JButton("Оформить");
    private final JLabel errorLabel = new JLabel(" ");

    private final JComboBox<String> filterTariffBox = new JComboBox<>(new String[]{
            "Все", "Старт", "Оптимум", "Безлим", "Премиум"
    });
    private final JTextField filterNameField = new JTextField(15);
    private final JLabel shownLabel = new JLabel("Показано 0 из 0 записей");

    private final SimTableModel tableModel = new SimTableModel();
    private final JTable table = new JTable(tableModel);

    private final JComboBox<String> periodBox = new JComboBox<>(new String[]{
            "День", "Неделя", "Месяц", "Год"
    });
    private final JLabel periodCountLabel = new JLabel("0", SwingConstants.CENTER);

    private final JComboBox<String> statTariffBox = new JComboBox<>(new String[]{
            "Старт", "Оптимум", "Безлим", "Премиум"
    });
    private final JLabel tariffRevenueLabel = new JLabel("0 ₽", SwingConstants.CENTER);

    private final DefaultListModel<String> top3Model = new DefaultListModel<>();
    private final JList<String> top3List = new JList<>(top3Model);

    private final JLabel statusLeftLabel = new JLabel("Записей: 0   Выручка: 0 ₽   Средний чек: —");
    private final JLabel statusRightLabel = new JLabel("Уникальных клиентов: 0");

    private final SimShopPresenter presenter;

    public SimShopFrame(SimShopModel model) {
        this.presenter = new SimShopPresenter(this, model);

        setTitle("Салон связи — оформление SIM-карт");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        buildLayout();
        setSize(980, 680);
        setLocationRelativeTo(null);
        presenter.start();
    }

    private void buildLayout() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));

        // 1. Форма оформления
        JPanel formFields = new JPanel(new GridLayout(4, 4, 6, 4));
        formFields.add(new JLabel("ФИО клиента:"));
        formFields.add(new JLabel("Серия паспорта:"));
        formFields.add(new JLabel("Номер паспорта:"));
        formFields.add(new JLabel("Код подразделения:"));

        formFields.add(fullNameField);
        formFields.add(seriesField);
        formFields.add(numberField);
        formFields.add(codeField);

        formFields.add(new JLabel("Номер телефона:"));
        formFields.add(new JLabel("Дата оформления:"));
        formFields.add(new JLabel("Тариф:"));
        formFields.add(new JLabel(" "));

        formFields.add(phoneField);
        formFields.add(dateField);
        formFields.add(tariffBox);

        JPanel actionBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        errorLabel.setForeground(Color.RED);
        actionBox.add(addButton);
        actionBox.add(errorLabel);
        formFields.add(actionBox);

        JPanel formPanel = new JPanel(new BorderLayout());
        formPanel.setBorder(new TitledBorder("Новое оформление"));
        formPanel.add(formFields, BorderLayout.CENTER);

        // 2. Панель фильтров
        JPanel filterLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8,


                4));
        filterLeft.add(new JLabel("Тариф:"));
        filterLeft.add(filterTariffBox);
        filterLeft.add(new JLabel("ФИО содержит:"));
        filterLeft.add(filterNameField);
        filterLeft.add(new JLabel("Пересчёт автоматический"));

        JPanel filterPanel = new JPanel(new BorderLayout(8, 0));
        filterPanel.setBorder(new TitledBorder("Фильтры"));
        filterPanel.add(filterLeft, BorderLayout.WEST);
        filterPanel.add(shownLabel, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.add(formPanel, BorderLayout.NORTH);
        top.add(filterPanel, BorderLayout.SOUTH);

        // 3. Таблица журнала
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(new TitledBorder("Журнал оформлений (только чтение)"));
        table.getTableHeader().setReorderingAllowed(false);
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // 4. Три карточки статистики
        JPanel periodCard = new JPanel(new BorderLayout(4, 4));
        periodCard.setBorder(new TitledBorder("Оформлено за период"));
        JPanel periodTop = new JPanel(new BorderLayout(6, 0));
        periodTop.add(new JLabel("Период:"), BorderLayout.WEST);
        periodTop.add(periodBox, BorderLayout.CENTER);
        periodCountLabel.setFont(periodCountLabel.getFont().deriveFont(Font.BOLD, 24f));
        periodCard.add(periodTop, BorderLayout.NORTH);
        periodCard.add(periodCountLabel, BorderLayout.CENTER);
        periodCard.add(new JLabel("номеров за выбранный период", SwingConstants.CENTER), BorderLayout.SOUTH);

        JPanel revCard = new JPanel(new BorderLayout(4, 4));
        revCard.setBorder(new TitledBorder("Выручка по тарифу"));
        JPanel revTop = new JPanel(new BorderLayout(6, 0));
        revTop.add(new JLabel("Тариф:"), BorderLayout.WEST);
        revTop.add(statTariffBox, BorderLayout.CENTER);
        tariffRevenueLabel.setFont(tariffRevenueLabel.getFont().deriveFont(Font.BOLD, 24f));
        revCard.add(revTop, BorderLayout.NORTH);
        revCard.add(tariffRevenueLabel, BorderLayout.CENTER);
        revCard.add(new JLabel("выручка по выбранному тарифу", SwingConstants.CENTER), BorderLayout.SOUTH);

        JPanel top3Card = new JPanel(new BorderLayout(4, 4));
        top3Card.setBorder(new TitledBorder("Топ-3 тарифа"));
        top3Card.add(new JScrollPane(top3List), BorderLayout.CENTER);

        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 8, 0));
        cardsPanel.setPreferredSize(new Dimension(0, 145));
        cardsPanel.add(periodCard);
        cardsPanel.add(revCard);
        cardsPanel.add(top3Card);

        // 5. Строка состояния
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(new EmptyBorder(4, 4, 0, 4));
        statusPanel.add(statusLeftLabel, BorderLayout.WEST);
        statusPanel.add(statusRightLabel, BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.add(cardsPanel, BorderLayout.CENTER);
        bottom.add(statusPanel, BorderLayout.SOUTH);

        root.add(top, BorderLayout.NORTH);
        root.add(tablePanel, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);
        setContentPane(root);

        // Обработчики событий в одну строку
        addButton.addActionListener(e -> presenter.onAdd());
        filterTariffBox.addActionListener(e -> presenter.onFilterChanged());
        periodBox.addActionListener(e -> presenter.onPeriodChanged());
        statTariffBox.addActionListener(e -> presenter.onStatTariffChanged());

        filterNameField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { presenter.onFilterChanged(); }
            @Override public void removeUpdate(DocumentEvent e)  { presenter.onFilterChanged(); }
            @Override public void changedUpdate(DocumentEvent e) { presenter.onFilterChanged(); }
        });
    }

    @Override
    public String[] formValues() {
        return new String[]{


                fullNameField.getText(),
                seriesField.getText(),
                numberField.getText(),
                codeField.getText(),
                phoneField.getText(),
                dateField.getText(),
                (String) tariffBox.getSelectedItem()
        };
    }

    @Override public String filterTariff() { return (String) filterTariffBox.getSelectedItem(); }
    @Override public String filterName()   { return filterNameField.getText(); }
    @Override public String statPeriod()   { return (String) periodBox.getSelectedItem(); }
    @Override public String statTariff()   { return (String) statTariffBox.getSelectedItem(); }

    @Override
    public void showTable(List<SimSale> list) {
        tableModel.setRows(list);
    }

    @Override
    public void showStatus(int shown, int total, int revenue, String average) {
        shownLabel.setText("Показано " + shown + " из " + total + " записей");
        statusLeftLabel.setText("Записей: " + shown + "   Выручка: " + revenue + " ₽   Средний чек: " + average + (average.equals("—") ? "" : " ₽"));
    }

    @Override
    public void showPeriodCount(int n) {
        periodCountLabel.setText(String.valueOf(n));
    }

    @Override
    public void showTariffRevenue(int sum) {
        tariffRevenueLabel.setText(sum + " ₽");
    }

    @Override
    public void showTop3(List<String> lines) {
        top3Model.clear();
        for (String line : lines) {
            top3Model.addElement(line);
        }
    }

    @Override
    public void showUnique(int n) {
        statusRightLabel.setText("Уникальных клиентов: " + n);
    }

    @Override
    public void showError(String message) {
        errorLabel.setText(message);
        JOptionPane.showMessageDialog(this, message, "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void clearError() {
        errorLabel.setText(" ");
    }
}