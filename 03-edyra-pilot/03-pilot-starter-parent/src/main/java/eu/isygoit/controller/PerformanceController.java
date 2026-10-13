package eu.isygoit.controller;

import eu.isygoit.api.PerformanceServiceApi;
import eu.isygoit.dto.data.PerformanceDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@Tag(name = "Performance", description = "Academic performance analytics")
@RequestMapping(path = "/api/v1/private/performance", produces = MediaType.APPLICATION_JSON_VALUE)
public class PerformanceController implements PerformanceServiceApi {

    private static final List<String> CLASSES = List.of(
            "CP A 2024", "CE1 A 2024", "CM2 A 2024",
            "CP A", "CP B", "CE1 A", "CE1 B", "CE2 A", "CE2 B",
            "CM1 A", "CM1 B", "CM2 A", "CM2 B",
            "CP A 2027", "CP B 2027", "CE1 A 2027", "CE1 B 2027",
            "CE2 A 2027", "CE2 B 2027", "CM1 A 2027", "CM1 B 2027",
            "CM2 A 2027", "CM2 B 2027");

    private static final List<String> SUBJECTS = List.of(
            "Français", "Mathématiques", "Questionner le monde", "Histoire-Géographie",
            "Enseignement moral et civique", "Anglais", "Éducation physique et sportive",
            "Arts plastiques", "Éducation musicale", "Informatique");

    private static final List<PerformanceDto> FAKE_PERFORMANCES = createFakePerformances();

    private static List<PerformanceDto> createFakePerformances() {
        List<PerformanceDto> performances = new ArrayList<>(CLASSES.size() * SUBJECTS.size());
        long id = 1;
        for (String className : CLASSES) {
            for (String subject : SUBJECTS) {
                performances.add(PerformanceDto.builder()
                        .id(id++)
                        .className(className)
                        .subjectName(subject)
                        .year(2025)
                        .averageScore(12.5)
                        .passRate(85.0)
                        .studentCount(20)
                        .benchmark(13.0)
                        .standardDeviation(1.8)
                        .previousYearAverage(12.0)
                        .absenteeismDays(4)
                        .topScore(19)
                        .lowScore(6)
                        .satisfactionRate(78.0)
                        .establishmentAverage(12.8)
                        .rank(3)
                        .progressRate(3.5)
                        .build());
            }
        }
        return List.copyOf(performances);
    }

    private static boolean isUnspecified(String value) {
        return value == null || value.isEmpty();
    }

    @Override
    public List<PerformanceDto> findAll() {
        log.debug("Returning fake performance records");
        return FAKE_PERFORMANCES;
    }

    @Override
    public List<PerformanceDto> filter(Integer year, String className, String subject) {
        return FAKE_PERFORMANCES.stream()
                .filter(performance -> year == null || performance.getYear() == year)
                .filter(performance -> isUnspecified(className)
                        || performance.getClassName().equals(className))
                .filter(performance -> isUnspecified(subject)
                        || performance.getSubjectName().equals(subject))
                .toList();
    }

    @Override
    public List<PerformanceDto> filterPaginated(
            Integer year, String className, String subject, int offset, int limit) {
        List<PerformanceDto> filtered = filter(year, className, subject);
        int from = Math.min(offset, filtered.size());
        int to = Math.min(offset + limit, filtered.size());
        return filtered.subList(from, to);
    }

    @Override
    public long countFiltered(Integer year, String className, String subject) {
        return filter(year, className, subject).size();
    }

    @Override
    public List<String> getAvailableYears() {
        return FAKE_PERFORMANCES.stream()
                .map(performance -> String.valueOf(performance.getYear()))
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    public List<String> getAvailableClasses() {
        return FAKE_PERFORMANCES.stream()
                .map(PerformanceDto::getClassName)
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    public List<String> getAvailableSubjects() {
        return FAKE_PERFORMANCES.stream()
                .map(PerformanceDto::getSubjectName)
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    public Map<String, Double> getAverageByClass(Integer year, String subject) {
        return filter(year, null, subject).stream()
                .collect(Collectors.groupingBy(PerformanceDto::getClassName,
                        Collectors.averagingDouble(PerformanceDto::getAverageScore)));
    }

    @Override
    public int getTotalStudents() {
        return 200;
    }

    @Override
    public double getOverallAverage() {
        return FAKE_PERFORMANCES.stream()
                .mapToDouble(PerformanceDto::getAverageScore)
                .average()
                .orElse(0.0);
    }

    @Override
    public double getOverallPassRate() {
        return FAKE_PERFORMANCES.stream()
                .mapToDouble(PerformanceDto::getPassRate)
                .average()
                .orElse(0.0);
    }

    @Override
    public int getTotalClasses() {
        return CLASSES.size();
    }

    @Override
    public int getTotalSubjects() {
        return SUBJECTS.size();
    }

    @Override
    public double getOverallSatisfaction() {
        return 82.0;
    }

    @Override
    public double getOverallAbsenteeism() {
        return 6.2;
    }

    @Override
    public String getDefaultYear() {
        return "2025";
    }

    @Override
    public Map<Integer, Double> getAverageByYear(String className, String subject) {
        return Map.of(2025, 12.5);
    }

    @Override
    public Map<Integer, Double> getBenchmarkByYear(String className, String subject) {
        return Map.of(2025, 13.0);
    }
}
