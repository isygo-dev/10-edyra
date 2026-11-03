package eu.isygoit.service;

import eu.isygoit.dto.data.AcademicGradingPolicyCreateDto;
import eu.isygoit.dto.data.AcademicAssessmentResultCreateDto;
import eu.isygoit.dto.data.ImprovementActionCreateDto;
import eu.isygoit.dto.data.PedagogicalReviewDto;
import eu.isygoit.enums.IEnumGradingAggregationMethod;
import eu.isygoit.enums.IEnumGradingPolicyState;
import eu.isygoit.model.*;
import eu.isygoit.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PedagogicalReviewServiceTest {

    private AcademicGradingPolicyRepository policies;
    private PedagogicalAssessmentRepository assessments;
    private AcademicAssessmentResultRepository results;
    private PedagogicalImprovementActionRepository actions;
    private AcademicPeriodRepository periods;
    private SchoolLevelRepository levels;
    private SchoolClassRepository classes;
    private SubjectRepository subjects;
    private StudentRepository students;
    private StaffRepository staff;
    private PedagogicalReviewService service;

    @BeforeEach
    void setUp() {
        policies = mock(AcademicGradingPolicyRepository.class);
        assessments = mock(PedagogicalAssessmentRepository.class);
        results = mock(AcademicAssessmentResultRepository.class);
        actions = mock(PedagogicalImprovementActionRepository.class);
        periods = mock(AcademicPeriodRepository.class);
        levels = mock(SchoolLevelRepository.class);
        classes = mock(SchoolClassRepository.class);
        subjects = mock(SubjectRepository.class);
        students = mock(StudentRepository.class);
        staff = mock(StaffRepository.class);
        service = new PedagogicalReviewService(policies, assessments, results, actions,
                periods, levels, classes, subjects, students, staff);
    }

    @Test
    void policyThresholdOutsideScaleIsRejectedWithoutSaving() {
        AcademicGradingPolicyCreateDto request = AcademicGradingPolicyCreateDto.builder()
                .name("Approved scale").scaleMaximum(new BigDecimal("20"))
                .passThreshold(new BigDecimal("21"))
                .aggregationMethod(IEnumGradingAggregationMethod.Types.MEAN).build();

        assertThrows(ResponseStatusException.class, () -> service.createPolicy("school-a", request));
        verify(policies, never()).save(any());
    }

    @Test
    void policyListingAlwaysQueriesOnlyTheRequestTenant() {
        when(policies.findAllByTenant("school-a")).thenReturn(List.of());

        assertTrue(service.listPolicies("school-a").isEmpty());

        verify(policies).findAllByTenant("school-a");
        verify(policies, never()).findAll();
    }

    @Test
    void policyMustBeSubmittedBeforeApprovalAndApprovedRevisionIsFinal() {
        when(policies.findMaxRevisionByTenant("school-a")).thenReturn(null);
        AtomicReference<AcademicGradingPolicy> stored = new AtomicReference<>();
        when(policies.save(any(AcademicGradingPolicy.class))).thenAnswer(invocation -> {
            AcademicGradingPolicy policy = invocation.getArgument(0);
            policy.setId(5L);
            stored.set(policy);
            return policy;
        });
        when(policies.findByTenantAndId("school-a", 5L)).thenAnswer(invocation ->
                Optional.ofNullable(stored.get()));
        AcademicGradingPolicyCreateDto request = AcademicGradingPolicyCreateDto.builder()
                .name("Institution scale").scaleMaximum(new BigDecimal("20"))
                .passThreshold(new BigDecimal("10"))
                .aggregationMethod(IEnumGradingAggregationMethod.Types.MEAN).build();

        assertEquals(IEnumGradingPolicyState.Types.DRAFT, service.createPolicy("school-a", request).getState());
        assertThrows(ResponseStatusException.class, () -> service.approvePolicy("school-a", 5L, "director"));
        assertEquals(IEnumGradingPolicyState.Types.PENDING_APPROVAL,
                service.submitPolicy("school-a", 5L, "manager").getState());
        var approved = service.approvePolicy("school-a", 5L, "director");

        assertEquals(IEnumGradingPolicyState.Types.APPROVED, approved.getState());
        assertEquals(Integer.valueOf(1), approved.getRevision());
        assertEquals("director", approved.getApprovedBy());
        assertThrows(ResponseStatusException.class, () -> service.submitPolicy("school-a", 5L, "manager"));
    }

    @Test
    void duplicateOrOutOfClassResultBatchIsRejectedAtomically() {
        PedagogicalAssessment assessment = assessment(10L, "eval", 1L);
        when(assessments.findByTenantAndId("school-a", 10L)).thenReturn(Optional.of(assessment));
        when(students.findCodesInClass("school-a", "class-a")).thenReturn(List.of("student-1"));
        AcademicAssessmentResultCreateDto duplicate = new AcademicAssessmentResultCreateDto(List.of(
                new AcademicAssessmentResultCreateDto.Result("student-1", new BigDecimal("8")),
                new AcademicAssessmentResultCreateDto.Result("STUDENT-1", new BigDecimal("9"))));

        assertThrows(ResponseStatusException.class, () -> service.recordResults("school-a", 10L, duplicate));
        verify(results, never()).saveAll(anyList());

        AcademicAssessmentResultCreateDto foreignStudent = new AcademicAssessmentResultCreateDto(List.of(
                new AcademicAssessmentResultCreateDto.Result("other-tenant-student", new BigDecimal("8"))));
        assertThrows(ResponseStatusException.class,
                () -> service.recordResults("school-a", 10L, foreignStudent));
        verify(results, never()).saveAll(anyList());
    }

    @Test
    void differentStudentPopulationsAreNotComparableAndReviewExposesNoStudentCodes() {
        setUpReviewScope();
        PedagogicalAssessment current = assessment(10L, "reading", 1L);
        PedagogicalAssessment prior = assessment(20L, "reading", 1L);
        when(assessments.findScopeOrdered("school-a", "period-current", "level-a", "class-a", "subject-a"))
                .thenReturn(List.of(current));
        when(assessments.findScopeOrdered("school-a", "period-prior", "level-a", "class-a", "subject-a"))
                .thenReturn(List.of(prior));
        when(results.findByAssessmentIds("school-a", List.of(10L))).thenReturn(List.of(
                result("student-secret-a", 10L, "8")));
        when(results.findByAssessmentIds("school-a", List.of(20L))).thenReturn(List.of(
                result("student-secret-b", 20L, "7")));
        when(actions.findByBaselineOrReevaluationPeriod("school-a", "period-current")).thenReturn(List.of());

        PedagogicalReviewDto review = service.review("school-a", "period-current", "level-a",
                "class-a", "subject-a", "period-prior");

        assertFalse(review.isComparable());
        assertEquals("Student populations differ between periods", review.getComparisonReason());
        assertNull(review.getAverageChange());
        assertTrue(review.getImprovementActions().isEmpty());
        assertFalse(java.util.Arrays.stream(PedagogicalReviewDto.class.getDeclaredFields())
                .anyMatch(field -> field.getName().toLowerCase().contains("studentcode")));
        verify(periods, times(2)).findByTenantAndCode(eq("school-a"), anyString());
    }

    @Test
    void policyCalculationChangesMakeSamePopulationNonComparable() {
        setUpReviewScope();
        PedagogicalAssessment current = assessment(10L, "reading", 1L);
        PedagogicalAssessment prior = assessment(20L, "reading", 2L);
        AcademicGradingPolicy otherPolicy = approvedPolicy(2L);
        otherPolicy.setPassThreshold(new BigDecimal("11"));
        when(policies.findByTenantAndId("school-a", 2L)).thenReturn(Optional.of(otherPolicy));
        when(assessments.findScopeOrdered("school-a", "period-current", "level-a", "class-a", "subject-a"))
                .thenReturn(List.of(current));
        when(assessments.findScopeOrdered("school-a", "period-prior", "level-a", "class-a", "subject-a"))
                .thenReturn(List.of(prior));
        when(results.findByAssessmentIds("school-a", List.of(10L))).thenReturn(List.of(
                result("student-same", 10L, "8")));
        when(results.findByAssessmentIds("school-a", List.of(20L))).thenReturn(List.of(
                result("student-same", 20L, "7")));
        when(actions.findByBaselineOrReevaluationPeriod("school-a", "period-current")).thenReturn(List.of());

        PedagogicalReviewDto review = service.review("school-a", "period-current", "level-a",
                "class-a", "subject-a", "period-prior");

        assertFalse(review.isComparable());
        assertEquals("Approved grading-policy calculation settings differ between periods",
                review.getComparisonReason());
        assertNull(review.getAverageChange());
    }

    @Test
    void improvementActionRetainsBaselineAndShowsReevaluationMetricOnReview() {
        setUpReviewScope();
        when(periods.findByTenantAndCode("school-a", "period-future"))
                .thenReturn(Optional.of(period("period-future")));
        when(assessments.findScopeOrdered("school-a", "period-current", "level-a", "class-a", "subject-a"))
                .thenReturn(List.of(assessment(10L, "reading", 1L)));
        when(assessments.findScopeOrdered("school-a", "period-future", "level-a", "class-a", "subject-a"))
                .thenReturn(List.of(assessment(20L, "reading", 1L)));
        when(results.findByAssessmentIds("school-a", List.of(10L))).thenReturn(List.of(
                result("student-same", 10L, "8")));
        when(results.findByAssessmentIds("school-a", List.of(20L))).thenReturn(List.of(
                result("student-same", 20L, "9")));
        when(staff.findByTenantAndCode("school-a", "staff-1")).thenReturn(Optional.of(new Staff()));
        AtomicReference<PedagogicalImprovementAction> savedAction = new AtomicReference<>();
        when(actions.save(any(PedagogicalImprovementAction.class)))
                .thenAnswer(invocation -> {
                    PedagogicalImprovementAction saved = invocation.getArgument(0);
                    saved.setId(99L);
                    savedAction.set(saved);
                    return saved;
                });
        ImprovementActionCreateDto request = ImprovementActionCreateDto.builder()
                .baselinePeriodCode("period-current").reevaluationPeriodCode("period-future")
                .schoolLevelCode("level-a").classCode("class-a").subjectCode("subject-a")
                .responsibleStaffCode("staff-1").actionText("Targeted reading group").build();

        var saved = service.createAction("school-a", request);

        assertEquals(new BigDecimal("16.000"), saved.getBaselineAverage());
        assertEquals(eu.isygoit.enums.IEnumImprovementActionStatus.Types.ASSIGNED, saved.getStatus());
        assertEquals(new BigDecimal("18.000"), saved.getReevaluationAverage());
        when(actions.findByBaselineOrReevaluationPeriod("school-a", "period-future"))
                .thenReturn(List.of(savedAction.get()));
        PedagogicalReviewDto review = service.review("school-a", "period-future", "level-a",
                "class-a", "subject-a", null);
        assertEquals(new BigDecimal("18.000"), review.getImprovementActions().get(0).getReevaluationAverage());
        assertEquals(new BigDecimal("16.000"), review.getImprovementActions().get(0).getBaselineAverage());
        verify(staff).findByTenantAndCode("school-a", "staff-1");
    }

    private void setUpReviewScope() {
        when(periods.findByTenantAndCode("school-a", "period-current"))
                .thenReturn(Optional.of(period("period-current")));
        when(periods.findByTenantAndCode("school-a", "period-prior"))
                .thenReturn(Optional.of(period("period-prior")));
        SchoolLevel level = new SchoolLevel();
        level.setCode("level-a");
        when(levels.findByTenantAndCode("school-a", "level-a")).thenReturn(Optional.of(level));
        when(classes.findByTenantAndCode("school-a", "class-a")).thenReturn(Optional.of(schoolClass()));
        when(subjects.findByTenantAndCode("school-a", "subject-a")).thenReturn(Optional.of(new Subject()));
        when(subjects.countTenantSubjectLevelLinks("school-a", "subject-a", "level-a")).thenReturn(1L);
        when(policies.findByTenantAndId("school-a", 1L)).thenReturn(Optional.of(approvedPolicy(1L)));
    }

    private AcademicPeriod period(String code) {
        AcademicPeriod period = new AcademicPeriod();
        period.setCode(code);
        period.setSchoolYear("year-a");
        return period;
    }

    private SchoolClass schoolClass() {
        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setCode("class-a");
        schoolClass.setSchoolLevel("level-a");
        schoolClass.setSchoolYear("year-a");
        return schoolClass;
    }

    private AcademicGradingPolicy approvedPolicy(Long id) {
        AcademicGradingPolicy policy = new AcademicGradingPolicy();
        policy.setId(id);
        policy.setName("School policy");
        policy.setState(IEnumGradingPolicyState.Types.APPROVED);
        policy.setScaleMaximum(new BigDecimal("20"));
        policy.setPassThreshold(new BigDecimal("10"));
        policy.setAggregationMethod(IEnumGradingAggregationMethod.Types.MEAN);
        return policy;
    }

    private PedagogicalAssessment assessment(Long id, String key, Long policyId) {
        PedagogicalAssessment assessment = new PedagogicalAssessment();
        assessment.setId(id);
        assessment.setPeriodCode(id == 10L ? "period-current" : "period-prior");
        assessment.setComparisonKey(key);
        assessment.setMaximumScore(new BigDecimal("10"));
        assessment.setWeight(BigDecimal.ONE);
        assessment.setGradingPolicyId(policyId);
        return assessment;
    }

    private AcademicAssessmentResult result(String studentCode, Long assessmentId, String score) {
        AcademicAssessmentResult result = new AcademicAssessmentResult();
        result.setStudentCode(studentCode);
        result.setAssessmentId(assessmentId);
        result.setScore(new BigDecimal(score));
        return result;
    }
}
