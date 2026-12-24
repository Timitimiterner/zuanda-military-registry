package com.zuanda.server.service;

import com.zuanda.common.dto.ServiceRecordDto;
import com.zuanda.common.enums.ServiceRecordType;
import com.zuanda.common.enums.ServicemanStatus;
import com.zuanda.server.entity.MilitaryUnitEntity;
import com.zuanda.server.entity.RankEntity;
import com.zuanda.server.entity.ServiceRecordEntity;
import com.zuanda.server.entity.ServicemanEntity;
import com.zuanda.server.exception.BusinessRuleException;
import com.zuanda.server.exception.ResourceNotFoundException;
import com.zuanda.server.mapper.EntityMapper;
import com.zuanda.server.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class ServiceRecordService {

    private final ServiceRecordRepository recordRepository;
    private final ServicemanRepository servicemanRepository;
    private final RankRepository rankRepository;
    private final MilitaryUnitRepository unitRepository;
    private final EquipmentRepository equipmentRepository;
    private final EntityMapper mapper;

    public ServiceRecordService(ServiceRecordRepository recordRepository,
                                ServicemanRepository servicemanRepository,
                                RankRepository rankRepository,
                                MilitaryUnitRepository unitRepository,
                                EquipmentRepository equipmentRepository,
                                EntityMapper mapper) {
        this.recordRepository = recordRepository;
        this.servicemanRepository = servicemanRepository;
        this.rankRepository = rankRepository;
        this.unitRepository = unitRepository;
        this.equipmentRepository = equipmentRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<ServiceRecordDto> findAll() {
        return recordRepository.findAllByOrderByOrderDateDescIdDesc().stream()
                .map(mapper::toDto)
                .toList();
    }

    public ServiceRecordDto create(ServiceRecordDto dto) {
        if (dto.getOrderNumber() == null || dto.getOrderNumber().isBlank()) {
            throw new IllegalArgumentException("Укажите номер приказа.");
        }
        if (dto.getOrderDate() == null) {
            throw new IllegalArgumentException("Укажите дату приказа.");
        }
        if (dto.getRecordType() == null) {
            throw new IllegalArgumentException("Выберите тип приказа.");
        }
        if (dto.getDescription() == null || dto.getDescription().isBlank()) {
            throw new IllegalArgumentException("Заполните описание / основание приказа.");
        }
        if (dto.getServicemanId() == null) {
            throw new IllegalArgumentException("Выберите военнослужащего.");
        }

        String trimmedNumber = dto.getOrderNumber().trim();
        if (recordRepository.existsByOrderNumberIgnoreCase(trimmedNumber)) {
            throw new BusinessRuleException("Приказ с номером «" + trimmedNumber + "» уже зарегистрирован.");
        }

        ServicemanEntity serviceman = servicemanRepository.findById(dto.getServicemanId())
                .orElseThrow(() -> new ResourceNotFoundException("Военнослужащий не найден."));

        if (dto.getOrderDate().isBefore(serviceman.getEnlistmentDate())) {
            throw new BusinessRuleException("Дата приказа не может быть раньше даты призыва военнослужащего.");
        }

        RankEntity targetRank = null;
        MilitaryUnitEntity targetUnit = null;

        switch (dto.getRecordType()) {
            case PROMOTION -> {
                if (serviceman.getStatus() == ServicemanStatus.DISCHARGED) {
                    throw new BusinessRuleException("Нельзя повысить в звании уволенного военнослужащего.");
                }
                if (dto.getTargetRankId() == null) {
                    throw new IllegalArgumentException("Для приказа о повышении необходимо выбрать новое звание.");
                }
                targetRank = rankRepository.findById(dto.getTargetRankId())
                        .orElseThrow(() -> new ResourceNotFoundException("Целевое звание не найдено."));
                if (targetRank.getHierarchyLevel() <= serviceman.getRank().getHierarchyLevel()) {
                    throw new BusinessRuleException(
                            "Новое звание («" + targetRank.getName() + "») должно быть выше текущего («" + serviceman.getRank().getName() + "»)."
                    );
                }
                serviceman.setRank(targetRank);
                servicemanRepository.save(serviceman);
            }
            case TRANSFER -> {
                if (serviceman.getStatus() == ServicemanStatus.DISCHARGED) {
                    throw new BusinessRuleException("Нельзя перевести уволенного военнослужащего в другую часть.");
                }
                if (dto.getTargetUnitId() == null) {
                    throw new IllegalArgumentException("Для приказа о переводе необходимо выбрать новую воинскую часть.");
                }
                targetUnit = unitRepository.findById(dto.getTargetUnitId())
                        .orElseThrow(() -> new ResourceNotFoundException("Целевая воинская часть не найдена."));
                if (targetUnit.getId().equals(serviceman.getUnit().getId())) {
                    throw new BusinessRuleException("Военнослужащий уже проходит службу в части " + targetUnit.getUnitNumber() + ".");
                }
                long eqCount = equipmentRepository.countByAssignedToId(serviceman.getId());
                if (eqCount > 0) {
                    throw new BusinessRuleException(
                            "Нельзя оформить приказ о переводе: за военнослужащим числится снаряжение (" + eqCount + " ед.). Сначала сдайте его на склад."
                    );
                }
                serviceman.setUnit(targetUnit);
                servicemanRepository.save(serviceman);
            }
            case DISCHARGE -> {
                if (serviceman.getStatus() == ServicemanStatus.DISCHARGED) {
                    throw new BusinessRuleException("Военнослужащий уже находится в статусе «Уволен в запас».");
                }
                long eqCount = equipmentRepository.countByAssignedToId(serviceman.getId());
                if (eqCount > 0) {
                    throw new BusinessRuleException(
                            "Нельзя оформить приказ об увольнении: военнослужащий не сдал снаряжение (" + eqCount + " ед.)."
                    );
                }
                serviceman.setStatus(ServicemanStatus.DISCHARGED);
                servicemanRepository.save(serviceman);
            }
            case AWARD -> {
                // Награждение не меняет поля карточки военнослужащего
            }
        }

        ServiceRecordEntity entity = new ServiceRecordEntity(
                trimmedNumber,
                dto.getOrderDate(),
                dto.getRecordType(),
                dto.getDescription().trim(),
                serviceman,
                targetRank,
                targetUnit
        );
        return mapper.toDto(recordRepository.save(entity));
    }

    public ServiceRecordDto update(Long id, ServiceRecordDto dto) {
        ServiceRecordEntity existing = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Приказ с ID " + id + " не найден."));

        if (dto.getDescription() == null || dto.getDescription().isBlank()) {
            throw new IllegalArgumentException("Описание приказа не может быть пустым.");
        }

        // Историческая неизменяемость: проверяем, что ключевые реквизиты не подменены
        if (dto.getOrderNumber() != null && !dto.getOrderNumber().trim().equals(existing.getOrderNumber())) {
            throw new BusinessRuleException("Нельзя изменять номер проведённого приказа — разрешено редактировать только описание.");
        }
        if (dto.getOrderDate() != null && !dto.getOrderDate().equals(existing.getOrderDate())) {
            throw new BusinessRuleException("Нельзя изменять дату проведённого приказа — разрешено редактировать только описание.");
        }
        if (dto.getRecordType() != null && dto.getRecordType() != existing.getRecordType()) {
            throw new BusinessRuleException("Нельзя изменять тип проведённого приказа — разрешено редактировать только описание.");
        }
        if (dto.getServicemanId() != null && !Objects.equals(dto.getServicemanId(), existing.getServiceman().getId())) {
            throw new BusinessRuleException("Нельзя менять военнослужащего в проведённом приказе — разрешено редактировать только описание.");
        }

        existing.setDescription(dto.getDescription().trim());
        return mapper.toDto(recordRepository.save(existing));
    }

    public void delete(Long id) {
        ServiceRecordEntity entity = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Приказ с ID " + id + " не найден."));
        recordRepository.delete(entity);
    }
}
