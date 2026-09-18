package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.model.Message;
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
        extends CrudTenantService<Long, Message, MessageRepository>
        implements IMessageService {
}