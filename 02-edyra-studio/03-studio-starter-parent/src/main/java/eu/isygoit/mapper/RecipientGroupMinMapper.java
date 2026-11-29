package eu.isygoit.mapper;

import eu.isygoit.dto.data.RecipientGroupMinDto;
import eu.isygoit.model.RecipientGroup;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link RecipientGroup}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface RecipientGroupMinMapper extends EntityMapper<RecipientGroup, RecipientGroupMinDto> {
}