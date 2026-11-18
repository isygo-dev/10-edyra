package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.enums.IEnumProspectConsentType;
import eu.isygoit.model.AdmissionProspectConsentEvent;

import java.util.List;

public interface IAdmissionProspectConsentEventService
        extends ICrudTenantServiceOperations<Long, AdmissionProspectConsentEvent> {

    /**
     * Append a consent grant/withdrawal event.
     */
    AdmissionProspectConsentEvent recordConsent(String tenant, Long prospectId,
                                                IEnumProspectConsentType.Types consentType,
                                                boolean granted, String channel, String sourceIp);

    /**
     * Full consent trail of a prospect, most recent first.
     */
    List<AdmissionProspectConsentEvent> trailFor(String tenant, Long prospectId);
}
