package eu.isygoit.edyra.mock;

import eu.isygoit.dto.data.KpiDto;
import eu.isygoit.enums.IEnumKpiFrequency;
import eu.isygoit.enums.IEnumKpiWidgetType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class KpiMockService {

    private final List<KpiDto> mockData = new ArrayList<>();
    private long nextId = 1L;

    public KpiMockService() {
        initMockData();
    }

    private void initMockData() {
        String[] names = {
                "Taux de réussite global",
                "Taux d'absentéisme",
                "Satisfaction des familles",
                "Budget par élève",
                "Taux de décrochage",
                "Nombre d'élèves par classe",
                "Progression des compétences"
        };
        String[] categories = {"ACADEMIC", "ATTENDANCE", "SATISFACTION", "FINANCIAL", "ACADEMIC", "ACADEMIC", "ACADEMIC"};
        String[] units = {"%", "jours", "%", "€", "%", "élèves", "%"};
        double[] targets = {85, 5, 80, 8000, 10, 25, 75};
        double[] thresholds = {60, 10, 60, 9000, 20, 30, 50};
        IEnumKpiFrequency.Types[] frequencies = {IEnumKpiFrequency.Types.MONTHLY, IEnumKpiFrequency.Types.DAILY, IEnumKpiFrequency.Types.MONTHLY, IEnumKpiFrequency.Types.QUARTERLY, IEnumKpiFrequency.Types.MONTHLY, IEnumKpiFrequency.Types.YEARLY, IEnumKpiFrequency.Types.MONTHLY};
        IEnumKpiWidgetType.Types[] widgetTypes = {IEnumKpiWidgetType.Types.GAUGE, IEnumKpiWidgetType.Types.NUMBER, IEnumKpiWidgetType.Types.GAUGE, IEnumKpiWidgetType.Types.NUMBER, IEnumKpiWidgetType.Types.CHART, IEnumKpiWidgetType.Types.NUMBER, IEnumKpiWidgetType.Types.PROGRESS};

        Random rand = new Random(456L);

        for (int i = 0; i < names.length; i++) {
            double current = targets[i] - rand.nextDouble() * targets[i] * 0.3;
            if (categories[i].equals("ATTENDANCE"))
                current = targets[i] + rand.nextDouble() * 5; // absenteeism can be higher
            if (categories[i].equals("FINANCIAL")) current = targets[i] + rand.nextDouble() * 2000 - 1000;

            KpiDto kpi = KpiDto.builder()
                    .id(nextId++)
                    .name(names[i])
                    .description("Description du KPI " + names[i])
                    .category(categories[i])
                    .unit(units[i])
                    .currentValue(Math.round(current * 10.0) / 10.0)
                    .targetValue(targets[i])
                    .alertThreshold(thresholds[i])
                    .calculationFrequency(frequencies[i])
                    .lastCalculated(LocalDateTime.now().minusDays(rand.nextInt(30)))
                    .widgetType(widgetTypes[i])
                    .active(true)
                    .build();
            kpi.updateStatus();
            mockData.add(kpi);
        }
    }

    public List<KpiDto> findAll() {
        return new ArrayList<>(mockData);
    }

    public Optional<KpiDto> findById(Long id) {
        return mockData.stream().filter(k -> k.getId().equals(id)).findFirst();
    }

    public KpiDto save(KpiDto kpi) {
        if (kpi.getId() == null) {
            kpi.setId(nextId++);
            mockData.add(kpi);
        } else {
            findById(kpi.getId()).ifPresent(existing -> {
                existing.setName(kpi.getName());
                existing.setDescription(kpi.getDescription());
                existing.setCategory(kpi.getCategory());
                existing.setUnit(kpi.getUnit());
                existing.setCurrentValue(kpi.getCurrentValue());
                existing.setTargetValue(kpi.getTargetValue());
                existing.setAlertThreshold(kpi.getAlertThreshold());
                existing.setCalculationFrequency(kpi.getCalculationFrequency());
                existing.setWidgetType(kpi.getWidgetType());
                existing.setActive(kpi.isActive());
                existing.updateStatus();
                existing.setLastCalculated(LocalDateTime.now());
            });
        }
        return kpi;
    }

    public void deleteById(Long id) {
        mockData.removeIf(k -> k.getId().equals(id));
    }

    public List<KpiDto> filter(String category, String status, Boolean active, String search) {
        return mockData.stream()
                .filter(k -> category == null || k.getCategory().equals(category))
                .filter(k -> status == null || k.getStatus().equals(status))
                .filter(k -> active == null || k.isActive() == active)
                .filter(k -> search == null || search.isEmpty()
                        || k.getName().toLowerCase().contains(search.toLowerCase())
                        || k.getDescription().toLowerCase().contains(search.toLowerCase()))
                .collect(Collectors.toList());
    }

    // Statistics
    public long getTotalKpis() {
        return mockData.size();
    }

    public long getOkKpis() {
        return mockData.stream().filter(k -> "OK".equals(k.getStatus())).count();
    }

    public long getWarningKpis() {
        return mockData.stream().filter(k -> "WARNING".equals(k.getStatus())).count();
    }

    public long getCriticalKpis() {
        return mockData.stream().filter(k -> "CRITICAL".equals(k.getStatus())).count();
    }

    public double getAverageValue() {
        return mockData.stream().mapToDouble(KpiDto::getCurrentValue).average().orElse(0);
    }

    public List<String> getAvailableCategories() {
        return Arrays.asList("ACADEMIC", "ATTENDANCE", "SATISFACTION", "FINANCIAL", "OPERATIONAL");
    }

    public List<String> getAvailableStatuses() {
        return Arrays.asList("OK", "WARNING", "CRITICAL");
    }

    public List<IEnumKpiFrequency.Types> getAvailableFrequencies() {
        return Arrays.asList(IEnumKpiFrequency.Types.values());
    }

    public List<IEnumKpiWidgetType.Types> getAvailableWidgetTypes() {
        return Arrays.asList(IEnumKpiWidgetType.Types.values());
    }
}