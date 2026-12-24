package com.zuanda.client.ui.dialog;

import com.zuanda.common.dto.MilitaryUnitDto;
import com.zuanda.common.dto.RankDto;
import com.zuanda.common.dto.ServiceRecordDto;
import com.zuanda.common.dto.ServicemanDto;
import com.zuanda.common.enums.ServiceRecordType;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

public class ServiceRecordDialog extends BaseFormDialog {

    private final JTextField orderNumberField;
    private final JTextField orderDateField;
    private final JComboBox<ServiceRecordType> typeBox;
    private final JComboBox<ServicemanDto> servicemanBox;
    private final JComboBox<RankDto> targetRankBox;
    private final JComboBox<MilitaryUnitDto> targetUnitBox;
    private final JTextArea descriptionArea;
    private final boolean editingMode;
    private ServiceRecordDto result;

    public ServiceRecordDialog(Frame owner, ServiceRecordDto existing,
                               List<ServicemanDto> servicemen,
                               List<RankDto> ranks,
                               List<MilitaryUnitDto> units) {
        super(owner, existing == null ? "Новый приказ / запись службы" : "Редактирование описания приказа");
        this.editingMode = (existing != null);

        orderNumberField = new JTextField(existing != null ? existing.getOrderNumber() : "ПР-2026/", 24);
        orderDateField = new JTextField(
                existing != null ? existing.getOrderDate().toString() : LocalDate.now().toString(), 24
        );
        typeBox = new JComboBox<>(ServiceRecordType.values());
        servicemanBox = new JComboBox<>(servicemen.toArray(new ServicemanDto[0]));
        targetRankBox = new JComboBox<>(ranks.toArray(new RankDto[0]));
        targetUnitBox = new JComboBox<>(units.toArray(new MilitaryUnitDto[0]));

        descriptionArea = new JTextArea(existing != null ? existing.getDescription() : "", 4, 24);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);

        if (existing != null) {
            typeBox.setSelectedItem(existing.getRecordType());
            servicemen.stream()
                    .filter(s -> Objects.equals(s.getId(), existing.getServicemanId()))
                    .findFirst()
                    .ifPresent(servicemanBox::setSelectedItem);
            if (existing.getTargetRankId() != null) {
                ranks.stream()
                        .filter(r -> Objects.equals(r.getId(), existing.getTargetRankId()))
                        .findFirst()
                        .ifPresent(targetRankBox::setSelectedItem);
            }
            if (existing.getTargetUnitId() != null) {
                units.stream()
                        .filter(u -> Objects.equals(u.getId(), existing.getTargetUnitId()))
                        .findFirst()
                        .ifPresent(targetUnitBox::setSelectedItem);
            }
        }

        addField("Номер приказа:", orderNumberField);
        addField("Дата приказа (ГГГГ-ММ-ДД):", orderDateField);
        addField("Тип приказа:", typeBox);
        addField("Военнослужащий:", servicemanBox);
        addField("Новое звание (для повышения):", targetRankBox);
        addField("Новая часть (для перевода):", targetUnitBox);
        addField("Описание / основание:", descriptionScroll);

        if (editingMode) {
            // Архивная неизменяемость: блокируем все ключевые поля, кроме описания
            orderNumberField.setEnabled(false);
            orderDateField.setEnabled(false);
            typeBox.setEnabled(false);
            servicemanBox.setEnabled(false);
            targetRankBox.setEnabled(false);
            targetUnitBox.setEnabled(false);
            addHint("Проведённый приказ защищён от изменений — доступно редактирование только описания.");
        } else {
            typeBox.addActionListener(e -> updateTargetFieldsState());
            updateTargetFieldsState();
            addHint("Приказы о повышении, переводе и увольнении автоматически обновляют карточку бойца.");
        }

        finishLayout(550);
    }

    private void updateTargetFieldsState() {
        ServiceRecordType selectedType = (ServiceRecordType) typeBox.getSelectedItem();
        targetRankBox.setEnabled(selectedType == ServiceRecordType.PROMOTION);
        targetUnitBox.setEnabled(selectedType == ServiceRecordType.TRANSFER);
    }

    @Override
    protected boolean validateAndSave() {
        String orderNumber = orderNumberField.getText().trim();
        String description = descriptionArea.getText().trim();
        if (orderNumber.isEmpty() || description.isEmpty()) {
            showValidationError("Заполните номер приказа и его описание.");
            return false;
        }

        LocalDate orderDate;
        try {
            orderDate = LocalDate.parse(orderDateField.getText().trim());
        } catch (DateTimeParseException e) {
            showValidationError("Введите дату приказа в формате ГГГГ-ММ-ДД.");
            return false;
        }

        ServicemanDto serviceman = (ServicemanDto) servicemanBox.getSelectedItem();
        if (serviceman == null) {
            showValidationError("Выберите военнослужащего.");
            return false;
        }

        ServiceRecordType type = (ServiceRecordType) typeBox.getSelectedItem();
        Long targetRankId = null;
        String targetRankName = null;
        Long targetUnitId = null;
        String targetUnitNumber = null;

        if (!editingMode && type == ServiceRecordType.PROMOTION) {
            RankDto rank = (RankDto) targetRankBox.getSelectedItem();
            if (rank == null) {
                showValidationError("Выберите новое воинское звание.");
                return false;
            }
            targetRankId = rank.getId();
            targetRankName = rank.getName();
        } else if (!editingMode && type == ServiceRecordType.TRANSFER) {
            MilitaryUnitDto unit = (MilitaryUnitDto) targetUnitBox.getSelectedItem();
            if (unit == null) {
                showValidationError("Выберите новую воинскую часть.");
                return false;
            }
            targetUnitId = unit.getId();
            targetUnitNumber = unit.getUnitNumber();
        }

        result = new ServiceRecordDto(
                null,
                orderNumber,
                orderDate,
                type,
                description,
                serviceman.getId(),
                serviceman.getFullName(),
                targetRankId,
                targetRankName,
                targetUnitId,
                targetUnitNumber
        );
        return true;
    }

    public ServiceRecordDto getResult() {
        return result;
    }
}
