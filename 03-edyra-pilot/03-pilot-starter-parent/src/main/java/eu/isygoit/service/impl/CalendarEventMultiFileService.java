package eu.isygoit.service.impl;

import eu.isygoit.annotation.*;
import eu.isygoit.com.rest.service.tenancy.MultiFileTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.CalendarEvent;
import eu.isygoit.model.CalendarEventLinkedFile;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.dms.DmsLinkedFileFeignService;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.CalendarEventLinkedFileRepository;
import eu.isygoit.repository.CalendarEventRepository;
import eu.isygoit.service.ICalendarEventMultiFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectDmsLinkedFileService(value = DmsLinkedFileFeignService.class)
@InjectRepository(value = CalendarEventRepository.class)
@InjectLinkedFileRepository(value = CalendarEventLinkedFileRepository.class)
public class CalendarEventMultiFileService
        extends MultiFileTenantService<Long, CalendarEvent, CalendarEventLinkedFile, CalendarEventRepository, CalendarEventLinkedFileRepository>
        implements ICalendarEventMultiFileService {


    @Override
    protected String getUploadDirectory() {
        return "/CalendarEvent/files";
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.DEFAULT_TENANT_NAME)
                .entity(CalendarEventLinkedFile.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("EVTLF")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}
