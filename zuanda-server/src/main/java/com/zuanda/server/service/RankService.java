package com.zuanda.server.service;

import com.zuanda.common.dto.RankDto;
import com.zuanda.server.entity.RankEntity;
import com.zuanda.server.exception.BusinessRuleException;
import com.zuanda.server.exception.ResourceNotFoundException;
import com.zuanda.server.mapper.EntityMapper;
import com.zuanda.server.repository.RankRepository;
import com.zuanda.server.repository.ServiceRecordRepository;
import com.zuanda.server.repository.ServicemanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RankService {

    private final RankRepository rankRepository;
    private final ServicemanRepository servicemanRepository;
    private final ServiceRecordRepository serviceRecordRepository;
    private final EntityMapper mapper;

    public RankService(RankRepository rankRepository,
                       ServicemanRepository servicemanRepository,
                       ServiceRecordRepository serviceRecordRepository,
                       EntityMapper mapper) {
        this.rankRepository = rankRepository;
        this.servicemanRepository = servicemanRepository;
        this.serviceRecordRepository = serviceRecordRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<RankDto> findAll() {
        return rankRepository.findAllByOrderByHierarchyLevelAsc().stream()
                .map(mapper::toDto)
                .toList();
    }

    public RankDto create(RankDto dto) {
        validate(dto, null);
        RankEntity entity = new RankEntity(
                dto.getName().trim(),
                dto.getCategory(),
                dto.getHierarchyLevel(),
                dto.getBaseSalary()
        );
        return mapper.toDto(rankRepository.save(entity));
    }

    public RankDto update(Long id, RankDto dto) {
        RankEntity entity = rankRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Воинское звание с ID " + id + " не найдено."));
        validate(dto, id);

        entity.setName(dto.getName().trim());
        entity.setCategory(dto.getCategory());
        entity.setHierarchyLevel(dto.getHierarchyLevel());
        entity.setBaseSalary(dto.getBaseSalary());
        return mapper.toDto(rankRepository.save(entity));
    }

    public void delete(Long id) {
        RankEntity entity = rankRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Воинское звание с ID " + id + " не найдено."));

        long assignedCount = servicemanRepository.countByRankId(id);
        if (assignedCount > 0) {
            throw new BusinessRuleException(
                    "Нельзя удалить звание «" + entity.getName() + "»: оно присвоено военнослужащим (" + assignedCount + " чел.)."
            );
        }
        if (serviceRecordRepository.existsByTargetRankId(id)) {
            throw new BusinessRuleException(
                    "Нельзя удалить звание «" + entity.getName() + "»: оно упоминается в архивных приказах о повышении."
            );
        }
        rankRepository.delete(entity);
    }

    private void validate(RankDto dto, Long editingId) {
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException("Название воинского звания не может быть пустым.");
        }
        if (dto.getCategory() == null) {
            throw new IllegalArgumentException("Необходимо выбрать категорию звания.");
        }
        if (dto.getHierarchyLevel() < 1) {
            throw new IllegalArgumentException("Уровень иерархии должен быть целым числом не меньше 1.");
        }
        if (dto.getBaseSalary() < 0) {
            throw new IllegalArgumentException("Базовый оклад не может быть отрицательным.");
        }

        String trimmedName = dto.getName().trim();
        boolean nameExists = (editingId == null)
                ? rankRepository.existsByNameIgnoreCase(trimmedName)
                : rankRepository.existsByNameIgnoreCaseAndIdNot(trimmedName, editingId);
        if (nameExists) {
            throw new BusinessRuleException("Звание с названием «" + trimmedName + "» уже существует.");
        }

        boolean levelExists = (editingId == null)
                ? rankRepository.existsByHierarchyLevel(dto.getHierarchyLevel())
                : rankRepository.existsByHierarchyLevelAndIdNot(dto.getHierarchyLevel(), editingId);
        if (levelExists) {
            throw new BusinessRuleException("Уровень иерархии " + dto.getHierarchyLevel() + " уже занят другим званием.");
        }
    }
}
