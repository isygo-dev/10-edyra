package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectLinkedFileRepository;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.MultiFileTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Student;
import eu.isygoit.model.StudentLinkedFile;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyService;
import eu.isygoit.repository.StudentLinkedFileRepository;
import eu.isygoit.repository.StudentRepository;
import eu.isygoit.service.IStudentMultiFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Multi-file service implementation for {@link Student}.
 * <p>
 * Mirrors {@link InstitutionMultiFileService} for consistency across the pilot domain.
 */
@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyService.class)
@InjectRepository(value = StudentRepository.class)
@InjectLinkedFileRepository(value = StudentLinkedFileRepository.class)
public class StudentMultiFileService
        extends MultiFileTenantService<Long, Student, StudentLinkedFile, StudentRepository, StudentLinkedFileRepository>
        implements IStudentMultiFileService {

    @Override
    protected String getUploadDirectory() {
        return "/Student/files";
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.DEFAULT_TENANT_NAME)
                .entity(StudentLinkedFile.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("SDLF")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}