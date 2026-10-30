package eu.isygoit.mapper;

import eu.isygoit.dto.data.RecipientGroupDto;
import eu.isygoit.model.RecipientGroup;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;


@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface RecipientGroupMapper extends EntityMapper<RecipientGroup, RecipientGroupDto> {
}