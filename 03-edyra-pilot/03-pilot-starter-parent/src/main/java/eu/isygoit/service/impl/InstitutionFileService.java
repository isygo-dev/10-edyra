package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectLinkedFileRepository;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.FileTenantService;
import eu.isygoit.com.rest.service.tenancy.MultiFileTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Institution;
import eu.isygoit.model.InstitutionLinkedFile;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyService;
import eu.isygoit.repository.InstitutionLinkedFileRepository;
import eu.isygoit.repository.InstitutionRepository;
import eu.isygoit.service.IInstitutionFileService;
import eu.isygoit.service.IInstitutionMultiFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyService.class)
@InjectRepository(value = InstitutionRepository.class)
public class InstitutionFileService
        extends FileTenantService<Long, Institution, InstitutionRepository>
        implements IInstitutionFileService {


    @Override
    protected String getUploadDirectory() {
        return "/Institution/file";
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.DEFAULT_TENANT_NAME)
                .entity(InstitutionLinkedFile.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("INSTF")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}
