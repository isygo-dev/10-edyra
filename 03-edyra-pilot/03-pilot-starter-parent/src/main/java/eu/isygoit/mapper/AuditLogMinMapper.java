package eu.isygoit.mapper;

import eu.isygoit.dto.data.AuditLogMinDto;
import eu.isygoit.model.AuditLog;
import org.mapstruct.Mapper;
import org.mapstruct.NullValueCheckStrategy;

/**
 * Lightweight projection mapper for {@link AuditLog} — used in list /
 * lookup endpoints. See {@link AuditLogMapper} for the detail projection.
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, componentModel = "spring")
public interface AuditLogMinMapper extends EntityMapper<AuditLog, AuditLogMinDto> {
}
