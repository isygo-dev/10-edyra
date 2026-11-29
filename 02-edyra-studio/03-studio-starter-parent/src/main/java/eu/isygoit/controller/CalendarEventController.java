package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.CalendarEventServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.dto.data.CalendarEventMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.CalendarEventMapper;
import eu.isygoit.mapper.CalendarEventMinMapper;
import eu.isygoit.model.CalendarEvent;
import eu.isygoit.service.impl.CalendarEventService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "CalendarEvent", description = "Endpoints for managing calendar events")
@RestController
@RequestMapping(path = "/api/v1/private/calendar-event")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = CalendarEventMapper.class,
        minMapper = CalendarEventMinMapper.class,
        service = CalendarEventService.class)
public class CalendarEventController
        extends MappedCrudTenantController<Long, CalendarEvent, CalendarEventMinDto, CalendarEventDto, CalendarEventService>
        implements CalendarEventServiceApi {
}