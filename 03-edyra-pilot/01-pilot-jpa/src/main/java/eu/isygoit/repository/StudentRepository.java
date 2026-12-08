package eu.isygoit.repository;

import eu.isygoit.enums.IEnumStudentStatus;
import eu.isygoit.model.Student;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAndCodeAssignableRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface StudentRepository extends JpaPagingAndSortingTenantAndCodeAssignableRepository<Student, Long> {

    /**
     * HQL predicate: student {@code s} belongs to class {@code :classCode} either through the classes picked on the
     * student record or through a live (provisional / definitive, not ended) class assignment of an enrolment.
     */
    String IN_CLASS = "(exists (select 1 from s.classes cl where lower(cl.tenant) = lower(coalesce(:tenant, '')) "
            + "and lower(cl.code) = lower(coalesce(:classCode, ''))) "
            + "or exists (select 1 from Enrollment en, Assignment asg where en.student = s.code "
            + "and lower(en.tenant) = lower(s.tenant) and asg.enrollment = en.id and lower(asg.tenant) = lower(s.tenant) "
            + "and lower(asg.schoolClass) = lower(coalesce(:classCode, '')) and asg.endDate is null "
            + "and asg.status in ('PROVISIONAL', 'DEFINITIVE')))";

    @Query("select distinct s.id as studentId, s.code as studentCode, s.firstName as firstName, "
            + "s.lastName as lastName, s.hasSpecialNeeds as supportFlag "
            + "from Student s "
            + "where lower(s.tenant) = lower(coalesce(:tenant, '')) and s.status = :status and " + IN_CLASS
            + " order by s.lastName, s.firstName, s.code")
    List<TeacherAttendanceStudentView> findAttendanceRoster(
            @Param("tenant") String tenant,
            @Param("classCode") String classCode,
            @Param("status") IEnumStudentStatus.Types status);

    /**
     * Active students of the given classes (lower-cased business codes), one row per student and class.
     */
    @Query("select distinct s.code as code, s.firstName as firstName, s.lastName as lastName, c.code as classCode "
            + "from Student s join s.classes c "
            + "where lower(s.tenant) = lower(coalesce(:tenant, '')) and lower(c.tenant) = lower(coalesce(:tenant, '')) "
            + "and lower(c.code) in :classCodes and s.status = :status")
    List<StudentLookupView> findActiveLookupByClasses(@Param("tenant") String tenant,
                                                      @Param("classCodes") Set<String> normalizedClassCodes,
                                                      @Param("status") eu.isygoit.enums.IEnumStudentStatus.Types status);

    /**
     * Active students holding a live class assignment (enrolment) on one of the given classes, one row per student
     * and class. Complements {@link #findActiveLookupByClasses}, which reads the classes of the student record.
     */
    @Query("select distinct s.code as code, s.firstName as firstName, s.lastName as lastName, c.code as classCode "
            + "from Enrollment e, Assignment a, Student s, SchoolClass c "
            + "where e.student = s.code and lower(e.tenant) = lower(s.tenant) and a.enrollment = e.id "
            + "and lower(a.tenant) = lower(s.tenant) and a.schoolClass = c.code and lower(c.tenant) = lower(s.tenant) "
            + "and lower(s.tenant) = lower(coalesce(:tenant, '')) and lower(c.code) in :classCodes "
            + "and a.endDate is null and a.status in ('PROVISIONAL', 'DEFINITIVE') and s.status = :status")
    List<StudentLookupView> findActiveLookupByAssignments(@Param("tenant") String tenant,
                                                          @Param("classCodes") Set<String> normalizedClassCodes,
                                                          @Param("status") IEnumStudentStatus.Types status);

    @Query("select distinct s from Student s left join fetch s.classes c " +
            "where lower(s.tenant) = lower(coalesce(:tenant, '')) and lower(s.code) in :codes")
    List<Student> findByTenantAndCodesWithClasses(@Param("tenant") String tenant,
                                                  @Param("codes") Set<String> normalizedCodes);

    @Query("select distinct s from Student s "
            + "left join fetch s.parents link left join fetch link.fatherRef left join fetch link.motherRef "
            + "where lower(s.tenant) = lower(coalesce(:tenant, '')) "
            + "and lower(s.code) = lower(coalesce(:studentCode, '')) and s.status = :status and " + IN_CLASS)
    Optional<Student> findTeacherFileByClassAndCode(
            @Param("tenant") String tenant,
            @Param("classCode") String classCode,
            @Param("studentCode") String studentCode,
            @Param("status") IEnumStudentStatus.Types status);

    /**
     * Address columns of every student of the tenant that has a city, straight from the database (no entities).
     */
    @Query("select s.id as id, s.code as code, s.firstName as firstName, s.lastName as lastName, "
            + "s.address as address, s.city as city, s.postalCode as postalCode, s.country as country, "
            + "s.status as status "
            + "from Student s "
            + "where lower(s.tenant) = lower(coalesce(:tenant, '')) and s.city is not null and trim(s.city) <> ''")
    List<StudentLocationView> findLocationsByTenant(@Param("tenant") String tenant);

    /**
     * The students that have the given parent (by business code) as father or mother in any of their family
     * units, ordered by name.
     */
    @Query("select distinct s from Student s join s.parents l "
            + "where lower(s.tenant) = lower(coalesce(:tenant, '')) and (l.father = :parentCode or l.mother = :parentCode) "
            + "order by s.lastName, s.firstName")
    List<Student> findChildrenOfParent(@Param("tenant") String tenant, @Param("parentCode") String parentCode);

    @Query("SELECT COUNT(s) FROM Student s WHERE lower(s.tenant) = lower(coalesce(:tenant, '')) AND s.status = 'ENROLLED'")
    long countActiveStudents(@Param("tenant") String tenant);

    @Query("select distinct s.code from Student s " +
            "where lower(s.tenant) = lower(coalesce(:tenant, '')) and " + IN_CLASS)
    List<String> findCodesInClass(@Param("tenant") String tenant, @Param("classCode") String classCode);

    @Query("select lower(c.code) as classCode, count(distinct s.code) as studentCount "
            + "from Student s join s.classes c "
            + "where lower(s.tenant) = lower(coalesce(:tenant, '')) "
            + "and lower(c.tenant) = lower(coalesce(:tenant, '')) "
            + "and lower(c.code) in :classCodes "
            + "group by lower(c.code)")
    List<StudentClassCountView> countStudentsByClasses(@Param("tenant") String tenant,
                                                       @Param("classCodes") Set<String> normalizedClassCodes);

    @Query("SELECT DISTINCT s.email AS email, s.firstName AS firstName, s.lastName AS lastName " +
            "FROM Enrollment e JOIN e.assignments a JOIN e.studentRef s JOIN a.schoolClassRef c " +
            "WHERE lower(e.tenant) = lower(coalesce(:tenant, '')) AND lower(s.tenant) = lower(coalesce(:tenant, '')) " +
            "AND lower(c.tenant) = lower(coalesce(:tenant, '')) AND lower(a.schoolClass) = lower(coalesce(:classCode, '')) " +
            "AND e.schoolYear = c.schoolYear AND a.endDate IS NULL AND s.status = 'ENROLLED'")
    @Transactional(readOnly = true)
    List<RecipientEmailProjection> findActiveStudentRecipientsInClass(@Param("tenant") String tenant,
                                                                      @Param("classCode") String classCode);

    @Query("SELECT DISTINCT p.email AS email, p.firstName AS firstName, p.lastName AS lastName " +
            "FROM Enrollment e JOIN e.assignments a JOIN e.studentRef s JOIN a.schoolClassRef c " +
            "JOIN s.parents link JOIN Parent p ON (p.code = link.father OR p.code = link.mother) " +
            "WHERE lower(e.tenant) = lower(coalesce(:tenant, '')) AND lower(s.tenant) = lower(coalesce(:tenant, '')) " +
            "AND lower(c.tenant) = lower(coalesce(:tenant, '')) AND lower(a.schoolClass) = lower(coalesce(:classCode, '')) " +
            "AND e.schoolYear = c.schoolYear AND a.endDate IS NULL AND s.status = 'ENROLLED' " +
            "AND lower(p.tenant) = lower(coalesce(:tenant, '')) AND p.status = 'ENABLED' " +
            "AND p.receiveEmailNotifications = true")
    @Transactional(readOnly = true)
    List<RecipientEmailProjection> findActiveParentRecipientsInClass(@Param("tenant") String tenant,
                                                                     @Param("classCode") String classCode);

    @Query("select s.city as city, s.postalCode as postalCode, s.country as country, count(s) as count "
            + "from Student s "
            + "where lower(s.tenant) = lower(coalesce(:tenant, '')) and s.city is not null and trim(s.city) <> '' "
            + "group by s.city, s.postalCode, s.country")
    List<StudentLocationCountView> findLocationCountsByTenant(@Param("tenant") String tenant);

    /**
     * One student of the tenant by id, for the status workflow.
     */
    @Query("select s from Student s where lower(s.tenant) = lower(coalesce(:tenant, '')) and s.id = :id")
    Optional<Student> findForWorkflow(@Param("tenant") String tenant, @Param("id") Long id);

    /**
     * Id of the student with this business code (empty when unknown), e.g. to load the student photo.
     */
    @Query("select s.id from Student s where lower(s.tenant) = lower(coalesce(:tenant, '')) "
            + "and lower(s.code) = lower(coalesce(:code, ''))")
    List<Long> findIdByCode(@Param("tenant") String tenant, @Param("code") String code);

    /**
     * {@code [firstName, lastName]} of the student with this business code (empty when unknown).
     */
    @Query("select s.firstName, s.lastName from Student s where lower(s.tenant) = lower(coalesce(:tenant, '')) "
            + "and lower(s.code) = lower(coalesce(:code, ''))")
    List<Object[]> findNamesByCode(@Param("tenant") String tenant, @Param("code") String code);

    /**
     * One student of the tenant by business code, for the status workflow.
     */
    @Query("select s from Student s where lower(s.tenant) = lower(coalesce(:tenant, '')) "
            + "and lower(s.code) = lower(coalesce(:code, ''))")
    Optional<Student> findForWorkflowByCode(@Param("tenant") String tenant, @Param("code") String code);

    /**
     * Students that are the given person: same first name, last name and date of birth (case-insensitive).
     */
    @Query("select s from Student s where lower(s.tenant) = lower(coalesce(:tenant, '')) "
            + "and lower(s.firstName) = lower(:firstName) and lower(s.lastName) = lower(:lastName) "
            + "and s.birthDate = :birthDate")
    List<Student> findAllByIdentity(@Param("tenant") String tenant, @Param("firstName") String firstName,
                                    @Param("lastName") String lastName, @Param("birthDate") java.time.LocalDate birthDate);

    interface StudentLocationCountView {
        String getCity();

        String getPostalCode();

        String getCountry();

        long getCount();
    }
}
