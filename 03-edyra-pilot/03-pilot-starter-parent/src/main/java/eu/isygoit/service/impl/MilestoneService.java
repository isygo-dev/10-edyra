package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.CrudService;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.model.Milestone;
import eu.isygoit.repository.MilestoneRepository;
import eu.isygoit.service.IMilestoneService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectRepository(value = MilestoneRepository.class)
public class MilestoneService
        extends CrudService<Long, Milestone, MilestoneRepository>
        implements IMilestoneService {
}