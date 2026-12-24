package com.zuanda.client.ui.dialog;

import com.zuanda.common.dto.MilitaryUnitDto;
import com.zuanda.common.enums.MilitaryBranch;

import javax.swing.*;
import java.awt.*;

public class MilitaryUnitDialog extends BaseFormDialog {

    private final JTextField numberField;
    private final JTextField nameField;
    private final JTextField locationField;
    private final JComboBox<MilitaryBranch> branchBox;
    private MilitaryUnitDto result;

    public MilitaryUnitDialog(Frame owner, MilitaryUnitDto existing) {
        super(owner, existing == null ? "Новая воинская часть" : "Редактирование воинской части");

        numberField = new JTextField(existing != null ? existing.getUnitNumber() : "в/ч ", 24);
        nameField = new JTextField(existing != null ? existing.getName() : "", 24);
        locationField = new JTextField(existing != null ? existing.getLocation() : "", 24);
        branchBox = new JComboBox<>(MilitaryBranch.values());

        if (existing != null && existing.getBranch() != null) {
            branchBox.setSelectedItem(existing.getBranch());
        }

        addField("Номер части:", numberField);
        addField("Наименование:", nameField);
        addField("Провинция / дислокация:", locationField);
        addField("Род войск:", branchBox);

        finishLayout(470);
    }

    @Override
    protected boolean validateAndSave() {
        String number = numberField.getText().trim();
        String name = nameField.getText().trim();
        String location = locationField.getText().trim();

        if (number.isEmpty() || name.isEmpty() || location.isEmpty()) {
            showValidationError("Заполните все поля карточки воинской части.");
            return false;
        }

        result = new MilitaryUnitDto(
                null,
                number,
                name,
                location,
                (MilitaryBranch) branchBox.getSelectedItem()
        );
        return true;
    }

    public MilitaryUnitDto getResult() {
        return result;
    }
}
