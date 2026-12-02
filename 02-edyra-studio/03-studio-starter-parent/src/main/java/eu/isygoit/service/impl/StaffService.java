package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Staff;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.StaffRepository;
import eu.isygoit.service.IStaffService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CRUD service implementation for {@link Staff}.
 * <p>
 * Mirrors {@link InstitutionService} for consistency across the studio domain.
 */
@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = StaffRepository.class)
public class StaffService
        extends CodeAssignableTenantService<Long, Staff, StaffRepository>
        implements IStaffService {

    @Override
    public List<Staff> findAllTeacherList(String tenant, boolean notLinked) {
        if (notLinked) {
            return repository().findAllTeacherNoltLinked(tenant);
        }
        return repository().findAllTeacher(tenant);
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(Staff.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("STF")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}