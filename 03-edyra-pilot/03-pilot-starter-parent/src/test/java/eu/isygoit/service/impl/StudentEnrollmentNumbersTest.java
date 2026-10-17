package eu.isygoit.service.impl;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import eu.isygoit.dto.data.EnrollmentDto;
import eu.isygoit.dto.data.EnrollmentMinDto;
import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.enums.IEnumGender;
import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.mapper.EnrollmentMapper;
import eu.isygoit.mapper.EnrollmentMinMapper;
import eu.isygoit.mapper.StudentMapper;
import eu.isygoit.mapper.StudentMinMapper;
import eu.isygoit.model.Enrollment;
import eu.isygoit.model.Student;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Contract of the backend-owned numbers: the admission number of a student, and the registration number and
 * enrollment date derived from its latest enrollment. The read payloads of students and enrollments (single and
 * list, i.e. the full and the min mappers) must always carry them, and a client can never write them.
 *
 * <p>These tests cover the mapping and the numbering rules without a database. The values derived by SQL on the
 * student entity ({@code @Formula}) still need an integration test against a real database.
 */
class StudentEnrollmentNumbersTest {

    private final StudentMapper studentMapper = Mappers.getMapper(StudentMapper.class);
    private final StudentMinMapper studentMinMapper = Mappers.getMapper(StudentMinMapper.class);
    private final EnrollmentMapper enrollmentMapper = Mappers.getMapper(EnrollmentMapper.class);
    private final EnrollmentMinMapper enrollmentMinMapper = Mappers.getMapper(EnrollmentMinMapper.class);

    private static Student enrolledStudent() {
        return Student.builder()
                .id(451L)
                .code("STU000451")
                .admissionNumber("ADM-STU000451")
                .registrationNumber("REG-2025-000042")
                .enrollmentDate(LocalDate.of(2025, 9, 1))
                .firstName("Yasmine").lastName("Trabelsi")
                .gender(IEnumGender.Types.FEMALE)
                .status(IEnumStudentStatus.Types.ACTIVE)
                .build();
    }

    private static Enrollment enrollment() {
        return Enrollment.builder()
                .id(7L)
                .code("REG-2025-000042")
                .student("STU000451")
                .schoolYear("SY2025")
                .registrationDate(LocalDate.of(2025, 9, 1))
                .status(IEnumEnrollmentStatus.Types.CONFIRMED)
                .build();
    }

    /* ---- numbering rules ---- */

    @Test
    void admissionNumberIsAdmPlusTheStudentCode() {
        assertEquals("ADM-STU000451", StudentService.admissionNumberFor("STU000451"));
    }

    @Test
    void registrationNumberEncodesTheYearAndIsPaddedToSixDigits() {
        assertEquals("REG-2025-000001", EnrollmentService.registrationNumber(2025, 1));
        assertEquals("REG-2025-000042", EnrollmentService.registrationNumber(2025, 42));
        assertEquals("REG-2026-000001", EnrollmentService.registrationNumber(2026, 1));
    }

    @Test
    void registrationNumbersNeverCollideAcrossYearsAndSequences() {
        Set<String> seen = new HashSet<>();
        for (int year = 2024; year <= 2027; year++) {
            for (long sequence = 1; sequence <= 500; sequence++) {
                assertTrue(seen.add(EnrollmentService.registrationNumber(year, sequence)),
                        "duplicate registration number for " + year + "/" + sequence);
            }
        }
    }

    /* ---- student reads ---- */

    @Test
    void studentReadsAlwaysCarryTheAdmissionNumber() {
        StudentDto full = studentMapper.entityToDto(enrolledStudent());
        StudentMinDto min = studentMinMapper.entityToDto(enrolledStudent());

        assertNotNull(full.getAdmissionNumber(), "full student read without an admission number");
        assertNotNull(min.getAdmissionNumber(), "list student read without an admission number");
        assertEquals("ADM-STU000451", full.getAdmissionNumber());
    }

    @Test
    void enrolledStudentReadsCarryTheLatestRegistrationNumberAndDate() {
        for (StudentMinDto dto : new StudentMinDto[]{
                studentMapper.entityToDto(enrolledStudent()),
                studentMinMapper.entityToDto(enrolledStudent())}) {
            assertEquals("REG-2025-000042", dto.getRegistrationNumber());
            assertEquals(LocalDate.of(2025, 9, 1), dto.getEnrollmentDate());
        }
    }

    @Test
    void studentWithoutEnrollmentHasNoDerivedValues() {
        Student admitted = enrolledStudent();
        admitted.setRegistrationNumber(null);
        admitted.setEnrollmentDate(null);

        StudentMinDto dto = studentMinMapper.entityToDto(admitted);
        assertNotNull(dto.getAdmissionNumber());
        assertNull(dto.getRegistrationNumber());
        assertNull(dto.getEnrollmentDate());
    }

    /* ---- enrollment reads ---- */

    @Test
    void enrollmentReadsCarryTheRegistrationNumberAndTheDate() {
        EnrollmentDto full = enrollmentMapper.entityToDto(enrollment());
        EnrollmentMinDto min = enrollmentMinMapper.entityToDto(enrollment());

        for (EnrollmentMinDto dto : new EnrollmentMinDto[]{full, min}) {
            assertEquals("REG-2025-000042", dto.getCode());
            assertEquals("REG-2025-000042", dto.getRegistrationNumber(),
                    "the registration number is the enrollment code, not a second value");
            assertEquals(LocalDate.of(2025, 9, 1), dto.getRegistrationDate());
        }
    }

    @Test
    void theRegistrationNumberIsSerializedButNeverReadFromARequest() throws Exception {
        ObjectMapper json = new ObjectMapper().registerModule(new JavaTimeModule())
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        ObjectNode out = (ObjectNode) json.valueToTree(enrollmentMapper.entityToDto(enrollment()));
        assertEquals("REG-2025-000042", out.get("registrationNumber").asText());

        EnrollmentDto in = json.readValue("{\"student\":\"STU000451\",\"registrationNumber\":\"HACKED\"}",
                EnrollmentDto.class);
        assertNull(in.getCode(), "a registration number sent by a client must not become the code");
        assertNull(in.getRegistrationNumber());
    }

    @Test
    void derivedValuesAreNotColumnsOfTheStudent() throws Exception {
        // the two values come from the enrollments through @Formula: no writable column of the same name exists
        for (String field : new String[]{"registrationNumber", "enrollmentDate"}) {
            var column = Student.class.getDeclaredField(field);
            assertFalse(column.isAnnotationPresent(jakarta.persistence.Column.class),
                    field + " must stay derived, not stored on the student");
            assertTrue(column.isAnnotationPresent(org.hibernate.annotations.Formula.class),
                    field + " must be computed from the enrollments");
        }
    }
}
