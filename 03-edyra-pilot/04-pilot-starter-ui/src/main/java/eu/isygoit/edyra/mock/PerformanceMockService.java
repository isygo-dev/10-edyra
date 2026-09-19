package eu.isygoit.edyra.mock;

import eu.isygoit.dto.data.PerformanceDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Profile("test")
@RequiredArgsConstructor
public class PerformanceMockService {

    private final MockStore store;

    public List<PerformanceDto> findAll() {
        return store.getSchoolClasses().stream()
                .flatMap(c -> store.getSubjects().stream().map(s -> PerformanceDto.builder()
                        .className(c.getName()).subjectName(s.getName())
                        .year(2025).averageScore(12.5).passRate(85.0)
                        .studentCount(c.getStudentCount() != null ? c.getStudentCount() : 0)
                        .benchmark(13.0).standardDeviation(1.8).previousYearAverage(12.0)
                        .absenteeismDays(4).topScore(19).lowScore(6).satisfactionRate(78.0)
                        .establishmentAverage(12.8).rank(3).progressRate(3.5)
                        .build()))
                .collect(Collectors.toList());
    }
    public List<PerformanceDto> filter(Integer year, String className, String subject) {
        return findAll().stream()
                .filter(d -> year == null || d.getYear() == year)
                .filter(d -> className == null || className.isEmpty() || d.getClassName().equals(className))
                .filter(d -> subject == null || subject.isEmpty() || d.getSubjectName().equals(subject))
                .collect(Collectors.toList());
    }
    public List<String> getAvailableYears() {
        return findAll().stream().map(d -> String.valueOf(d.getYear())).distinct().sorted().collect(Collectors.toList());
    }
    public List<String> getAvailableClasses() {
        return findAll().stream().map(PerformanceDto::getClassName).distinct().sorted().collect(Collectors.toList());
    }
    public List<String> getAvailableSubjects() {
        return findAll().stream().map(PerformanceDto::getSubjectName).distinct().sorted().collect(Collectors.toList());
    }
    public Map<String, Double> getAverageByClass(Integer year, String subject) {
        return findAll().stream()
                .filter(d -> (year == null || d.getYear() == year))
                .collect(Collectors.groupingBy(PerformanceDto::getClassName,
                        Collectors.averagingDouble(PerformanceDto::getAverageScore)));
    }
    public int getTotalStudents() { return store.getStudents().size(); }
    public double getOverallAverage() { return findAll().stream().mapToDouble(PerformanceDto::getAverageScore).average().orElse(0); }
    public double getOverallPassRate() { return findAll().stream().mapToDouble(PerformanceDto::getPassRate).average().orElse(0); }
    public int getTotalClasses() { return store.getSchoolClasses().size(); }
    public int getTotalSubjects() { return store.getSubjects().size(); }
    public double getOverallSatisfaction() { return 82.0; }
    public double getOverallAbsenteeism() { return 6.2; }
    public String getDefaultYear() { return "2025"; }
    public Map<Integer, Double> getAverageByYear(String c, String s) { return Map.of(2025, 12.5); }
    public Map<Integer, Double> getBenchmarkByYear(String c, String s) { return Map.of(2025, 13.0); }
    public List<PerformanceDto> filterPaginated(Integer year, String cn, String s, int offset, int limit) {
        List<PerformanceDto> all = filter(year, cn, s);
        int from = Math.min(offset, all.size()), to = Math.min(offset + limit, all.size());
        return all.subList(from, to);
    }
    public long countFiltered(Integer year, String cn, String s) { return filter(year, cn, s).size(); }
}