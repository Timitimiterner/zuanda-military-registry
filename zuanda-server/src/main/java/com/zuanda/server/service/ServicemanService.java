package com.zuanda.server.service;

import com.zuanda.common.dto.ServicemanDto;
import com.zuanda.common.enums.ServicemanStatus;
import com.zuanda.server.entity.MilitaryUnitEntity;
import com.zuanda.server.entity.RankEntity;
import com.zuanda.server.entity.ServicemanEntity;
import com.zuanda.server.exception.BusinessRuleException;
import com.zuanda.server.exception.ResourceNotFoundException;
import com.zuanda.server.mapper.EntityMapper;
import com.zuanda.server.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
@Transactional
public class ServicemanService {

    private final ServicemanRepository servicemanRepository;
    private final RankRepository rankRepository;
    private final MilitaryUnitRepository unitRepository;
    private final EquipmentRepository equipmentRepository;
    private final ServiceRecordRepository serviceRecordRepository;
    private final EntityMapper mapper;

    public ServicemanService(ServicemanRepository servicemanRepository,
                             RankRepository rankRepository,
                             MilitaryUnitRepository unitRepository,
                             EquipmentRepository equipmentRepository,
                             ServiceRecordRepository serviceRecordRepository,
                             EntityMapper mapper) {
        this.servicemanRepository = servicemanRepository;
        this.rankRepository = rankRepository;
        this.unitRepository = unitRepository;
        this.equipmentRepository = equipmentRepository;
        this.serviceRecordRepository = serviceRecordRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<ServicemanDto> findAll() {
        return servicemanRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(mapper::toDto)
                .toList();
    }

    public ServicemanDto create(ServicemanDto dto) {
        validateBasicFields(dto, null);
        RankEntity rank = findRank(dto.getRankId());
        MilitaryUnitEntity unit = findUnit(dto.getUnitId());

        ServicemanEntity entity = new ServicemanEntity(
                dto.getPersonalNumber().trim(),
                dto.getFullName().trim(),
                dto.getBirthDate(),
                dto.getEnlistmentDate(),
                dto.getStatus(),
                rank,
                unit
        );
        return mapper.toDto(servicemanRepository.save(entity));
    }

    public ServicemanDto update(Long id, ServicemanDto dto) {
        ServicemanEntity entity = servicemanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Военнослужащий с ID " + id + " не найден."));
        validateBasicFields(dto, id);

        RankEntity rank = findRank(dto.getRankId());
        MilitaryUnitEntity unit = findUnit(dto.getUnitId());

        long eqCount = equipmentRepository.countByAssignedToId(id);
        if (dto.getStatus() == ServicemanStatus.DISCHARGED && eqCount > 0) {
            throw new BusinessRuleException(
                    "Нельзя уволить военнослужащего в запас, пока за ним числится снаряжение (" + eqCount + " ед.). Сначала верните имущество на склад."
            );
        }
        if (!entity.getUnit().getId().equals(unit.getId()) && eqCount > 0) {
            throw new BusinessRuleException(
                    "Нельзя перевести военнослужащего в другую часть, пока за ним закреплено снаряжение (" + eqCount + " ед.). Сначала сдайте его на склад."
            );
        }

        entity.setPersonalNumber(dto.getPersonalNumber().trim());
        entity.setFullName(dto.getFullName().trim());
        entity.setBirthDate(dto.getBirthDate());
        entity.setEnlistmentDate(dto.getEnlistmentDate());
        entity.setStatus(dto.getStatus());
        entity.setRank(rank);
        entity.setUnit(unit);

        return mapper.toDto(servicemanRepository.save(entity));
    }

    public void delete(Long id) {
        ServicemanEntity entity = servicemanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Военнослужащий с ID " + id + " не найден."));

        long eqCount = equipmentRepository.countByAssignedToId(id);
        if (eqCount > 0) {
            throw new BusinessRuleException(
                    "Нельзя удалить военнослужащего «" + entity.getFullName() + "»: за ним числится снаряжение (" + eqCount + " ед.). Сначала верните его на склад."
            );
        }

        // Очищаем связанные приказы личного дела в той же транзакции, затем удаляем карточку
        serviceRecordRepository.deleteByServicemanId(id);
        serviceRecordRepository.flush();
        servicemanRepository.delete(entity);
    }

    private void validateBasicFields(ServicemanDto dto, Long editingId) {
        if (dto.getPersonalNumber() == null || dto.getPersonalNumber().isBlank()) {
            throw new IllegalArgumentException("Укажите номер личного жетона.");
        }
        if (dto.getFullName() == null || dto.getFullName().isBlank()) {
            throw new IllegalArgumentException("Укажите ФИО военнослужащего.");
        }
        if (dto.getBirthDate() == null || dto.getEnlistmentDate() == null) {
            throw new IllegalArgumentException("Укажите дату рождения и дату призыва.");
        }
        if (dto.getStatus() == null) {
            throw new IllegalArgumentException("Выберите статус службы.");
        }
        if (dto.getBirthDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Дата рождения не может быть в будущем.");
        }
        if (dto.getEnlistmentDate().isBefore(dto.getBirthDate())) {
            throw new IllegalArgumentException("Дата призыва не может быть раньше даты рождения.");
        }
        int ageAtEnlistment = Period.between(dto.getBirthDate(), dto.getEnlistmentDate()).getYears();
        if (ageAtEnlistment < 18) {
            throw new BusinessRuleException(
                    "Нарушение закона о службе Зуанды: возраст при призыве составляет " + ageAtEnlistment + " лет (минимум 18 лет)."
            );
        }

        String trimmedBadge = dto.getPersonalNumber().trim();
        boolean exists = (editingId == null)
                ? servicemanRepository.existsByPersonalNumberIgnoreCase(trimmedBadge)
                : servicemanRepository.existsByPersonalNumberIgnoreCaseAndIdNot(trimmedBadge, editingId);
        if (exists) {
            throw new BusinessRuleException("Личный жетон «" + trimmedBadge + "» уже зарегистрирован.");
        }
    }

    private RankEntity findRank(Long rankId) {
        if (rankId == null) {
            throw new IllegalArgumentException("Необходимо выбрать воинское звание.");
        }
        return rankRepository.findById(rankId)
                .orElseThrow(() -> new ResourceNotFoundException("Указанное воинское звание не найдено."));
    }

    private MilitaryUnitEntity findUnit(Long unitId) {
        if (unitId == null) {
            throw new IllegalArgumentException("Необходимо выбрать воинскую часть.");
        }
        return unitRepository.findById(unitId)
                .orElseThrow(() -> new ResourceNotFoundException("Указанная воинская часть не найдена."));
    }
}
