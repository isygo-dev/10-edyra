package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.exception.handler.PilotExceptionHandler;
import eu.isygoit.mapper.StaffMapper;
import eu.isygoit.mapper.StaffMinMapper;
import eu.isygoit.model.Staff;
import eu.isygoit.service.impl.StaffService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * CRUD controller for {@link Staff}.
 * <p>
 * Mirrors {@link InstitutionController} for consistency across the pilot domain.
 */
@Slf4j
@Validated
@Tag(name = "Staff", description = "Endpoints for managing staff members")
@RestController
@RequestMapping(path = "/api/v1/private/staff")
@InjectMapperAndService(handler = PilotExceptionHandler.class,
        mapper = StaffMapper.class,
        minMapper = StaffMinMapper.class,
        service = StaffService.class)
public class StaffController
        extends MappedCrudTenantController<Long, Staff, StaffMinDto, StaffDto, StaffService>
        implements StaffServiceApi {
}