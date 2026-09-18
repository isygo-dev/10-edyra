package eu.isygoit.edyra.mock;

import eu.isygoit.dto.data.PerformanceDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PerformanceMockService {

    private final List<PerformanceDto> mockData = new ArrayList<>();

    public PerformanceMockService() {
        initMockData();
    }

    private void initMockData() {
        Random rand = new Random(42);
        String[] classes = {"3A", "3B", "4A", "4B", "5A", "5B", "Terminale S", "Terminale ES"};
        String[] subjects = {"Mathématiques", "Français", "Anglais", "Physique-Chimie", "SVT", "Histoire-Géo"};
        int[] years = {2021, 2022, 2023, 2024, 2025};

        List<PerformanceDto> tempData = new ArrayList<>();

        for (int year : years) {
            for (String cls : classes) {
                for (String subject : subjects) {
                    double avg = 7 + rand.nextDouble() * 9;
                    double pass = 40 + rand.nextDouble() * 55;
                    int count = 18 + rand.nextInt(18);
                    double benchmark = 9 + rand.nextDouble() * 5;
                    double stdDev = 0.8 + rand.nextDouble() * 2.7;
                    double prevAvg = Math.max(0, avg + (rand.nextDouble() * 4 - 2));
                    int absDays = rand.nextInt(16);
                    int top = (int) Math.min(20, avg + 4 + rand.nextInt(3));
                    int low = (int) Math.max(0, avg - 4 - rand.nextInt(3));
                    double sat = 60 + rand.nextDouble() * 35;

                    tempData.add(PerformanceDto.builder()
                            .className(cls)
                            .subjectName(subject)
                            .year(year)
                            .averageScore(Math.round(avg * 10) / 10.0)
                            .passRate(Math.round(pass * 10) / 10.0)
                            .studentCount(count)
                            .benchmark(Math.round(benchmark * 10) / 10.0)
                            .standardDeviation(Math.round(stdDev * 10) / 10.0)
                            .previousYearAverage(Math.round(prevAvg * 10) / 10.0)
                            .absenteeismDays(absDays)
                            .topScore(top)
                            .lowScore(low)
                            .satisfactionRate(Math.round(sat * 10) / 10.0)
                            .build());
                }
            }
        }

        // Calculs supplémentaires
        Map<String, List<Double>> subjectYearScores = new HashMap<>();
        for (PerformanceDto dto : tempData) {
            String key = dto.getSubjectName() + "-" + dto.getYear();
            subjectYearScores.computeIfAbsent(key, k -> new ArrayList<>()).add(dto.getAverageScore());
        }

        for (PerformanceDto dto : tempData) {
            String key = dto.getSubjectName() + "-" + dto.getYear();
            List<Double> scores = subjectYearScores.get(key);
            double estAvg = scores.stream().mapToDouble(v -> v).average().orElse(0);
            dto.setEstablishmentAverage(Math.round(estAvg * 10) / 10.0);

            List<Double> sortedScores = scores.stream().sorted(Comparator.reverseOrder()).collect(Collectors.toList());
            int rank = sortedScores.indexOf(dto.getAverageScore()) + 1;
            dto.setRank(rank);

            double prevAvg = dto.getPreviousYearAverage();
            if (prevAvg > 0) {
                double progress = ((dto.getAverageScore() - prevAvg) / prevAvg) * 100;
                dto.setProgressRate(Math.round(progress * 10) / 10.0);
            } else {
                dto.setProgressRate(0);
            }
        }

        mockData.addAll(tempData);
    }

    public List<PerformanceDto> findAll() {
        return new ArrayList<>(mockData);
    }

    public List<PerformanceDto> filter(Integer year, String className, String subject) {
        return mockData.stream()
                .filter(d -> year == null || d.getYear() == year)
                .filter(d -> className == null || className.isEmpty() || d.getClassName().equals(className))
                .filter(d -> subject == null || subject.isEmpty() || d.getSubjectName().equals(subject))
                .collect(Collectors.toList());
    }

    public List<String> getAvailableYears() {
        return mockData.stream().map(d -> String.valueOf(d.getYear())).distinct().sorted().collect(Collectors.toList());
    }

    public List<String> getAvailableClasses() {
        return mockData.stream().map(PerformanceDto::getClassName).distinct().sorted().collect(Collectors.toList());
    }

    public List<String> getAvailableSubjects() {
        return mockData.stream().map(PerformanceDto::getSubjectName).distinct().sorted().collect(Collectors.toList());
    }

    public Map<String, Double> getAverageByClass(Integer year, String subject) {
        return mockData.stream()
                .filter(d -> (year == null || d.getYear() == year) && (subject == null || subject.isEmpty() || d.getSubjectName().equals(subject)))
                .collect(Collectors.groupingBy(PerformanceDto::getClassName,
                        Collectors.averagingDouble(PerformanceDto::getAverageScore)));
    }

    public int getTotalStudents() {
        return mockData.stream().mapToInt(PerformanceDto::getStudentCount).sum();
    }

    public double getOverallAverage() {
        return mockData.stream().mapToDouble(PerformanceDto::getAverageScore).average().orElse(0);
    }

    public double getOverallPassRate() {
        return mockData.stream().mapToDouble(PerformanceDto::getPassRate).average().orElse(0);
    }

    public int getTotalClasses() {
        return (int) mockData.stream().map(PerformanceDto::getClassName).distinct().count();
    }

    public int getTotalSubjects() {
        return (int) mockData.stream().map(PerformanceDto::getSubjectName).distinct().count();
    }

    public double getOverallSatisfaction() {
        return mockData.stream().mapToDouble(PerformanceDto::getSatisfactionRate).average().orElse(0);
    }

    public double getOverallAbsenteeism() {
        return mockData.stream().mapToInt(PerformanceDto::getAbsenteeismDays).average().orElse(0);
    }

    // Additional utility methods
    public String getDefaultYear() {
        String currentYear = String.valueOf(Year.now().getValue());
        List<String> years = getAvailableYears();
        if (years.contains(currentYear)) {
            return currentYear;
        }
        return years.isEmpty() ? null : years.get(years.size() - 1);
    }

    public Map<Integer, Double> getAverageByYear(String className, String subject) {
        return filter(null, className, subject).stream()
                .collect(Collectors.groupingBy(
                        PerformanceDto::getYear,
                        Collectors.averagingDouble(PerformanceDto::getAverageScore)
                ));
    }

    public Map<Integer, Double> getBenchmarkByYear(String className, String subject) {
        return filter(null, className, subject).stream()
                .collect(Collectors.groupingBy(
                        PerformanceDto::getYear,
                        Collectors.averagingDouble(PerformanceDto::getBenchmark)
                ));
    }

    // Pagination support – returns sublist and total count
    public List<PerformanceDto> filterPaginated(Integer year, String className, String subject,
                                                int offset, int limit) {
        List<PerformanceDto> all = filter(year, className, subject);
        int fromIndex = Math.min(offset, all.size());
        int toIndex = Math.min(offset + limit, all.size());
        return all.subList(fromIndex, toIndex);
    }

    public long countFiltered(Integer year, String className, String subject) {
        return filter(year, className, subject).size();
    }
}