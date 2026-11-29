package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.dto.data.AdmissionGroupBulkResultDto;
import eu.isygoit.dto.data.AdmissionGroupBulkStageResultDto;
import eu.isygoit.dto.data.AdmissionGroupLineErrorDto;
import eu.isygoit.dto.data.AdmissionGroupMemberLineDto;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.enums.IEnumGroupStatus;
import eu.isygoit.enums.IEnumProspectLostReason;
import eu.isygoit.enums.IEnumProspectStatus;
import eu.isygoit.exception.BadRequestException;
import eu.isygoit.exception.ObjectNotFoundException;
import eu.isygoit.model.AdmissionProspect;
import eu.isygoit.model.AdmissionProspectActivity;
import eu.isygoit.model.AdmissionProspectGroup;
import eu.isygoit.repository.AdmissionProspectActivityRepository;
import eu.isygoit.repository.AdmissionProspectGroupRepository;
import eu.isygoit.repository.AdmissionProspectRepository;
import eu.isygoit.service.IAdmissionProspectGroupService;
import eu.isygoit.service.IAdmissionProspectService;
import eu.isygoit.util.AdmissionGroupMemberLines;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

/**
 * CRUD and bulk actions of {@link AdmissionProspectGroup}.
 *
 * <p>The generic create/update only sets the manual statuses (new, active, confirmed): a group is created new,
 * becomes active with its first member, is confirmed by hand once it has members, and is closed (cancelled or lost)
 * by {@link #close} only, which also closes its open members as lost. A closed group is read-only. A group that
 * still has members cannot be deleted. Members are created, moved and closed through the prospect service, which
 * keeps every prospect rule (stage order, identity from the application stage, duplicates, history) in one place; a
 * bulk action is one transaction, and the cases it can foresee (duplicates, unusable lines, members already
 * further, identity missing) are counted and reported rather than thrown.
 */
