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
 * A teaching cohort and its source classes and optional explicit student members.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TeachingGroupDto extends AuditableIdAssignableDto<Long> {

    private Long id;
    private String code;
    private String name;
    private String schoolYear;
    private Type type;

    @Builder.Default
    private List<String> schoolClasses = new ArrayList<>();

    @Builder.Default
    private List<String> students = new ArrayList<>();

    public enum Type {
        OPTION,
        SPLIT
    }
}
