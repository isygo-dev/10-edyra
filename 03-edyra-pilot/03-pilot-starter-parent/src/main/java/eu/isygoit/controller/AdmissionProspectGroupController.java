package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.AdmissionProspectGroupServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.AdmissionGroupBulkResultDto;
import eu.isygoit.dto.data.AdmissionGroupBulkStageResultDto;
import eu.isygoit.dto.data.AdmissionGroupMemberLineDto;
import eu.isygoit.dto.data.AdmissionProspectGroupDetailDto;
import eu.isygoit.dto.data.AdmissionProspectGroupDto;
import eu.isygoit.dto.data.AdmissionProspectGroupMinDto;
import eu.isygoit.enums.IEnumAdmissionStage;
import eu.isygoit.enums.IEnumGroupStatus;
import eu.isygoit.enums.IEnumProspectLostReason;
import eu.isygoit.enums.IEnumProspectStatus;
import eu.isygoit.exception.ObjectNotFoundException;
import eu.isygoit.exception.handler.PilotExceptionHandler;
import eu.isygoit.mapper.AdmissionProspectActivityMapper;
import eu.isygoit.mapper.AdmissionProspectGroupMapper;
import eu.isygoit.mapper.AdmissionProspectGroupMinMapper;
import eu.isygoit.mapper.AdmissionProspectMinMapper;
import eu.isygoit.model.AdmissionProspect;
import eu.isygoit.model.AdmissionProspectGroup;
import eu.isygoit.service.impl.AdmissionProspectGroupService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Validated
@Tag(name = "AdmissionProspectGroup", description = "Endpoints for managing groups of admission prospects")
@RestController
@RequestMapping(path = "/api/v1/private/admission-prospect-group")
@InjectMapperAndService(handler = PilotExceptionHandler.class,
        mapper = AdmissionProspectGroupMapper.class,
        minMapper = AdmissionProspectGroupMinMapper.class,
        service = AdmissionProspectGroupService.class)
public class AdmissionProspectGroupController
        extends MappedCrudTenantController<Long, AdmissionProspectGroup,
        AdmissionProspectGroupMinDto, AdmissionProspectGroupDto, AdmissionProspectGroupService>
        implements AdmissionProspectGroupServiceApi {

    @Autowired
    private AdmissionProspectMinMapper prospectMinMapper;
    @Autowired
    private AdmissionProspectActivityMapper activityMapper;

    @Override
    public AdmissionProspectGroupDetailDto detail(Long id) {
        String tenant = tenant();
        AdmissionProspectGroup group = crudService().findById(tenant, id)
                .orElseThrow(() -> new ObjectNotFoundException("with id: " + id));
        List<AdmissionProspect> members = crudService().members(tenant, id);
        Map<IEnumAdmissionStage.Types, Long> openByStage = new EnumMap<>(IEnumAdmissionStage.Types.class);
        for (IEnumAdmissionStage.Types stage : IEnumAdmissionStage.Types.values()) {
            openByStage.put(stage, members.stream()
                    .filter(member -> member.getStatus() == IEnumProspectStatus.Types.OPEN
                            && member.getCurrentStage() == stage)
                    .count());
        }
        return AdmissionProspectGroupDetailDto.builder()
                .group(mapper().entityToDto(group))
                .members(prospectMinMapper.listEntityToDto(members))
                .activities(activityMapper.listEntityToDto(crudService().activities(tenant, id)))
                .openMembersByStage(openByStage)
                .membersWithoutConsent(members.stream()
                        .filter(member -> !Boolean.TRUE.equals(member.getContactConsent())).count())
                .build();
    }

    @Override
    public AdmissionGroupBulkResultDto addMembers(Long id, List<AdmissionGroupMemberLineDto> lines) {
        return crudService().addMembers(tenant(), id, lines);
    }

    @Override
    public AdmissionGroupBulkStageResultDto advanceMembers(Long id, IEnumAdmissionStage.Types stage, String reason) {
        return crudService().advanceMembers(tenant(), id, stage, reason);
    }

    @Override
    public AdmissionProspectGroupDto close(Long id, IEnumGroupStatus.Types status,
                                           IEnumProspectLostReason.Types reason, String comment) {
        return mapper().entityToDto(crudService().close(tenant(), id, status, reason, comment));
    }

    private String tenant() {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        if (tenant == null || tenant.isBlank()) {
            throw new IllegalStateException("Authenticated request does not contain a tenant");
        }
        return tenant;
    }
}
