package eu.isygoit.ui.edyra.pilot.views.dashboard;

import eu.isygoit.api.DashboardStatsServiceApi;
import eu.isygoit.dto.data.AddressMapDto;
import eu.isygoit.dto.data.DashboardResponseEnvelopeDto;
import eu.isygoit.dto.data.StaffGeographicStatsDto;
import eu.isygoit.dto.data.StudentGeographicStatsDto;
import eu.isygoit.dto.data.TeacherGeographicStatsDto;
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
     * Fetches every student location from the dashboard stats API.
     *
     * @throws IllegalStateException when the API call fails (callers show their own error state)
     */
    public static StudentGeographicStatsDto fetch(DashboardStatsServiceApi dashboardStatsService) {
        ResponseEntity<DashboardResponseEnvelopeDto<StudentGeographicStatsDto>> response = dashboardStatsService.getStudentGeographicStats();
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new IllegalStateException("Student locations could not be loaded");
        }
        return response.getBody().getData();
    }

    /**
     * Fetches every teacher location from the dashboard stats API.
     */
    public static TeacherGeographicStatsDto fetchTeachers(DashboardStatsServiceApi dashboardStatsService) {
        ResponseEntity<DashboardResponseEnvelopeDto<TeacherGeographicStatsDto>> response = dashboardStatsService.getTeacherGeographicStats();
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new IllegalStateException("Teacher locations could not be loaded");
        }
        return response.getBody().getData();
    }

    /**
     * Fetches every staff location from the dashboard stats API.
     */
    public static StaffGeographicStatsDto fetchStaff(DashboardStatsServiceApi dashboardStatsService) {
        ResponseEntity<DashboardResponseEnvelopeDto<StaffGeographicStatsDto>> response = dashboardStatsService.getStaffGeographicStats();
        if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new IllegalStateException("Staff locations could not be loaded");
        }
        return response.getBody().getData();
    }

    /**
     * Groups students by (city, postal code, country): one map point per group, sized by the student count.
     */
    public static StudentGeographicStatsDto toStats(List<AddressMapDto> locations) {
        Map<Key, List<AddressMapDto>> grouped = locations.stream()
                .filter(location -> location.getCity() != null && !location.getCity().isBlank())
                .collect(Collectors.groupingBy(location -> new Key(
                        location.getCity().trim(),
                        blankToEmpty(location.getPostalCode()),
                        blankToEmpty(location.getCountry()))));

        List<StudentGeographicStatsDto.LocationCount> breakdown = grouped.entrySet().stream()
                .map(entry -> {
                    // Every student of a group shares the same city, hence the same centroid.
                    AddressMapDto first = entry.getValue().get(0);
                    return StudentGeographicStatsDto.LocationCount.builder()
                            .city(entry.getKey().city())
                            .postalCode(entry.getKey().postalCode())
                            .country(entry.getKey().country())
                            .latitude(first.getLatitude())
                            .longitude(first.getLongitude())
                            .count(entry.getValue().size())
                            .build();
                })
                .sorted(Comparator.comparingLong(StudentGeographicStatsDto.LocationCount::getCount).reversed()
                        .thenComparing(StudentGeographicStatsDto.LocationCount::getCity))
                .toList();

        return StudentGeographicStatsDto.builder().locationBreakdown(breakdown).build();
    }

    private static String blankToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private record Key(String city, String postalCode, String country) {
    }
}
