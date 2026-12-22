package eu.isygoit.service;

import eu.isygoit.dto.data.StudioPageDto;
import eu.isygoit.dto.data.TeacherAssignmentDto;
import eu.isygoit.dto.data.TeacherClassDto;
import eu.isygoit.enums.IEnumAssignmentStatus;
import eu.isygoit.enums.IEnumAssignmentType;
import eu.isygoit.model.TeacherAssignment;
import eu.isygoit.repository.LessonDeliveryRepository;
import eu.isygoit.repository.TeacherAssignmentRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * The teacher's homework. Draft until published; once published only closing, cancelling (with a reason) and
 * changing the due date are possible, and a due-date change keeps the previous date.
 */
@Service
@RequiredArgsConstructor
public class TeacherAssignmentService {

    private static final int MAX_PAGE_SIZE = 100;

    private final TeacherAssignmentRepository repository;
    private final LessonDeliveryRepository deliveryRepository;
    private final TeacherScope scope;

    private static IEnumAssignmentStatus.Types parseStatus(String status) {
        String cleaned = StudioTexts.clean(status);
        if (cleaned == null) {
            return null;
        }
        try {
            return IEnumAssignmentStatus.Types.valueOf(cleaned.toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Unknown status: " + cleaned);
        }
    }

    static TeacherAssignmentDto toDto(TeacherAssignment assignment) {
        return TeacherAssignmentDto.builder()
                .id(assignment.getId())
                .title(assignment.getTitle())
                .instructions(assignment.getInstructions())
                .type(assignment.getType())
                .classCode(assignment.getClassCode())
                .className(assignment.getClassName())
                .subjectCode(assignment.getSubjectCode())
                .subjectName(assignment.getSubjectName())
                .assignedDate(assignment.getAssignedDate())
                .dueDate(assignment.getDueDate())
                .estimatedMinutes(assignment.getEstimatedMinutes())
                .status(assignment.getStatus())
                .deliveryId(assignment.getDeliveryId())
                .publishedAt(assignment.getPublishedAt())
                .previousDueDate(assignment.getPreviousDueDate())
                .cancellationReason(assignment.getCancellationReason())
                .version(assignment.getVersion())
                .build();
    }

    @Transactional(readOnly = true)
    public StudioPageDto<TeacherAssignmentDto> find(String tenant, String search, String status, String classCode,
                                                    int page, int size) {
        String teacher = scope.requireTeacherCode();
        IEnumAssignmentStatus.Types statusFilter = parseStatus(status);
        String classFilter = StudioTexts.clean(classCode);
        String pattern = StudioTexts.likePattern(search);
        Specification<TeacherAssignment> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(cb.lower(root.get("tenant")), tenant.toLowerCase()));
            predicates.add(cb.equal(root.get("teacherCode"), teacher));
            if (statusFilter != null) {
                predicates.add(cb.equal(root.get("status"), statusFilter));
            }
            if (classFilter != null) {
                predicates.add(cb.equal(root.get("classCode"), classFilter));
            }
            if (pattern != null) {
                predicates.add(cb.like(cb.lower(root.get("title")), pattern, '\\'));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        Page<TeacherAssignment> result = repository.findAll(spec, PageRequest.of(Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Order.desc("dueDate"), Sort.Order.desc("id"))));
        return StudioPageDto.<TeacherAssignmentDto>builder()
                .content(result.getContent().stream().map(TeacherAssignmentService::toDto).toList())
                .totalElements(result.getTotalElements())
                .totalPages(result.getTotalPages())
                .page(result.getNumber())
                .size(result.getSize())
                .build();
    }

    @Transactional(readOnly = true)
    public TeacherAssignmentDto get(String tenant, Long id) {
        return toDto(owned(tenant, id));
    }

    @Transactional
    public TeacherAssignmentDto create(String tenant, TeacherAssignmentDto request) {
        String teacher = scope.requireTeacherCode();
        TeacherAssignment assignment = new TeacherAssignment();
        assignment.setTenant(tenant);
        assignment.setTeacherCode(teacher);
        assignment.setStatus(IEnumAssignmentStatus.Types.DRAFT);
        assignment.setAssignedDate(LocalDate.now());
        apply(tenant, teacher, assignment, request, true);
        return toDto(repository.save(assignment));
    }

