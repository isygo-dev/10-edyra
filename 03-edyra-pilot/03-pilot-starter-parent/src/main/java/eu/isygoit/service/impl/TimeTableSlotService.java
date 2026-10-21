package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.CrudService;
import eu.isygoit.com.rest.service.tenancy.CrudTenantService;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.repository.TimeTableSlotRepository;
import eu.isygoit.service.ITimeTableSlotService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
@InjectRepository(value = TimeTableSlotRepository.class)
public class TimeTableSlotService
        extends CrudService<Long, TimeTableSlot, TimeTableSlotRepository>
        implements ITimeTableSlotService {
}