package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectLinkedFileRepository;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.MultiFileTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AcademicPeriod;
import eu.isygoit.model.AcademicPeriodLinkedFile;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.schema.ComSchemaColumnConstantName;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyService;
import eu.isygoit.repository.AcademicPeriodLinkedFileRepository;
import eu.isygoit.repository.AcademicPeriodRepository;
import eu.isygoit.service.IAcademicPeriodMultiFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyService.class)
@InjectRepository(value = AcademicPeriodRepository.class)
@InjectLinkedFileRepository(value = AcademicPeriodLinkedFileRepository.class)
public class AcademicPeriodMultiFileService
        extends MultiFileTenantService<Long, AcademicPeriod, AcademicPeriodLinkedFile, AcademicPeriodRepository, AcademicPeriodLinkedFileRepository>
        implements IAcademicPeriodMultiFileService {


    @Override
    protected String getUploadDirectory() {
        return "/AcademicPeriod/files";
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.DEFAULT_TENANT_NAME)
                .entity(AcademicPeriodLinkedFile.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("SCLLF")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}
