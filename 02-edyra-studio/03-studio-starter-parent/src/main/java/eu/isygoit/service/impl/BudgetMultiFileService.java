package eu.isygoit.service.impl;

import eu.isygoit.annotation.*;
import eu.isygoit.com.rest.service.tenancy.MultiFileTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Budget;
import eu.isygoit.model.BudgetLinkedFile;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.dms.DmsLinkedFileFeignService;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.BudgetLinkedFileRepository;
import eu.isygoit.repository.BudgetRepository;
import eu.isygoit.service.IBudgetMultiFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectDmsLinkedFileService(value = DmsLinkedFileFeignService.class)
@InjectRepository(value = BudgetRepository.class)
@InjectLinkedFileRepository(value = BudgetLinkedFileRepository.class)
public class BudgetMultiFileService
        extends MultiFileTenantService<Long, Budget, BudgetLinkedFile, BudgetRepository, BudgetLinkedFileRepository>
        implements IBudgetMultiFileService {


    @Override
    protected String getUploadDirectory() {
        return "/Budget/files";
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.DEFAULT_TENANT_NAME)
                .entity(BudgetLinkedFile.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("BDGLF")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}
