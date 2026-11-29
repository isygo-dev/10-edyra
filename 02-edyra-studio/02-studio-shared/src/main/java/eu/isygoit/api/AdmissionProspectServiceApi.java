package eu.isygoit.api;

import eu.isygoit.com.rest.api.IMappedCrudApi;
import eu.isygoit.dto.data.AdmissionProspectDetailDto;
import eu.isygoit.dto.data.AdmissionProspectDto;
import eu.isygoit.dto.data.AdmissionProspectMinDto;
import eu.isygoit.dto.data.AdmissionProspectStatsDto;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.enums.IEnumProspectConsentType;
import eu.isygoit.enums.IEnumProspectLostReason;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * CRUD API for admission prospects plus their pipeline workflow. The stage, the status and the consent of a
 * prospect are never changed through the generic create/update: only the endpoints below move them, after checking
 * the allowed transitions, and each one leaves its trace (stage history, consent events). The author of a change
 * is the authenticated user.
 */
@Tag(name = "AdmissionProspect", description = "Endpoints for managing admission prospects")
public interface AdmissionProspectServiceApi
        extends IMappedCrudApi<Long, AdmissionProspectMinDto, AdmissionProspectDto> {

    @Operation(summary = "The record of a prospect with its group, stage history, activities and consent events")
    @GetMapping("/{id}/detail")
    AdmissionProspectDetailDto detail(@PathVariable("id") Long id);

    @Operation(summary = "Counters of the admission pipeline: prospects per status and open prospects per stage")
    @GetMapping("/stats")
    AdmissionProspectStatsDto stats();

    @Operation(summary = "Move an open prospect forward to a later pipeline stage")
    @PostMapping("/{id}/stage")
    AdmissionProspectDto changeStage(@PathVariable("id") Long id,
                                     @RequestParam("stage") IEnumAdmissionStage.Types stage,
                                     @RequestParam(value = "reason", required = false) String reason);

    @Operation(summary = "Mark an open prospect as lost; the reason is mandatory")
    @PostMapping("/{id}/lose")
    AdmissionProspectDto markAsLost(@PathVariable("id") Long id,
                                    @RequestParam("reason") IEnumProspectLostReason.Types reason,
                                    @RequestParam(value = "comment", required = false) String comment);

    @Operation(summary = "Convert a prospect whose application is filed: creates (or reuses) the student and the "
            + "enrollment with the data the prospect holds, and closes the prospect as converted")
    @PostMapping("/{id}/convert")
    AdmissionProspectDto convertToStudent(@PathVariable("id") Long id);

    @Operation(summary = "Record the grant or the withdrawal of a consent")
    @PostMapping("/{id}/consent")
    AdmissionProspectDto recordConsent(@PathVariable("id") Long id,
                                       @RequestParam("type") IEnumProspectConsentType.Types type,
                                       @RequestParam("granted") boolean granted,
                                       @RequestParam(value = "channel", required = false) String channel);
}
