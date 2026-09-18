package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.BudgetAllocationMultiFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedMultiFileTenatController;
import eu.isygoit.dto.data.BudgetAllocationDto;
import eu.isygoit.dto.data.BudgetAllocationLinkedFileDto;
import eu.isygoit.dto.data.BudgetAllocationMinDto;
import eu.isygoit.mapper.BudgetAllocationLinkedFileMapper;
import eu.isygoit.mapper.BudgetAllocationMapper;
import eu.isygoit.mapper.BudgetAllocationMinMapper;
import eu.isygoit.mapper.EntityMapper;
import eu.isygoit.model.BudgetAllocation;
import eu.isygoit.service.impl.BudgetAllocationMultiFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = BudgetAllocationMapper.class, minMapper = BudgetAllocationMinMapper.class)
@InjectService(BudgetAllocationMultiFileService.class)
@RestController
@RequestMapping("/api/v1/private/budget-allocation")
public class BudgetAllocationMultiFileController
        extends MappedMultiFileTenatController<Long, BudgetAllocation, BudgetAllocationLinkedFileDto,
        BudgetAllocationMinDto, BudgetAllocationDto, BudgetAllocationMultiFileService>
        implements BudgetAllocationMultiFileServiceApi {

    @Autowired
    private BudgetAllocationLinkedFileMapper budgetAllocationLinkedFileMapper;

    @Override
    public EntityMapper linkedFileMapper() {
        return budgetAllocationLinkedFileMapper;
    }
}