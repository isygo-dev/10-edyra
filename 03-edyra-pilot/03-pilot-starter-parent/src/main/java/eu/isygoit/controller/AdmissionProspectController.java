package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.AdmissionProspectServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.AdmissionProspectDetailDto;
import eu.isygoit.dto.data.AdmissionProspectDto;
import eu.isygoit.dto.data.AdmissionProspectMinDto;
import eu.isygoit.dto.data.AdmissionProspectStatsDto;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.enums.IEnumProspectConsentType;
import eu.isygoit.enums.IEnumProspectLostReason;
import eu.isygoit.exception.ObjectNotFoundException;
import eu.isygoit.exception.handler.PilotExceptionHandler;
import eu.isygoit.mapper.AdmissionProspectActivityMapper;
import eu.isygoit.mapper.AdmissionProspectConsentEventMapper;
import eu.isygoit.mapper.AdmissionProspectGroupMinMapper;
import eu.isygoit.mapper.AdmissionProspectMapper;
import eu.isygoit.mapper.AdmissionProspectMinMapper;
import eu.isygoit.mapper.AdmissionProspectStageHistoryMapper;
import eu.isygoit.model.AdmissionProspect;
import eu.isygoit.repository.AdmissionProspectGroupRepository;
import eu.isygoit.service.IAdmissionProspectActivityService;
import eu.isygoit.service.IAdmissionProspectConsentEventService;
import eu.isygoit.service.IAdmissionProspectStageHistoryService;
import eu.isygoit.service.impl.AdmissionProspectService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "AdmissionProspect", description = "Endpoints for managing admission prospects")
@RestController
@RequestMapping(path = "/api/v1/private/admission-prospect")
@InjectMapperAndService(handler = PilotExceptionHandler.class,
        mapper = AdmissionProspectMapper.class,
        minMapper = AdmissionProspectMinMapper.class,
        service = AdmissionProspectService.class)
public class AdmissionProspectController
        extends MappedCrudTenantController<Long, AdmissionProspect, AdmissionProspectMinDto,
        AdmissionProspectDto, AdmissionProspectService>
        implements AdmissionProspectServiceApi {

    @Autowired
    private IAdmissionProspectStageHistoryService stageHistoryService;
    @Autowired
    private IAdmissionProspectActivityService activityService;
    @Autowired
    private IAdmissionProspectConsentEventService consentEventService;
    @Autowired
    private AdmissionProspectGroupRepository groupRepository;
    @Autowired
    private AdmissionProspectStageHistoryMapper stageHistoryMapper;
    @Autowired
    private AdmissionProspectActivityMapper activityMapper;
    @Autowired
    private AdmissionProspectConsentEventMapper consentEventMapper;
    @Autowired
    private AdmissionProspectGroupMinMapper groupMinMapper;

    @Override
    public AdmissionProspectDetailDto detail(Long id) {
        String tenant = tenant();
        AdmissionProspect prospect = crudService().findById(tenant, id)
                .orElseThrow(() -> new ObjectNotFoundException("with id: " + id));
        return AdmissionProspectDetailDto.builder()
                .prospect(mapper().entityToDto(prospect))
                .group(prospect.getGroupId() == null ? null
                        : groupRepository.findByIdAndTenantIgnoreCase(prospect.getGroupId(), tenant)
                        .map(groupMinMapper::entityToDto).orElse(null))
                .stageHistory(stageHistoryMapper.listEntityToDto(stageHistoryService.historyFor(tenant, id)))
                .activities(activityMapper.listEntityToDto(activityService.forProspect(tenant, id)))
                .consentEvents(consentEventMapper.listEntityToDto(consentEventService.trailFor(tenant, id)))
                .build();
    }

    @Override
    public AdmissionProspectStatsDto stats() {
        return crudService().stats(tenant());
    }

    @Override
    public AdmissionProspectDto changeStage(Long id, IEnumAdmissionStage.Types stage, String reason) {
        return mapper().entityToDto(crudService().changeStage(tenant(), id, stage, reason));
    }

    @Override
    public AdmissionProspectDto markAsLost(Long id, IEnumProspectLostReason.Types reason, String comment) {
        return mapper().entityToDto(crudService().markAsLost(tenant(), id, reason, comment));
    }

    @Override
    public AdmissionProspectDto convertToStudent(Long id) {
        return mapper().entityToDto(crudService().convertToStudent(tenant(), id));
    }

    @Override
    public AdmissionProspectDto recordConsent(Long id, IEnumProspectConsentType.Types type, boolean granted,
                                              String channel) {
        return mapper().entityToDto(crudService().recordConsent(tenant(), id, type, granted, channel));
    }

    private String tenant() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        if (tenant == null || tenant.isBlank()) {
            throw new IllegalStateException("Authenticated request does not contain a tenant");
        }
        return tenant;
    }
}
