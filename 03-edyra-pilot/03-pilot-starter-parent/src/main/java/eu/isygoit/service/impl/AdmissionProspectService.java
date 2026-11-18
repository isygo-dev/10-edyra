package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.dto.data.AdmissionProspectStatsDto;
import eu.isygoit.enums.IEnumAdmissionContactPreference;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.enums.IEnumProspectConsentType;
import eu.isygoit.enums.IEnumProspectLostReason;
import eu.isygoit.enums.IEnumProspectStatus;
import eu.isygoit.enums.IEnumEnrollmentStatus;
import eu.isygoit.enums.IEnumSchoolYearStatus;
import eu.isygoit.exception.BadRequestException;
import eu.isygoit.exception.ObjectNotFoundException;
import eu.isygoit.model.AdmissionProspect;
import eu.isygoit.model.Enrollment;
import eu.isygoit.model.SchoolLevel;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.model.Student;
import eu.isygoit.repository.AdmissionProspectActivityRepository;
import eu.isygoit.repository.AdmissionProspectConsentEventRepository;
import eu.isygoit.repository.AdmissionProspectGroupRepository;
import eu.isygoit.repository.AdmissionProspectRepository;
import eu.isygoit.repository.AdmissionProspectStageHistoryRepository;
import eu.isygoit.repository.EnrollmentRepository;
import eu.isygoit.repository.SchoolLevelRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.StudentRepository;
import eu.isygoit.service.IAdmissionProspectConsentEventService;
import eu.isygoit.service.IAdmissionProspectService;
import eu.isygoit.service.IEnrollmentService;
import eu.isygoit.service.IStudentService;
import eu.isygoit.service.event.EnrollmentCreatedEvent;
import eu.isygoit.service.IAdmissionProspectStageHistoryService;
import eu.isygoit.service.StatusWorkflowService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * CRUD and pipeline workflow of {@link AdmissionProspect}.
 *
 * <p>A prospect is created {@code OPEN} in the first stage; from then on the stage, the status (open, lost,
 * converted) and the consent snapshot change only through {@link #changeStage}, {@link #markAsLost},
 * {@link #convertToStudent} (which creates the student and its enrollment) and {@link #recordConsent}, each of which writes its trail (stage history, consent
 * events). A closed prospect (lost or converted) can no longer be edited, and a converted one is never deleted.
 * A person is registered once per cohort and e-mail.
 */
@Slf4j
@Service
@Transactional
@InjectRepository(value = AdmissionProspectRepository.class)
public class AdmissionProspectService
        extends CrudTenantService<Long, AdmissionProspect, AdmissionProspectRepository>
        implements IAdmissionProspectService {

    @Autowired
    private IAdmissionProspectStageHistoryService stageHistoryService;
    @Autowired
    private IAdmissionProspectConsentEventService consentEventService;
    @Autowired
    private AdmissionProspectGroupRepository groupRepository;
    @Autowired
    private AdmissionProspectStageHistoryRepository stageHistoryRepository;
    @Autowired
    private AdmissionProspectActivityRepository activityRepository;
    @Autowired
    private AdmissionProspectConsentEventRepository consentEventRepository;
    @Autowired
    private IStudentService studentService;
    @Autowired
    private IEnrollmentService enrollmentService;
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private SchoolYearRepository schoolYearRepository;
    @Autowired
    private SchoolLevelRepository schoolLevelRepository;

    /**
     * {@code text} cut to {@code max} characters, {@code null} when blank.
     */
    static String truncate(String text, int max) {
        if (!StringUtils.hasText(text)) {
            return null;
        }
        String trimmed = text.trim();
        return trimmed.length() <= max ? trimmed : trimmed.substring(0, max);
    }

    private static String actor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null ? StatusWorkflowService.SYSTEM_ACTOR : authentication.getName();
    }

    private static String remoteAddress() {
        return RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes
                ? attributes.getRequest().getRemoteAddr() : null;
    }

    private static void requireText(String value, String field) {
        if (!StringUtils.hasText(value)) {
            throw new BadRequestException("The field " + field + " of a prospect is required");
        }
    }

    private static void requireIdentity(AdmissionProspect prospect, IEnumAdmissionStage.Types stage) {
        if (prospect.getGender() == null || prospect.getDateOfBirth() == null) {
            throw new BadRequestException("The gender and the date of birth of the prospect are required from the stage "
                    + IEnumAdmissionStage.HANDOVER + " on (" + stage + "): complete the prospect first");
        }
    }

    private static void requireOpen(AdmissionProspect prospect) {
        if (prospect.getStatus() != IEnumProspectStatus.Types.OPEN) {
            throw new BadRequestException("The prospect " + prospect.getId() + " is closed ("
                    + prospect.getStatus() + ") and cannot be changed");
        }
    }

    @Override
    @Transactional
    public AdmissionProspect create(String tenant, AdmissionProspect prospect) {
        requireText(prospect.getFirstName(), "firstName");
        requireText(prospect.getLastName(), "lastName");
        requireText(prospect.getCohort(), "cohort");
        requireText(prospect.getSource(), "source");
        requireText(prospect.getCampaign(), "campaign");
        boolean consent = Boolean.TRUE.equals(prospect.getContactConsent());

        // The pipeline starts here; everything after is moved by the workflow.
        prospect.setCurrentStage(IEnumAdmissionStage.INITIAL);
        prospect.setStatus(IEnumProspectStatus.Types.OPEN);
        prospect.setLostReason(null);
        prospect.setLostDate(null);
        prospect.setConvertedStudentId(null);
        prospect.setConversionDate(null);
        prospect.setContactConsent(false);
        prospect.setConsentDate(null);
        if (prospect.getInquiryDate() == null) {
            prospect.setInquiryDate(LocalDate.now());
        }
        if (prospect.getContactPreference() == null) {
            prospect.setContactPreference(IEnumAdmissionContactPreference.Types.NONE);
        }
        prospect.setContactEmail(truncate(prospect.getContactEmail(), 160));
        checkGroup(tenant, prospect.getGroupId());
        checkNotDuplicate(tenant, prospect, null);

        AdmissionProspect saved = super.create(tenant, prospect);
        stageHistoryService.recordTransition(tenant, saved.getId(), null, IEnumAdmissionStage.INITIAL,
                actor(), "Prospect registered");
        if (consent) {
            applyConsent(tenant, saved, IEnumProspectConsentType.Types.DATA_PROCESSING, true, "REGISTRATION");
        }
        return saved;
    }

    /**
     * The stage, the status, the outcome and the consent are workflow-owned: the values of the request are
     * replaced by the stored ones. A closed prospect is read-only.
     */
    @Override
    @Transactional
    public AdmissionProspect update(String tenant, AdmissionProspect prospect) {
        AdmissionProspect existing = load(tenant, prospect.getId());
        requireOpen(existing);
        requireText(prospect.getFirstName(), "firstName");
        requireText(prospect.getLastName(), "lastName");
        requireText(prospect.getCohort(), "cohort");
        requireText(prospect.getSource(), "source");
        requireText(prospect.getCampaign(), "campaign");

        prospect.setCurrentStage(existing.getCurrentStage());
        prospect.setStatus(existing.getStatus());
        prospect.setLostReason(existing.getLostReason());
        prospect.setLostDate(existing.getLostDate());
        prospect.setConvertedStudentId(existing.getConvertedStudentId());
        prospect.setConversionDate(existing.getConversionDate());
        prospect.setContactConsent(existing.getContactConsent());
        prospect.setConsentDate(existing.getConsentDate());
        if (existing.getConsentDate() != null && !Boolean.TRUE.equals(existing.getContactConsent())) {
            // The data-processing consent was withdrawn: the contact details stay erased.
            prospect.setContactEmail(null);
            prospect.setContactPhone(null);
            prospect.setContactPreference(IEnumAdmissionContactPreference.Types.NONE);
        }
        if (IEnumAdmissionStage.requiresIdentity(existing.getCurrentStage())) {
            requireIdentity(prospect, existing.getCurrentStage());
        }
        checkGroup(tenant, prospect.getGroupId());
        checkNotDuplicate(tenant, prospect, prospect.getId());
        return super.update(tenant, prospect);
    }

    @Override
    public void beforeDelete(String tenant, Long id) {
        repository().findByIdAndTenantIgnoreCase(id, tenant).ifPresent(prospect -> {
            if (prospect.getStatus() == IEnumProspectStatus.Types.CONVERTED) {
                throw new BadRequestException("A converted prospect is kept for traceability and cannot be deleted");
            }
            stageHistoryRepository.deleteByProspectIdAndTenantIgnoreCase(id, tenant);
            activityRepository.deleteByProspectIdAndTenantIgnoreCase(id, tenant);
            consentEventRepository.deleteByProspectIdAndTenantIgnoreCase(id, tenant);
        });
        super.beforeDelete(tenant, id);
    }

    @Override
    public AdmissionProspect changeStage(String tenant, Long prospectId, IEnumAdmissionStage.Types newStage,
                                         String reason) {
        AdmissionProspect prospect = load(tenant, prospectId);
        requireOpen(prospect);
        IEnumAdmissionStage.Types previous = prospect.getCurrentStage();
        if (!IEnumAdmissionStage.canTransition(previous, newStage)) {
            throw new BadRequestException("A prospect in stage " + previous + " cannot move to " + newStage);
        }
        if (IEnumAdmissionStage.requiresIdentity(newStage)) {
            requireIdentity(prospect, newStage);
        }
        prospect.setCurrentStage(newStage);
        AdmissionProspect saved = repository().saveAndFlush(prospect);
        stageHistoryService.recordTransition(tenant, prospectId, previous, newStage, actor(), reason);
        return saved;
    }

    @Override
    public AdmissionProspect markAsLost(String tenant, Long prospectId, IEnumProspectLostReason.Types reason,
                                        String comment) {
        if (reason == null) {
            throw new BadRequestException("The reason is required to mark a prospect as lost");
        }
        AdmissionProspect prospect = load(tenant, prospectId);
        requireOpen(prospect);
        prospect.setStatus(IEnumProspectStatus.Types.LOST);
        prospect.setLostReason(reason);
        prospect.setLostDate(LocalDateTime.now());
        prospect.setNextFollowUpDate(null);
        AdmissionProspect saved = repository().saveAndFlush(prospect);
        IEnumAdmissionStage.Types stage = prospect.getCurrentStage();
        stageHistoryService.recordTransition(tenant, prospectId, stage, stage, actor(),
                "LOST: " + reason.name() + (StringUtils.hasText(comment) ? " - " + comment.trim() : ""));
        return saved;
    }

    /**
     * Prospect being converted by the current thread: the enrollment it creates must not close it a second time
     * through the {@link EnrollmentCreatedEvent} listener.
     */
    private static final ThreadLocal<Long> CONVERTING = new ThreadLocal<>();

    @Override
    public AdmissionProspect convertToStudent(String tenant, Long prospectId) {
        AdmissionProspect prospect = load(tenant, prospectId);
        requireOpen(prospect);
        if (!IEnumAdmissionStage.canConvert(prospect.getCurrentStage())) {
            throw new BadRequestException("A prospect can be converted once its application is filed (stage "
                    + IEnumAdmissionStage.HANDOVER + "), not in " + prospect.getCurrentStage());
        }
        // Guaranteed since the application stage; re-checked because the student record requires them.
        requireIdentity(prospect, prospect.getCurrentStage());
        SchoolYear schoolYear = schoolYearFor(tenant, prospect);

        // Never a second record for the same child: a student with the same name and date of birth is reused.
        List<Student> known = studentRepository.findAllByIdentity(tenant, prospect.getFirstName().trim(),
                prospect.getLastName().trim(), prospect.getDateOfBirth());
        if (known.size() > 1) {
            throw new BadRequestException("Several students have the name and the date of birth of this prospect: "
                    + "link the prospect by creating its enrollment from the enrollment screen");
        }
        Student student = known.isEmpty() ? studentService.create(tenant, Student.builder()
                .firstName(prospect.getFirstName().trim())
                .lastName(prospect.getLastName().trim())
                .gender(prospect.getGender())
                .birthDate(prospect.getDateOfBirth())
                .email(prospect.getContactEmail())
                .phone(prospect.getContactPhone())
                .levels(levelsOf(tenant, prospect))
                .notes(truncate(prospect.getNotes(), 1000))
                .build()) : known.get(0);

        // ... and never a second enrollment for the same school year: a live one is linked.
        Enrollment enrollment = enrollmentRepository.findAllOfStudent(tenant, student.getCode()).stream()
                .filter(other -> schoolYear.getCode().equals(other.getSchoolYear()))
                .filter(other -> !IEnumEnrollmentStatus.isFinal(other.getStatus()))
                .findFirst().orElse(null);
        if (enrollment == null) {
            CONVERTING.set(prospectId);
            try {
                enrollment = enrollmentService.create(tenant, Enrollment.builder()
                        .student(student.getCode())
                        .schoolYear(schoolYear.getCode())
                        .registrationDate(LocalDate.now())
                        .status(IEnumEnrollmentStatus.Types.APPLICATION)
                        .contactEmail(prospect.getContactEmail())
                        .contactPhone(prospect.getContactPhone())
                        .build());
            } finally {
                CONVERTING.remove();
            }
        }
        return closeAsConverted(tenant, prospect, student, enrollment.getCode(),
                "CONVERTED: student " + student.getCode() + ", enrollment " + enrollment.getCode());
    }

    /**
     * An enrollment was created (typically directly, for a known family): the open prospects that are the same person
     * (same name and same date of birth or e-mail) are closed as converted, linked to the student and the enrollment.
     * The enrollment is the source of truth from the application on, so nobody has to close the prospect by hand.
     */
    @EventListener
    public void onEnrollmentCreated(EnrollmentCreatedEvent event) {
        if (!StringUtils.hasText(event.studentCode())) {
            return;
        }
        studentRepository.findForWorkflowByCode(event.tenant(), event.studentCode()).ifPresent(student -> {
            for (AdmissionProspect prospect : repository()
                    .findByTenantIgnoreCaseAndStatusAndFirstNameIgnoreCaseAndLastNameIgnoreCase(event.tenant(),
                            IEnumProspectStatus.Types.OPEN, student.getFirstName(), student.getLastName())) {
                boolean sameBirth = student.getBirthDate() != null
                        && student.getBirthDate().equals(prospect.getDateOfBirth());
                boolean sameEmail = StringUtils.hasText(student.getEmail())
                        && student.getEmail().equalsIgnoreCase(prospect.getContactEmail());
                if ((sameBirth || sameEmail) && !prospect.getId().equals(CONVERTING.get())) {
                    closeAsConverted(event.tenant(), prospect, student, event.enrollmentCode(),
                            "CONVERTED: enrollment " + event.enrollmentCode() + " created directly for student "
                                    + student.getCode());
                }
            }
        });
    }

    private AdmissionProspect closeAsConverted(String tenant, AdmissionProspect prospect, Student student,
                                               String enrollmentCode, String history) {
        prospect.setStatus(IEnumProspectStatus.Types.CONVERTED);
        prospect.setConvertedStudentId(student.getId());
        prospect.setConvertedEnrollment(enrollmentCode);
        prospect.setConversionDate(LocalDateTime.now());
        prospect.setNextFollowUpDate(null);
        AdmissionProspect saved = repository().saveAndFlush(prospect);
        IEnumAdmissionStage.Types stage = prospect.getCurrentStage();
        stageHistoryService.recordTransition(tenant, prospect.getId(), stage, stage, actor(), history);
        return saved;
    }

    /**
     * The school year the enrollment is for: the one whose code or name is the intake (or the cohort) of the
     * prospect, otherwise the open one.
     */
    private SchoolYear schoolYearFor(String tenant, AdmissionProspect prospect) {
        List<SchoolYear> years = schoolYearRepository.findAllByTenant(tenant);
        for (String wanted : Arrays.asList(prospect.getIntake(), prospect.getCohort())) {
            if (StringUtils.hasText(wanted)) {
                Optional<SchoolYear> match = years.stream()
                        .filter(year -> wanted.trim().equalsIgnoreCase(year.getCode())
                                || wanted.trim().equalsIgnoreCase(year.getName()))
                        .findFirst();
                if (match.isPresent()) {
                    return match.get();
                }
            }
        }
        return years.stream().filter(year -> year.getStatus() == IEnumSchoolYearStatus.Type.OPEN).findFirst()
                .orElseThrow(() -> new BadRequestException("No school year matches the intake of the prospect "
                        + "and none is open: open a school year first"));
    }

    private List<SchoolLevel> levelsOf(String tenant, AdmissionProspect prospect) {
        if (!StringUtils.hasText(prospect.getIntendedLevel())) {
            return new ArrayList<>();
        }
        return schoolLevelRepository.findByTenantAndCode(tenant, prospect.getIntendedLevel())
                .map(level -> new ArrayList<>(List.of(level))).orElseGet(ArrayList::new);
    }

    @Override
    public AdmissionProspect recordConsent(String tenant, Long prospectId, IEnumProspectConsentType.Types type,
                                           boolean granted, String channel) {
        if (type == null) {
            throw new BadRequestException("The consent type is required");
        }
        // A consent can be withdrawn at any time, even once the prospect is closed.
        return applyConsent(tenant, load(tenant, prospectId), type, granted, channel);
    }

    private AdmissionProspect applyConsent(String tenant, AdmissionProspect prospect,
                                           IEnumProspectConsentType.Types type, boolean granted, String channel) {
        consentEventService.recordConsent(tenant, prospect.getId(), type, granted, channel, remoteAddress());
        if (type != IEnumProspectConsentType.Types.DATA_PROCESSING) {
            return prospect;
        }
        prospect.setContactConsent(granted);
        prospect.setConsentDate(LocalDateTime.now());
        if (!granted) {
            prospect.setContactEmail(null);
            prospect.setContactPhone(null);
            prospect.setContactPreference(IEnumAdmissionContactPreference.Types.NONE);
        }
        return repository().saveAndFlush(prospect);
    }

    @Override
    @Transactional(readOnly = true)
    public AdmissionProspectStatsDto stats(String tenant) {
        Map<IEnumAdmissionStage.Types, Long> openByStage = new EnumMap<>(IEnumAdmissionStage.Types.class);
        for (IEnumAdmissionStage.Types stage : IEnumAdmissionStage.Types.values()) {
            openByStage.put(stage, repository().countByTenantIgnoreCaseAndStatusAndCurrentStage(
                    tenant, IEnumProspectStatus.Types.OPEN, stage));
        }
        return AdmissionProspectStatsDto.builder()
                .open(repository().countByTenantIgnoreCaseAndStatus(tenant, IEnumProspectStatus.Types.OPEN))
                .converted(repository().countByTenantIgnoreCaseAndStatus(tenant, IEnumProspectStatus.Types.CONVERTED))
                .lost(repository().countByTenantIgnoreCaseAndStatus(tenant, IEnumProspectStatus.Types.LOST))
                .overdueFollowUps(repository().countByTenantIgnoreCaseAndStatusAndNextFollowUpDateBefore(
                        tenant, IEnumProspectStatus.Types.OPEN, LocalDate.now()))
                .openByStage(openByStage)
                .build();
    }

    private AdmissionProspect load(String tenant, Long id) {
        return repository().findByIdAndTenantIgnoreCase(id, tenant)
                .orElseThrow(() -> new ObjectNotFoundException("with id: " + id));
    }

    private void checkGroup(String tenant, Long groupId) {
        if (groupId != null && groupRepository.findByIdAndTenantIgnoreCase(groupId, tenant).isEmpty()) {
            throw new BadRequestException("The prospect group " + groupId + " does not exist");
        }
    }

    private void checkNotDuplicate(String tenant, AdmissionProspect prospect, Long excludedId) {
        if (repository().existsDuplicate(tenant, prospect.getCohort(), prospect.getFirstName().trim(),
                prospect.getLastName().trim(), prospect.getContactEmail(), excludedId)) {
            throw new BadRequestException("This person is already registered as a prospect for the cohort "
                    + prospect.getCohort());
        }
    }
}
