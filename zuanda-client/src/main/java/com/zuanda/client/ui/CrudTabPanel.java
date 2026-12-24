package com.zuanda.client.ui;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Pattern;

public class CrudTabPanel<T> extends JPanel {

    @FunctionalInterface
    public interface DataLoader<T> {
        List<T> load() throws Exception;
    }

    @FunctionalInterface
    public interface DeleteAction<T> {
        void delete(T item) throws Exception;
    }

    private final GenericTableModel<T> tableModel;
    private final JTable table;
    private final TableRowSorter<GenericTableModel<T>> sorter;
    private final JTextField searchField;
    private final JLabel statusLabel;
    private final DataLoader<T> loader;
    private final Runnable onAdd;
    private final Consumer<T> onEdit;
    private final DeleteAction<T> onDelete;

    public CrudTabPanel(String[] columns,
                        Class<?>[] columnClasses,
                        Function<T, Object[]> rowMapper,
                        DataLoader<T> loader,
                        Runnable onAdd,
                        Consumer<T> onEdit,
                        DeleteAction<T> onDelete) {
        super(new BorderLayout(8, 8));
        this.loader = loader;
        this.onAdd = onAdd;
        this.onEdit = onEdit;
        this.onDelete = onDelete;

        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 1. Модель и таблица с сортировкой и фильтрацией
        this.tableModel = new GenericTableModel<>(columns, columnClasses, rowMapper);
        this.table = new JTable(tableModel);
        this.table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.table.setRowHeight(26);
        this.table.setAutoCreateRowSorter(false);
        this.table.getTableHeader().setReorderingAllowed(false);

        this.sorter = new TableRowSorter<>(tableModel);
        this.table.setRowSorter(sorter);

        // Двойной клик по строке открывает редактирование
        this.table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    handleEdit();
                }
            }
        });

        // 2. Панель инструментов и строка быстрого поиска
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);

        JButton addButton = new JButton("Добавить");
        JButton editButton = new JButton("Редактировать");
        JButton deleteButton = new JButton("Удалить");
        JButton refreshButton = new JButton("Обновить");

        addButton.addActionListener(e -> onAdd.run());
        editButton.addActionListener(e -> handleEdit());
        deleteButton.addActionListener(e -> handleDelete());
        refreshButton.addActionListener(e -> reload());

        toolBar.add(addButton);
        toolBar.add(Box.createHorizontalStrut(6));
        toolBar.add(editButton);
        toolBar.add(Box.createHorizontalStrut(6));
        toolBar.add(deleteButton);
        toolBar.addSeparator(new Dimension(16, 0));
        toolBar.add(refreshButton);

        searchField = new JTextField(20);
        searchField.putClientProperty("JTextField.placeholderText", "Быстрый поиск по таблице...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchPanel.add(new JLabel("Поиск:"));
        searchPanel.add(searchField);

        JPanel topPanel = new JPanel(new BorderLayout(8, 0));
        topPanel.add(toolBar, BorderLayout.WEST);
        topPanel.add(searchPanel, BorderLayout.EAST);

        // 3. Строка состояния внизу вкладки
        statusLabel = new JLabel("Готово");
        statusLabel.setForeground(UIManager.getColor("Label.disabledForeground"));

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
    }

    public void reload() {
        statusLabel.setText("Загрузка данных с сервера...");
        new SwingWorker<List<T>, Void>() {
            @Override
            protected List<T> doInBackground() throws Exception {
                return loader.load();
            }

            @Override
            protected void done() {
                try {
                    List<T> data = get();
                    tableModel.setItems(data);
                    updateStatusCount();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    statusLabel.setText("Ошибка загрузки данных");
                    showError(unwrapMessage(e));
                }
            }
        }.execute();
    }

    private void handleEdit() {
        T selected = getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите строку в таблице для редактирования.",
                    "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }
        onEdit.accept(selected);
    }

    private void handleDelete() {
        T selected = getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите строку в таблице для удаления.",
                    "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Вы уверены, что хотите удалить выбранную запись?",
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        statusLabel.setText("Выполнение удаления на сервере...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                onDelete.delete(selected);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    reload();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    updateStatusCount();
                    showError(unwrapMessage(e));
                }
            }
        }.execute();
    }

    private T getSelectedItem() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        return tableModel.getItemAt(modelRow);
    }

    private void applyFilter() {
        String text = searchField.getText();
        if (text == null || text.isBlank()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text.trim())));
        }
        updateStatusCount();
    }

    private void updateStatusCount() {
        int total = tableModel.getRowCount();
        int shown = table.getRowCount();
        if (total == shown) {
            statusLabel.setText("Всего записей: " + total);
        } else {
            statusLabel.setText("Показано: " + shown + " из " + total);
        }
    }

    private String unwrapMessage(ExecutionException e) {
        Throwable cause = e.getCause();
        return (cause != null && cause.getMessage() != null) ? cause.getMessage() : e.getMessage();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ограничение целостности / Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
