package eu.isygoit.ui.edyra.pilot.views.dashboard;

import eu.isygoit.api.StudentServiceApi;
import eu.isygoit.dto.dashboard.DashboardStatsDto;
import eu.isygoit.dto.data.StudentLocationDto;
import org.springframework.http.ResponseEntity;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Turns the student API's per-student locations into the per-city counts the geographic map renders, so the map
 * is fed by the students themselves rather than by pre-aggregated dashboard statistics.
 */
public final class StudentLocationStats {

    private StudentLocationStats() {
    }

    /**
     * Fetches every student location from the student API and groups them by city.
     *
     * @throws IllegalStateException when the API call fails (callers show their own error state)
     */
    public static DashboardStatsDto fetch(StudentServiceApi studentService) {
        ResponseEntity<List<StudentLocationDto>> response = studentService.getStudentLocations();
        if (response == null || !response.getStatusCode().is2xxSuccessful()) {
            throw new IllegalStateException("Student locations could not be loaded");
        }
        return toStats(response.getBody() == null ? List.of() : response.getBody());
    }

    /**
     * Groups students by (city, postal code, country): one map point per group, sized by the student count.
     */
    public static DashboardStatsDto toStats(List<StudentLocationDto> locations) {
        Map<Key, List<StudentLocationDto>> grouped = locations.stream()
                .filter(location -> location.getCity() != null && !location.getCity().isBlank())
                .collect(Collectors.groupingBy(location -> new Key(
                        location.getCity().trim(),
                        blankToEmpty(location.getPostalCode()),
                        blankToEmpty(location.getCountry()))));

        List<DashboardStatsDto.StudentLocationCount> breakdown = grouped.entrySet().stream()
                .map(entry -> {
                    // Every student of a group shares the same city, hence the same centroid.
                    StudentLocationDto first = entry.getValue().get(0);
                    return DashboardStatsDto.StudentLocationCount.builder()
                            .city(entry.getKey().city())
                            .postalCode(entry.getKey().postalCode())
                            .country(entry.getKey().country())
                            .latitude(first.getLatitude())
                            .longitude(first.getLongitude())
                            .count(entry.getValue().size())
                            .build();
                })
                .sorted(Comparator.comparingLong(DashboardStatsDto.StudentLocationCount::getCount).reversed()
                        .thenComparing(DashboardStatsDto.StudentLocationCount::getCity))
                .toList();

        return DashboardStatsDto.builder().studentLocationBreakdown(breakdown).build();
    }

    private static String blankToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private record Key(String city, String postalCode, String country) {
    }
}
