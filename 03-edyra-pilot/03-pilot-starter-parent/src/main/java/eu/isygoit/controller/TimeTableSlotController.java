package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.TimeTableSlotServiceApi;
import eu.isygoit.com.rest.controller.impl.MappedCrudController;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.TimetableSlotDto;
import eu.isygoit.dto.data.TimetableSlotMinDto;
import eu.isygoit.exception.handler.KmsExceptionHandler;
import eu.isygoit.mapper.TimeTableSlotMapper;
import eu.isygoit.mapper.TimeTableSlotMinMapper;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.service.impl.TimeTableSlotService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "TimeTableSlot", description = "Endpoints for managing timetable slots")
@RestController
@RequestMapping(path = "/api/v1/private/timetable-slot")
@InjectMapperAndService(handler = KmsExceptionHandler.class,
        mapper = TimeTableSlotMapper.class,
        minMapper = TimeTableSlotMinMapper.class,
        service = TimeTableSlotService.class)
public class TimeTableSlotController
        extends MappedCrudController<Long, TimeTableSlot, TimetableSlotMinDto, TimetableSlotDto, TimeTableSlotService>
        implements TimeTableSlotServiceApi {
}