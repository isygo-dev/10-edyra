package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectLinkedFileRepository;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.MultiFileTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.BudgetAllocation;
import eu.isygoit.model.BudgetAllocationLinkedFile;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyService;
import eu.isygoit.repository.BudgetAllocationLinkedFileRepository;
import eu.isygoit.repository.BudgetAllocationRepository;
import eu.isygoit.service.IBudgetAllocationMultiFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyService.class)
@InjectRepository(value = BudgetAllocationRepository.class)
@InjectLinkedFileRepository(value = BudgetAllocationLinkedFileRepository.class)
public class BudgetAllocationMultiFileService
        extends MultiFileTenantService<Long, BudgetAllocation, BudgetAllocationLinkedFile, BudgetAllocationRepository, BudgetAllocationLinkedFileRepository>
        implements IBudgetAllocationMultiFileService {


    @Override
    protected String getUploadDirectory() {
        return "/BudgetAllocation/files";
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.DEFAULT_TENANT_NAME)
                .entity(BudgetAllocationLinkedFile.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("BDA")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}
