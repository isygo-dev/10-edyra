package eu.isygoit.mapper;

import eu.isygoit.dto.data.SettingsDto;
import eu.isygoit.model.Settings;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface SettingsMapper extends EntityMapper<Settings, SettingsDto> {

}
