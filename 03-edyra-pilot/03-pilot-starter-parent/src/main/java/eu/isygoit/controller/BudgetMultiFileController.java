package eu.isygoit.controller;

import eu.isygoit.annotation.InjectMapper;
import eu.isygoit.annotation.InjectService;
import eu.isygoit.api.BudgetMultiFileServiceApi;
import eu.isygoit.com.rest.controller.impl.tenancy.MappedMultiFileTenatController;
import eu.isygoit.dto.data.BudgetDto;
import eu.isygoit.dto.data.BudgetLinkedFileDto;
import eu.isygoit.dto.data.BudgetMinDto;
import eu.isygoit.mapper.BudgetLinkedFileMapper;
import eu.isygoit.mapper.BudgetMapper;
import eu.isygoit.mapper.BudgetMinMapper;
import eu.isygoit.mapper.EntityMapper;
import eu.isygoit.model.Budget;
import eu.isygoit.service.impl.BudgetMultiFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = "http://localhost:8081")
@InjectMapper(mapper = BudgetMapper.class, minMapper = BudgetMinMapper.class)
@InjectService(BudgetMultiFileService.class)
@RestController
@RequestMapping("/api/v1/private/budget")
public class BudgetMultiFileController
        extends MappedMultiFileTenatController<Long, Budget, BudgetLinkedFileDto,
        BudgetMinDto, BudgetDto, BudgetMultiFileService>
        implements BudgetMultiFileServiceApi {

    @Autowired
    private BudgetLinkedFileMapper budgetLinkedFileMapper;

    @Override
    public EntityMapper linkedFileMapper() {
        return budgetLinkedFileMapper;
    }
}