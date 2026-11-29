package eu.isygoit.mapper;

import eu.isygoit.dto.data.StudentParentLinkDto;
import eu.isygoit.model.StudentParentLink;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Mapper for {@link StudentParentLink} ↔ {@link StudentParentLinkDto}.
 * <p>
 * Write-side fields {@code father} / {@code mother} (String, business codes)
 * are mapped one-to-one. The read-only references {@code fatherRef} /
 * {@code motherRef} are mapped by MapStruct using the registered
 * {@link ParentMinMapper} bean.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface StudentParentLinkMapper extends EntityMapper<StudentParentLink, StudentParentLinkDto> {
}