package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.TimeTableServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.TimetableDto;
import eu.isygoit.dto.data.TimetableMinDto;
import eu.isygoit.exception.handler.PilotExceptionHandler;
import eu.isygoit.mapper.TimeTableMapper;
import eu.isygoit.mapper.TimetableMinMapper;
import eu.isygoit.model.TimeTable;
import eu.isygoit.service.impl.TimeTableService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "TimeTable", description = "Endpoints for managing timetables")
@RestController
@RequestMapping(path = "/api/v1/private/timetable")
@InjectMapperAndService(handler = PilotExceptionHandler.class,
        mapper = TimeTableMapper.class,
        minMapper = TimetableMinMapper.class,
        service = TimeTableService.class)
public class TimeTableController
        extends MappedCrudTenantController<Long, TimeTable, TimetableMinDto, TimetableDto, TimeTableService>
        implements TimeTableServiceApi {
}