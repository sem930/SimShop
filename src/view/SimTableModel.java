package view;

import model.SimSale;
import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SimTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {"№", "Дата", "ФИО", "Телефон", "Тариф", "Цена ₽", "Паспорт"};
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private List<SimSale> rows = new ArrayList<>();

    public void setRows(List<SimSale> list) {
        this.rows = new ArrayList<>(list);
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        SimSale item = rows.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> rowIndex + 1;
            case 1 -> item.date() != null ? item.date().format(FORMATTER) : "";
            case 2 -> item.fullName();
            case 3 -> item.phone();
            case 4 -> item.tariff();
            case 5 -> item.price();
            case 6 -> item.passportSeries() + " " + item.passportNumber();
            default -> "";
        };
    }
}