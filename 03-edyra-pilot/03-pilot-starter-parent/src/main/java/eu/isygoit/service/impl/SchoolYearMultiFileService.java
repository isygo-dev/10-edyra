package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectLinkedFileRepository;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.MultiFileTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.SchoolYear;
import eu.isygoit.model.SchoolYearLinkedFile;
import eu.isygoit.model.schema.ComSchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyService;
import eu.isygoit.repository.SchoolYearLinkedFileRepository;
import eu.isygoit.repository.SchoolYearRepository;
import eu.isygoit.service.ISchoolYearMultiFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyService.class)
@InjectRepository(value = SchoolYearRepository.class)
@InjectLinkedFileRepository(value = SchoolYearLinkedFileRepository.class)
public class SchoolYearMultiFileService
        extends MultiFileTenantService<Long, SchoolYear, SchoolYearLinkedFile, SchoolYearRepository, SchoolYearLinkedFileRepository>
        implements ISchoolYearMultiFileService {


    @Override
    protected String getUploadDirectory() {
        return "/SchoolYear/files";
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.DEFAULT_TENANT_NAME)
                .entity(SchoolYearLinkedFile.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("SCYLF")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}
