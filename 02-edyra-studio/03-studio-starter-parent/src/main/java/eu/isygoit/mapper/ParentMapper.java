package eu.isygoit.mapper;

import eu.isygoit.dto.data.ParentDto;
import eu.isygoit.model.Parent;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Parent} ↔ {@link ParentDto}.
 * <p>
 * Mirrors {@link InstitutionMapper} for consistency across the studio domain.
 * <p>
 * Nested collections ({@code additionalFiles}, {@code tags}) are mapped
 * automatically by MapStruct using the registered
 * {@link ParentLinkedFileMapper} bean.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface ParentMapper extends EntityMapper<Parent, ParentDto> {
}