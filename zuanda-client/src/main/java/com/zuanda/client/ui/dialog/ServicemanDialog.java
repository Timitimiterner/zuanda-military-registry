package com.zuanda.client.ui.dialog;

import com.zuanda.common.dto.MilitaryUnitDto;
import com.zuanda.common.dto.RankDto;
import com.zuanda.common.dto.ServicemanDto;
import com.zuanda.common.enums.ServicemanStatus;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

public class ServicemanDialog extends BaseFormDialog {

    private final JTextField personalNumberField;
    private final JTextField fullNameField;
    private final JTextField birthDateField;
    private final JTextField enlistmentDateField;
    private final JComboBox<ServicemanStatus> statusBox;
    private final JComboBox<RankDto> rankBox;
    private final JComboBox<MilitaryUnitDto> unitBox;
    private ServicemanDto result;

    public ServicemanDialog(Frame owner, ServicemanDto existing, List<RankDto> ranks, List<MilitaryUnitDto> units) {
        super(owner, existing == null ? "Новый военнослужащий" : "Редактирование военнослужащего");

        personalNumberField = new JTextField(existing != null ? existing.getPersonalNumber() : "ZN-", 24);
        fullNameField = new JTextField(existing != null ? existing.getFullName() : "", 24);
        birthDateField = new JTextField(existing != null ? existing.getBirthDate().toString() : "2002-05-15", 24);
        enlistmentDateField = new JTextField(
                existing != null ? existing.getEnlistmentDate().toString() : LocalDate.now().toString(), 24
        );
        statusBox = new JComboBox<>(ServicemanStatus.values());
        rankBox = new JComboBox<>(ranks.toArray(new RankDto[0]));
        unitBox = new JComboBox<>(units.toArray(new MilitaryUnitDto[0]));

        if (existing != null) {
            statusBox.setSelectedItem(existing.getStatus());
            ranks.stream()
                    .filter(r -> Objects.equals(r.getId(), existing.getRankId()))
                    .findFirst()
                    .ifPresent(rankBox::setSelectedItem);
            units.stream()
                    .filter(u -> Objects.equals(u.getId(), existing.getUnitId()))
                    .findFirst()
                    .ifPresent(unitBox::setSelectedItem);
        }

        addField("Личный жетон:", personalNumberField);
        addField("ФИО:", fullNameField);
        addField("Дата рождения (ГГГГ-ММ-ДД):", birthDateField);
        addField("Дата призыва (ГГГГ-ММ-ДД):", enlistmentDateField);
        addField("Статус службы:", statusBox);
        addField("Воинское звание:", rankBox);
        addField("Воинская часть:", unitBox);
        addHint("По закону Зуанды возраст при призыве должен быть не меньше 18 лет.");

        finishLayout(520);
    }

    @Override
    protected boolean validateAndSave() {
        String badge = personalNumberField.getText().trim();
        String fullName = fullNameField.getText().trim();
        if (badge.isEmpty() || fullName.isEmpty()) {
            showValidationError("Укажите личный жетон и ФИО военнослужащего.");
            return false;
        }

        LocalDate birthDate;
        LocalDate enlistmentDate;
        try {
            birthDate = LocalDate.parse(birthDateField.getText().trim());
            enlistmentDate = LocalDate.parse(enlistmentDateField.getText().trim());
        } catch (DateTimeParseException e) {
            showValidationError("Введите даты в формате ГГГГ-ММ-ДД (например, 2002-05-15).");
            return false;
        }

        RankDto selectedRank = (RankDto) rankBox.getSelectedItem();
        MilitaryUnitDto selectedUnit = (MilitaryUnitDto) unitBox.getSelectedItem();
        if (selectedRank == null || selectedUnit == null) {
            showValidationError("Необходимо сначала создать хотя бы одно звание и одну воинскую часть.");
            return false;
        }

        result = new ServicemanDto(
                null,
                badge,
                fullName,
                birthDate,
                enlistmentDate,
                (ServicemanStatus) statusBox.getSelectedItem(),
                selectedRank.getId(),
                selectedRank.getName(),
                selectedUnit.getId(),
                selectedUnit.getUnitNumber(),
                selectedUnit.getName()
        );
        return true;
    }

    public ServicemanDto getResult() {
        return result;
    }
}
