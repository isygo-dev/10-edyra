package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapperAndService;
import eu.isygoit.api.ReceiptServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedCrudTenantController;
import eu.isygoit.dto.data.ReceiptDto;
import eu.isygoit.dto.data.ReceiptMinDto;
import eu.isygoit.exception.handler.PilotExceptionHandler;
import eu.isygoit.mapper.ReceiptMapper;
import eu.isygoit.mapper.ReceiptMinMapper;
import eu.isygoit.model.Receipt;
import eu.isygoit.service.impl.ReceiptService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@Tag(name = "Receipt", description = "Endpoints for managing message receipts")
@RestController
@RequestMapping(path = "/api/v1/private/receipt")
@InjectMapperAndService(handler = PilotExceptionHandler.class,
        mapper = ReceiptMapper.class,
        minMapper = ReceiptMinMapper.class,
        service = ReceiptService.class)
public class ReceiptController
        extends MappedCrudTenantController<Long, Receipt, ReceiptMinDto, ReceiptDto, ReceiptService>
        implements ReceiptServiceApi {
}