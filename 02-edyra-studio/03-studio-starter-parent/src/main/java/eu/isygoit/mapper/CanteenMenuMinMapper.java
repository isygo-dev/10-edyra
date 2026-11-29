package eu.isygoit.mapper;

import eu.isygoit.dto.data.CanteenMenuMinDto;
import eu.isygoit.model.CanteenMenu;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface CanteenMenuMinMapper extends EntityMapper<CanteenMenu, CanteenMenuMinDto> {
}
