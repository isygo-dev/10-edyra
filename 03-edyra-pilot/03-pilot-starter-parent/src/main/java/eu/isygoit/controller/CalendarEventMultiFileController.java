package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.CalendarEventMultiFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedMultiFileTenatController;
import eu.isygoit.dto.data.CalendarEventDto;
import eu.isygoit.dto.data.CalendarEventLinkedFileDto;
import eu.isygoit.dto.data.CalendarEventMinDto;
import eu.isygoit.mapper.EntityMapper;
import eu.isygoit.mapper.CalendarEventLinkedFileMapper;
import eu.isygoit.mapper.CalendarEventMapper;
import eu.isygoit.mapper.CalendarEventMinMapper;
import eu.isygoit.model.CalendarEvent;
import eu.isygoit.service.impl.CalendarEventMultiFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * The type CalendarEvent multi file controller.
 */

@InjectMapper(mapper = CalendarEventMapper.class, minMapper = CalendarEventMinMapper.class)
@InjectService(CalendarEventMultiFileService.class)
@RestController
@RequestMapping("/api/v1/private/calendar-event")
public class CalendarEventMultiFileController extends MappedMultiFileTenatController<Long, CalendarEvent, CalendarEventLinkedFileDto,
        CalendarEventMinDto, CalendarEventDto, CalendarEventMultiFileService>
        implements CalendarEventMultiFileServiceApi {

    @Autowired
    private CalendarEventLinkedFileMapper CalendarEventLinkedFileMapper;

    @Override
    public EntityMapper linkedFileMapper() {
        return CalendarEventLinkedFileMapper;
    }
}
