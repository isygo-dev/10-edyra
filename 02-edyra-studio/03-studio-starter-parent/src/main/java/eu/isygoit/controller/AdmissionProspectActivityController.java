package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.AdmissionProspectActivityServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.AdmissionProspectActivityDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.AdmissionProspectActivityMapper;
import eu.isygoit.model.AdmissionProspectActivity;
import eu.isygoit.service.impl.AdmissionProspectActivityService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "AdmissionProspectActivity", description = "Endpoints for managing the activities logged on a prospect")
@RestController
@RequestMapping(path = "/api/v1/private/admission-prospect-activity")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = AdmissionProspectActivityMapper.class,
        minMapper = AdmissionProspectActivityMapper.class,
        service = AdmissionProspectActivityService.class)
public class AdmissionProspectActivityController
        extends MappedCrudTenantController<Long, AdmissionProspectActivity, AdmissionProspectActivityDto,
        AdmissionProspectActivityDto, AdmissionProspectActivityService>
        implements AdmissionProspectActivityServiceApi {
}
