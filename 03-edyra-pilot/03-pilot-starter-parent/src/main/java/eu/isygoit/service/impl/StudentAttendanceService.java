package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.StudentAttendance;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.StudentAttendanceRepository;
import eu.isygoit.service.IStudentAttendanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = StudentAttendanceRepository.class)
public class StudentAttendanceService
        extends CodeAssignableTenantService<Long, StudentAttendance, StudentAttendanceRepository>
        implements IStudentAttendanceService {

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(StudentAttendance.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("ATT")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}
