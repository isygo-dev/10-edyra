package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.model.RiskAssessment;
import eu.isygoit.repository.RiskAssessmentRepository;
import eu.isygoit.service.IRiskAssessmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectRepository(value = RiskAssessmentRepository.class)
public class RiskAssessmentService
        extends CrudTenantService<Long, RiskAssessment, RiskAssessmentRepository>
        implements IRiskAssessmentService {
}