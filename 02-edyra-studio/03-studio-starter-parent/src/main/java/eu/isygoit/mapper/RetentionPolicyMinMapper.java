package eu.isygoit.mapper;

import eu.isygoit.dto.data.RetentionPolicyMinDto;
import eu.isygoit.model.RetentionPolicy;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link RetentionPolicy}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface RetentionPolicyMinMapper extends EntityMapper<RetentionPolicy, RetentionPolicyMinDto> {
}