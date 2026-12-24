package com.zuanda.server.service;

import com.zuanda.common.dto.EquipmentDto;
import com.zuanda.common.enums.EquipmentCondition;
import com.zuanda.common.enums.ServicemanStatus;
import com.zuanda.server.entity.EquipmentEntity;
import com.zuanda.server.entity.MilitaryUnitEntity;
import com.zuanda.server.entity.ServicemanEntity;
import com.zuanda.server.exception.BusinessRuleException;
import com.zuanda.server.exception.ResourceNotFoundException;
import com.zuanda.server.mapper.EntityMapper;
import com.zuanda.server.repository.EquipmentRepository;
import com.zuanda.server.repository.MilitaryUnitRepository;
import com.zuanda.server.repository.ServicemanRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;
    private final MilitaryUnitRepository unitRepository;
    private final ServicemanRepository servicemanRepository;
    private final EntityMapper mapper;

    public EquipmentService(EquipmentRepository equipmentRepository,
                            MilitaryUnitRepository unitRepository,
                            ServicemanRepository servicemanRepository,
                            EntityMapper mapper) {
        this.equipmentRepository = equipmentRepository;
        this.unitRepository = unitRepository;
        this.servicemanRepository = servicemanRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<EquipmentDto> findAll() {
        return equipmentRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(mapper::toDto)
                .toList();
    }

    public EquipmentDto create(EquipmentDto dto) {
        validateBasicFields(dto, null);
        MilitaryUnitEntity unit = findUnit(dto.getUnitId());
        ServicemanEntity assignedTo = resolveAndValidateAssignee(dto, unit);

        EquipmentEntity entity = new EquipmentEntity(
                dto.getSerialNumber().trim(),
                dto.getName().trim(),
                dto.getType(),
                dto.getCondition(),
                unit,
                assignedTo
        );
        return mapper.toDto(equipmentRepository.save(entity));
    }

    public EquipmentDto update(Long id, EquipmentDto dto) {
        EquipmentEntity entity = equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Снаряжение с ID " + id + " не найдено."));
        validateBasicFields(dto, id);

        MilitaryUnitEntity unit = findUnit(dto.getUnitId());
        ServicemanEntity assignedTo = resolveAndValidateAssignee(dto, unit);

        entity.setSerialNumber(dto.getSerialNumber().trim());
        entity.setName(dto.getName().trim());
        entity.setType(dto.getType());
        entity.setCondition(dto.getCondition());
        entity.setUnit(unit);
        entity.setAssignedTo(assignedTo);

        return mapper.toDto(equipmentRepository.save(entity));
    }

    public void delete(Long id) {
        EquipmentEntity entity = equipmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Снаряжение с ID " + id + " не найдено."));

        if (entity.getAssignedTo() != null) {
            throw new BusinessRuleException(
                    "Нельзя удалить «" + entity.getName() + "»: имущество выдано на руки (" +
                            entity.getAssignedTo().getFullName() + "). Сначала оформите возврат на склад."
            );
        }

        equipmentRepository.delete(entity);
    }

    private void validateBasicFields(EquipmentDto dto, Long editingId) {
        if (dto.getSerialNumber() == null || dto.getSerialNumber().isBlank()) {
            throw new IllegalArgumentException("Укажите серийный номер.");
        }
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException("Укажите наименование вооружения или снаряжения.");
        }
        if (dto.getType() == null) {
            throw new IllegalArgumentException("Выберите тип снаряжения.");
        }
        if (dto.getCondition() == null) {
            throw new IllegalArgumentException("Выберите техническое состояние.");
        }

        String trimmedSerial = dto.getSerialNumber().trim();
        boolean exists = (editingId == null)
                ? equipmentRepository.existsBySerialNumberIgnoreCase(trimmedSerial)
                : equipmentRepository.existsBySerialNumberIgnoreCaseAndIdNot(trimmedSerial, editingId);
        if (exists) {
            throw new BusinessRuleException("Предмет с серийным номером «" + trimmedSerial + "» уже числится на учёте.");
        }
    }

    private MilitaryUnitEntity findUnit(Long unitId) {
        if (unitId == null) {
            throw new IllegalArgumentException("Необходимо выбрать воинскую часть приписки.");
        }
        return unitRepository.findById(unitId)
                .orElseThrow(() -> new ResourceNotFoundException("Указанная воинская часть не найдена."));
    }

    private ServicemanEntity resolveAndValidateAssignee(EquipmentDto dto, MilitaryUnitEntity unit) {
        if (dto.getAssignedToId() == null) {
            return null;
        }
        if (dto.getCondition() == EquipmentCondition.WRITTEN_OFF) {
            throw new BusinessRuleException("Нельзя выдать списанное снаряжение военнослужащему.");
        }
        ServicemanEntity serviceman = servicemanRepository.findById(dto.getAssignedToId())
                .orElseThrow(() -> new ResourceNotFoundException("Указанный военнослужащий не найден."));

        if (serviceman.getStatus() == ServicemanStatus.DISCHARGED) {
            throw new BusinessRuleException(
                    "Нельзя закрепить снаряжение за уволенным военнослужащим (" + serviceman.getFullName() + ")."
            );
        }
        if (!serviceman.getUnit().getId().equals(unit.getId())) {
            throw new BusinessRuleException(
                    "Военнослужащий служит в " + serviceman.getUnit().getUnitNumber() +
                            ", а снаряжение приписано к " + unit.getUnitNumber() + ". Выдача из чужой части запрещена."
            );
        }
        return serviceman;
    }
}
