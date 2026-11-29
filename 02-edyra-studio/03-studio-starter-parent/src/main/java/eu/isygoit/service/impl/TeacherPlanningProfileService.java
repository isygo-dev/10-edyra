package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectDmsLinkedFileService;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.exception.BadRequestException;
import eu.isygoit.exception.ObjectNotFoundException;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.model.Teacher;
import eu.isygoit.model.TeacherPlanningProfile;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.dms.DmsLinkedFileFeignService;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.repository.TeacherPlanningProfileRepository;
import eu.isygoit.repository.TeacherRepository;
import eu.isygoit.service.ITeacherPlanningProfileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectDmsLinkedFileService(value = DmsLinkedFileFeignService.class)
@InjectRepository(value = TeacherPlanningProfileRepository.class)
public class TeacherPlanningProfileService
        extends CodeAssignableTenantService<Long, TeacherPlanningProfile, TeacherPlanningProfileRepository>
        implements ITeacherPlanningProfileService {

    private static final Set<String> WEEK_PATTERNS = Set.of("DEFAULT", "A", "B");

    private final TeacherPlanningProfileRepository profileRepository;
    private final TeacherRepository teacherRepository;
    private final SchoolYearRepository schoolYearRepository;

    public TeacherPlanningProfileService(TeacherPlanningProfileRepository profileRepository,
                                         TeacherRepository teacherRepository,
                                         SchoolYearRepository schoolYearRepository) {
        this.profileRepository = profileRepository;
        this.teacherRepository = teacherRepository;
        this.schoolYearRepository = schoolYearRepository;
    }

    @Override
    @Transactional
    public TeacherPlanningProfile create(String tenant, TeacherPlanningProfile profile) {
        if (profile == null) {
            throw new BadRequestException("A teacher planning profile is required.");
        }
        profile.setCode(null);
        prepareProfile(tenant, profile, null);
        return super.create(tenant, profile);
    }

    @Override
    @Transactional
    public TeacherPlanningProfile update(String tenant, TeacherPlanningProfile profile) {
        if (profile == null || profile.getId() == null) {
            throw new BadRequestException("A teacher planning profile id is required for update.");
        }
        TeacherPlanningProfile existing = profileRepository.findByTenantAndId(tenant, profile.getId())
                .orElseThrow(() -> new ObjectNotFoundException("with id: " + profile.getId()));
        if (StringUtils.hasText(profile.getCode())
                && !existing.getCode().equalsIgnoreCase(profile.getCode())) {
            throw new BadRequestException("A teacher planning profile code cannot be changed.");
        }
        profile.setCode(existing.getCode());
        prepareProfile(tenant, profile, existing.getId());
        return super.update(tenant, profile);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherPlanningProfile> findAll(String tenant) {
        List<TeacherPlanningProfile> profiles = super.findAll(tenant);
        profiles.forEach(this::initializePlanningRules);
        return profiles;
    }

    private void initializePlanningRules(TeacherPlanningProfile profile) {
        if (profile.getWorkingDays() != null) {
            profile.getWorkingDays().size();
        }
        if (profile.getWeeklyRules() != null) {
            profile.getWeeklyRules().size();
        }
        if (profile.getDatedUnavailabilities() != null) {
            profile.getDatedUnavailabilities().size();
        }
    }

    private void prepareProfile(String tenant, TeacherPlanningProfile profile, Long currentId) {
        if (!StringUtils.hasText(profile.getTeacher()) || !StringUtils.hasText(profile.getSchoolYear())) {
            throw new BadRequestException("Teacher and school year are required for a planning profile.");
        }
        Teacher teacher = teacherRepository.findByTenantAndCode(tenant, profile.getTeacher().trim())
                .orElseThrow(() -> new BadRequestException("The selected teacher is invalid for this tenant."));
        SchoolYear schoolYear = schoolYearRepository.findByTenantAndCode(tenant, profile.getSchoolYear().trim())
                .orElseThrow(() -> new BadRequestException("The selected school year is invalid for this tenant."));

        validateLimits(profile);
        validateWorkingDays(profile);
        validateWeeklyRules(profile);
        validateDatedUnavailabilities(profile);

        boolean duplicate = profileRepository
                .findAllWithRulesByTenantAndSchoolYear(tenant, schoolYear.getCode()).stream()
                .anyMatch(existing -> !existing.getId().equals(currentId)
                        && existing.getTeacher().equalsIgnoreCase(teacher.getCode()));
        if (duplicate) {
            throw new BadRequestException("A planning profile already exists for this teacher and school year.");
        }

        profile.setTenant(tenant);
        profile.setTeacher(teacher.getCode());
        profile.setSchoolYear(schoolYear.getCode());
    }

    private void validateLimits(TeacherPlanningProfile profile) {
        if (profile.getMaxWeeklyMinutes() != null && profile.getMaxWeeklyMinutes() < 1
                || profile.getMaxDailyMinutes() != null && profile.getMaxDailyMinutes() < 1
                || profile.getMaxDaysPerWeek() != null
                && (profile.getMaxDaysPerWeek() < 1 || profile.getMaxDaysPerWeek() > 7)
                || profile.getMaxConsecutiveSessions() != null && profile.getMaxConsecutiveSessions() < 1) {
            throw new BadRequestException("Teacher workload limits must be positive and days per week cannot exceed 7.");
        }
    }

    private void validateWorkingDays(TeacherPlanningProfile profile) {
        if (profile.getWorkingDays() == null) {
            return;
        }
        Set<String> seen = new java.util.HashSet<>();
        for (var day : profile.getWorkingDays()) {
            if (day == null || !validPattern(day.getWeekPattern()) || day.getDayOfWeek() == null
                    || day.getWorking() == null
                    || !seen.add(day.getWeekPattern() + ":" + day.getDayOfWeek())) {
                throw new BadRequestException("Working days need a unique DEFAULT/A/B pattern and day.");
            }
        }
    }

    private void validateWeeklyRules(TeacherPlanningProfile profile) {
        if (profile.getWeeklyRules() == null) {
            return;
        }
        for (var rule : profile.getWeeklyRules()) {
            if (rule == null || !validPattern(rule.getWeekPattern()) || rule.getDayOfWeek() == null
                    || rule.getStartTime() == null || rule.getEndTime() == null
                    || !rule.getStartTime().isBefore(rule.getEndTime()) || rule.getType() == null
                    || (rule.getType() == eu.isygoit.model.TeacherWeeklyTimeRule.Type.PREFERRED
                    && rule.getWeight() == null)
                    || (rule.getType() == eu.isygoit.model.TeacherWeeklyTimeRule.Type.UNAVAILABLE
                    && rule.getWeight() != null)) {
                throw new BadRequestException("Weekly rules need valid pattern, day, time range and weight.");
            }
        }
    }

    private void validateDatedUnavailabilities(TeacherPlanningProfile profile) {
        if (profile.getDatedUnavailabilities() == null) {
            return;
        }
        for (var period : profile.getDatedUnavailabilities()) {
            if (period == null || period.getDateFrom() == null || period.getDateUntil() == null
                    || period.getDateFrom().isAfter(period.getDateUntil())
                    || (period.getStartTime() == null) != (period.getEndTime() == null)
                    || (period.getStartTime() != null && !period.getStartTime().isBefore(period.getEndTime()))) {
                throw new BadRequestException("Dated unavailability must have a valid date range and optional times.");
            }
        }
    }

    private boolean validPattern(String pattern) {
        return StringUtils.hasText(pattern) && WEEK_PATTERNS.contains(pattern.trim().toUpperCase(Locale.ROOT));
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(TeacherPlanningProfile.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("TPP")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}
