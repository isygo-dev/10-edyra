package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.BudgetLineMultiFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedMultiFileTenatController;
import eu.isygoit.dto.data.BudgetLineItemDto;
import eu.isygoit.dto.data.BudgetLineItemMinDto;
import eu.isygoit.dto.data.BudgetLineLinkedFileDto;
import eu.isygoit.mapper.BudgetLineItemMinMapper;
import eu.isygoit.mapper.BudgetLineLinkedFileMapper;
import eu.isygoit.mapper.BudgetLineMapper;
import eu.isygoit.mapper.EntityMapper;
import eu.isygoit.model.BudgetLineItem;
import eu.isygoit.service.impl.BudgetLineMultiFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = BudgetLineMapper.class, minMapper = BudgetLineItemMinMapper.class)
@InjectService(BudgetLineMultiFileService.class)
@RestController
@RequestMapping("/api/v1/private/budget-line")
public class BudgetLineMultiFileController
        extends MappedMultiFileTenatController<Long, BudgetLineItem, BudgetLineLinkedFileDto,
        BudgetLineItemMinDto, BudgetLineItemDto, BudgetLineMultiFileService>
        implements BudgetLineMultiFileServiceApi {

    @Autowired
    private BudgetLineLinkedFileMapper budgetLineLinkedFileMapper;

    @Override
    public EntityMapper linkedFileMapper() {
        return budgetLineLinkedFileMapper;
    }
}