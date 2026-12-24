package com.zuanda.client.ui.dialog;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

public abstract class BaseFormDialog extends JDialog {

    private final JPanel formPanel;
    private int currentRow = 0;
    private boolean confirmed = false;

    protected BaseFormDialog(Frame owner, String title) {
        super(owner, title, true);
        setLayout(new BorderLayout(10, 10));

        formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 6, 16));

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        JButton saveButton = new JButton("Сохранить");
        JButton cancelButton = new JButton("Отмена");

        saveButton.addActionListener(e -> {
            if (validateAndSave()) {
                confirmed = true;
                dispose();
            }
        });
        cancelButton.addActionListener(e -> dispose());

        buttonsPanel.add(saveButton);
        buttonsPanel.add(cancelButton);
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(0, 8, 4, 8));

        getRootPane().setDefaultButton(saveButton);
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        add(formPanel, BorderLayout.CENTER);
        add(buttonsPanel, BorderLayout.SOUTH);
    }

    protected void addField(String labelText, JComponent component) {
        GridBagConstraints gbcLabel = new GridBagConstraints();
        gbcLabel.gridx = 0;
        gbcLabel.gridy = currentRow;
        gbcLabel.anchor = GridBagConstraints.WEST;
        gbcLabel.insets = new Insets(5, 0, 5, 12);
        formPanel.add(new JLabel(labelText), gbcLabel);

        GridBagConstraints gbcComp = new GridBagConstraints();
        gbcComp.gridx = 1;
        gbcComp.gridy = currentRow;
        gbcComp.weightx = 1.0;
        gbcComp.fill = GridBagConstraints.HORIZONTAL;
        gbcComp.insets = new Insets(5, 0, 5, 0);
        formPanel.add(component, gbcComp);

        currentRow++;
    }

    protected void addHint(String text) {
        JLabel hint = new JLabel(text);
        hint.setFont(hint.getFont().deriveFont(Font.ITALIC, 11.5f));
        hint.setForeground(UIManager.getColor("Label.disabledForeground"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = currentRow;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(4, 0, 6, 0);
        formPanel.add(hint, gbc);

        currentRow++;
    }

    protected void finishLayout(int minWidth) {
        pack();
        if (getWidth() < minWidth) {
            setSize(minWidth, getHeight());
        }
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }

    protected void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Проверка данных", JOptionPane.WARNING_MESSAGE);
    }

    protected abstract boolean validateAndSave();

    public boolean isConfirmed() {
        return confirmed;
    }
}
