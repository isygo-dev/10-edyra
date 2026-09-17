package eu.isygoit.mapper;

import eu.isygoit.dto.data.ParentMinDto;
import eu.isygoit.model.Parent;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link Parent} ↔ {@link ParentMinDto}.
 * <p>
 * Used when a lightweight parent reference is needed (e.g. inside
 * {@code StudentParentLinkDto}).
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface ParentMinMapper extends EntityMapper<Parent, ParentMinDto> {
}