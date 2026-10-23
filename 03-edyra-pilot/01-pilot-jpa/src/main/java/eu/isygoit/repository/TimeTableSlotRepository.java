package eu.isygoit.repository;

import eu.isygoit.model.TimeTableSlot;
import org.springframework.stereotype.Repository;

@Repository
public interface TimeTableSlotRepository extends JpaPagingAndSortingRepository<TimeTableSlot, Long> {

}