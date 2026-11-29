package eu.isygoit.mapper;

import eu.isygoit.model.Enrollment;
import eu.isygoit.model.Student;
import eu.isygoit.repository.StudentRepository;
import org.hibernate.Hibernate;

import java.util.List;

/**
 * Full name ("first last") of the student of an enrollment, for the enrollment mappers.
 *
 * <p>Read from {@code Enrollment.studentRef} when it is already loaded; the relation is lazy and the mapping may
 * run outside a session, so otherwise the name is read from the student code with a small query instead of
 * touching the proxy. Stateless and thread-safe.
 */
final class EnrollmentStudentName {

    private EnrollmentStudentName() {
    }

    /**
     * The full name, or {@code null} when the student is unknown or has no name.
     */
    static String of(Enrollment enrollment, StudentRepository students) {
        Student ref = enrollment.getStudentRef();
        if (ref != null && Hibernate.isInitialized(ref)) {
            return join(ref.getFirstName(), ref.getLastName());
        }
        if (enrollment.getStudent() == null || enrollment.getTenant() == null) {
            return null;
        }
        List<Object[]> rows = students.findNamesByCode(enrollment.getTenant(), enrollment.getStudent());
        return rows.isEmpty() ? null : join((String) rows.get(0)[0], (String) rows.get(0)[1]);
    }

    private static String join(String first, String last) {
        String full = ((first == null ? "" : first) + " " + (last == null ? "" : last)).trim();
        return full.isEmpty() ? null : full;
    }
}
