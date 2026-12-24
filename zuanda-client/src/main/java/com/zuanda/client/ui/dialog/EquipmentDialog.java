package com.zuanda.client.ui.dialog;

import com.zuanda.common.dto.EquipmentDto;
import com.zuanda.common.dto.MilitaryUnitDto;
import com.zuanda.common.dto.ServicemanDto;
import com.zuanda.common.enums.EquipmentCondition;
import com.zuanda.common.enums.EquipmentType;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Objects;

public class EquipmentDialog extends BaseFormDialog {

    private final JTextField serialField;
    private final JTextField nameField;
    private final JComboBox<EquipmentType> typeBox;
    private final JComboBox<EquipmentCondition> conditionBox;
    private final JComboBox<MilitaryUnitDto> unitBox;
    private final JComboBox<ServicemanDto> assignedBox;
    private final ServicemanDto warehousePlaceholder = new ServicemanDto(); // id == null -> "— На складе —"
    private EquipmentDto result;

    public EquipmentDialog(Frame owner, EquipmentDto existing,
                           List<MilitaryUnitDto> units, List<ServicemanDto> servicemen) {
        super(owner, existing == null ? "Новое вооружение / снаряжение" : "Редактирование снаряжения");

        serialField = new JTextField(existing != null ? existing.getSerialNumber() : "", 24);
        nameField = new JTextField(existing != null ? existing.getName() : "", 24);
        typeBox = new JComboBox<>(EquipmentType.values());
        conditionBox = new JComboBox<>(EquipmentCondition.values());
        unitBox = new JComboBox<>(units.toArray(new MilitaryUnitDto[0]));

        assignedBox = new JComboBox<>();
        assignedBox.addItem(warehousePlaceholder);
        for (ServicemanDto sm : servicemen) {
            assignedBox.addItem(sm);
        }

        if (existing != null) {
            typeBox.setSelectedItem(existing.getType());
            conditionBox.setSelectedItem(existing.getCondition());
            units.stream()
                    .filter(u -> Objects.equals(u.getId(), existing.getUnitId()))
                    .findFirst()
                    .ifPresent(unitBox::setSelectedItem);

            if (existing.getAssignedToId() != null) {
                servicemen.stream()
                        .filter(s -> Objects.equals(s.getId(), existing.getAssignedToId()))
                        .findFirst()
                        .ifPresent(assignedBox::setSelectedItem);
            } else {
                assignedBox.setSelectedItem(warehousePlaceholder);
            }
        }

        addField("Серийный номер:", serialField);
        addField("Наименование:", nameField);
        addField("Тип имущества:", typeBox);
        addField("Техническое состояние:", conditionBox);
        addField("Воинская часть приписки:", unitBox);
        addField("Закреплено за:", assignedBox);
        addHint("Выдать можно только несписанное имущество бойцу из той же части.");

        finishLayout(520);
    }

    @Override
    protected boolean validateAndSave() {
        String serial = serialField.getText().trim();
        String name = nameField.getText().trim();
        if (serial.isEmpty() || name.isEmpty()) {
            showValidationError("Укажите серийный номер и наименование.");
            return false;
        }

        MilitaryUnitDto unit = (MilitaryUnitDto) unitBox.getSelectedItem();
        if (unit == null) {
            showValidationError("Выберите воинскую часть приписки.");
            return false;
        }

        ServicemanDto assigned = (ServicemanDto) assignedBox.getSelectedItem();
        Long assignedId = (assigned != null && assigned.getId() != null) ? assigned.getId() : null;
        String assignedName = (assignedId != null) ? assigned.getFullName() : null;

        result = new EquipmentDto(
                null,
                serial,
                name,
                (EquipmentType) typeBox.getSelectedItem(),
                (EquipmentCondition) conditionBox.getSelectedItem(),
                unit.getId(),
                unit.getUnitNumber(),
                assignedId,
                assignedName
        );
        return true;
    }

    public EquipmentDto getResult() {
        return result;
    }
}
