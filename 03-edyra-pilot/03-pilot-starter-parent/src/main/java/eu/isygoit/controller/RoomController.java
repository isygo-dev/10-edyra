package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.dto.data.RoomMinDto;
import eu.isygoit.exception.handler.PilotExceptionHandler;
import eu.isygoit.mapper.RoomMapper;
import eu.isygoit.mapper.RoomMinMapper;
import eu.isygoit.model.Room;
import eu.isygoit.service.impl.RoomService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Room", description = "Endpoints for managing rooms")
@RestController
@RequestMapping(path = "/api/v1/private/room")
@InjectMapperAndService(handler = PilotExceptionHandler.class,
        mapper = RoomMapper.class,
        minMapper = RoomMinMapper.class,
        service = RoomService.class)
public class RoomController
        extends MappedCrudTenantController<Long, Room, RoomMinDto, RoomDto, RoomService>
        implements RoomServiceApi {
}