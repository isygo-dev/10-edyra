package eu.isygoit.service;

import eu.isygoit.com.rest.service.tenancy.ICrudTenantServiceOperations;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.model.AdmissionProspectStageHistory;

import java.util.List;

public interface IAdmissionProspectStageHistoryService
        extends ICrudTenantServiceOperations<Long, AdmissionProspectStageHistory> {

    /**
     * Append a transition row. {@code fromStage} is {@code null} for the registration of the prospect.
     */
    AdmissionProspectStageHistory recordTransition(String tenant, Long prospectId,
                                                   IEnumAdmissionStage.Types fromStage,
                                                   IEnumAdmissionStage.Types toStage,
                                                   String changedBy, String reason);

    /**
     * Full history of a prospect, most recent first.
     */
    List<AdmissionProspectStageHistory> historyFor(String tenant, Long prospectId);
}
