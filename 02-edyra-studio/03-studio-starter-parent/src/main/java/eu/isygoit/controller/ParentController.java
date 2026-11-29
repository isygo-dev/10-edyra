package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.ParentServiceApi;
import eu.isygoit.com.rest.controller.ResponseFactory;
import eu.isygoit.com.rest.controller.constants.CtrlConstants;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.dto.data.StudentMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.ParentMapper;
import eu.isygoit.mapper.ParentMinMapper;
import eu.isygoit.mapper.StudentMinMapper;
import eu.isygoit.model.Parent;
import eu.isygoit.service.impl.ParentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CRUD controller for {@link Parent}.
 * <p>
 * Mirrors {@link InstitutionController} for consistency across the studio domain.
 */
@Slf4j
@Validated
@Tag(name = "Parent", description = "Endpoints for managing parents")
@RestController
@RequestMapping(path = "/api/v1/private/parent")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = ParentMapper.class,
        minMapper = ParentMinMapper.class,
        service = ParentService.class)
public class ParentController
        extends MappedCrudTenantController<Long, Parent, ParentMinDto, ParentDto, ParentService>
        implements ParentServiceApi {

    @Autowired
    private StudentMinMapper studentMinMapper;

    /**
     * The students whose family units name this parent as father or mother, for the caller's tenant.
     */
    @Override
    public ResponseEntity<List<StudentMinDto>> getChildren(Long id) {
        try {
            String tenant = requestContextService().getCurrentContext().getSenderTenant();
            List<StudentMinDto> children = crudService().findChildren(tenant, id).stream()
                    .map(studentMinMapper::entityToDto)
                    .toList();
            return ResponseFactory.responseOk(children);
        } catch (Throwable e) {
            log.error(CtrlConstants.ERROR_API_EXCEPTION, e);
            return getBackExceptionResponse(e);
        }
    }
}
