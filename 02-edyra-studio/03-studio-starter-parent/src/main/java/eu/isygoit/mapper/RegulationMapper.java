package eu.isygoit.mapper;

import eu.isygoit.dto.data.RegulationDto;
import eu.isygoit.model.Regulation;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface RegulationMapper extends EntityMapper<Regulation, RegulationDto> {

}
