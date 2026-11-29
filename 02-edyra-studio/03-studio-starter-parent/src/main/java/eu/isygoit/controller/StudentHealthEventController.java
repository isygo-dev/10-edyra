package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.StudentHealthEventServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.StudentHealthEventDto;
import eu.isygoit.dto.data.StudentHealthEventMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.StudentHealthEventMapper;
import eu.isygoit.mapper.StudentHealthEventMinMapper;
import eu.isygoit.model.StudentHealthEvent;
import eu.isygoit.service.impl.StudentHealthEventService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Student health event", description = "Endpoints for minimal operational health records")
@RestController
@RequestMapping(path = "/api/v1/private/student-health-event")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = StudentHealthEventMapper.class,
        minMapper = StudentHealthEventMinMapper.class,
        service = StudentHealthEventService.class)
public class StudentHealthEventController
        extends MappedCrudTenantController<Long, StudentHealthEvent, StudentHealthEventMinDto,
        StudentHealthEventDto, StudentHealthEventService>
        implements StudentHealthEventServiceApi {
}
