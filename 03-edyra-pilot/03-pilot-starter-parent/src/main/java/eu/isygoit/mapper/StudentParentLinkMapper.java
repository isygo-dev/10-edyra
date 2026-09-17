package eu.isygoit.mapper;

import eu.isygoit.dto.data.StudentParentLinkDto;
import eu.isygoit.model.StudentParentLink;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link StudentParentLink} ↔ {@link StudentParentLinkDto}.
 * <p>
 * The {@code father} and {@code mother} fields are mapped automatically by
 * MapStruct using the registered {@link ParentMinMapper} bean.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StudentParentLinkMapper extends EntityMapper<StudentParentLink, StudentParentLinkDto> {
}