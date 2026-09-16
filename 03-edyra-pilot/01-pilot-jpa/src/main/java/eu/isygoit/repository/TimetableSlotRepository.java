package eu.isygoit.repository;

import eu.isygoit.enums.IEnumTimeSlotStatus;
import eu.isygoit.model.*;
import eu.isygoit.repository.tenancy.JpaPagingAndSortingTenantAssignableRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.util.List;

@Repository
public interface TimetableSlotRepository extends JpaPagingAndSortingTenantAssignableRepository<TimetableSlot, Long> {

}