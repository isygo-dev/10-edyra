package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.RetentionPolicyServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.RetentionPolicyDto;
import eu.isygoit.dto.data.RetentionPolicyMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.RetentionPolicyMapper;
import eu.isygoit.mapper.RetentionPolicyMinMapper;
import eu.isygoit.model.RetentionPolicy;
import eu.isygoit.service.impl.RetentionPolicyService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "RetentionPolicy", description = "Endpoints for managing retention policies")
@RestController
@RequestMapping(path = "/api/v1/private/retention-policy")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = RetentionPolicyMapper.class,
        minMapper = RetentionPolicyMinMapper.class,
        service = RetentionPolicyService.class)
public class RetentionPolicyController
        extends MappedCrudTenantController<Long, RetentionPolicy, RetentionPolicyMinDto, RetentionPolicyDto, RetentionPolicyService>
        implements RetentionPolicyServiceApi {
}