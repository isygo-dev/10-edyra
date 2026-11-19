package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.StudentTransportAssignment;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.StudentTransportAssignmentRepository;
import eu.isygoit.service.IStudentTransportAssignmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = StudentTransportAssignmentRepository.class)
public class StudentTransportAssignmentService
        extends CodeAssignableTenantService<Long, StudentTransportAssignment, StudentTransportAssignmentRepository>
        implements IStudentTransportAssignmentService {

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(StudentTransportAssignment.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("TRA")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}
