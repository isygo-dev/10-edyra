package eu.isygoit.mapper;

import eu.isygoit.dto.data.AssignmentDto;
import eu.isygoit.model.Assignment;
import eu.isygoit.model.SchoolClass;
import eu.isygoit.repository.SchoolClassRepository;
import org.hibernate.LazyInitializationException;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * Mapper for {@link Assignment} ↔ {@link AssignmentDto}.
 * <p>
 * The {@code enrollment} write-side field is a {@code Long} (parent
 * {@code Enrollment} is not codifiable); {@code schoolClass} is a String
 * business code (parent {@code SchoolClass} is codifiable). Both are mapped
 * one-to-one. The read-only {@code schoolClassName} is looked up from the class code so screens can show
 * "name (code)".
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public abstract class AssignmentMapper implements EntityMapper<Assignment, AssignmentDto> {

    @Autowired
    private SchoolClassRepository classes;

    @AfterMapping
    protected void fillClassName(Assignment entity, @MappingTarget AssignmentDto dto) {
        // the class relation of the assignment; it is lazy, so it can only be read inside a session
        String name = null;
        SchoolClass ref = entity.getSchoolClassRef();
        if (ref != null) {
            try {
                name = ref.getName();
            } catch (LazyInitializationException outsideSession) {
                name = null;
            }
        }
        // mapped outside a session: read the name by the class code instead
        if (name == null && entity.getSchoolClass() != null && entity.getTenant() != null) {
            List<String> names = classes.findNameByCode(entity.getTenant(), entity.getSchoolClass());
            name = names.isEmpty() ? null : names.get(0);
        }
        if (name != null) {
            dto.setSchoolClassName(name);
        }

        // the school level of that class, the same way: relation first, query when outside a session
        String levelName = null;
        try {
            levelName = ref != null && ref.getSchoolLevelRef() != null ? ref.getSchoolLevelRef().getName() : null;
        } catch (LazyInitializationException outsideSession) {
            levelName = null;
        }
        if (levelName == null && entity.getSchoolClass() != null && entity.getTenant() != null) {
            List<String> levels = classes.findLevelNameByClassCode(entity.getTenant(), entity.getSchoolClass());
            levelName = levels.isEmpty() ? null : levels.get(0);
        }
        if (levelName != null) {
            dto.setSchoolLevelName(levelName);
        }
    }
}
