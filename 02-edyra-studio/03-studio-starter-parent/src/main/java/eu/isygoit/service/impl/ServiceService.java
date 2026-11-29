package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.ServiceRepository;
import eu.isygoit.service.IServiceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * CRUD service implementation for {@link eu.isygoit.model.Service}.
 * <p>Mirrors {@link StudentService} for consistency across the studio domain.
 * <p>Uses the fully-qualified entity name to avoid a clash with
 * {@link org.springframework.stereotype.Service}.
 */
@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = ServiceRepository.class)
public class ServiceService
        extends CodeAssignableTenantService<Long, eu.isygoit.model.Service, ServiceRepository>
        implements IServiceService {

    /**
     * The service code is always server-assigned: a code sent with a new
     * service is dropped, so the generator always runs.
     */
    @Override
    @Transactional
    public eu.isygoit.model.Service create(String tenant, eu.isygoit.model.Service service) {
        service.setCode(null);
        return super.create(tenant, service);
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(eu.isygoit.model.Service.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("SRVC")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}