package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.model.AuditLog;
import eu.isygoit.repository.AuditLogRepository;
import eu.isygoit.service.IAuditLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectRepository(value = AuditLogRepository.class)
public class AuditLogService
        extends CrudTenantService<Long, AuditLog, AuditLogRepository>
        implements IAuditLogService {
}