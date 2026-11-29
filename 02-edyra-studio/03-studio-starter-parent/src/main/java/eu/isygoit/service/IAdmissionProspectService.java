package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.dto.data.AdmissionProspectStatsDto;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.enums.IEnumProspectConsentType;
import eu.isygoit.enums.IEnumProspectLostReason;
import eu.isygoit.model.AdmissionProspect;

/**
 * Admission pipeline of the prospects. The stage, the status and the consent snapshot are moved by the methods
 * below only (a plain update keeps them as they are); the author of each change is the authenticated user.
 */
public interface IAdmissionProspectService extends ICrudTenantServiceOperations<Long, AdmissionProspect> {

    /**
     * Move an open prospect forward to a later stage and append the history row.
     */
    AdmissionProspect changeStage(String tenant, Long prospectId, IEnumAdmissionStage.Types newStage, String reason);

    /**
     * Close an open prospect as lost: reason mandatory, {@code lostDate} stamped, history row appended.
     */
    AdmissionProspect markAsLost(String tenant, Long prospectId, IEnumProspectLostReason.Types reason, String comment);

    /**
     * Convert a prospect whose application is filed: create the student and its enrollment (status application) from
     * the data the prospect holds (name, gender, date of birth, contact, intended level) in the school year of the
     * intake or the open one, then close the prospect as converted and keep the link to both. A student with the same
     * name and date of birth, and a live enrollment of the same school year, are reused instead of duplicated. All or
     * nothing. A prospect is also closed as converted by itself when an enrollment is created directly for the same
     * person.
     */
    AdmissionProspect convertToStudent(String tenant, Long prospectId);

    /**
     * Append a consent event; for the data-processing consent also refreshes the snapshot of the prospect, and a
     * withdrawal erases the contact details.
     */
    AdmissionProspect recordConsent(String tenant, Long prospectId, IEnumProspectConsentType.Types type,
                                    boolean granted, String channel);

    /**
     * Counters of the pipeline of the tenant.
     */
    AdmissionProspectStatsDto stats(String tenant);
}
