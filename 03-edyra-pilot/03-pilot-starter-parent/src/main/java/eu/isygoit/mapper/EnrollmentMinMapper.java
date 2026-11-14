package eu.isygoit.mapper;

import eu.isygoit.dto.data.EnrollmentMinDto;
import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.model.Enrollment;
import eu.isygoit.repository.AssignmentRepository;
import eu.isygoit.repository.StudentRepository;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValueCheckStrategy;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Set;

/**
 * Lightweight projection mapper for {@link Enrollment} — used in list /
 * lookup endpoints. See {@link EnrollmentMapper} for the detail projection.
 *
 * <p>The list also carries the class the student currently attends (live assignment, most recent first), looked up
 * once per enrollment of the page.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public abstract class EnrollmentMinMapper implements EntityMapper<Enrollment, EnrollmentMinDto> {

    private static final Set<IEnumAssignmentStatus.Types> LIVE =
            Set.of(IEnumAssignmentStatus.Types.PROVISIONAL, IEnumAssignmentStatus.Types.DEFINITIVE);

    @Autowired
    private AssignmentRepository assignments;

    @Autowired
    private StudentRepository students;

    @AfterMapping
    protected void fillStudentName(Enrollment entity, @MappingTarget EnrollmentMinDto dto) {
        String name = EnrollmentStudentName.of(entity, students);
        if (name != null) {
            dto.setStudentName(name);
        }
        if (entity.getStudent() != null && entity.getTenant() != null) {
            List<Long> ids = students.findIdByCode(entity.getTenant(), entity.getStudent());
            if (!ids.isEmpty()) {
                dto.setStudentId(ids.get(0));
            }
        }
    }

    @AfterMapping
    protected void fillCurrentClass(Enrollment entity, @MappingTarget EnrollmentMinDto dto) {
        if (entity.getId() == null || entity.getTenant() == null) {
            return;
        }
        List<Object[]> rows = assignments.findClassesOfEnrollment(entity.getTenant(), entity.getId(), LIVE);
        if (!rows.isEmpty()) {
            dto.setSchoolClass((String) rows.get(0)[0]);
            dto.setSchoolClassName((String) rows.get(0)[1]);
            dto.setSchoolLevelName((String) rows.get(0)[2]);
        }
    }
}