@Slf4j
@Service
@Transactional
@InjectRepository(value = AdmissionProspectGroupRepository.class)
public class AdmissionProspectGroupService
        extends CrudTenantService<Long, AdmissionProspectGroup, AdmissionProspectGroupRepository>
        implements IAdmissionProspectGroupService {

    @Autowired
    private AdmissionProspectRepository prospectRepository;
    @Autowired
    private AdmissionProspectActivityRepository activityRepository;
    @Autowired
    private IAdmissionProspectService prospectService;

    private static void validate(AdmissionProspectGroup group) {
        if (group.getGroupName() == null || group.getGroupName().isBlank()) {
            throw new BadRequestException("The name of a prospect group is required");
        }
        if (group.getExpectedSize() != null && group.getExpectedSize() < 0) {
            throw new BadRequestException("The expected size of a group cannot be negative");
        }
    }

    private static void requireOpen(AdmissionProspectGroup group) {
        if (IEnumGroupStatus.isClosed(group.getStatus())) {
            throw new BadRequestException("The group " + group.getId() + " is closed (" + group.getStatus()
                    + ") and cannot be changed");
        }
    }

    private static String groupReason(AdmissionProspectGroup group, String reason) {
        return "Group \"" + group.getGroupName() + "\""
                + (StringUtils.hasText(reason) ? " - " + reason.trim() : "");
    }

    @Override
    public AdmissionProspectGroup beforeCreate(String tenant, AdmissionProspectGroup group) {
        validate(group);
        if (group.getInquiryDate() == null) {
            group.setInquiryDate(LocalDate.now());
        }
        // A group starts new: it turns active with its first member, and is confirmed or closed afterwards.
        group.setStatus(IEnumGroupStatus.Types.NEW);
        return super.beforeCreate(tenant, group);
    }

    @Override
    @Transactional
    public AdmissionProspectGroup update(String tenant, AdmissionProspectGroup group) {
        AdmissionProspectGroup existing = load(tenant, group.getId());
        requireOpen(existing);
        if (IEnumGroupStatus.isClosed(group.getStatus())) {
            throw new BadRequestException("A group is cancelled or lost with the close action, not by editing it");
        }
        if (group.getStatus() == IEnumGroupStatus.Types.CONFIRMED
                && prospectRepository.countByTenantIgnoreCaseAndGroupId(tenant, group.getId()) == 0) {
            throw new BadRequestException("A group without members cannot be confirmed");
        }
        return super.update(tenant, group);
    }

    @Override
    public AdmissionProspectGroup beforeUpdate(String tenant, AdmissionProspectGroup group) {
        validate(group);
        return super.beforeUpdate(tenant, group);
    }

    @Override
    public void beforeDelete(String tenant, Long id) {
        if (prospectRepository.countByTenantIgnoreCaseAndGroupId(tenant, id) > 0) {
            throw new BadRequestException("The group still has prospects: move or delete them first");
        }
        activityRepository.deleteByGroupIdAndTenantIgnoreCase(id, tenant);
        super.beforeDelete(tenant, id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdmissionProspect> members(String tenant, Long groupId) {
        load(tenant, groupId);
        return prospectRepository.findByTenantIgnoreCaseAndGroupId(tenant, groupId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdmissionProspectActivity> activities(String tenant, Long groupId) {
        load(tenant, groupId);
        return activityRepository.findByGroupIdAndTenantIgnoreCaseOrderByOccurredAtDesc(groupId, tenant);
    }

    @Override
    public AdmissionGroupBulkResultDto addMembers(String tenant, Long groupId,
                                                  List<AdmissionGroupMemberLineDto> lines) {
        AdmissionProspectGroup group = load(tenant, groupId);
        requireOpen(group);
        if (lines == null || lines.isEmpty()) {
            throw new BadRequestException("At least one line is required to add members to a group");
        }
        AdmissionGroupBulkResultDto result = new AdmissionGroupBulkResultDto();
        for (int index = 0; index < lines.size(); index++) {
            int number = index + 1;
            AdmissionGroupMemberLineDto line = lines.get(index);
            if (index >= AdmissionGroupMemberLines.MAX_LINES) {
                result.getErrors().add(new AdmissionGroupLineErrorDto(number, "limit"));
                continue;
            }
            String cause = AdmissionGroupMemberLines.check(line);
            if (cause != null) {
                result.getErrors().add(new AdmissionGroupLineErrorDto(number, cause));
                continue;
            }
            String email = StringUtils.hasText(line.getContactEmail()) ? line.getContactEmail().trim() : null;
            String firstName = line.getFirstName().trim();
            String lastName = line.getLastName().trim();
            if (prospectRepository.existsDuplicate(tenant, group.getCohort(), firstName, lastName, email, null)) {
                result.setDuplicates(result.getDuplicates() + 1);
                continue;
            }
            prospectService.create(tenant, AdmissionProspect.builder()
                    .groupId(groupId)
                    .cohort(group.getCohort())
                    .source(group.getSource())
                    .campaign(group.getCampaign())
                    .inquiryDate(group.getInquiryDate())
                    .owner(group.getOwner())
                    .firstName(firstName)
                    .lastName(lastName)
                    .contactEmail(email)
                    .contactPhone(StringUtils.hasText(line.getContactPhone()) ? line.getContactPhone().trim() : null)
                    .build());
            result.setCreated(result.getCreated() + 1);
        }
        if (result.getCreated() > 0 && group.getStatus() == IEnumGroupStatus.Types.NEW) {
            group.setStatus(IEnumGroupStatus.Types.ACTIVE);
            repository().saveAndFlush(group);
        }
        return result;
    }

    @Override
    public AdmissionGroupBulkStageResultDto advanceMembers(String tenant, Long groupId,
                                                           IEnumAdmissionStage.Types stage, String reason) {
        if (stage == null) {
            throw new BadRequestException("The target stage is required");
        }
        AdmissionProspectGroup group = load(tenant, groupId);
        requireOpen(group);
        AdmissionGroupBulkStageResultDto result = new AdmissionGroupBulkStageResultDto();
        for (AdmissionProspect member : prospectRepository.findByTenantIgnoreCaseAndGroupIdAndStatus(
                tenant, groupId, IEnumProspectStatus.Types.OPEN)) {
            if (!IEnumAdmissionStage.canTransition(member.getCurrentStage(), stage)) {
                result.setAlreadyBeyond(result.getAlreadyBeyond() + 1);
            } else if (IEnumAdmissionStage.requiresIdentity(stage)
                    && (member.getGender() == null || member.getDateOfBirth() == null)) {
                result.getMissingIdentity().add(member.getFullName());
            } else {
                prospectService.changeStage(tenant, member.getId(), stage, groupReason(group, reason));
                result.setMoved(result.getMoved() + 1);
            }
        }
        return result;
    }

    @Override
    public AdmissionProspectGroup close(String tenant, Long groupId, IEnumGroupStatus.Types status,
                                        IEnumProspectLostReason.Types reason, String comment) {
        if (!IEnumGroupStatus.isClosed(status)) {
            throw new BadRequestException("A group is closed as " + IEnumGroupStatus.Types.CANCELLED + " or "
                    + IEnumGroupStatus.Types.LOST + ", not as " + status);
        }
        IEnumProspectLostReason.Types lostReason = status == IEnumGroupStatus.Types.CANCELLED
                ? IEnumProspectLostReason.Types.PROGRAM_CANCELLED : reason;
        if (lostReason == null) {
            throw new BadRequestException("The reason is required to mark a group as lost");
        }
        AdmissionProspectGroup group = load(tenant, groupId);
        requireOpen(group);
        for (AdmissionProspect member : prospectRepository.findByTenantIgnoreCaseAndGroupIdAndStatus(
                tenant, groupId, IEnumProspectStatus.Types.OPEN)) {
            prospectService.markAsLost(tenant, member.getId(), lostReason, groupReason(group, comment));
        }
        group.setStatus(status);
        return repository().saveAndFlush(group);
    }

    private AdmissionProspectGroup load(String tenant, Long id) {
        return repository().findByIdAndTenantIgnoreCase(id, tenant)
                .orElseThrow(() -> new ObjectNotFoundException("with id: " + id));
    }
}
