package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Department;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.DepartmentRepository;
import eu.isygoit.service.IDepartmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * CRUD service implementation for {@link Department}.
 * <p>Mirrors {@link StudentService} for consistency across the studio domain.
 */
@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = DepartmentRepository.class)
public class DepartmentService
        extends CodeAssignableTenantService<Long, Department, DepartmentRepository>
        implements IDepartmentService {

    /**
     * The department code is always server-assigned: a code sent with a new
     * department is dropped, so the generator always runs.
     */
    @Override
    @Transactional
    public Department create(String tenant, Department department) {
        department.setCode(null);
        return super.create(tenant, department);
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(Department.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("DEPT")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}