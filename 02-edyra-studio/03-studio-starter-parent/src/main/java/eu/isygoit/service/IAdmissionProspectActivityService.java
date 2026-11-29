package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.model.AdmissionProspectActivity;

import java.util.List;

public interface IAdmissionProspectActivityService
        extends ICrudTenantServiceOperations<Long, AdmissionProspectActivity> {

    /**
     * Activities logged on a prospect, most recent first.
     */
    List<AdmissionProspectActivity> forProspect(String tenant, Long prospectId);
}
