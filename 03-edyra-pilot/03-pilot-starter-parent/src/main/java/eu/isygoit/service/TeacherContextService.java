package eu.isygoit.service;

import eu.isygoit.dto.data.TeacherContextDto;
import eu.isygoit.enums.IEnumTeacherLinkStatus;
import eu.isygoit.enums.IEnumTeacherStatus;
import eu.isygoit.model.SchoolLevel;
import eu.isygoit.model.Staff;
import eu.isygoit.model.Subject;
import eu.isygoit.model.Teacher;
import eu.isygoit.repository.StaffRepository;
import eu.isygoit.repository.TeacherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/**
 * Resolves the signed-in user to a teacher of the school (US-002).
 *
 * <p>Link rules, applied in this order, never guessing:
 * <ol>
 *   <li>staff whose {@code accountCode} equals the user (explicit link);</li>
 *   <li>otherwise staff whose {@code email} equals the user (fallback);</li>
 *   <li>zero staff: {@code NOT_LINKED}; several staff at the same step: {@code AMBIGUOUS};</li>
 *   <li>the staff must own exactly one teacher record: none gives {@code NOT_A_TEACHER}, several {@code AMBIGUOUS};</li>
 *   <li>a teacher who is not {@code ACTIVE} gives {@code INACTIVE} (profile still returned).</li>
 * </ol>
 * Comparison is case-insensitive and tenant-scoped. Read-only: nothing is created or copied.
 */
@Service
@RequiredArgsConstructor
public class TeacherContextService {

    private final StaffRepository staffRepository;
    private final TeacherRepository teacherRepository;

    @Transactional(readOnly = true)
    public TeacherContextDto resolve(String tenant, String user) {
        List<Staff> staff = staffRepository.findAllByTenantAndAccountCode(tenant, user);
        if (staff.isEmpty()) {
            staff = staffRepository.findAllByTenantAndEmail(tenant, user);
        }
        if (staff.isEmpty()) {
            return status(IEnumTeacherLinkStatus.Types.NOT_LINKED);
        }
        if (staff.size() > 1) {
            return status(IEnumTeacherLinkStatus.Types.AMBIGUOUS);
        }

        Staff person = staff.get(0);
        List<Teacher> teachers = teacherRepository.findAllByTenantAndStaff(tenant, person.getCode());
        if (teachers.isEmpty()) {
            return status(IEnumTeacherLinkStatus.Types.NOT_A_TEACHER);
        }
        if (teachers.size() > 1) {
            return status(IEnumTeacherLinkStatus.Types.AMBIGUOUS);
        }

        Teacher teacher = teachers.get(0);
        return TeacherContextDto.builder()
                .status(teacher.getStatus() == IEnumTeacherStatus.Types.ACTIVE
                        ? IEnumTeacherLinkStatus.Types.LINKED
                        : IEnumTeacherLinkStatus.Types.INACTIVE)
                .teacherCode(teacher.getCode())
                .staffCode(person.getCode())
                .staffId(person.getId())
                .title(person.getTitle())
                .firstName(person.getFirstName())
                .lastName(person.getLastName())
                .email(person.getEmail())
                .mainSubject(teacher.getMainSubject())
                .mainSubjectName(teacher.getMainSubjectRef() == null
                        ? null : teacher.getMainSubjectRef().getName())
                .secondarySubjectNames(teacher.getSecondarySubjects() == null
                        ? List.of()
                        : teacher.getSecondarySubjects().stream()
                                .map(Subject::getName)
                                .filter(name -> name != null && !name.isBlank())
                                .sorted(String.CASE_INSENSITIVE_ORDER)
                                .toList())
                .teachingLevels(teacher.getTeachingLevels().stream()
                        .map(SchoolLevel::getCode)
                        .sorted(Comparator.naturalOrder())
                        .toList())
                .build();
    }

    private static TeacherContextDto status(IEnumTeacherLinkStatus.Types status) {
        return TeacherContextDto.builder().status(status).build();
    }
}
