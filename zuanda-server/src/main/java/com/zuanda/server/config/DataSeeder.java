package com.zuanda.server.config;

import com.zuanda.common.enums.*;
import com.zuanda.server.entity.*;
import com.zuanda.server.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataSeeder implements CommandLineRunner {

    private final RankRepository rankRepository;
    private final MilitaryUnitRepository unitRepository;
    private final ServicemanRepository servicemanRepository;
    private final EquipmentRepository equipmentRepository;
    private final ServiceRecordRepository recordRepository;

    public DataSeeder(RankRepository rankRepository,
                      MilitaryUnitRepository unitRepository,
                      ServicemanRepository servicemanRepository,
                      EquipmentRepository equipmentRepository,
                      ServiceRecordRepository recordRepository) {
        this.rankRepository = rankRepository;
        this.unitRepository = unitRepository;
        this.servicemanRepository = servicemanRepository;
        this.equipmentRepository = equipmentRepository;
        this.recordRepository = recordRepository;
    }

    @Override
    public void run(String... args) {
        if (rankRepository.count() > 0) {
            return;
        }

        // 1. Воинские звания (5 шт.)
        RankEntity priv = rankRepository.save(new RankEntity("Рядовой", RankCategory.SOLDIERS, 1, 35000));
        RankEntity sgt = rankRepository.save(new RankEntity("Сержант", RankCategory.SERGEANTS, 2, 52000));
        RankEntity lt = rankRepository.save(new RankEntity("Лейтенант", RankCategory.OFFICERS, 3, 74000));
        RankEntity capt = rankRepository.save(new RankEntity("Капитан", RankCategory.OFFICERS, 4, 92000));
        RankEntity maj = rankRepository.save(new RankEntity("Майор", RankCategory.OFFICERS, 5, 115000));

        // 2. Воинские части по 5 военным округам (5 шт.)
        MilitaryUnitEntity uNorth = unitRepository.save(new MilitaryUnitEntity(
                "в/ч 101-З", "1-й горнострелковый полк", "Северный военный округ", MilitaryBranch.MOUNTAIN_TROOPS));
        MilitaryUnitEntity uCapital = unitRepository.save(new MilitaryUnitEntity(
                "в/ч 204-З", "Отдельный батальон связи", "Столичный военный округ", MilitaryBranch.SIGNAL_CORPS));
        MilitaryUnitEntity uEast = unitRepository.save(new MilitaryUnitEntity(
                "в/ч 312-З", "2-я мотострелковая бригада", "Восточный военный округ", MilitaryBranch.GROUND_FORCES));
        MilitaryUnitEntity uSouth = unitRepository.save(new MilitaryUnitEntity(
                "в/ч 409-З", "3-я инженерная бригада", "Южный военный округ", MilitaryBranch.ENGINEERING));
        MilitaryUnitEntity uWest = unitRepository.save(new MilitaryUnitEntity(
                "в/ч 515-З", "Авиационная база «Зуанда-Запад»", "Западный военный округ", MilitaryBranch.AIR_FORCES));

        // 3. Военнослужащие (5 шт.: 3 зимбабвийских, 2 английских)
        ServicemanEntity sm1 = servicemanRepository.save(new ServicemanEntity(
                "ZN-1001", "Тендай Мойо", LocalDate.of(1994, 3, 14), LocalDate.of(2014, 6, 1),
                ServicemanStatus.ACTIVE, maj, uNorth));
        ServicemanEntity sm2 = servicemanRepository.save(new ServicemanEntity(
                "ZN-1002", "Джеймс Картер", LocalDate.of(1996, 8, 22), LocalDate.of(2016, 10, 10),
                ServicemanStatus.ACTIVE, capt, uCapital));
        ServicemanEntity sm3 = servicemanRepository.save(new ServicemanEntity(
                "ZN-1003", "Татенда Нкубе", LocalDate.of(1999, 1, 19), LocalDate.of(2019, 5, 15),
                ServicemanStatus.ACTIVE, lt, uEast));
        ServicemanEntity sm4 = servicemanRepository.save(new ServicemanEntity(
                "ZN-1004", "Оливер Тейлор", LocalDate.of(2001, 11, 5), LocalDate.of(2021, 4, 1),
                ServicemanStatus.ACTIVE, sgt, uSouth));
        ServicemanEntity sm5 = servicemanRepository.save(new ServicemanEntity(
                "ZN-1005", "Чипо Ндлову", LocalDate.of(2003, 7, 30), LocalDate.of(2023, 9, 1),
                ServicemanStatus.RESERVE, priv, uWest));

        // 4. Вооружение и снаряжение (10 шт., часть названий повторяется)
        equipmentRepository.save(new EquipmentEntity(
                "AR-7701", "Штурмовая винтовка Z-14", EquipmentType.WEAPON, EquipmentCondition.OPERATIONAL, uNorth, sm1));
        equipmentRepository.save(new EquipmentEntity(
                "AR-7702", "Штурмовая винтовка Z-14", EquipmentType.WEAPON, EquipmentCondition.OPERATIONAL, uEast, sm3));
        equipmentRepository.save(new EquipmentEntity(
                "AR-7703", "Штурмовая винтовка Z-14", EquipmentType.WEAPON, EquipmentCondition.OPERATIONAL, uSouth, null));

        equipmentRepository.save(new EquipmentEntity(
                "RD-901", "Радиостанция «Зуанда-М2»", EquipmentType.COMMUNICATION, EquipmentCondition.OPERATIONAL, uCapital, sm2));
        equipmentRepository.save(new EquipmentEntity(
                "RD-902", "Радиостанция «Зуанда-М2»", EquipmentType.COMMUNICATION, EquipmentCondition.OPERATIONAL, uCapital, null));

        equipmentRepository.save(new EquipmentEntity(
                "NV-310", "Прибор ночного видения «Сокол-З»", EquipmentType.GEAR, EquipmentCondition.OPERATIONAL, uNorth, sm1));
        equipmentRepository.save(new EquipmentEntity(
                "NV-311", "Прибор ночного видения «Сокол-З»", EquipmentType.GEAR, EquipmentCondition.REPAIR, uEast, null));

        equipmentRepository.save(new EquipmentEntity(
                "TR-055", "Бронеавтомобиль «Саванна-4»", EquipmentType.VEHICLE, EquipmentCondition.OPERATIONAL, uSouth, sm4));
        equipmentRepository.save(new EquipmentEntity(
                "TR-056", "Бронеавтомобиль «Саванна-4»", EquipmentType.VEHICLE, EquipmentCondition.REPAIR, uWest, null));

        equipmentRepository.save(new EquipmentEntity(
                "AR-1009", "Карабин учебного образца Z-02", EquipmentType.WEAPON, EquipmentCondition.WRITTEN_OFF, uWest, null));

        // 5. Приказы (5 шт.)
        recordRepository.save(new ServiceRecordEntity(
                "ПР-2024/019", LocalDate.of(2024, 5, 9), ServiceRecordType.AWARD,
                "Награждён медалью «За доблесть на горных учениях».", sm1, null, null));
        recordRepository.save(new ServiceRecordEntity(
                "ПР-2024/112", LocalDate.of(2024, 11, 20), ServiceRecordType.PROMOTION,
                "Присвоено очередное воинское звание «Капитан».", sm2, capt, null));
        recordRepository.save(new ServiceRecordEntity(
                "ПР-2025/034", LocalDate.of(2025, 3, 15), ServiceRecordType.TRANSFER,
                "Переведён для дальнейшего прохождения службы в Восточный военный округ.", sm3, null, uEast));
        recordRepository.save(new ServiceRecordEntity(
                "ПР-2025/088", LocalDate.of(2025, 8, 12), ServiceRecordType.PROMOTION,
                "Присвоено звание «Сержант» за отличные показатели на инженерных сборах.", sm4, sgt, null));
        recordRepository.save(new ServiceRecordEntity(
                "ПР-2026/007", LocalDate.of(2026, 2, 14), ServiceRecordType.AWARD,
                "Объявлена благодарность командования Западного военного округа.", sm5, null, null));
    }
}