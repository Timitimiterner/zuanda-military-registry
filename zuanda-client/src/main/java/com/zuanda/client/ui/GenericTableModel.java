package com.zuanda.client.ui;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class GenericTableModel<T> extends AbstractTableModel {

    private final String[] columnNames;
    private final Class<?>[] columnClasses;
    private final Function<T, Object[]> rowMapper;
    private final List<T> items = new ArrayList<>();

    public GenericTableModel(String[] columnNames, Class<?>[] columnClasses, Function<T, Object[]> rowMapper) {
        this.columnNames = columnNames;
        this.columnClasses = columnClasses;
        this.rowMapper = rowMapper;
    }

    public void setItems(List<T> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        fireTableDataChanged();
    }

    public T getItemAt(int modelRow) {
        return items.get(modelRow);
    }

    @Override
    public int getRowCount() {
        return items.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnClasses != null && columnIndex < columnClasses.length) {
            return columnClasses[columnIndex];
        }
        return Object.class;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Object[] row = rowMapper.apply(items.get(rowIndex));
        return row[columnIndex];
    }
}
