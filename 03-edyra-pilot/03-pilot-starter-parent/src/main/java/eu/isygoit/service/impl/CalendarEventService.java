package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.CalendarEvent;
import eu.isygoit.model.Student;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyService;
import eu.isygoit.repository.CalendarEventRepository;
import eu.isygoit.service.ICalendarEventService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyService.class)
@InjectRepository(value = CalendarEventRepository.class)
public class CalendarEventService
        extends CodeAssignableTenantService<Long, CalendarEvent, CalendarEventRepository>
        implements ICalendarEventService {


    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(Student.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("CEV")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}