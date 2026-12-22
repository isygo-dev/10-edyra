package eu.isygoit.service;

import eu.isygoit.dto.data.StudioPageDto;
import eu.isygoit.dto.data.TeacherLessonPlanDto;
import eu.isygoit.dto.data.TeacherLessonPlanStepDto;
import eu.isygoit.enums.IEnumLessonPlanStatus;
import eu.isygoit.enums.IEnumLessonStepType;
import eu.isygoit.model.LessonPlan;
import eu.isygoit.model.LessonPlanStep;
import eu.isygoit.repository.LessonPlanRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * The teacher's own lesson plans. Every operation is scoped to the signed-in teacher: a plan of someone else is
 * reported as not found.
 */
@Service
@RequiredArgsConstructor
public class TeacherLessonPlanService {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_STEPS = 30;

    private final LessonPlanRepository repository;
    private final TeacherScope scope;

    private static void apply(LessonPlan plan, TeacherLessonPlanDto request) {
        if (request == null) {
            throw new IllegalArgumentException("A lesson plan is required.");
        }
        plan.setTitle(StudioTexts.required(request.getTitle(), 100, "Title"));
        plan.setSubjectCode(StudioTexts.optional(request.getSubjectCode(), 20, "Subject code"));
        plan.setSubjectName(StudioTexts.optional(request.getSubjectName(), 100, "Subject name"));
        plan.setLevelCode(StudioTexts.optional(request.getLevelCode(), 20, "Level code"));
        plan.setObjectives(StudioTexts.optional(request.getObjectives(), 2000, "Objectives"));
        plan.setSequence(StudioTexts.optional(request.getSequence(), 4000, "Sequence"));
        plan.setMaterials(StudioTexts.optional(request.getMaterials(), 1000, "Materials"));
        plan.setDifferentiation(StudioTexts.optional(request.getDifferentiation(), 1000, "Differentiation"));
        Integer minutes = request.getDurationMinutes();
        if (minutes != null && (minutes < 1 || minutes > 600)) {
            throw new IllegalArgumentException("Duration must be between 1 and 600 minutes.");
        }
        plan.setDurationMinutes(minutes);
        List<LessonPlanStep> steps = toSteps(request.getSteps());
        plan.getSteps().clear();
        plan.getSteps().addAll(steps);
    }

    /**
     * Validates the steps and keeps their order: at most {@value #MAX_STEPS}, each with a title, a known kind
     * (default OTHER), 1 to 600 minutes when given, and a description of at most 1000 characters.
     */
    private static List<LessonPlanStep> toSteps(List<TeacherLessonPlanStepDto> requested) {
        if (requested == null || requested.isEmpty()) {
            return List.of();
        }
        if (requested.size() > MAX_STEPS) {
            throw new IllegalArgumentException("A lesson plan has at most " + MAX_STEPS + " steps.");
        }
        List<LessonPlanStep> steps = new ArrayList<>();
        for (TeacherLessonPlanStepDto step : requested) {
            if (step == null) {
                throw new IllegalArgumentException("A step is empty.");
            }
            Integer minutes = step.getMinutes();
            if (minutes != null && (minutes < 1 || minutes > 600)) {
                throw new IllegalArgumentException("A step lasts between 1 and 600 minutes.");
            }
            steps.add(new LessonPlanStep(StudioTexts.required(step.getTitle(), 100, "Step title"),
                    step.getActivityType() == null ? IEnumLessonStepType.Types.OTHER : step.getActivityType(),
                    minutes, StudioTexts.optional(step.getDescription(), 1000, "Step description")));
        }
        return steps;
    }

    private static IEnumLessonPlanStatus.Types parseStatus(String status) {
        String cleaned = StudioTexts.clean(status);
        if (cleaned == null) {
            return null;
        }
        try {
            return IEnumLessonPlanStatus.Types.valueOf(cleaned.toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Unknown status: " + cleaned);
        }
    }

    private static String truncate(String value, int max) {
        return value.length() <= max ? value : value.substring(0, max);
    }

    static TeacherLessonPlanDto toDto(LessonPlan plan) {
        return TeacherLessonPlanDto.builder()
                .id(plan.getId())
                .title(plan.getTitle())
                .subjectCode(plan.getSubjectCode())
                .subjectName(plan.getSubjectName())
                .levelCode(plan.getLevelCode())
                .objectives(plan.getObjectives())
                .sequence(plan.getSequence())
                .steps(plan.getSteps().stream().map(step -> TeacherLessonPlanStepDto.builder()
                        .title(step.getTitle()).activityType(step.getActivityType())
                        .minutes(step.getMinutes()).description(step.getDescription()).build()).toList())
                .materials(plan.getMaterials())
                .differentiation(plan.getDifferentiation())
                .durationMinutes(plan.getDurationMinutes())
                .status(plan.getStatus())
                .sourcePlanId(plan.getSourcePlanId())
                .version(plan.getVersion())
                .createDate(plan.getCreateDate())
                .updateDate(plan.getUpdateDate())
                .build();
    }

    @Transactional(readOnly = true)
    public StudioPageDto<TeacherLessonPlanDto> find(String tenant, String search, String status, String subjectCode,
                                                    int page, int size) {
        String teacher = scope.requireTeacherCode();
        IEnumLessonPlanStatus.Types statusFilter = parseStatus(status);
        String pattern = StudioTexts.likePattern(search);
        String subject = StudioTexts.clean(subjectCode);
        Specification<LessonPlan> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(cb.lower(root.get("tenant")), tenant.toLowerCase()));
            predicates.add(cb.equal(root.get("teacherCode"), teacher));
            if (statusFilter != null) {
                predicates.add(cb.equal(root.get("status"), statusFilter));
            }
            if (subject != null) {
                predicates.add(cb.equal(root.get("subjectCode"), subject));
            }
            if (pattern != null) {
                predicates.add(cb.like(cb.lower(root.get("title")), pattern, '\\'));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        Page<LessonPlan> result = repository.findAll(spec, PageRequest.of(Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Order.desc("updateDate"), Sort.Order.desc("id"))));
        return StudioPageDto.<TeacherLessonPlanDto>builder()
                .content(result.getContent().stream().map(TeacherLessonPlanService::toDto).toList())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .page(result.getNumber())
                .size(result.getSize())
                .build();
    }

