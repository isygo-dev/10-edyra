package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.RoomServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.RoomDto;
import eu.isygoit.dto.data.RoomMinDto;
import eu.isygoit.dto.data.RoomUtilizationReportDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.RoomMapper;
import eu.isygoit.mapper.RoomMinMapper;
import eu.isygoit.model.Room;
import eu.isygoit.service.RoomUtilizationService;
import eu.isygoit.service.impl.RoomService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@Slf4j
@Validated
@Tag(name = "Room", description = "Endpoints for managing rooms")
@RestController
@RequestMapping(path = "/api/v1/private/room")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = RoomMapper.class,
        minMapper = RoomMinMapper.class,
        service = RoomService.class)
public class RoomController
        extends MappedCrudTenantController<Long, Room, RoomMinDto, RoomDto, RoomService>
        implements RoomServiceApi {

    @Autowired
    private RoomUtilizationService utilizationService;

    @Override
    public java.util.List<String> equipment() {
        return crudService().findEquipment(requestContextService().getCurrentContext().getSenderTenant());
    }

    @Override
    @GetMapping("/utilization")
    public RoomUtilizationReportDto utilization(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) eu.isygoit.enums.IEnumRoomType.Types type,
            @RequestParam(required = false) String site) {
        String tenant = requestContextService().getCurrentContext().getSenderTenant();
        if (tenant == null || tenant.isBlank()) {
            throw new IllegalStateException("Authenticated request does not contain a tenant");
        }
        return utilizationService.report(tenant, from, to, type, site);
    }
}