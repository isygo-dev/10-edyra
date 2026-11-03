package eu.isygoit.service;

import eu.isygoit.dto.data.AttendanceFollowUpPolicyDto;
import eu.isygoit.dto.data.RepeatedAttendanceAlertDto;
import eu.isygoit.dto.data.WellbeingFollowUpActionCreateDto;
import eu.isygoit.dto.data.WellbeingFollowUpActionDto;
import eu.isygoit.dto.data.WellbeingFollowUpCreateDto;
import eu.isygoit.dto.data.WellbeingFollowUpDto;
import eu.isygoit.dto.data.WellbeingFollowUpResolveDto;
import eu.isygoit.dto.data.WellbeingFollowUpUpdateDto;
import eu.isygoit.enums.IEnumAttendanceStatus;
import eu.isygoit.enums.IEnumFollowUpPolicyState;
import eu.isygoit.enums.IEnumWellbeingFollowUpStatus;
import eu.isygoit.enums.IEnumWellbeingFollowUpType;
import eu.isygoit.model.AttendanceFollowUpPolicy;
import eu.isygoit.model.StudentAttendance;
import eu.isygoit.model.WellbeingFollowUp;
import eu.isygoit.model.WellbeingFollowUpAction;
import eu.isygoit.repository.AttendanceFollowUpPolicyRepository;
import eu.isygoit.repository.StudentAttendanceRepository;
import eu.isygoit.repository.WellbeingFollowUpActionRepository;
import eu.isygoit.repository.WellbeingFollowUpRepository;
import eu.isygoit.service.RequestContextService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudentWellbeingFollowUpService {

    private final StudentAttendanceRepository attendanceRepository;
    private final AttendanceFollowUpPolicyRepository policyRepository;
    private final WellbeingFollowUpRepository followUpRepository;
    private final WellbeingFollowUpActionRepository actionRepository;
    private final RequestContextService requestContextService;

    @Transactional(readOnly = true)
    public List<AttendanceFollowUpPolicyDto> listPolicies() {
        String tenant = tenant();
        return policyRepository.findAllByTenantOrderByRevisionDesc(tenant).stream()
                .map(this::toPolicyDto)
                .toList();
    }

    @Transactional
    public AttendanceFollowUpPolicyDto createPolicy(AttendanceFollowUpPolicyDto request) {
        validatePolicy(request);
        String tenant = tenant();
        boolean hasPending = policyRepository.findByTenantAndStateOrderByRevisionDesc(
                        tenant, IEnumFollowUpPolicyState.Types.PENDING_APPROVAL)
                .stream().findAny().isPresent();
        if (hasPending) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A follow-up policy is already awaiting approval");
        }

        Integer latestRevision = policyRepository.findMaxRevisionByTenant(tenant);
        AttendanceFollowUpPolicy policy = AttendanceFollowUpPolicy.builder()
                .tenant(tenant)
                .revision(latestRevision == null ? 1 : latestRevision + 1)
                .windowDays(request.getWindowDays())
                .absenceThreshold(request.getAbsenceThreshold())
                .lateThreshold(request.getLateThreshold())
                .absenceEscalationThreshold(request.getAbsenceEscalationThreshold())
                .lateEscalationThreshold(request.getLateEscalationThreshold())
                .state(IEnumFollowUpPolicyState.Types.DRAFT)
                .build();
        return toPolicyDto(policyRepository.save(policy));
    }

    @Transactional
    public AttendanceFollowUpPolicyDto submitPolicy(Long id) {
        AttendanceFollowUpPolicy policy = requirePolicy(id);
        if (policy.getState() != IEnumFollowUpPolicyState.Types.DRAFT
                && policy.getState() != IEnumFollowUpPolicyState.Types.REJECTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only a draft or rejected policy can be submitted");
        }
        policy.setState(IEnumFollowUpPolicyState.Types.PENDING_APPROVAL);
        policy.setSubmittedBy(user());
        policy.setSubmittedAt(LocalDateTime.now());
        policy.setApprovedBy(null);
        policy.setApprovedAt(null);
        return toPolicyDto(policyRepository.save(policy));
    }

    @Transactional
    public AttendanceFollowUpPolicyDto approvePolicy(Long id) {
        AttendanceFollowUpPolicy policy = requirePolicy(id);
        if (policy.getState() != IEnumFollowUpPolicyState.Types.PENDING_APPROVAL) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only a policy awaiting approval can be approved");
        }
        policy.setState(IEnumFollowUpPolicyState.Types.APPROVED);
        policy.setApprovedBy(user());
        policy.setApprovedAt(LocalDateTime.now());
        return toPolicyDto(policyRepository.save(policy));
    }

    @Transactional(readOnly = true)
    public List<RepeatedAttendanceAlertDto> searchRepetitions(
            LocalDate from, LocalDate to, String classCode, IEnumAttendanceStatus.Types status) {
        validatePeriod(from, to);
        AttendanceFollowUpPolicy policy = policyRepository.findByTenantAndStateOrderByRevisionDesc(
                        tenant(), IEnumFollowUpPolicyState.Types.APPROVED)
                .stream().findFirst().orElse(null);
        if (policy == null) {
            return List.of();
        }

        Map<AttendanceGroup, List<LocalDate>> datesByGroup = new HashMap<>();
        for (StudentAttendance attendance : attendanceRepository.findForFollowUpSearch(
                tenant(), from, to, blankToNull(classCode), status)) {
            if (attendance.getStatus() == IEnumAttendanceStatus.Types.PRESENT) {
                continue;
            }
            AttendanceGroup key = new AttendanceGroup(attendance.getStudentCode(),
                    attendance.getClassCode(), attendance.getStatus());
            datesByGroup.computeIfAbsent(key, ignored -> new ArrayList<>())
                    .add(attendance.getAttendanceDate());
        }

        List<RepeatedAttendanceAlertDto> result = new ArrayList<>();
        datesByGroup.forEach((group, dates) -> {
            dates.sort(Comparator.naturalOrder());
            int count;
            LocalDate windowStart;
            LocalDate windowEnd;
            Integer repeatThreshold = null;
            Integer escalationThreshold = null;
            if (group.status() == IEnumAttendanceStatus.Types.EXCUSED) {
                count = dates.size();
                windowStart = dates.get(0);
                windowEnd = dates.get(dates.size() - 1);
            } else {
                int[] window = maxCountInWindow(dates, policy.getWindowDays());
                count = window[0];
                windowStart = dates.get(window[1]);
                windowEnd = dates.get(window[2]);
                repeatThreshold = group.status() == IEnumAttendanceStatus.Types.ABSENT
                        ? policy.getAbsenceThreshold() : policy.getLateThreshold();
                escalationThreshold = group.status() == IEnumAttendanceStatus.Types.ABSENT
                        ? policy.getAbsenceEscalationThreshold() : policy.getLateEscalationThreshold();
            }
            boolean repeated = repeatThreshold != null && count >= repeatThreshold;
            result.add(RepeatedAttendanceAlertDto.builder()
                    .studentCode(group.studentCode())
                    .classCode(group.classCode())
                    .attendanceStatus(group.status())
                    .periodStart(windowStart)
                    .periodEnd(windowEnd)
                    .occurrenceCount(count)
                    .repeatThreshold(repeatThreshold)
                    .escalationThreshold(escalationThreshold)
                    .repeated(repeated)
                    .escalated(escalationThreshold != null && count >= escalationThreshold)
                    .build());
        });
        return result.stream()
                .sorted(Comparator.comparing(RepeatedAttendanceAlertDto::getPeriodEnd).reversed()
                        .thenComparing(RepeatedAttendanceAlertDto::getClassCode,
                                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                        .thenComparing(RepeatedAttendanceAlertDto::getStudentCode,
                                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<WellbeingFollowUpDto> searchCases(LocalDate from, LocalDate to, String classCode,
                                                   IEnumWellbeingFollowUpStatus.Types status) {
        if (from != null && to != null) {
            validatePeriod(from, to);
        }
        return followUpRepository.search(tenant(), blankToNull(classCode), status, from, to).stream()
                .map(this::toFollowUpDto)
                .toList();
    }

    @Transactional
    public WellbeingFollowUpDto createCase(WellbeingFollowUpCreateDto request) {
        validateFollowUp(request);
        WellbeingFollowUp followUp = WellbeingFollowUp.builder()
                .tenant(tenant())
                .studentCode(request.getStudentCode().trim())
                .classCode(blankToNull(request.getClassCode()))
                .type(request.getType())
                .periodStart(request.getPeriodStart())
                .periodEnd(request.getPeriodEnd())
                .occurrenceCount(request.getOccurrenceCount())
                .responsible(request.getResponsible().trim())
                .dueDate(request.getDueDate())
                .status(IEnumWellbeingFollowUpStatus.Types.OPEN)
                .build();
        return toFollowUpDto(followUpRepository.save(followUp));
    }

    @Transactional
    public WellbeingFollowUpDto updateCase(Long id, WellbeingFollowUpUpdateDto request) {
        WellbeingFollowUp followUp = requireFollowUp(id);
        if (followUp.getStatus() == IEnumWellbeingFollowUpStatus.Types.RESOLVED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A resolved follow-up cannot be updated");
        }
        if (request.getResponsible() == null || request.getResponsible().isBlank()
                || request.getDueDate() == null
                || request.getStatus() == null
                || request.getStatus() == IEnumWellbeingFollowUpStatus.Types.RESOLVED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A responsible person, due date, and non-resolved state are required");
        }
        followUp.setResponsible(request.getResponsible().trim());
        followUp.setDueDate(request.getDueDate());
        followUp.setStatus(request.getStatus());
        return toFollowUpDto(followUpRepository.save(followUp));
    }

    @Transactional
    public WellbeingFollowUpActionDto addAction(Long id, WellbeingFollowUpActionCreateDto request) {
        WellbeingFollowUp followUp = requireFollowUp(id);
        if (followUp.getStatus() == IEnumWellbeingFollowUpStatus.Types.RESOLVED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Actions cannot be added to a resolved follow-up");
        }
        if (request.getActionText() == null || request.getActionText().isBlank()
                || request.getActionText().length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Action text must contain between 1 and 2000 characters");
        }
        WellbeingFollowUpAction action = WellbeingFollowUpAction.builder()
                .tenant(tenant())
                .followUp(followUp)
                .actionAt(LocalDateTime.now())
                .performedBy(user())
                .actionText(request.getActionText().trim())
                .build();
        WellbeingFollowUpAction saved = actionRepository.save(action);
        if (followUp.getStatus() == IEnumWellbeingFollowUpStatus.Types.OPEN) {
            followUp.setStatus(IEnumWellbeingFollowUpStatus.Types.IN_PROGRESS);
            followUpRepository.save(followUp);
        }
        return toActionDto(saved);
    }

    @Transactional
    public WellbeingFollowUpDto resolveCase(Long id, WellbeingFollowUpResolveDto request) {
        WellbeingFollowUp followUp = requireFollowUp(id);
        if (request.getResolutionNotes() == null || request.getResolutionNotes().isBlank()
                || request.getResolutionNotes().length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Resolution notes must contain between 1 and 1000 characters");
        }
        followUp.setStatus(IEnumWellbeingFollowUpStatus.Types.RESOLVED);
        followUp.setResolutionNotes(request.getResolutionNotes().trim());
        followUp.setResolvedAt(LocalDateTime.now());
        return toFollowUpDto(followUpRepository.save(followUp));
    }

    private int[] maxCountInWindow(List<LocalDate> dates, int windowDays) {
        int maxCount = 0;
        int bestStart = 0;
        int bestEnd = 0;
        int left = 0;
        for (int right = 0; right < dates.size(); right++) {
            LocalDate firstAllowedDate = dates.get(right).minusDays(windowDays - 1L);
            while (dates.get(left).isBefore(firstAllowedDate)) {
                left++;
            }
            int count = right - left + 1;
            if (count > maxCount) {
                maxCount = count;
                bestStart = left;
                bestEnd = right;
            }
        }
        return new int[]{maxCount, bestStart, bestEnd};
    }

    private void validatePolicy(AttendanceFollowUpPolicyDto request) {
        if (request == null || request.getWindowDays() == null
                || request.getWindowDays() < 1 || request.getWindowDays() > 365
                || request.getAbsenceThreshold() == null || request.getAbsenceThreshold() < 1
                || request.getLateThreshold() == null || request.getLateThreshold() < 1
                || request.getAbsenceEscalationThreshold() == null
                || request.getAbsenceEscalationThreshold() < request.getAbsenceThreshold()
                || request.getLateEscalationThreshold() == null
                || request.getLateEscalationThreshold() < request.getLateThreshold()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Policy thresholds must be positive, with escalation at or above repetition");
        }
    }

    private void validateFollowUp(WellbeingFollowUpCreateDto request) {
        if (request == null || request.getStudentCode() == null || request.getStudentCode().isBlank()
                || request.getType() == null || request.getPeriodStart() == null || request.getPeriodEnd() == null
                || request.getPeriodEnd().isBefore(request.getPeriodStart())
                || request.getOccurrenceCount() == null || request.getOccurrenceCount() < 1
                || request.getResponsible() == null || request.getResponsible().isBlank()
                || request.getDueDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Student, type, period, count, responsible person, and due date are required");
        }
    }

    private void validatePeriod(LocalDate from, LocalDate to) {
        if (from == null || to == null || to.isBefore(from)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid date range is required");
        }
        if (from.isBefore(to.minusDays(365))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search period cannot exceed 366 days");
        }
    }

    private AttendanceFollowUpPolicy requirePolicy(Long id) {
        return policyRepository.findByTenantAndId(tenant(), id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Policy not found"));
    }

    private WellbeingFollowUp requireFollowUp(Long id) {
        return followUpRepository.findByTenantAndId(tenant(), id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Follow-up not found"));
    }

    private AttendanceFollowUpPolicyDto toPolicyDto(AttendanceFollowUpPolicy policy) {
        return AttendanceFollowUpPolicyDto.builder()
                .id(policy.getId())
                .revision(policy.getRevision())
                .windowDays(policy.getWindowDays())
                .absenceThreshold(policy.getAbsenceThreshold())
                .lateThreshold(policy.getLateThreshold())
                .absenceEscalationThreshold(policy.getAbsenceEscalationThreshold())
                .lateEscalationThreshold(policy.getLateEscalationThreshold())
                .state(policy.getState())
                .submittedBy(policy.getSubmittedBy())
                .submittedAt(policy.getSubmittedAt())
                .approvedBy(policy.getApprovedBy())
                .approvedAt(policy.getApprovedAt())
                .build();
    }

    private WellbeingFollowUpDto toFollowUpDto(WellbeingFollowUp followUp) {
        List<WellbeingFollowUpActionDto> actions = actionRepository
                .findByTenantAndFollowUpId(tenant(), followUp.getId()).stream()
                .map(this::toActionDto)
                .toList();
        return WellbeingFollowUpDto.builder()
                .id(followUp.getId())
                .studentCode(followUp.getStudentCode())
                .classCode(followUp.getClassCode())
                .type(followUp.getType())
                .periodStart(followUp.getPeriodStart())
                .periodEnd(followUp.getPeriodEnd())
                .occurrenceCount(followUp.getOccurrenceCount())
                .responsible(followUp.getResponsible())
                .dueDate(followUp.getDueDate())
                .status(followUp.getStatus())
                .resolutionNotes(followUp.getResolutionNotes())
                .resolvedAt(followUp.getResolvedAt())
                .actions(actions)
                .build();
    }

    private WellbeingFollowUpActionDto toActionDto(WellbeingFollowUpAction action) {
        return WellbeingFollowUpActionDto.builder()
                .id(action.getId())
                .actionAt(action.getActionAt())
                .performedBy(action.getPerformedBy())
                .actionText(action.getActionText())
                .build();
    }

    private String tenant() {
        String tenant = requestContextService.getCurrentContext().getSenderTenant();
        if (tenant == null || tenant.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Tenant context is required");
        }
        return tenant;
    }

    private String user() {
        String username = requestContextService.getCurrentContext().getSenderUser();
        if (username == null || username.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User context is required");
        }
        return username;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private record AttendanceGroup(String studentCode, String classCode,
                                   IEnumAttendanceStatus.Types status) {
    }
}
