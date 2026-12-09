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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TeacherContextServiceTest {

    private static final String TENANT = "SCHOOL";
    private static final String USER = "ACC000123";

    @Mock
    private StaffRepository staffRepository;
    @Mock
    private TeacherRepository teacherRepository;

    private TeacherContextService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new TeacherContextService(staffRepository, teacherRepository);
    }

    @Test
    void linkedByAccountCodeReturnsTeacherProfile() {
        when(staffRepository.findAllByTenantAndAccountCode(TENANT, USER)).thenReturn(List.of(staff("STF000001")));
        when(teacherRepository.findAllByTenantAndStaff(TENANT, "STF000001"))
                .thenReturn(List.of(teacher("TCH000001", IEnumTeacherStatus.Types.ACTIVE)));

        TeacherContextDto dto = service.resolve(TENANT, USER);

        assertEquals(IEnumTeacherLinkStatus.Types.LINKED, dto.getStatus());
        assertEquals("TCH000001", dto.getTeacherCode());
        assertEquals("STF000001", dto.getStaffCode());
        assertEquals(1L, dto.getStaffId());
        assertEquals("Claire", dto.getFirstName());
        assertEquals("MATH", dto.getMainSubject());
        assertEquals("Mathematics", dto.getMainSubjectName());
        assertEquals(List.of("Physics"), dto.getSecondarySubjectNames());
        assertEquals(List.of("LVL-3E", "LVL-4E"), dto.getTeachingLevels());
        verify(staffRepository, never()).findAllByTenantAndEmail(any(), any());
    }

    @Test
    void fallsBackToEmailWhenNoAccountCodeMatches() {
        when(staffRepository.findAllByTenantAndAccountCode(TENANT, "claire@school.test")).thenReturn(List.of());
        when(staffRepository.findAllByTenantAndEmail(TENANT, "claire@school.test"))
                .thenReturn(List.of(staff("STF000001")));
        when(teacherRepository.findAllByTenantAndStaff(TENANT, "STF000001"))
                .thenReturn(List.of(teacher("TCH000001", IEnumTeacherStatus.Types.ACTIVE)));

        assertEquals(IEnumTeacherLinkStatus.Types.LINKED, service.resolve(TENANT, "claire@school.test").getStatus());
    }

    @Test
    void noStaffMeansNotLinkedAndNoData() {
        TeacherContextDto dto = service.resolve(TENANT, USER);

        assertEquals(IEnumTeacherLinkStatus.Types.NOT_LINKED, dto.getStatus());
        assertNull(dto.getTeacherCode());
        assertNull(dto.getFirstName());
    }

    @Test
    void severalStaffMatchingIsAmbiguousAndNothingIsGuessed() {
        when(staffRepository.findAllByTenantAndAccountCode(TENANT, USER))
                .thenReturn(List.of(staff("STF000001"), staff("STF000002")));

        TeacherContextDto dto = service.resolve(TENANT, USER);

        assertEquals(IEnumTeacherLinkStatus.Types.AMBIGUOUS, dto.getStatus());
        assertNull(dto.getStaffCode());
        verify(teacherRepository, never()).findAllByTenantAndStaff(any(), any());
    }

    @Test
    void staffWithoutTeacherRecordIsNotATeacher() {
        when(staffRepository.findAllByTenantAndAccountCode(TENANT, USER)).thenReturn(List.of(staff("STF000001")));

        assertEquals(IEnumTeacherLinkStatus.Types.NOT_A_TEACHER, service.resolve(TENANT, USER).getStatus());
    }

    @Test
    void severalTeacherRecordsForOneStaffIsAmbiguous() {
        when(staffRepository.findAllByTenantAndAccountCode(TENANT, USER)).thenReturn(List.of(staff("STF000001")));
        when(teacherRepository.findAllByTenantAndStaff(TENANT, "STF000001"))
                .thenReturn(List.of(teacher("TCH000001", IEnumTeacherStatus.Types.ACTIVE),
                        teacher("TCH000002", IEnumTeacherStatus.Types.ACTIVE)));

        assertEquals(IEnumTeacherLinkStatus.Types.AMBIGUOUS, service.resolve(TENANT, USER).getStatus());
    }

    @Test
    void teacherOnLeaveIsInactiveButProfileIsStillReturned() {
        when(staffRepository.findAllByTenantAndAccountCode(TENANT, USER)).thenReturn(List.of(staff("STF000001")));
        when(teacherRepository.findAllByTenantAndStaff(TENANT, "STF000001"))
                .thenReturn(List.of(teacher("TCH000001", IEnumTeacherStatus.Types.ON_LEAVE)));

        TeacherContextDto dto = service.resolve(TENANT, USER);

        assertEquals(IEnumTeacherLinkStatus.Types.INACTIVE, dto.getStatus());
        assertEquals("TCH000001", dto.getTeacherCode());
    }

    private static Staff staff(String code) {
        Staff staff = new Staff();
        staff.setId(1L);
        staff.setCode(code);
        staff.setFirstName("Claire");
        staff.setLastName("Martin");
        staff.setEmail("claire@school.test");
        return staff;
    }

    private static Teacher teacher(String code, IEnumTeacherStatus.Types status) {
        Teacher teacher = new Teacher();
        teacher.setCode(code);
        teacher.setStatus(status);
        teacher.setMainSubject("MATH");
        teacher.setMainSubjectRef(subject("MATH", "Mathematics"));
        teacher.setSecondarySubjects(Set.of(subject("PHYS", "Physics")));
        Set<SchoolLevel> levels = new LinkedHashSet<>();
        levels.add(level("LVL-4E"));
        levels.add(level("LVL-3E"));
        teacher.setTeachingLevels(levels);
        return teacher;
    }

    private static Subject subject(String code, String name) {
        Subject subject = new Subject();
        subject.setCode(code);
        subject.setName(name);
        return subject;
    }

    private static SchoolLevel level(String code) {
        SchoolLevel level = new SchoolLevel();
        level.setCode(code);
        return level;
    }
}
