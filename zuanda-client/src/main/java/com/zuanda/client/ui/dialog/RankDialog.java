package com.zuanda.client.ui.dialog;

import com.zuanda.common.dto.RankDto;
import com.zuanda.common.enums.RankCategory;

import javax.swing.*;
import java.awt.*;

public class RankDialog extends BaseFormDialog {

    private final JTextField nameField;
    private final JComboBox<RankCategory> categoryBox;
    private final JSpinner levelSpinner;
    private final JTextField salaryField;
    private RankDto result;

    public RankDialog(Frame owner, RankDto existing) {
        super(owner, existing == null ? "Новое воинское звание" : "Редактирование звания");

        nameField = new JTextField(existing != null ? existing.getName() : "", 22);
        categoryBox = new JComboBox<>(RankCategory.values());
        levelSpinner = new JSpinner(new SpinnerNumberModel(
                existing != null ? existing.getHierarchyLevel() : 1, 1, 100, 1
        ));
        salaryField = new JTextField(existing != null ? String.valueOf(existing.getBaseSalary()) : "40000", 22);

        if (existing != null && existing.getCategory() != null) {
            categoryBox.setSelectedItem(existing.getCategory());
        }

        addField("Название звания:", nameField);
        addField("Категория:", categoryBox);
        addField("Уровень иерархии:", levelSpinner);
        addField("Базовый оклад (зуанд):", salaryField);

        finishLayout(440);
    }

    @Override
    protected boolean validateAndSave() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            showValidationError("Введите название воинского звания.");
            return false;
        }
        double salary;
        try {
            salary = Double.parseDouble(salaryField.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            showValidationError("Базовый оклад должен быть числом.");
            return false;
        }
        if (salary < 0) {
            showValidationError("Базовый оклад не может быть отрицательным.");
            return false;
        }

        result = new RankDto(
                null,
                name,
                (RankCategory) categoryBox.getSelectedItem(),
                (Integer) levelSpinner.getValue(),
                salary
        );
        return true;
    }

    public RankDto getResult() {
        return result;
    }
}
