package eu.isygoit.dto.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Geographic distribution of students by city.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentGeographicStatsDto {

    @Builder.Default
    private List<LocationCount> locationBreakdown = new ArrayList<>();

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LocationCount {
        private String city;
        private String postalCode;
        private String country;
        private Double latitude;
        private Double longitude;
        private long count;
    }
}
