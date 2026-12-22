package eu.isygoit.service;

import eu.isygoit.dto.data.StudioPageDto;
import eu.isygoit.dto.data.TeacherLessonDeliveryDto;
import eu.isygoit.dto.data.TeacherLessonDto;
import eu.isygoit.enums.IEnumLessonDeliveryStatus;
import eu.isygoit.exception.StudioForbiddenException;
import eu.isygoit.model.LessonDelivery;
import eu.isygoit.model.LessonPlan;
import eu.isygoit.repository.LessonDeliveryRepository;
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
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * The teacher's lesson diary. One entry per lesson (slot and date), kept as a draft until published. A published
 * entry is never edited silently: each edit raises its revision and its "last edited" time, and a withdrawal keeps
 * the record and its reason.
 */
@Service
@RequiredArgsConstructor
public class TeacherLessonDiaryService {

    private static final int MAX_PAGE_SIZE = 100;

    private final LessonDeliveryRepository repository;
    private final LessonPlanRepository planRepository;
    private final TeacherScope scope;

    private static IEnumLessonDeliveryStatus.Types parseStatus(String status) {
        String cleaned = StudioTexts.clean(status);
        if (cleaned == null) {
            return null;
        }
        try {
            return IEnumLessonDeliveryStatus.Types.valueOf(cleaned.toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Unknown status: " + cleaned);
        }
    }

    static TeacherLessonDeliveryDto toDto(LessonDelivery entry) {
        return TeacherLessonDeliveryDto.builder()
                .id(entry.getId())
                .slotId(entry.getSlotId())
                .lessonDate(entry.getLessonDate())
                .classCode(entry.getClassCode())
                .className(entry.getClassName())
                .subjectCode(entry.getSubjectCode())
                .subjectName(entry.getSubjectName())
                .planId(entry.getPlanId())
                .planTitle(entry.getPlanTitle())
                .contentCovered(entry.getContentCovered())
                .objectivesReached(entry.getObjectivesReached())
                .adaptations(entry.getAdaptations())
                .resources(entry.getResources())
                .remarks(entry.getRemarks())
                .status(entry.getStatus())
                .revision(entry.getRevision())
                .publishedAt(entry.getPublishedAt())
                .lastEditedAt(entry.getLastEditedAt())
                .withdrawalReason(entry.getWithdrawalReason())
                .version(entry.getVersion())
                .build();
    }

    @Transactional(readOnly = true)
    public StudioPageDto<TeacherLessonDeliveryDto> find(String tenant, LocalDate from, LocalDate to, String status,
                                                        String classCode, int page, int size) {
        String teacher = scope.requireTeacherCode();
        IEnumLessonDeliveryStatus.Types statusFilter = parseStatus(status);
        String classFilter = StudioTexts.clean(classCode);
        Specification<LessonDelivery> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(cb.lower(root.get("tenant")), tenant.toLowerCase()));
            predicates.add(cb.equal(root.get("teacherCode"), teacher));
            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("lessonDate"), from));
            }
            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("lessonDate"), to));
            }
            if (statusFilter != null) {
                predicates.add(cb.equal(root.get("status"), statusFilter));
            }
            if (classFilter != null) {
                predicates.add(cb.equal(root.get("classCode"), classFilter));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        Page<LessonDelivery> result = repository.findAll(spec, PageRequest.of(Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Order.desc("lessonDate"), Sort.Order.desc("id"))));
        return StudioPageDto.<TeacherLessonDeliveryDto>builder()
                .content(result.getContent().stream().map(TeacherLessonDiaryService::toDto).toList())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .page(result.getNumber())
                .size(result.getSize())
                .build();
    }

    @Transactional(readOnly = true)
    public TeacherLessonDeliveryDto get(String tenant, Long slotId, LocalDate date) {
        String teacher = scope.requireTeacherCode();
        return repository.findBySlot(tenant, teacher, slotId, date).map(TeacherLessonDiaryService::toDto)
                .orElseThrow(() -> new NoSuchElementException("No diary entry for this lesson."));
    }

    @Transactional
    public TeacherLessonDeliveryDto save(String tenant, Long slotId, LocalDate date,
                                         TeacherLessonDeliveryDto request) {
        if (slotId == null || date == null || request == null) {
            throw new IllegalArgumentException("A lesson, a date and the entry are required.");
        }
        String teacher = scope.requireTeacherCode();
        TeacherLessonDto lesson = scope.myLesson(slotId, date)
                .orElseThrow(() -> new StudioForbiddenException("This lesson is not in your timetable."));
        LocalDate today = LocalDate.now();
        if (date.isAfter(today) || (date.equals(today) && lesson.getStartTime() != null
                && lesson.getStartTime().isAfter(LocalTime.now()))) {
            throw new IllegalArgumentException("The lesson has not started yet; prepare it as a lesson plan.");
        }

        LessonDelivery entry = repository.findBySlot(tenant, teacher, slotId, date).orElse(null);
        if (entry == null) {
            entry = new LessonDelivery();
            entry.setTenant(tenant);
            entry.setTeacherCode(teacher);
            entry.setSlotId(slotId);
            entry.setLessonDate(date);
            entry.setClassCode(lesson.getClassCode());
            entry.setClassName(lesson.getClassName());
            entry.setSubjectCode(lesson.getSubjectCode());
            entry.setSubjectName(lesson.getSubjectName());
            entry.setStatus(IEnumLessonDeliveryStatus.Types.DRAFT);
        } else {
            if (entry.getStatus() == IEnumLessonDeliveryStatus.Types.WITHDRAWN) {
                throw new IllegalArgumentException("A withdrawn entry cannot be edited.");
            }
            if (request.getVersion() == null || !request.getVersion().equals(entry.getVersion())) {
                throw new ObjectOptimisticLockingFailureException(LessonDelivery.class, entry.getId());
            }
            if (entry.getStatus() == IEnumLessonDeliveryStatus.Types.PUBLISHED) {
                entry.setRevision(entry.getRevision() + 1);
                entry.setLastEditedAt(LocalDateTime.now());
            }
        }
        applyPlan(tenant, teacher, entry, request.getPlanId());
        entry.setContentCovered(StudioTexts.optional(request.getContentCovered(), 4000, "Content covered"));
        entry.setObjectivesReached(request.getObjectivesReached());
        entry.setAdaptations(StudioTexts.optional(request.getAdaptations(), 1000, "Adaptations"));
        entry.setResources(StudioTexts.optional(request.getResources(), 1000, "Resources"));
        entry.setRemarks(StudioTexts.optional(request.getRemarks(), 1000, "Remarks"));
        if (entry.getStatus() == IEnumLessonDeliveryStatus.Types.PUBLISHED
                && !StringUtils.hasText(entry.getContentCovered())) {
            throw new IllegalArgumentException("A published entry must say what was covered.");
        }
        return toDto(repository.saveAndFlush(entry));
    }

    @Transactional
    public TeacherLessonDeliveryDto publish(String tenant, Long id) {
        LessonDelivery entry = owned(tenant, id);
        if (entry.getStatus() == IEnumLessonDeliveryStatus.Types.PUBLISHED) {
            return toDto(entry);
        }
        if (entry.getStatus() == IEnumLessonDeliveryStatus.Types.WITHDRAWN) {
            throw new IllegalArgumentException("A withdrawn entry cannot be published again.");
        }
        if (!StringUtils.hasText(entry.getContentCovered())) {
            throw new IllegalArgumentException("Say what was covered before publishing.");
        }
        entry.setStatus(IEnumLessonDeliveryStatus.Types.PUBLISHED);
        entry.setPublishedAt(LocalDateTime.now());
        entry.setLastEditedAt(entry.getPublishedAt());
        return toDto(repository.saveAndFlush(entry));
    }

    @Transactional
    public TeacherLessonDeliveryDto withdraw(String tenant, Long id, String reason) {
        LessonDelivery entry = owned(tenant, id);
        if (entry.getStatus() != IEnumLessonDeliveryStatus.Types.PUBLISHED) {
            throw new IllegalArgumentException("Only a published entry can be withdrawn.");
        }
        entry.setWithdrawalReason(StudioTexts.required(reason, 500, "Reason"));
        entry.setStatus(IEnumLessonDeliveryStatus.Types.WITHDRAWN);
        entry.setLastEditedAt(LocalDateTime.now());
        return toDto(repository.saveAndFlush(entry));
    }

    private void applyPlan(String tenant, String teacher, LessonDelivery entry, Long planId) {
        if (planId == null) {
            entry.setPlanId(null);
            entry.setPlanTitle(null);
            return;
        }
        LessonPlan plan = planRepository.findOwned(tenant, teacher, planId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown lesson plan."));
        entry.setPlanId(plan.getId());
        entry.setPlanTitle(plan.getTitle());
    }

    private LessonDelivery owned(String tenant, Long id) {
        String teacher = scope.requireTeacherCode();
        return repository.findOwned(tenant, teacher, id)
                .orElseThrow(() -> new NoSuchElementException("Diary entry not found."));
    }
}
