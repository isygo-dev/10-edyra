package eu.isygoit.dto.data;

import eu.isygoit.dto.extendable.AuditableIdAssignableDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Exact recurring weekly lesson demand for either a class or a teaching group.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TeachingRequirementDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String name;
    private String schoolYear;
    private String schoolClass;
    private String teachingGroup;
    private String subject;
    private Integer sessionsPerWeek;
    private Integer sessionDurationMinutes;
    private Integer consecutiveSlots;
    private PreferredPeriod preferredPeriod;
    private Integer maxSessionsPerDay;
    private String requiredRoomType;
    private Boolean requiresAccessibleRoom;

    @Builder.Default
    private List<String> requiredRoomFeatures = new ArrayList<>();

    @Builder.Default
    private List<String> candidateTeacherCodes = new ArrayList<>();

    public enum PreferredPeriod {
        MORNING,
        AFTERNOON
    }
}
