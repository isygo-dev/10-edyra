package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.model.Kpi;
import eu.isygoit.repository.KpiRepository;
import eu.isygoit.service.IKpiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectRepository(value = KpiRepository.class)
public class KpiService
        extends CrudTenantService<Long, Kpi, KpiRepository>
        implements IKpiService {
}