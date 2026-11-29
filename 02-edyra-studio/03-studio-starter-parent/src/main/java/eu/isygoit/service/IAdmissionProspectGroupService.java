package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.dto.data.AdmissionGroupBulkResultDto;
import eu.isygoit.dto.data.AdmissionGroupBulkStageResultDto;
import eu.isygoit.dto.data.AdmissionGroupMemberLineDto;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.enums.IEnumGroupStatus;
import eu.isygoit.enums.IEnumProspectLostReason;
import eu.isygoit.model.AdmissionProspect;
import eu.isygoit.model.AdmissionProspectActivity;
import eu.isygoit.model.AdmissionProspectGroup;

import java.util.List;

/**
 * Groups of prospects and the actions on all their members. Every effect on a member goes through the prospect
 * service, so its rules (stage order, identity from the application stage, duplicates, history) apply unchanged.
 */
public interface IAdmissionProspectGroupService extends ICrudTenantServiceOperations<Long, AdmissionProspectGroup> {

    /**
     * Every prospect of the group, whatever its status.
     */
    List<AdmissionProspect> members(String tenant, Long groupId);

    /**
     * Activities logged on the group, most recent first.
     */
    List<AdmissionProspectActivity> activities(String tenant, Long groupId);

    /**
     * Register a prospect per line in the group (cohort, source, campaign, inquiry date and owner come from the
     * group). A person already registered for the cohort is counted and skipped; an unusable line is reported.
     * The first member turns a new group into an active one. A closed group refuses.
     */
    AdmissionGroupBulkResultDto addMembers(String tenant, Long groupId, List<AdmissionGroupMemberLineDto> lines);

    /**
     * Move every open member to a later stage. A member already at or beyond the stage is left; from the application stage
     * on, a member without gender or date of birth is left and reported.
     */
    AdmissionGroupBulkStageResultDto advanceMembers(String tenant, Long groupId, IEnumAdmissionStage.Types stage,
                                                    String reason);

    /**
     * Close the group as cancelled (members closed as lost with the reason "program cancelled") or lost (members
     * closed as lost with {@code reason}, mandatory). All or nothing; a closed group is final.
     */
    AdmissionProspectGroup close(String tenant, Long groupId, IEnumGroupStatus.Types status,
                                 IEnumProspectLostReason.Types reason, String comment);
}
