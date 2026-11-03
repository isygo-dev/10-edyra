package eu.isygoit.service;

import eu.isygoit.dto.data.*;
import eu.isygoit.enums.IEnumGradingAggregationMethod;
import eu.isygoit.enums.IEnumGradingPolicyState;
import eu.isygoit.enums.IEnumImprovementActionStatus;
import eu.isygoit.model.*;
import eu.isygoit.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class PedagogicalReviewService {

    private static final int SCALE = 3;
    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final AcademicGradingPolicyRepository policyRepository;
    private final PedagogicalAssessmentRepository assessmentRepository;
    private final AcademicAssessmentResultRepository resultRepository;
    private final PedagogicalImprovementActionRepository actionRepository;
    private final AcademicPeriodRepository periodRepository;
    private final SchoolLevelRepository levelRepository;
    private final SchoolClassRepository classRepository;
    private final SubjectRepository subjectRepository;
    private final StudentRepository studentRepository;
    private final StaffRepository staffRepository;

    public PedagogicalReviewService(AcademicGradingPolicyRepository policyRepository,
                                   PedagogicalAssessmentRepository assessmentRepository,
                                   AcademicAssessmentResultRepository resultRepository,
                                   PedagogicalImprovementActionRepository actionRepository,
                                   AcademicPeriodRepository periodRepository,
                                   SchoolLevelRepository levelRepository,
                                   SchoolClassRepository classRepository,
                                   SubjectRepository subjectRepository,
                                   StudentRepository studentRepository,
                                   StaffRepository staffRepository) {
        this.policyRepository = policyRepository;
        this.assessmentRepository = assessmentRepository;
        this.resultRepository = resultRepository;
        this.actionRepository = actionRepository;
        this.periodRepository = periodRepository;
        this.levelRepository = levelRepository;
        this.classRepository = classRepository;
        this.subjectRepository = subjectRepository;
        this.studentRepository = studentRepository;
        this.staffRepository = staffRepository;
    }

    public List<AcademicGradingPolicyDto> listPolicies(String tenant) {
        return policyRepository.findAllByTenant(tenant).stream().map(this::toPolicyDto).toList();
    }

    public AcademicGradingPolicyDto createPolicy(String tenant, AcademicGradingPolicyCreateDto request) {
        require(request != null && hasText(request.getName()), "Policy name is required");
        require(positive(request.getScaleMaximum()), "Policy scale maximum must be greater than zero");
        require(request.getPassThreshold() != null
                        && request.getPassThreshold().compareTo(ZERO) >= 0
                        && request.getPassThreshold().compareTo(request.getScaleMaximum()) <= 0,
                "Pass threshold must be between zero and the policy scale maximum");
        require(request.getAggregationMethod() != null, "Aggregation method is required");
        Integer latestRevision = policyRepository.findMaxRevisionByTenant(tenant);
        AcademicGradingPolicy policy = new AcademicGradingPolicy();
        policy.setTenant(tenant);
        policy.setRevision(latestRevision == null ? 1 : latestRevision + 1);
        policy.setName(request.getName().trim());
        policy.setScaleMaximum(request.getScaleMaximum());
        policy.setPassThreshold(request.getPassThreshold());
        policy.setAggregationMethod(request.getAggregationMethod());
        policy.setState(IEnumGradingPolicyState.Types.DRAFT);
        return toPolicyDto(policyRepository.save(policy));
    }

    public AcademicGradingPolicyDto submitPolicy(String tenant, Long id, String actor) {
        AcademicGradingPolicy policy = policy(tenant, id);
        require(policy.getState() == IEnumGradingPolicyState.Types.DRAFT,
                "Only a draft grading policy can be submitted");
        policy.setState(IEnumGradingPolicyState.Types.PENDING_APPROVAL);
        policy.setSubmittedBy(actor);
        policy.setSubmittedAt(LocalDateTime.now());
        return toPolicyDto(policyRepository.save(policy));
    }

    public AcademicGradingPolicyDto approvePolicy(String tenant, Long id, String actor) {
        AcademicGradingPolicy policy = policy(tenant, id);
        require(policy.getState() == IEnumGradingPolicyState.Types.PENDING_APPROVAL,
                "Only a submitted grading policy can be approved");
        policy.setState(IEnumGradingPolicyState.Types.APPROVED);
        policy.setApprovedBy(actor);
        policy.setApprovedAt(LocalDateTime.now());
        return toPolicyDto(policyRepository.save(policy));
    }

    public Long createAssessment(String tenant, PedagogicalAssessmentCreateDto request) {
        require(request != null, "Assessment is required");
        require(hasText(request.getPeriodCode()) && hasText(request.getSchoolLevelCode())
                        && hasText(request.getClassCode()) && hasText(request.getSubjectCode())
                        && hasText(request.getComparisonKey()) && hasText(request.getName()),
                "Period, level, class, subject, evaluation key and name are required");
        require(positive(request.getMaximumScore()), "Assessment maximum score must be greater than zero");
        require(positive(request.getWeight()), "Assessment weight must be greater than zero");
        AcademicPeriod period = period(tenant, request.getPeriodCode());
        SchoolLevel level = level(tenant, request.getSchoolLevelCode());
        SchoolClass schoolClass = schoolClass(tenant, request.getClassCode());
        subject(tenant, request.getSubjectCode(), level.getCode());
        require(schoolClass.getSchoolLevel() != null
                        && equalsCode(schoolClass.getSchoolLevel(), level.getCode()),
                "The class does not belong to the selected school level");
        require(schoolClass.getSchoolYear() != null
                        && equalsCode(schoolClass.getSchoolYear(), period.getSchoolYear()),
                "The class and academic period must belong to the same school year");
        AcademicGradingPolicy policy = policy(tenant, request.getGradingPolicyId());
        require(policy.getState() == IEnumGradingPolicyState.Types.APPROVED,
                "An approved grading policy is required");
        boolean duplicateEvaluation = assessmentRepository.findScopeOrdered(tenant, period.getCode(), level.getCode(),
                        schoolClass.getCode(), request.getSubjectCode()).stream()
                .anyMatch(existing -> equalsCode(existing.getComparisonKey(), request.getComparisonKey()));
        require(!duplicateEvaluation, "An evaluation with this comparison key already exists in the scope");
        validateBenchmark(request);

        PedagogicalAssessment assessment = new PedagogicalAssessment();
        assessment.setTenant(tenant);
        assessment.setPeriodCode(period.getCode());
        assessment.setSchoolLevelCode(level.getCode());
        assessment.setClassCode(schoolClass.getCode());
        assessment.setSubjectCode(request.getSubjectCode().trim());
        assessment.setComparisonKey(request.getComparisonKey().trim());
        assessment.setName(request.getName().trim());
        assessment.setMaximumScore(request.getMaximumScore());
        assessment.setWeight(request.getWeight());
        assessment.setGradingPolicyId(policy.getId());
        assessment.setBenchmarkScore(request.getBenchmarkScore());
        assessment.setBenchmarkSource(trimToNull(request.getBenchmarkSource()));
        assessment.setBenchmarkSourceUrl(trimToNull(request.getBenchmarkSourceUrl()));
        assessment.setBenchmarkReferenceDate(request.getBenchmarkReferenceDate());
        return assessmentRepository.save(assessment).getId();
    }

    public int recordResults(String tenant, Long assessmentId, AcademicAssessmentResultCreateDto request) {
        PedagogicalAssessment assessment = assessmentRepository.findByTenantAndId(tenant, assessmentId)
                .orElseThrow(() -> notFound("Assessment not found"));
        require(request != null && request.getResults() != null && !request.getResults().isEmpty(),
                "At least one result is required");
        Set<String> roster = studentRepository.findCodesInClass(tenant, assessment.getClassCode()).stream()
                .map(this::normalizedCode).collect(Collectors.toSet());
        Map<String, AcademicAssessmentResultCreateDto.Result> unique = new LinkedHashMap<>();
        for (AcademicAssessmentResultCreateDto.Result item : request.getResults()) {
            require(item != null && hasText(item.getStudentCode()) && item.getScore() != null,
                    "Every result needs a student code and score");
            String code = normalizedCode(item.getStudentCode());
            require(unique.putIfAbsent(code, item) == null, "Duplicate student codes are not allowed");
            require(roster.contains(code), "Every student must belong to the assessment class");
            require(item.getScore().compareTo(ZERO) >= 0
                            && item.getScore().compareTo(assessment.getMaximumScore()) <= 0,
                    "A score is outside the assessment's allowed range");
        }
        Set<String> alreadyRecorded = resultRepository.findByAssessment(tenant, assessmentId).stream()
                .map(AcademicAssessmentResult::getStudentCode).map(this::normalizedCode)
                .collect(Collectors.toSet());
        require(Collections.disjoint(alreadyRecorded, unique.keySet()),
                "A result already exists for one or more students; result batches are append-only");

        List<AcademicAssessmentResult> entities = unique.values().stream().map(item -> {
            AcademicAssessmentResult result = new AcademicAssessmentResult();
            result.setTenant(tenant);
            result.setAssessmentId(assessmentId);
            result.setStudentCode(item.getStudentCode().trim());
            result.setScore(item.getScore());
            return result;
        }).toList();
        resultRepository.saveAll(entities);
        return entities.size();
    }

    public PedagogicalReviewDto review(String tenant, String periodCode, String levelCode,
                                       String classCode, String subjectCode, String comparedPeriodCode) {
        validateScope(tenant, periodCode, levelCode, classCode, subjectCode);
        Metric current = metric(tenant, periodCode, levelCode, classCode, subjectCode);
        PedagogicalReviewDto.PedagogicalReviewDtoBuilder builder = PedagogicalReviewDto.builder()
                .periodCode(periodCode).schoolLevelCode(levelCode).classCode(classCode).subjectCode(subjectCode)
                .studentCount(current.population.size()).average(current.average).passRate(current.passRate)
                .gradingPolicy(current.policyLabel)
                .comparable(comparedPeriodCode == null || comparedPeriodCode.isBlank())
                .comparisonReason(comparedPeriodCode == null || comparedPeriodCode.isBlank()
                        ? "No comparison period requested" : null)
                .comparedPeriodCode(comparedPeriodCode)
                .externalBenchmarks(current.externalBenchmarks);
        if (hasText(comparedPeriodCode)) {
            try {
                validateScope(tenant, comparedPeriodCode, levelCode, classCode, subjectCode);
                Metric compared = metric(tenant, comparedPeriodCode, levelCode, classCode, subjectCode);
                String reason = incomparableReason(current, compared);
                builder.comparable(reason == null).comparisonReason(reason)
                        .comparedAverage(reason == null ? compared.average : null)
                        .averageChange(reason == null ? current.average.subtract(compared.average)
                                .setScale(SCALE, RoundingMode.HALF_UP) : null);
            } catch (ResponseStatusException exception) {
                builder.comparable(false).comparisonReason("Comparison period has no recorded assessment results")
                        .comparedAverage(null).averageChange(null);
            }
        }
        builder.improvementActions(actionRepository.findByBaselineOrReevaluationPeriod(tenant, periodCode).stream()
                .filter(action -> equalsCode(action.getSchoolLevelCode(), levelCode)
                        && equalsCode(action.getClassCode(), classCode)
                        && equalsCode(action.getSubjectCode(), subjectCode))
                .map(action -> toActionDto(action, tenant)).toList());
        return builder.build();
    }

    public ImprovementActionDto createAction(String tenant, ImprovementActionCreateDto request) {
        require(request != null && hasText(request.getBaselinePeriodCode())
                        && hasText(request.getReevaluationPeriodCode())
                        && hasText(request.getSchoolLevelCode()) && hasText(request.getClassCode())
                        && hasText(request.getSubjectCode()) && hasText(request.getResponsibleStaffCode())
                        && hasText(request.getActionText()),
                "Baseline, reevaluation, scope, responsible staff and action are required");
        require(!equalsCode(request.getBaselinePeriodCode(), request.getReevaluationPeriodCode()),
                "Baseline and reevaluation periods must differ");
        validateScope(tenant, request.getBaselinePeriodCode(), request.getSchoolLevelCode(),
                request.getClassCode(), request.getSubjectCode());
        validateScope(tenant, request.getReevaluationPeriodCode(), request.getSchoolLevelCode(),
                request.getClassCode(), request.getSubjectCode());
        staffRepository.findByTenantAndCode(tenant, request.getResponsibleStaffCode())
                .orElseThrow(() -> badRequest("Responsible staff code is not valid for this tenant"));
        Metric baseline = metric(tenant, request.getBaselinePeriodCode(), request.getSchoolLevelCode(),
                request.getClassCode(), request.getSubjectCode());
        PedagogicalImprovementAction action = new PedagogicalImprovementAction();
        action.setTenant(tenant);
        action.setBaselinePeriodCode(request.getBaselinePeriodCode().trim());
        action.setReevaluationPeriodCode(request.getReevaluationPeriodCode().trim());
        action.setSchoolLevelCode(request.getSchoolLevelCode().trim());
        action.setClassCode(request.getClassCode().trim());
        action.setSubjectCode(request.getSubjectCode().trim());
        action.setResponsibleStaffCode(request.getResponsibleStaffCode().trim());
        action.setActionText(request.getActionText().trim());
        action.setBaselineAverage(baseline.average);
        action.setStatus(IEnumImprovementActionStatus.Types.ASSIGNED);
        return toActionDto(actionRepository.save(action), tenant);
    }

    private Metric metric(String tenant, String periodCode, String levelCode, String classCode, String subjectCode) {
        List<PedagogicalAssessment> assessments = assessmentRepository.findScopeOrdered(
                tenant, periodCode, levelCode, classCode, subjectCode);
        require(!assessments.isEmpty(), "No assessments are recorded for the requested period and scope");
        Map<Long, AcademicGradingPolicy> policies = new HashMap<>();
        assessments.forEach(assessment -> {
            AcademicGradingPolicy approvedPolicy = policies.computeIfAbsent(assessment.getGradingPolicyId(),
                    id -> policy(tenant, id));
            require(approvedPolicy.getState() == IEnumGradingPolicyState.Types.APPROVED,
                    "Assessment results must use an approved grading policy");
        });
        require(policies.values().stream().map(AcademicGradingPolicy::getScaleMaximum).distinct().count() == 1,
                "Assessments in one review must use a consistent approved grading scale");
        require(policies.values().stream().map(AcademicGradingPolicy::getAggregationMethod).distinct().count() == 1,
                "Assessments in one review must use a consistent aggregation method");
        require(policies.values().stream().map(AcademicGradingPolicy::getPassThreshold).distinct().count() == 1,
                "Assessments in one review must use a consistent pass threshold");
        List<AcademicAssessmentResult> results = resultRepository.findByAssessmentIds(
                tenant, assessments.stream().map(PedagogicalAssessment::getId).toList());
        require(!results.isEmpty(), "No student results are recorded for the requested period and scope");
        Map<Long, PedagogicalAssessment> byId = assessments.stream()
                .collect(Collectors.toMap(PedagogicalAssessment::getId, Function.identity()));

        Map<String, List<NormalizedResult>> byStudent = new TreeMap<>();
        for (AcademicAssessmentResult result : results) {
            PedagogicalAssessment assessment = byId.get(result.getAssessmentId());
            if (assessment == null) {
                continue;
            }
            AcademicGradingPolicy policy = policies.get(assessment.getGradingPolicyId());
            BigDecimal normalized = result.getScore().multiply(policy.getScaleMaximum())
                    .divide(assessment.getMaximumScore(), 6, RoundingMode.HALF_UP);
            byStudent.computeIfAbsent(normalizedCode(result.getStudentCode()), ignored -> new ArrayList<>())
                    .add(new NormalizedResult(assessment, policy, normalized));
        }
        List<BigDecimal> studentAverages = new ArrayList<>();
        long passed = 0;
        for (List<NormalizedResult> studentResults : byStudent.values()) {
            BigDecimal aggregate = aggregate(studentResults);
            studentAverages.add(aggregate);
            BigDecimal threshold = studentResults.stream().map(r -> r.policy.getPassThreshold())
                    .max(BigDecimal::compareTo).orElse(ZERO);
            if (aggregate.compareTo(threshold) >= 0) {
                passed++;
            }
        }
        BigDecimal average = mean(studentAverages);
        List<ExternalBenchmarkDto> externalBenchmarks = assessments.stream()
                .filter(a -> a.getBenchmarkScore() != null)
                .map(a -> {
                    AcademicGradingPolicy benchmarkPolicy = policies.get(a.getGradingPolicyId());
                    BigDecimal normalized = a.getBenchmarkScore().multiply(benchmarkPolicy.getScaleMaximum())
                            .divide(a.getMaximumScore(), SCALE, RoundingMode.HALF_UP);
                    return ExternalBenchmarkDto.builder().evaluationKey(a.getComparisonKey()).score(normalized)
                            .source(a.getBenchmarkSource()).sourceUrl(a.getBenchmarkSourceUrl())
                            .referenceDate(a.getBenchmarkReferenceDate()).build();
                }).toList();
        return new Metric(assessments, policies, byStudent, average,
                BigDecimal.valueOf(passed).multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(byStudent.size()), 2, RoundingMode.HALF_UP),
                byStudent.keySet(), assessments.stream().map(a -> policies.get(a.getGradingPolicyId()).getName())
                .distinct().collect(Collectors.joining(", ")),
                externalBenchmarks);
    }

    private BigDecimal aggregate(List<NormalizedResult> results) {
        if (results.stream().anyMatch(r -> r.policy.getAggregationMethod()
                == IEnumGradingAggregationMethod.Types.WEIGHTED_MEAN)) {
            BigDecimal weighted = ZERO;
            BigDecimal weights = ZERO;
            for (NormalizedResult result : results) {
                weighted = weighted.add(result.score.multiply(result.assessment.getWeight()));
                weights = weights.add(result.assessment.getWeight());
            }
            return weighted.divide(weights, SCALE, RoundingMode.HALF_UP);
        }
        return mean(results.stream().map(r -> r.score).toList());
    }

    private BigDecimal mean(List<BigDecimal> values) {
        return values.stream().reduce(ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(values.size()), SCALE, RoundingMode.HALF_UP);
    }

    private String incomparableReason(Metric first, Metric second) {
        Set<String> firstKeys = first.assessments.stream().map(PedagogicalAssessment::getComparisonKey)
                .map(this::normalizedCode).collect(Collectors.toCollection(TreeSet::new));
        Set<String> secondKeys = second.assessments.stream().map(PedagogicalAssessment::getComparisonKey)
                .map(this::normalizedCode).collect(Collectors.toCollection(TreeSet::new));
        if (!firstKeys.equals(secondKeys)) {
            return "Evaluation keys differ between periods";
        }
        if (!first.population.equals(second.population)) {
            return "Student populations differ between periods";
        }
        if (!isComplete(first) || !isComplete(second)) {
            return "At least one student is missing an evaluation";
        }
        Map<String, String> firstSettings = settings(first);
        Map<String, String> secondSettings = settings(second);
        if (!firstSettings.equals(secondSettings)) {
            return "Approved grading-policy calculation settings differ between periods";
        }
        return null;
    }

    private boolean isComplete(Metric metric) {
        Set<String> expected = metric.assessments.stream().map(PedagogicalAssessment::getComparisonKey)
                .map(this::normalizedCode).collect(Collectors.toSet());
        return metric.byStudent.values().stream().allMatch(values ->
                values.stream().map(r -> normalizedCode(r.assessment.getComparisonKey()))
                        .collect(Collectors.toSet()).equals(expected));
    }

    private Map<String, String> settings(Metric metric) {
        return metric.assessments.stream().collect(Collectors.toMap(
                a -> normalizedCode(a.getComparisonKey()),
                a -> {
                    AcademicGradingPolicy p = metric.policies.get(a.getGradingPolicyId());
                    return a.getMaximumScore().stripTrailingZeros().toPlainString() + "|"
                            + a.getWeight().stripTrailingZeros().toPlainString() + "|"
                            + p.getScaleMaximum().stripTrailingZeros().toPlainString() + "|"
                            + p.getPassThreshold().stripTrailingZeros().toPlainString() + "|"
                            + p.getAggregationMethod();
                }));
    }

    private ImprovementActionDto toActionDto(PedagogicalImprovementAction action, String tenant) {
        BigDecimal reevaluation = null;
        try {
            reevaluation = metric(tenant, action.getReevaluationPeriodCode(), action.getSchoolLevelCode(),
                    action.getClassCode(), action.getSubjectCode()).average;
        } catch (ResponseStatusException ignored) {
            // The reevaluation value remains absent until results exist for that period.
        }
        return ImprovementActionDto.builder().id(action.getId())
                .baselinePeriodCode(action.getBaselinePeriodCode())
                .reevaluationPeriodCode(action.getReevaluationPeriodCode())
                .schoolLevelCode(action.getSchoolLevelCode()).classCode(action.getClassCode())
                .subjectCode(action.getSubjectCode()).responsibleStaffCode(action.getResponsibleStaffCode())
                .actionText(action.getActionText()).baselineAverage(action.getBaselineAverage())
                .reevaluationAverage(reevaluation).status(action.getStatus()).build();
    }

    private void validateScope(String tenant, String periodCode, String levelCode,
                               String classCode, String subjectCode) {
        AcademicPeriod period = period(tenant, periodCode);
        SchoolLevel level = level(tenant, levelCode);
        SchoolClass schoolClass = schoolClass(tenant, classCode);
        subject(tenant, subjectCode, level.getCode());
        require(equalsCode(schoolClass.getSchoolLevel(), level.getCode()),
                "The class does not belong to the selected school level");
        require(equalsCode(schoolClass.getSchoolYear(), period.getSchoolYear()),
                "The class and academic period must belong to the same school year");
    }

    private void validateBenchmark(PedagogicalAssessmentCreateDto request) {
        boolean hasScore = request.getBenchmarkScore() != null;
        boolean hasSource = hasText(request.getBenchmarkSource());
        boolean hasUrl = hasText(request.getBenchmarkSourceUrl());
        require(!hasScore && !hasSource && !hasUrl && request.getBenchmarkReferenceDate() == null
                        || hasScore && hasSource && hasUrl,
                "A benchmark requires both a source identity and source URL; omit all benchmark fields otherwise");
        if (hasScore) {
            require(request.getBenchmarkScore().compareTo(ZERO) >= 0,
                    "Benchmark score cannot be negative");
            require(request.getMaximumScore() != null
                            && request.getBenchmarkScore().compareTo(request.getMaximumScore()) <= 0,
                    "Benchmark score must be within the assessment score scale");
            try {
                URI uri = URI.create(request.getBenchmarkSourceUrl());
                require("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()),
                        "Benchmark source URL must use HTTP or HTTPS");
                require(uri.getHost() != null, "Benchmark source URL must include a host");
            } catch (IllegalArgumentException ex) {
                throw badRequest("Benchmark source URL is invalid");
            }
        }
    }

    private AcademicGradingPolicy policy(String tenant, Long id) {
        if (id == null) {
            throw badRequest("Grading policy is required");
        }
        return policyRepository.findByTenantAndId(tenant, id)
                .orElseThrow(() -> badRequest("Grading policy does not exist for this tenant"));
    }

    private AcademicPeriod period(String tenant, String code) {
        return periodRepository.findByTenantAndCode(tenant, code)
                .orElseThrow(() -> badRequest("Academic period does not exist for this tenant"));
    }

    private SchoolLevel level(String tenant, String code) {
        return levelRepository.findByTenantAndCode(tenant, code)
                .orElseThrow(() -> badRequest("School level does not exist for this tenant"));
    }

    private SchoolClass schoolClass(String tenant, String code) {
        return classRepository.findByTenantAndCode(tenant, code)
                .orElseThrow(() -> badRequest("Class does not exist for this tenant"));
    }

    private void subject(String tenant, String code, String levelCode) {
        subjectRepository.findByTenantAndCode(tenant, code)
                .orElseThrow(() -> badRequest("Subject does not exist for this tenant"));
        require(subjectRepository.countTenantSubjectLevelLinks(tenant, code, levelCode) > 0,
                "Subject is not assigned to the selected school level for this tenant");
    }

    private AcademicGradingPolicyDto toPolicyDto(AcademicGradingPolicy p) {
        return AcademicGradingPolicyDto.builder().id(p.getId()).revision(p.getRevision()).name(p.getName())
                .scaleMaximum(p.getScaleMaximum()).passThreshold(p.getPassThreshold())
                .aggregationMethod(p.getAggregationMethod()).state(p.getState())
                .submittedBy(p.getSubmittedBy()).submittedAt(p.getSubmittedAt())
                .approvedBy(p.getApprovedBy()).approvedAt(p.getApprovedAt()).build();
    }

    private String normalizedCode(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }

    private boolean equalsCode(String one, String two) {
        return one != null && two != null && normalizedCode(one).equals(normalizedCode(two));
    }

    private boolean positive(BigDecimal value) {
        return value != null && value.compareTo(ZERO) > 0;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String trimToNull(String value) {
        return hasText(value) ? value.trim() : null;
    }

    private void require(boolean condition, String message) {
        if (!condition) {
            throw badRequest(message);
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    private static final class NormalizedResult {
        private final PedagogicalAssessment assessment;
        private final AcademicGradingPolicy policy;
        private final BigDecimal score;

        private NormalizedResult(PedagogicalAssessment assessment, AcademicGradingPolicy policy, BigDecimal score) {
            this.assessment = assessment;
            this.policy = policy;
            this.score = score;
        }
    }

    private static final class Metric {
        private final List<PedagogicalAssessment> assessments;
        private final Map<Long, AcademicGradingPolicy> policies;
        private final Map<String, List<NormalizedResult>> byStudent;
        private final BigDecimal average;
        private final BigDecimal passRate;
        private final Set<String> population;
        private final String policyLabel;
        private final List<ExternalBenchmarkDto> externalBenchmarks;

        private Metric(List<PedagogicalAssessment> assessments, Map<Long, AcademicGradingPolicy> policies,
                       Map<String, List<NormalizedResult>> byStudent, BigDecimal average, BigDecimal passRate,
                       Set<String> population, String policyLabel,
                       List<ExternalBenchmarkDto> externalBenchmarks) {
            this.assessments = assessments;
            this.policies = policies;
            this.byStudent = byStudent;
            this.average = average;
            this.passRate = passRate;
            this.population = population;
            this.policyLabel = policyLabel;
            this.externalBenchmarks = externalBenchmarks;
        }
    }
}
