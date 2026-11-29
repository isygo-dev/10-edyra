package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.CanteenReservationServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.CanteenReservationDto;
import eu.isygoit.dto.data.CanteenReservationMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.CanteenReservationMapper;
import eu.isygoit.mapper.CanteenReservationMinMapper;
import eu.isygoit.model.CanteenReservation;
import eu.isygoit.service.impl.CanteenReservationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Canteen reservation", description = "Endpoints for managing canteen reservations")
@RestController
@RequestMapping(path = "/api/v1/private/canteen-reservation")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = CanteenReservationMapper.class,
        minMapper = CanteenReservationMinMapper.class,
        service = CanteenReservationService.class)
public class CanteenReservationController
        extends MappedCrudTenantController<Long, CanteenReservation, CanteenReservationMinDto,
        CanteenReservationDto, CanteenReservationService>
        implements CanteenReservationServiceApi {
}
