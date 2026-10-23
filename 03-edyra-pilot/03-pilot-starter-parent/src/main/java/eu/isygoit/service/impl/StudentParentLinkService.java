package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.CrudService;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.model.StudentParentLink;
import eu.isygoit.repository.StudentParentLinkRepository;
import eu.isygoit.service.IStudentParentLinkService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectRepository(value = StudentParentLinkRepository.class)
public class StudentParentLinkService
        extends CrudService<Long, StudentParentLink, StudentParentLinkRepository>
        implements IStudentParentLinkService {
}