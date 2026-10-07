package eu.isygoit.api;

import eu.isygoit.dto.data.PerformanceDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@Tag(name = "Performance", description = "Read-only academic performance analytics")
public interface PerformanceServiceApi {

    @GetMapping("/list")
    List<PerformanceDto> findAll();

    @GetMapping("/filter")
    List<PerformanceDto> filter(
            @RequestParam(name = "year", required = false) Integer year,
            @RequestParam(name = "className", required = false) String className,
            @RequestParam(name = "subject", required = false) String subject);

    @GetMapping("/filter/page")
    List<PerformanceDto> filterPaginated(
            @RequestParam(name = "year", required = false) Integer year,
            @RequestParam(name = "className", required = false) String className,
            @RequestParam(name = "subject", required = false) String subject,
            @RequestParam(name = "offset", defaultValue = "0") int offset,
            @RequestParam(name = "limit", defaultValue = "10") int limit);

    @GetMapping("/filter/count")
    long countFiltered(
            @RequestParam(name = "year", required = false) Integer year,
            @RequestParam(name = "className", required = false) String className,
            @RequestParam(name = "subject", required = false) String subject);

    @GetMapping("/years")
    List<String> getAvailableYears();

    @GetMapping("/classes")
    List<String> getAvailableClasses();

    @GetMapping("/subjects")
    List<String> getAvailableSubjects();

    @GetMapping("/average-by-class")
    Map<String, Double> getAverageByClass(
            @RequestParam(name = "year", required = false) Integer year,
            @RequestParam(name = "subject", required = false) String subject);

    @GetMapping("/stats/total-students")
    int getTotalStudents();

    @GetMapping("/stats/overall-average")
    double getOverallAverage();

    @GetMapping("/stats/overall-pass-rate")
    double getOverallPassRate();

    @GetMapping("/stats/total-classes")
    int getTotalClasses();

    @GetMapping("/stats/total-subjects")
    int getTotalSubjects();

    @GetMapping("/stats/overall-satisfaction")
    double getOverallSatisfaction();

    @GetMapping("/stats/overall-absenteeism")
    double getOverallAbsenteeism();

    @GetMapping("/default-year")
    String getDefaultYear();

    @GetMapping("/trends/average-by-year")
    Map<Integer, Double> getAverageByYear(
            @RequestParam(name = "className", required = false) String className,
            @RequestParam(name = "subject", required = false) String subject);

    @GetMapping("/trends/benchmark-by-year")
    Map<Integer, Double> getBenchmarkByYear(
            @RequestParam(name = "className", required = false) String className,
            @RequestParam(name = "subject", required = false) String subject);
}
