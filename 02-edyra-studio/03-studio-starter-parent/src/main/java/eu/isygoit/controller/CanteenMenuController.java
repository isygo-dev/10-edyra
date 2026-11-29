package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.CanteenMenuServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.CanteenMenuDto;
import eu.isygoit.dto.data.CanteenMenuMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.CanteenMenuMapper;
import eu.isygoit.mapper.CanteenMenuMinMapper;
import eu.isygoit.model.CanteenMenu;
import eu.isygoit.service.impl.CanteenMenuService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Validated
@Tag(name = "Canteen menu", description = "Endpoints for managing canteen menus")
@RestController
@RequestMapping(path = "/api/v1/private/canteen-menu")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = CanteenMenuMapper.class,
        minMapper = CanteenMenuMinMapper.class,
        service = CanteenMenuService.class)
public class CanteenMenuController extends MappedCrudTenantController<Long, CanteenMenu, CanteenMenuMinDto,
        CanteenMenuDto, CanteenMenuService> implements CanteenMenuServiceApi {

    @Override
    public ResponseEntity<List<CanteenMenuMinDto>> findByWeek(LocalDate date) {
        List<CanteenMenu> menus = crudService().findByWeek(date);
        List<CanteenMenuMinDto> result = menus.stream()
                .map(minDtoMapper()::entityToDto)
                .toList();
        return ResponseEntity.ok(result);
    }
}