    @Transactional(readOnly = true)
    public TeacherLessonPlanDto get(String tenant, Long id) {
        return toDto(owned(tenant, id));
    }

    @Transactional
    public TeacherLessonPlanDto create(String tenant, TeacherLessonPlanDto request) {
        String teacher = scope.requireTeacherCode();
        LessonPlan plan = new LessonPlan();
        plan.setTenant(tenant);
        plan.setTeacherCode(teacher);
        plan.setStatus(request != null && request.getStatus() == IEnumLessonPlanStatus.Types.READY
                ? IEnumLessonPlanStatus.Types.READY : IEnumLessonPlanStatus.Types.DRAFT);
        apply(plan, request);
        return toDto(repository.save(plan));
    }

    @Transactional
    public TeacherLessonPlanDto update(String tenant, Long id, TeacherLessonPlanDto request) {
        LessonPlan plan = owned(tenant, id);
        if (plan.getStatus() == IEnumLessonPlanStatus.Types.ARCHIVED) {
            throw new IllegalArgumentException("An archived plan must be restored before it is edited.");
        }
        if (request == null || request.getVersion() == null || !request.getVersion().equals(plan.getVersion())) {
            throw new ObjectOptimisticLockingFailureException(LessonPlan.class, id);
        }
        apply(plan, request);
        if (request.getStatus() == IEnumLessonPlanStatus.Types.DRAFT
                || request.getStatus() == IEnumLessonPlanStatus.Types.READY) {
            plan.setStatus(request.getStatus());
        }
        return toDto(repository.saveAndFlush(plan));
    }

    @Transactional
    public TeacherLessonPlanDto duplicate(String tenant, Long id) {
        LessonPlan source = owned(tenant, id);
        LessonPlan copy = new LessonPlan();
        copy.setTenant(tenant);
        copy.setTeacherCode(source.getTeacherCode());
        copy.setTitle(truncate(source.getTitle() + " (copy)", 100));
        copy.setSubjectCode(source.getSubjectCode());
        copy.setSubjectName(source.getSubjectName());
        copy.setLevelCode(source.getLevelCode());
        copy.setObjectives(source.getObjectives());
        copy.setSequence(source.getSequence());
        copy.setMaterials(source.getMaterials());
        copy.setDifferentiation(source.getDifferentiation());
        copy.setDurationMinutes(source.getDurationMinutes());
        source.getSteps().forEach(step -> copy.getSteps().add(new LessonPlanStep(
                step.getTitle(), step.getActivityType(), step.getMinutes(), step.getDescription())));
        copy.setStatus(IEnumLessonPlanStatus.Types.DRAFT);
        copy.setSourcePlanId(source.getId());
        return toDto(repository.save(copy));
    }

    @Transactional
    public TeacherLessonPlanDto archive(String tenant, Long id) {
        LessonPlan plan = owned(tenant, id);
        plan.setStatus(IEnumLessonPlanStatus.Types.ARCHIVED);
        return toDto(repository.saveAndFlush(plan));
    }

    @Transactional
    public TeacherLessonPlanDto restore(String tenant, Long id) {
        LessonPlan plan = owned(tenant, id);
        if (plan.getStatus() == IEnumLessonPlanStatus.Types.ARCHIVED) {
            plan.setStatus(IEnumLessonPlanStatus.Types.DRAFT);
        }
        return toDto(repository.saveAndFlush(plan));
    }

    private LessonPlan owned(String tenant, Long id) {
        String teacher = scope.requireTeacherCode();
        return repository.findOwned(tenant, teacher, id)
                .orElseThrow(() -> new NoSuchElementException("Lesson plan not found."));
    }
}
