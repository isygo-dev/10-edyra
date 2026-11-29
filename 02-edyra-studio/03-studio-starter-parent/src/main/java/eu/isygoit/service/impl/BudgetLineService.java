package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.config.JwtProperties;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.BudgetLineItem;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.BudgetLineItemRepository;
import eu.isygoit.service.IBudgetLineService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = BudgetLineItemRepository.class)
public class BudgetLineService
        extends CodeAssignableTenantService<Long, BudgetLineItem, BudgetLineItemRepository>
        implements IBudgetLineService {

    private final JwtProperties jwtProperties;

    public BudgetLineService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(BudgetLineItem.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("BDGL")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}