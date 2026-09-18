package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.model.Enrollment;
import eu.isygoit.repository.EnrollmentRepository;
import eu.isygoit.service.IEnrollmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectRepository(value = EnrollmentRepository.class)
public class EnrollmentService
        extends CrudTenantService<Long, Enrollment, EnrollmentRepository>
        implements IEnrollmentService {
}