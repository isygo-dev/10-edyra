package eu.isygoit.service.impl;

import eu.isygoit.annotation.*;
import eu.isygoit.com.rest.service.tenancy.MultiFileTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Message;
import eu.isygoit.model.MessageLinkedFile;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.dms.DmsLinkedFileFeignService;
import eu.isygoit.remote.kms.KmsIncrementalKeyFeignService;
import eu.isygoit.repository.MessageLinkedFileRepository;
import eu.isygoit.repository.MessageRepository;
import eu.isygoit.service.IMessageMultiFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Multi-file service implementation for {@link Message}.
 * <p>
 * Mirrors {@link InstitutionMultiFileService} for consistency across the studio domain.
 */
@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyFeignService.class)
@InjectDmsLinkedFileService(value = DmsLinkedFileFeignService.class)
@InjectRepository(value = MessageRepository.class)
@InjectLinkedFileRepository(value = MessageLinkedFileRepository.class)
public class MessageMultiFileService
        extends MultiFileTenantService<Long, Message, MessageLinkedFile, MessageRepository, MessageLinkedFileRepository>
        implements IMessageMultiFileService {

    @Override
    protected String getUploadDirectory() {
        return "/Message/files";
    }

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.DEFAULT_TENANT_NAME)
                .entity(MessageLinkedFile.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("SDLF")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}