    @Transactional
    public TeacherAssignmentDto update(String tenant, Long id, TeacherAssignmentDto request) {
        String teacher = scope.requireTeacherCode();
        TeacherAssignment assignment = owned(tenant, id);
        if (assignment.getStatus() == IEnumAssignmentStatus.Types.CLOSED
                || assignment.getStatus() == IEnumAssignmentStatus.Types.CANCELLED) {
            throw new IllegalArgumentException("A closed or cancelled assignment cannot be edited.");
        }
        if (request == null || request.getVersion() == null || !request.getVersion().equals(assignment.getVersion())) {
            throw new ObjectOptimisticLockingFailureException(TeacherAssignment.class, id);
        }
        LocalDateTime oldDue = assignment.getDueDate();
        boolean published = assignment.getStatus() == IEnumAssignmentStatus.Types.PUBLISHED;
        apply(tenant, teacher, assignment, request, !published);
        if (published) {
            if (assignment.getDueDate() == null) {
                throw new IllegalArgumentException("A published assignment must keep a due date.");
            }
            if (oldDue != null && !oldDue.equals(assignment.getDueDate())) {
                assignment.setPreviousDueDate(oldDue);
            }
        }
        return toDto(repository.saveAndFlush(assignment));
    }

    @Transactional
    public TeacherAssignmentDto publish(String tenant, Long id) {
        TeacherAssignment assignment = owned(tenant, id);
        if (assignment.getStatus() == IEnumAssignmentStatus.Types.PUBLISHED) {
            return toDto(assignment);
        }
        if (assignment.getStatus() != IEnumAssignmentStatus.Types.DRAFT) {
            throw new IllegalArgumentException("Only a draft can be published.");
        }
        if (assignment.getDueDate() == null) {
            throw new IllegalArgumentException("Set a due date before publishing.");
        }
        assignment.setStatus(IEnumAssignmentStatus.Types.PUBLISHED);
        assignment.setPublishedAt(LocalDateTime.now());
        return toDto(repository.saveAndFlush(assignment));
    }

    @Transactional
    public TeacherAssignmentDto close(String tenant, Long id) {
        TeacherAssignment assignment = owned(tenant, id);
        if (assignment.getStatus() != IEnumAssignmentStatus.Types.PUBLISHED) {
            throw new IllegalArgumentException("Only a published assignment can be closed.");
        }
        assignment.setStatus(IEnumAssignmentStatus.Types.CLOSED);
        return toDto(repository.saveAndFlush(assignment));
    }

    @Transactional
    public TeacherAssignmentDto cancel(String tenant, Long id, String reason) {
        TeacherAssignment assignment = owned(tenant, id);
        if (assignment.getStatus() != IEnumAssignmentStatus.Types.PUBLISHED) {
            throw new IllegalArgumentException("Only a published assignment can be cancelled; delete a draft.");
        }
        assignment.setCancellationReason(StudioTexts.required(reason, 500, "Reason"));
        assignment.setStatus(IEnumAssignmentStatus.Types.CANCELLED);
        return toDto(repository.saveAndFlush(assignment));
    }

    @Transactional
    public void delete(String tenant, Long id) {
        TeacherAssignment assignment = owned(tenant, id);
        if (assignment.getStatus() != IEnumAssignmentStatus.Types.DRAFT) {
            throw new IllegalArgumentException("Only a draft can be deleted; close or cancel a published one.");
        }
        repository.delete(assignment);
    }

    private TeacherAssignment owned(String tenant, Long id) {
        String teacher = scope.requireTeacherCode();
        return repository.findOwned(tenant, teacher, id)
                .orElseThrow(() -> new NoSuchElementException("Assignment not found."));
    }

    /**
     * Copies the editable fields. {@code classEditable} is false once published: the audience cannot change then.
     */
    private void apply(String tenant, String teacher, TeacherAssignment assignment, TeacherAssignmentDto request,
                       boolean classEditable) {
        if (request == null) {
            throw new IllegalArgumentException("An assignment is required.");
        }
        assignment.setTitle(StudioTexts.required(request.getTitle(), 100, "Title"));
        assignment.setInstructions(StudioTexts.optional(request.getInstructions(), 4000, "Instructions"));
        assignment.setType(request.getType() == null ? IEnumAssignmentType.Types.EXERCISE : request.getType());
        assignment.setSubjectCode(StudioTexts.optional(request.getSubjectCode(), 20, "Subject code"));
        assignment.setSubjectName(StudioTexts.optional(request.getSubjectName(), 100, "Subject name"));
        assignment.setDueDate(request.getDueDate());
        Integer minutes = request.getEstimatedMinutes();
        if (minutes != null && (minutes < 1 || minutes > 1440)) {
            throw new IllegalArgumentException("Estimated duration must be between 1 and 1440 minutes.");
        }
        assignment.setEstimatedMinutes(minutes);
        if (classEditable) {
            TeacherClassDto schoolClass = scope.myClass(request.getClassCode())
                    .orElseThrow(() -> new IllegalArgumentException("Choose one of your classes."));
            assignment.setClassCode(schoolClass.getCode());
            assignment.setClassName(schoolClass.getName());
        }
        if (request.getDeliveryId() != null) {
            deliveryRepository.findOwned(tenant, teacher, request.getDeliveryId())
                    .orElseThrow(() -> new IllegalArgumentException("Unknown diary entry."));
        }
        assignment.setDeliveryId(request.getDeliveryId());
    }
}
