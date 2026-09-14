package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectLinkedFileRepository;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.MultiFileTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.SchoolLevel;
import eu.isygoit.model.SchoolLevelLinkedFile;
import eu.isygoit.model.schema.ComSchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyService;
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
@InjectCodeGenKms(value = KmsIncrementalKeyService.class)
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
