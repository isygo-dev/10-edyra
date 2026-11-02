package eu.isygoit.mapper;

import eu.isygoit.dto.data.CanteenBillingEntryMinDto;
import eu.isygoit.model.CanteenBillingEntry;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface CanteenBillingEntryMinMapper
        extends EntityMapper<CanteenBillingEntry, CanteenBillingEntryMinDto> {
}
