package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.exception.BadRequestException;
import eu.isygoit.model.AdmissionProspectActivity;
import eu.isygoit.repository.AdmissionProspectActivityRepository;
import eu.isygoit.repository.AdmissionProspectGroupRepository;
import eu.isygoit.repository.AdmissionProspectRepository;
import eu.isygoit.service.IAdmissionProspectActivityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Interactions logged on a prospect or on a group (call, e-mail, meeting, campus visit...). An activity belongs to
 * exactly one of them, which cannot be changed afterwards.
 */
@Slf4j
@Service
@Transactional
@InjectRepository(value = AdmissionProspectActivityRepository.class)
public class AdmissionProspectActivityService
        extends CrudTenantService<Long, AdmissionProspectActivity, AdmissionProspectActivityRepository>
        implements IAdmissionProspectActivityService {

    @Autowired
    private AdmissionProspectRepository prospectRepository;
    @Autowired
    private AdmissionProspectGroupRepository groupRepository;

    @Override
    @Transactional
    public AdmissionProspectActivity create(String tenant, AdmissionProspectActivity activity) {
        if ((activity.getProspectId() == null) == (activity.getGroupId() == null)) {
            throw new BadRequestException("An activity belongs to exactly one prospect or one group");
        }
        if (activity.getActivityType() == null) {
            throw new BadRequestException("The type of an activity is required");
        }
        if (activity.getProspectId() != null
                && prospectRepository.findByIdAndTenantIgnoreCase(activity.getProspectId(), tenant).isEmpty()) {
            throw new BadRequestException("The prospect " + activity.getProspectId() + " does not exist");
        }
        if (activity.getGroupId() != null
                && groupRepository.findByIdAndTenantIgnoreCase(activity.getGroupId(), tenant).isEmpty()) {
            throw new BadRequestException("The prospect group " + activity.getGroupId() + " does not exist");
        }
        if (activity.getOccurredAt() == null) {
            activity.setOccurredAt(LocalDateTime.now());
        }
        return super.create(tenant, activity);
    }

    @Override
    @Transactional
    public AdmissionProspectActivity update(String tenant, AdmissionProspectActivity activity) {
        // The owner of an activity is fixed at creation.
        findById(tenant, activity.getId()).ifPresent(existing -> {
            activity.setProspectId(existing.getProspectId());
            activity.setGroupId(existing.getGroupId());
        });
        return super.update(tenant, activity);
    }

    @Override
    public List<AdmissionProspectActivity> forProspect(String tenant, Long prospectId) {
        return repository().findByProspectIdAndTenantIgnoreCaseOrderByOccurredAtDesc(prospectId, tenant);
    }
}
