package eu.isygoit.mapper;

import eu.isygoit.dto.data.SchoolSiteDto;
import eu.isygoit.model.SchoolSite;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SchoolSiteMapper extends EntityMapper<SchoolSite, SchoolSiteDto> {
}
