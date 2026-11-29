package eu.isygoit.service.impl;

import eu.isygoit.annotation.InjectRepository;
import eu.isygoit.com.rest.service.CrudService;
import eu.isygoit.model.TimeTableSlot;
import eu.isygoit.repository.TimeTableSlotRepository;
import eu.isygoit.service.ITimeTableSlotService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@Transactional
@InjectRepository(value = TimeTableSlotRepository.class)
public class TimeTableSlotService
        extends CrudService<Long, TimeTableSlot, TimeTableSlotRepository>
        implements ITimeTableSlotService {

    @Override
    @Transactional
    public TimeTableSlot create(TimeTableSlot slot) {
        validateHeadcount(slot);
        return super.create(slot);
    }

    @Override
    @Transactional
    public TimeTableSlot update(TimeTableSlot slot) {
        validateHeadcount(slot);
        return super.update(slot);
    }

    private void validateHeadcount(TimeTableSlot slot) {
        if (slot.getExpectedHeadcount() != null && slot.getExpectedHeadcount() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Expected headcount cannot be negative.");
        }
    }
}