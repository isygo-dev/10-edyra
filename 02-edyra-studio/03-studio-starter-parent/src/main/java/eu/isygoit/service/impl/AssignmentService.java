package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.model.Assignment;
import eu.isygoit.repository.AssignmentRepository;
import eu.isygoit.service.IAssignmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectRepository(value = AssignmentRepository.class)
public class AssignmentService
        extends CrudTenantService<Long, Assignment, AssignmentRepository>
        implements IAssignmentService {
}