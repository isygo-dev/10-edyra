package eu.isygoit.service.impl;

import eu.isygoit.annotation.*;
import eu.isygoit.com.rest.service.tenancy.MultiFileTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.SchoolLevel;
import eu.isygoit.model.SchoolLevelLinkedFile;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.dms.DmsLinkedFileFeignService;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.SchoolLevelLinkedFileRepository;
import eu.isygoit.repository.SchoolLevelRepository;
import eu.isygoit.service.ISchoolLevelMultiFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectDmsLinkedFileService(value = DmsLinkedFileFeignService.class)
@InjectRepository(value = SchoolLevelRepository.class)
@InjectLinkedFileRepository(value = SchoolLevelLinkedFileRepository.class)
public class SchoolLevelMultiFileService
        extends MultiFileTenantService<Long, SchoolLevel, SchoolLevelLinkedFile, SchoolLevelRepository, SchoolLevelLinkedFileRepository>
        implements ISchoolLevelMultiFileService {


    @Override
    protected String getUploadDirectory() {
        return "/SchoolLevel/files";
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.DEFAULT_TENANT_NAME)
                .entity(SchoolLevelLinkedFile.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("SCLLF")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}
