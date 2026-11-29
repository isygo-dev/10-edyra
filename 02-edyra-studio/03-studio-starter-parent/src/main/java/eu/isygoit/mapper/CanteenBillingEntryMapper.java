package eu.isygoit.mapper;

import eu.isygoit.dto.data.CanteenBillingEntryDto;
import eu.isygoit.model.CanteenBillingEntry;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface CanteenBillingEntryMapper extends EntityMapper<CanteenBillingEntry, CanteenBillingEntryDto> {
}
