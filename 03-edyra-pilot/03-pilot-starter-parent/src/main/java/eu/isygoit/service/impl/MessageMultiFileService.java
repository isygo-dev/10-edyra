package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectCodeGen;
import eu.isygoit.annotation.InjectCodeGenKms;
import eu.isygoit.annotation.InjectLinkedFileRepository;
import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.MultiFileTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Message;
import eu.isygoit.model.MessageLinkedFile;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.remote.kms.KmsIncrementalKeyService;
import eu.isygoit.repository.MessageLinkedFileRepository;
import eu.isygoit.repository.MessageRepository;
import eu.isygoit.service.IMessageMultiFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Multi-file service implementation for {@link Message}.
 * <p>
 * Mirrors {@link InstitutionMultiFileService} for consistency across the pilot domain.
 */
@Slf4j
@Service
@Transactional
@InjectCodeGen(value = NextCodeService.class)
@InjectCodeGenKms(value = KmsIncrementalKeyService.class)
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