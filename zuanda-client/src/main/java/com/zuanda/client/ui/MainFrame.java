package com.zuanda.client.ui;

import com.zuanda.client.api.ApiClient;
import com.zuanda.client.ui.dialog.*;
import com.zuanda.common.dto.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class MainFrame extends JFrame {

    private static final String SERVER_URL = "http://localhost:8080";
    private final ApiClient apiClient = new ApiClient(SERVER_URL);

    private final CrudTabPanel<ServicemanDto> servicemenTab;
    private final CrudTabPanel<MilitaryUnitDto> unitsTab;
    private final CrudTabPanel<RankDto> ranksTab;
    private final CrudTabPanel<EquipmentDto> equipmentTab;
    private final CrudTabPanel<ServiceRecordDto> recordsTab;

    public MainFrame() {
        super("Военный учёт военнослужащих — Государство Зуанда");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1120, 680);
        setMinimumSize(new Dimension(920, 540));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. Вкладка «Военнослужащие»
        servicemenTab = new CrudTabPanel<>(
                new String[]{"ID", "Личный жетон", "ФИО", "Дата рождения", "Дата призыва", "Звание", "Воинская часть", "Статус"},
                new Class<?>[]{Long.class, String.class, String.class, String.class, String.class, String.class, String.class, String.class},
                s -> new Object[]{
                        s.getId(),
                        s.getPersonalNumber(),
                        s.getFullName(),
                        s.getBirthDate().toString(),
                        s.getEnlistmentDate().toString(),
                        s.getRankName(),
                        s.getUnitNumber() + " (" + s.getUnitName() + ")",
                        s.getStatus().getDisplayName()
                },
                apiClient::getServicemen,
                () -> openServicemanDialog(null),
                this::openServicemanDialog,
                s -> apiClient.deleteServiceman(s.getId())
        );

        // 2. Вкладка «Воинские части»
        unitsTab = new CrudTabPanel<>(
                new String[]{"ID", "Номер части", "Наименование", "Провинция / дислокация", "Род войск"},
                new Class<?>[]{Long.class, String.class, String.class, String.class, String.class},
                u -> new Object[]{
                        u.getId(),
                        u.getUnitNumber(),
                        u.getName(),
                        u.getLocation(),
                        u.getBranch().getDisplayName()
                },
                apiClient::getUnits,
                () -> openUnitDialog(null),
                this::openUnitDialog,
                u -> apiClient.deleteUnit(u.getId())
        );

        // 3. Вкладка «Воинские звания»
        ranksTab = new CrudTabPanel<>(
                new String[]{"ID", "Звание", "Категория", "Уровень иерархии", "Базовый оклад (зуанд)"},
                new Class<?>[]{Long.class, String.class, String.class, Integer.class, Double.class},
                r -> new Object[]{
                        r.getId(),
                        r.getName(),
                        r.getCategory().getDisplayName(),
                        r.getHierarchyLevel(),
                        r.getBaseSalary()
                },
                apiClient::getRanks,
                () -> openRankDialog(null),
                this::openRankDialog,
                r -> apiClient.deleteRank(r.getId())
        );

        // 4. Вкладка «Вооружение и снаряжение»
        equipmentTab = new CrudTabPanel<>(
                new String[]{"ID", "Серийный №", "Наименование", "Тип", "Состояние", "Часть", "Закреплено за"},
                new Class<?>[]{Long.class, String.class, String.class, String.class, String.class, String.class, String.class},
                e -> new Object[]{
                        e.getId(),
                        e.getSerialNumber(),
                        e.getName(),
                        e.getType().getDisplayName(),
                        e.getCondition().getDisplayName(),
                        e.getUnitNumber(),
                        e.getAssignedToName() != null ? e.getAssignedToName() : "— На складе —"
                },
                apiClient::getEquipment,
                () -> openEquipmentDialog(null),
                this::openEquipmentDialog,
                e -> apiClient.deleteEquipment(e.getId())
        );

        // 5. Вкладка «Приказы и личные дела»
        recordsTab = new CrudTabPanel<>(
                new String[]{"ID", "№ приказа", "Дата", "Тип приказа", "Военнослужащий", "Изменение", "Описание / основание"},
                new Class<?>[]{Long.class, String.class, String.class, String.class, String.class, String.class, String.class},
                rec -> {
                    String change = "—";
                    if (rec.getTargetRankName() != null) {
                        change = "Звание → " + rec.getTargetRankName();
                    } else if (rec.getTargetUnitNumber() != null) {
                        change = "Часть → " + rec.getTargetUnitNumber();
                    }
                    return new Object[]{
                            rec.getId(),
                            rec.getOrderNumber(),
                            rec.getOrderDate().toString(),
                            rec.getRecordType().getDisplayName(),
                            rec.getServicemanName(),
                            change,
                            rec.getDescription()
                    };
                },
                apiClient::getRecords,
                () -> openRecordDialog(null),
                this::openRecordDialog,
                rec -> apiClient.deleteRecord(rec.getId())
        );

        // Вкладки главного окна
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Военнослужащие", servicemenTab);
        tabbedPane.addTab("Воинские части", unitsTab);
        tabbedPane.addTab("Звания", ranksTab);
        tabbedPane.addTab("Снаряжение", equipmentTab);
        tabbedPane.addTab("Приказы", recordsTab);

        // При переключении вкладки автоматически подтягиваем свежие данные с сервера
        tabbedPane.addChangeListener(e -> {
            Component selected = tabbedPane.getSelectedComponent();
            if (selected instanceof CrudTabPanel<?> panel) {
                panel.reload();
            }
        });

        // Информационная шапка
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 14));
        JLabel titleLabel = new JLabel("Информационная система военного учёта — Государство Зуанда");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
        JLabel serverLabel = new JLabel("Сервер: " + apiClient.getBaseUrl());
        serverLabel.setForeground(UIManager.getColor("Label.disabledForeground"));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(serverLabel, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);

        // Загружаем первую вкладку при открытии окна
        servicemenTab.reload();
    }

    // --- Диалоги создания / редактирования ---

    private void openRankDialog(RankDto existing) {
        RankDialog dialog = new RankDialog(this, existing);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) return;

        RankDto dto = dialog.getResult();
        executeAsync(() -> {
            if (existing == null) apiClient.createRank(dto);
            else apiClient.updateRank(existing.getId(), dto);
            return null;
        }, ignored -> ranksTab.reload());
    }

    private void openUnitDialog(MilitaryUnitDto existing) {
        MilitaryUnitDialog dialog = new MilitaryUnitDialog(this, existing);
        dialog.setVisible(true);
        if (!dialog.isConfirmed()) return;

        MilitaryUnitDto dto = dialog.getResult();
        executeAsync(() -> {
            if (existing == null) apiClient.createUnit(dto);
            else apiClient.updateUnit(existing.getId(), dto);
            return null;
        }, ignored -> unitsTab.reload());
    }

    private void openServicemanDialog(ServicemanDto existing) {
        record Refs(List<RankDto> ranks, List<MilitaryUnitDto> units) {}
        executeAsync(() -> new Refs(apiClient.getRanks(), apiClient.getUnits()), refs -> {
            ServicemanDialog dialog = new ServicemanDialog(this, existing, refs.ranks(), refs.units());
            dialog.setVisible(true);
            if (!dialog.isConfirmed()) return;

            ServicemanDto dto = dialog.getResult();
            executeAsync(() -> {
                if (existing == null) apiClient.createServiceman(dto);
                else apiClient.updateServiceman(existing.getId(), dto);
                return null;
            }, ignored -> servicemenTab.reload());
        });
    }

    private void openEquipmentDialog(EquipmentDto existing) {
        record Refs(List<MilitaryUnitDto> units, List<ServicemanDto> servicemen) {}
        executeAsync(() -> new Refs(apiClient.getUnits(), apiClient.getServicemen()), refs -> {
            EquipmentDialog dialog = new EquipmentDialog(this, existing, refs.units(), refs.servicemen());
            dialog.setVisible(true);
            if (!dialog.isConfirmed()) return;

            EquipmentDto dto = dialog.getResult();
            executeAsync(() -> {
                if (existing == null) apiClient.createEquipment(dto);
                else apiClient.updateEquipment(existing.getId(), dto);
                return null;
            }, ignored -> equipmentTab.reload());
        });
    }

    private void openRecordDialog(ServiceRecordDto existing) {
        record Refs(List<ServicemanDto> servicemen, List<RankDto> ranks, List<MilitaryUnitDto> units) {}
        executeAsync(() -> new Refs(apiClient.getServicemen(), apiClient.getRanks(), apiClient.getUnits()), refs -> {
            ServiceRecordDialog dialog = new ServiceRecordDialog(
                    this, existing, refs.servicemen(), refs.ranks(), refs.units()
            );
            dialog.setVisible(true);
            if (!dialog.isConfirmed()) return;

            ServiceRecordDto dto = dialog.getResult();
            executeAsync(() -> {
                if (existing == null) apiClient.createRecord(dto);
                else apiClient.updateRecord(existing.getId(), dto);
                return null;
            }, ignored -> recordsTab.reload());
        });
    }

    // --- Асинхронное выполнение запросов в SwingWorker ---

    @FunctionalInterface
    private interface BackgroundTask<R> {
        R run() throws Exception;
    }

    private <R> void executeAsync(BackgroundTask<R> task, Consumer<R> onSuccess) {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<R, Void>() {
            @Override
            protected R doInBackground() throws Exception {
                return task.run();
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    R result = get();
                    onSuccess.accept(result);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    String msg = (cause != null && cause.getMessage() != null) ? cause.getMessage() : e.getMessage();
                    JOptionPane.showMessageDialog(
                            MainFrame.this,
                            msg,
                            "Ограничение целостности / Ошибка",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        }.execute();
    }
}
