package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.AdmissionGroupBulkResultDto;
import eu.isygoit.dto.data.AdmissionGroupBulkStageResultDto;
import eu.isygoit.dto.data.AdmissionGroupMemberLineDto;
import eu.isygoit.dto.data.AdmissionProspectGroupDetailDto;
import eu.isygoit.dto.data.AdmissionProspectGroupDto;
import eu.isygoit.dto.data.AdmissionProspectGroupMinDto;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.enums.IEnumGroupStatus;
import eu.isygoit.enums.IEnumProspectLostReason;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * CRUD API for groups of admission prospects plus the actions on all their members. The generic create/update only
 * sets the manual statuses (new, active, confirmed); a group is closed (cancelled or lost) by {@link #close} only,
 * which also closes its open members. The members themselves stay ordinary prospects: every rule (stage order,
 * identity from the application stage, duplicates, history) is the one of the prospect service.
 */
@Tag(name = "AdmissionProspectGroup", description = "Endpoints for managing groups of admission prospects")
public interface AdmissionProspectGroupServiceApi
        extends IMappedCrudApi<Long, AdmissionProspectGroupMinDto, AdmissionProspectGroupDto> {

    @Operation(summary = "The file of a group: members, activities, open members per stage, members without consent")
    @GetMapping("/{id}/detail")
    AdmissionProspectGroupDetailDto detail(@PathVariable("id") Long id);

    @Operation(summary = "Register several prospects in the group at once (at most 200 lines); duplicates are "
            + "ignored and invalid lines reported")
    @PostMapping("/{id}/members")
    AdmissionGroupBulkResultDto addMembers(@PathVariable("id") Long id,
                                           @RequestBody List<AdmissionGroupMemberLineDto> lines);

    @Operation(summary = "Move every open member to a later stage; members already further are left, and from the "
            + "application stage on those without gender or date of birth are reported and left")
    @PostMapping("/{id}/stage")
    AdmissionGroupBulkStageResultDto advanceMembers(@PathVariable("id") Long id,
                                                    @RequestParam("stage") IEnumAdmissionStage.Types stage,
                                                    @RequestParam(value = "reason", required = false) String reason);

    @Operation(summary = "Close the group as cancelled or lost, and close its open members as lost")
    @PostMapping("/{id}/close")
    AdmissionProspectGroupDto close(@PathVariable("id") Long id,
                                    @RequestParam("status") IEnumGroupStatus.Types status,
                                    @RequestParam(value = "reason", required = false) IEnumProspectLostReason.Types reason,
                                    @RequestParam(value = "comment", required = false) String comment);
}
