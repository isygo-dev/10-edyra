package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CodeAssignableTenantService;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.constants.TenantConstants;
import eu.isygoit.model.AppNextCode;
import eu.isygoit.model.Message;
import eu.isygoit.model.Student;
import eu.isygoit.model.schema.SchemaColumnConstantName;
import eu.isygoit.repository.MessageRepository;
import eu.isygoit.service.IMessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectRepository(value = MessageRepository.class)
public class MessageService
        extends CodeAssignableTenantService<Long, Message, MessageRepository>
        implements IMessageService {

    @Override
    public AppNextCode initCodeGenerator() {
        return AppNextCode.builder()
                .tenant(TenantConstants.SUPER_TENANT_NAME)
                .entity(Message.class.getSimpleName())
                .attribute(SchemaColumnConstantName.C_CODE)
                .prefix("MSG")
                .valueLength(6L)
                .codeValue(1L)
                .increment(1)
                .build();
    }
}