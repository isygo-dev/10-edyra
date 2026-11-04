package eu.isygoit.mapper;

import eu.isygoit.dto.data.SchoolSiteMinDto;
import eu.isygoit.model.SchoolSite;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SchoolSiteMinMapper extends EntityMapper<SchoolSite, SchoolSiteMinDto> {
}
