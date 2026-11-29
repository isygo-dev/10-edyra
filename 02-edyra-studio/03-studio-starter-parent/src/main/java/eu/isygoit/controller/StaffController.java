package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.StaffServiceApi;
import eu.isygoit.com.rest.controller.constants.CtrlConstants;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.AnnexDto;
import eu.isygoit.dto.data.StaffDto;
import eu.isygoit.dto.data.StaffMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.StaffMapper;
import eu.isygoit.mapper.StaffMinMapper;
import eu.isygoit.model.Staff;
import eu.isygoit.service.impl.StaffService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CRUD controller for {@link Staff}.
 * <p>
 * Mirrors {@link InstitutionController} for consistency across the studio domain.
 */
@Slf4j
@Validated
@Tag(name = "Staff", description = "Endpoints for managing staff members")
@RestController
@RequestMapping(path = "/api/v1/private/staff")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = StaffMapper.class,
        minMapper = StaffMinMapper.class,
        service = StaffService.class)
public class StaffController
        extends MappedCrudTenantController<Long, Staff, StaffMinDto, StaffDto, StaffService>
        implements StaffServiceApi {

    @Override
    public ResponseEntity<List<StaffMinDto>> findAllTeacherList(boolean notLinked) {
        log.info("Fetching all staff teacher members (not linked: {})", notLinked);
        try {
            String senderTenant = requestContextService().getCurrentContext().getSenderTenant();
            List<StaffMinDto> list = minDtoMapper().listEntityToDto(crudService().findAllTeacherList(senderTenant, notLinked));
            if (!CollectionUtils.isEmpty(list)) {
                return new ResponseEntity<>(list, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
        } catch (Throwable e) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, e);
            return getBackExceptionResponse(e);
        }
    }
}