package eu.isygoit.mapper;

import eu.isygoit.dto.data.RetentionPolicyDto;
import eu.isygoit.model.RetentionPolicy;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link RetentionPolicy} ↔ {@link RetentionPolicyDto}.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface RetentionPolicyMapper extends EntityMapper<RetentionPolicy, RetentionPolicyDto> {
}