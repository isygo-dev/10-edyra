package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.StudentHealthEvent;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.StudentHealthEventRepository;
import eu.isygoit.service.IStudentHealthEventService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectRepository(value = StudentHealthEventRepository.class)
public class StudentHealthEventService
        extends CodeAssignableTenantService<Long, StudentHealthEvent, StudentHealthEventRepository>
        implements IStudentHealthEventService {

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(StudentHealthEvent.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("HLT")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}
