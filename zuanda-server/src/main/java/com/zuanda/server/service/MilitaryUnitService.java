package com.zuanda.server.service;

import com.zuanda.common.dto.MilitaryUnitDto;
import com.zuanda.server.entity.MilitaryUnitEntity;
import com.zuanda.server.exception.BusinessRuleException;
import com.zuanda.server.exception.ResourceNotFoundException;
import com.zuanda.server.mapper.EntityMapper;
import com.zuanda.server.repository.EquipmentRepository;
import com.zuanda.server.repository.MilitaryUnitRepository;
import com.zuanda.server.repository.ServiceRecordRepository;
import com.zuanda.server.repository.ServicemanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MilitaryUnitService {

    private final MilitaryUnitRepository unitRepository;
    private final ServicemanRepository servicemanRepository;
    private final EquipmentRepository equipmentRepository;
    private final ServiceRecordRepository serviceRecordRepository;
    private final EntityMapper mapper;

    public MilitaryUnitService(MilitaryUnitRepository unitRepository,
                               ServicemanRepository servicemanRepository,
                               EquipmentRepository equipmentRepository,
                               ServiceRecordRepository serviceRecordRepository,
                               EntityMapper mapper) {
        this.unitRepository = unitRepository;
        this.servicemanRepository = servicemanRepository;
        this.equipmentRepository = equipmentRepository;
        this.serviceRecordRepository = serviceRecordRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<MilitaryUnitDto> findAll() {
        return unitRepository.findAllByOrderByUnitNumberAsc().stream()
                .map(mapper::toDto)
                .toList();
    }

    public MilitaryUnitDto create(MilitaryUnitDto dto) {
        validate(dto, null);
        MilitaryUnitEntity entity = new MilitaryUnitEntity(
                dto.getUnitNumber().trim(),
                dto.getName().trim(),
                dto.getLocation().trim(),
                dto.getBranch()
        );
        return mapper.toDto(unitRepository.save(entity));
    }

    public MilitaryUnitDto update(Long id, MilitaryUnitDto dto) {
        MilitaryUnitEntity entity = unitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Воинская часть с ID " + id + " не найдена."));
        validate(dto, id);

        entity.setUnitNumber(dto.getUnitNumber().trim());
        entity.setName(dto.getName().trim());
        entity.setLocation(dto.getLocation().trim());
        entity.setBranch(dto.getBranch());
        return mapper.toDto(unitRepository.save(entity));
    }

    public void delete(Long id) {
        MilitaryUnitEntity entity = unitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Воинская часть с ID " + id + " не найдена."));

        long soldiersCount = servicemanRepository.countByUnitId(id);
        if (soldiersCount > 0) {
            throw new BusinessRuleException(
                    "Нельзя удалить часть " + entity.getUnitNumber() + ": в ней числятся военнослужащие (" + soldiersCount + " чел.)."
            );
        }

        long equipmentCount = equipmentRepository.countByUnitId(id);
        if (equipmentCount > 0) {
            throw new BusinessRuleException(
                    "Нельзя удалить часть " + entity.getUnitNumber() + ": к ней приписано снаряжение (" + equipmentCount + " ед.)."
            );
        }

        if (serviceRecordRepository.existsByTargetUnitId(id)) {
            throw new BusinessRuleException(
                    "Нельзя удалить часть " + entity.getUnitNumber() + ": она фигурирует в архивных приказах о переводе."
            );
        }

        unitRepository.delete(entity);
    }

    private void validate(MilitaryUnitDto dto, Long editingId) {
        if (dto.getUnitNumber() == null || dto.getUnitNumber().isBlank()) {
            throw new IllegalArgumentException("Номер воинской части не может быть пустым.");
        }
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException("Наименование воинской части не может быть пустым.");
        }
        if (dto.getLocation() == null || dto.getLocation().isBlank()) {
            throw new IllegalArgumentException("Укажите место дислокации (провинцию Зуанды).");
        }
        if (dto.getBranch() == null) {
            throw new IllegalArgumentException("Необходимо выбрать род войск.");
        }

        String trimmedNumber = dto.getUnitNumber().trim();
        boolean exists = (editingId == null)
                ? unitRepository.existsByUnitNumberIgnoreCase(trimmedNumber)
                : unitRepository.existsByUnitNumberIgnoreCaseAndIdNot(trimmedNumber, editingId);
        if (exists) {
            throw new BusinessRuleException("Воинская часть с номером «" + trimmedNumber + "» уже существует.");
        }
    }
}
