package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.SettingsServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.SettingsMapper;
import eu.isygoit.model.Settings;
import eu.isygoit.service.impl.SettingsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * The type School Level controller.
 */
@Slf4j
@Validated
@Tag(name = "Settings", description = "Endpoints for managing settings")
@RestController
@RequestMapping(path = "/api/v1/private/settings")
@InjectMapperAndService(handler = StudioExceptionHandler.class, mapper = SettingsMapper.class, minMapper = SettingsMapper.class, service = SettingsService.class)
public class SettingsController extends MappedCrudTenantController<Long, Settings, SettingsDto, SettingsDto, SettingsService>
        implements SettingsServiceApi {

}
