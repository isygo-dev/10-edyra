package eu.isygoit.dto.data;

import eu.isygoit.enums.IEnumStudentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Where one student lives: the postal address plus an optional map position.
 * <p>
 * Served by {@code GET /api/v1/private/student/locations} for every student of the tenant, so the dashboard and
 * the location map no longer depend on pre-aggregated dashboard statistics.
 * <p>
 * The map position is the centroid of the student's <em>city</em> (see {@code CityCoordinates}), never a geocoded
 * street address: exact home positions are not sent to any third-party map service. {@code latitude} and
 * {@code longitude} are {@code null} when the city is not in the known-cities table; the student then only
 * appears in the lists.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentLocationDto {

    /**
     * Student surrogate id.
     */
    private Long id;

    /**
     * Student business code. Example: {@code "STU-000042"}.
     */
    private String code;

    private String firstName;
    private String lastName;

    /**
     * Street address as recorded on the student.
     */
    private String address;
    private String city;
    private String postalCode;
    private String country;

    private IEnumStudentStatus.Types status;

    /**
     * City centroid latitude, or {@code null} when unknown.
     */
    private Double latitude;

    /**
     * City centroid longitude, or {@code null} when unknown.
     */
    private Double longitude;
}
