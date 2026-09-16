package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectLinkedFileRepository;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.MultiFileTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.BudgetLineItem;
import eu.isygoit.model.BudgetLineLinkedFile;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyService;
import eu.isygoit.repository.BudgetLineItemRepository;
import eu.isygoit.repository.BudgetLineLinkedFileRepository;
import eu.isygoit.service.IBudgetLineMultiFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyService.class)
@InjectRepository(value = BudgetLineItemRepository.class)
@InjectLinkedFileRepository(value = BudgetLineLinkedFileRepository.class)
public class BudgetLineMultiFileService
        extends MultiFileTenantService<Long, BudgetLineItem, BudgetLineLinkedFile, BudgetLineItemRepository, BudgetLineLinkedFileRepository>
        implements IBudgetLineMultiFileService {


    @Override
    protected String getUploadDirectory() {
        return "/BudgetLine/files";
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.DEFAULT_TENANT_NAME)
                .entity(BudgetLineLinkedFile.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("BLF")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}
