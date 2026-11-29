package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.PaymentServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.PaymentDto;
import eu.isygoit.dto.data.PaymentMinDto;
import eu.isygoit.exception.handler.StudioExceptionHandler;
import eu.isygoit.mapper.PaymentMapper;
import eu.isygoit.mapper.PaymentMinMapper;
import eu.isygoit.model.Payment;
import eu.isygoit.service.impl.PaymentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Payment", description = "Endpoints for managing payments")
@RestController
@RequestMapping(path = "/api/v1/private/payment")
@InjectMapperAndService(handler = StudioExceptionHandler.class,
        mapper = PaymentMapper.class,
        minMapper = PaymentMinMapper.class,
        service = PaymentService.class)
public class PaymentController
        extends MappedCrudTenantController<Long, Payment, PaymentMinDto, PaymentDto, PaymentService>
        implements PaymentServiceApi {
}