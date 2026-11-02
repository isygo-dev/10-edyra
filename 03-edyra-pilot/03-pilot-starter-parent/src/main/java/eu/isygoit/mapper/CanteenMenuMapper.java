package eu.isygoit.mapper;

import eu.isygoit.dto.data.CanteenMenuDto;
import eu.isygoit.model.CanteenMenu;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface CanteenMenuMapper extends EntityMapper<CanteenMenu, CanteenMenuDto> {
}
