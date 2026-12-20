package com.carrental.ui;

import com.carrental.exception.ValidationException;
import java.awt.BorderLayout;
import java.util.List;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Read-only, sortable table that holds domain objects instead of raw rows. */
public class EntityTable<T> extends JPanel {
    private final JTable table;
    private final DefaultTableModel model;
    private final Function<T, Object[]> rowMapper;
    private List<T> items = List.of();

    public EntityTable(String[] columns, Function<T, Object[]> rowMapper) {
        super(new BorderLayout());
        this.rowMapper = rowMapper;
        this.model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        this.table = new JTable(model);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void setItems(List<T> newItems) {
        items = List.copyOf(newItems);
        model.setRowCount(0);
        for (T item : items) {
            model.addRow(rowMapper.apply(item));
        }
        fitColumns();
    }

    /** Sizes every column to its widest content. */
    private void fitColumns() {
        for (int c = 0; c < table.getColumnCount(); c++) {
            int width = table.getTableHeader().getDefaultRenderer()
                    .getTableCellRendererComponent(table, table.getColumnName(c), false, false, -1, c)
                    .getPreferredSize().width;
            for (int r = 0; r < table.getRowCount(); r++) {
                width = Math.max(width, table.prepareRenderer(table.getCellRenderer(r, c), r, c).getPreferredSize().width);
            }
            table.getColumnModel().getColumn(c).setPreferredWidth(width + 24);
        }
    }

    public T requireSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new ValidationException("Select a row in the table first.");
        }
        return items.get(table.convertRowIndexToModel(row));
    }

    /** Selected item or null when nothing is selected. */
    public T requireSelectedOrNull() {
        int row = table.getSelectedRow();
        return row < 0 ? null : items.get(table.convertRowIndexToModel(row));
    }
}
