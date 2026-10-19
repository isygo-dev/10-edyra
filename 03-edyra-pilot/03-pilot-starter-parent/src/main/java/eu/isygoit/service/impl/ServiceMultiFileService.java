package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectLinkedFileRepository;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.MultiFileTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.ServiceLinkedFile;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyService;
import eu.isygoit.repository.ServiceLinkedFileRepository;
import eu.isygoit.repository.ServiceRepository;
import eu.isygoit.service.IServiceMultiFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Multi-file service implementation for {@link eu.isygoit.model.Service}.
 * <p>Mirrors {@link StudentMultiFileService} for consistency across the pilot domain.
 */
@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyService.class)
@InjectRepository(value = ServiceRepository.class)
@InjectLinkedFileRepository(value = ServiceLinkedFileRepository.class)
public class ServiceMultiFileService
        extends MultiFileTenantService<Long, eu.isygoit.model.Service, ServiceLinkedFile,
        ServiceRepository, ServiceLinkedFileRepository>
        implements IServiceMultiFileService {

    @Override
    protected String getUploadDirectory() {
        return "/Service/files";
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.DEFAULT_TENANT_NAME)
                .entity(ServiceLinkedFile.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("SRVLF")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}